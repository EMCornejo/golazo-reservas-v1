# GolazoReservas ⚽

**Sistema Web Distribuido para la Gestión y Reserva de Canchas Deportivas del Complejo Deportivo "El Golazo"**
Curso: Soluciones Web y Aplicaciones Distribuidas · Grupo 7 · Docente: MSc. Victor Muguerza

Aplicación distribuida en **3 capas** (N-Capas):

| Capa | Tecnología | Carpeta |
|------|-----------|---------|
| Presentación (SPA) | Angular 18 (standalone), Bootstrap 5, SASS, Flexbox y CSS Grid | `frontend/` |
| Lógica de negocio (API REST) | Java 17, Spring Boot 3.3, Spring Security + JWT, Bean Validation, Swagger/OpenAPI | `backend/` |
| Persistencia | Spring Data JPA (Hibernate) sobre **MySQL 8** (o H2 en memoria para la demo) | `database/` |

---

## 1. Requisitos

- Java **17** o superior y Maven 3.9+ (o usar el IDE: IntelliJ / Eclipse / VS Code)
- Node.js **18.19+ / 20+** y npm
- MySQL **8** (opcional: se puede ejecutar sin MySQL con el perfil `h2`)

## 2. Ejecución rápida (sin instalar MySQL)

```bash
# Terminal 1 – Backend con base de datos en memoria H2
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Terminal 2 – Frontend
cd frontend
npm install
npm start          # abre http://localhost:4200
```

## 3. Ejecución con MySQL

1. Crear la base (opcional, el backend la crea solo): `mysql -u root -p < database/01_schema.sql`
2. Ajustar credenciales en `backend/src/main/resources/application-mysql.properties`
   o con variables de entorno `DB_URL`, `DB_USER`, `DB_PASSWORD` (por defecto `root` / `root`).
3. `cd backend && mvn spring-boot:run`  (el perfil por defecto es `mysql`)
4. `cd frontend && npm install && npm start`

## 4. Con Docker (todo en un comando)

```bash
docker compose up --build
# Web: http://localhost:4200  ·  API: http://localhost:8080  ·  MySQL: 3306
```

## 5. Accesos

| Recurso | URL |
|---------|-----|
| Aplicación web | http://localhost:4200 |
| Swagger UI (documentación y pruebas de la API) | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Consola H2 (solo perfil h2) | http://localhost:8080/h2-console (JDBC: `jdbc:h2:mem:golazo`, usuario `sa`) |

**Usuarios de prueba** (se crean automáticamente al primer arranque):

| Rol | Correo | Contraseña |
|-----|--------|-----------|
| Administrador | admin@golazo.pe | Admin2026 |
| Cliente | cliente@golazo.pe | Cliente2026 |

En Swagger: ejecutar `POST /api/auth/login`, copiar el `token` y pulsar **Authorize**.

## 6. Pruebas automáticas

```bash
cd backend
mvn test
```
- `PatronesTest`: patrones Decorator (tarifa y recargo nocturno), Factory (validación por medio de pago) y Singleton.
- `ReservaFlujoIntegrationTest`: flujo completo con MockMvc — reserva (total S/ 120, adelanto 50 %), **cruce de horario → 409**, cliente sin acceso al panel admin → 403, pago Yape sin N.° de operación → 400, validación del pago → reserva *Confirmada* con historial; validaciones de registro (DNI 8 dígitos, celular 9 dígitos que inicia en 9).

---

## 7. Cobertura de requerimientos (Capítulo 3)

| RF | Descripción | Implementación |
|----|-------------|----------------|
| RF-01 | Registro de clientes con validaciones | `AuthController /registro`, `RegistroRequest` (Bean Validation) + formulario reactivo `registro.component` |
| RF-02 | Login con JWT y redirección por rol | `JwtService`, `AuthService`, `login.component` |
| RF-03 | Autorización por rol (API y rutas) | `SecurityConfig` + `@PreAuthorize`; `authGuard` y `roleGuard` en Angular |
| RF-04 | CRUD de canchas, no eliminar con reservas futuras | `CanchaController` (show/create/update/delete), `canchas-admin.component` |
| RF-05 | Disponibilidad por fecha y tipo (Disponible/Ocupada/Bloqueada/Mi reserva) | `DisponibilidadService`, `reservar.component` (CSS Grid, query params `?fecha=&tipo=`) |
| RF-06/07/08 | Reserva 1–2 h, verificación transaccional de cruces (409), tarifa/adelanto/saldo | `ReservaService.crear` con `@Transactional` + **bloqueo pesimista** de la cancha |
| RF-09 | Ciclo de estados y liberación automática tras 30 min | `ReservaScheduler` (`@Scheduled`) |
| RF-10 | Cancelación cliente (24 h antes) y admin; reprogramación | `cancelarCliente`, `cancelarAdmin`, `modificar` |
| RF-11 | Historial y detalle del cliente | `mis-reservas`, `detalle-reserva` (paginado) |
| RF-12 | Reservas manuales y bloqueos por mantenimiento | `POST /api/admin/reservas`, `BloqueoService` |
| RF-13 | Informar pago (Efectivo, Transferencia, Yape, Plin) | `PagoService.registrar` + `ValidadorPagoFactory` |
| RF-14 | Validar/rechazar pagos (motivo obligatorio) | `PATCH /api/admin/pagos/{id}/validar|rechazar` |
| RF-15 | Dashboard del día | `ReporteService.dashboard`, `dashboard.component` |
| RF-16 | Listar y filtrar reservas, pagos, clientes | Endpoints paginados con `Pageable` + `app-paginador` |
| RF-17 | Reportes de ocupación e ingresos por periodo, cancha y medio | `ReporteRepository` (EntityManager + JPQL), exportación CSV |

**Parámetros de negocio configurables** desde *Panel → Parámetros* (sin tocar código): adelanto 50 %, retención 30 min, anticipación 30 días, cancelación 24 h, recargo nocturno.

**No funcionales:** contraseñas con BCrypt (12), JWT con expiración (8 h), CORS restringido al dominio del frontend, cabeceras de seguridad (CSP, frame-options), prevención de inyección SQL (JPQL con parámetros nombrados), sin `innerHTML` (Angular escapa por defecto ante XSS), manejo global de errores sin exponer trazas (`GlobalExceptionHandler`), trazabilidad de cambios de estado (`historial_estados`: usuario, fecha, detalle), control de concurrencia (`@Version` + `PESSIMISTIC_WRITE`), botones ≥ 44 px, diseño responsive.

## 8. Temas del sílabo aplicados

| Tema | Dónde |
|------|-------|
| Arquitectura N-Capas | Controller → Service → Repository → Entity, DTOs separados |
| Patrón **Singleton** | `pattern/singleton/RelojNegocio` (holder idiom) y servicios Angular `providedIn: 'root'` |
| Patrón **Factory** | `pattern/factory/ValidadorPagoFactory` |
| Patrón **Decorador** | `pattern/decorator/` – `TarifaBase` → `RecargoNocturnoDecorator` → `RedondeoDecorator` |
| Bootstrap, SASS, Flexbox, Grid | `frontend/src/styles.scss` (variables SASS sobre Bootstrap, grilla de disponibilidad con CSS Grid) |
| Angular: componentes, interpolación, property binding, directivas | Todos los componentes; directiva propia `appSoloNumeros`; `@if/@for` |
| Comunicación entre componentes | `@Input` (`app-estado-badge`), `@Output` (`app-paginador`), servicio compartido (`NotificacionService`) |
| Servicios y Data Services | `core/services/*.service.ts` |
| Routing y Query Params | `app.routes.ts` (lazy loading), `?fecha=&tipo=`, `?returnUrl=`, `:id` |
| Peticiones HTTP, Autenticación y Autorización | `HttpClient`, `jwtInterceptor`, `errorInterceptor`, `authGuard`, `roleGuard` |
| CORS | `SecurityConfig.corsConfigurationSource()` |
| Spring Data, EntityManager, @Repository | `ReporteRepository` |
| JPA, JpaRepository, JPQL, Named Queries, named parameters | `@NamedQuery` en `Usuario` y `Reserva`, `@Query` con `:parametros` |
| CRUD API REST (show, create, update, delete) | `CanchaController` |
| Spring Security, JWT | `security/` |
| Transacciones, `@Transactional`, rollback | Servicios (`rollbackFor = Exception.class`, `readOnly`, `Propagation.MANDATORY`) |
| Paginación con Spring Boot | `Pageable`, `@PageableDefault`, `PageResponse` |
| Pruebas de API y documentación Swagger | `src/test`, springdoc-openapi |
| Automatización de procesos | `ReservaScheduler` |
| Despliegue | `Dockerfile` (backend y frontend), `docker-compose.yml`, `environment.prod.ts` |

## 9. Estructura del proyecto

```text
golazo-reservas/
├── backend/                         API REST Spring Boot
│   ├── pom.xml  Dockerfile
│   └── src/
│       ├── main/java/pe/golazo/reservas/
│       │   ├── config/       SecurityConfig, OpenApiConfig, DataInitializer
│       │   ├── controller/   Auth, Cancha, Reserva, Admin, ParametroPublico
│       │   ├── dto/          Requests / Responses (records)
│       │   ├── entity/       Usuario, Cancha, Reserva, Pago, Bloqueo, HistorialEstado, Parametro
│       │   ├── enums/        Rol, estados, tipos, medios de pago
│       │   ├── exception/    BusinessException, GlobalExceptionHandler
│       │   ├── pattern/      singleton/, factory/, decorator/
│       │   ├── repository/   JpaRepository + ReporteRepository (EntityManager)
│       │   ├── scheduler/    ReservaScheduler
│       │   ├── security/     JwtService, JwtAuthFilter, UsuarioPrincipal
│       │   └── service/      Auth, Cancha, Disponibilidad, Reserva, Pago, Bloqueo, Cliente, Reporte, Parametro, Tarifa, Historial
│       ├── main/resources/   application*.properties (mysql / h2)
│       └── test/             pruebas unitarias e integración
├── frontend/                        SPA Angular
│   ├── angular.json  package.json  Dockerfile  nginx.conf
│   └── src/app/
│       ├── core/       models, services, guards, interceptors
│       ├── shared/     componentes, pipes, directivas, utilidades
│       ├── layout/     navbar, footer, admin-layout
│       └── features/   public/, auth/, cliente/, admin/
├── database/          01_schema.sql, 02_datos_iniciales.sql
├── docs/capturas/     capturas de pantalla
└── docker-compose.yml
```

## 10. Endpoints principales

| Método | Ruta | Rol |
|--------|------|-----|
| POST | `/api/auth/registro`, `/api/auth/login` | Público |
| GET | `/api/canchas`, `/api/canchas/{id}` | Público |
| GET | `/api/disponibilidad?fecha=YYYY-MM-DD&tipo=FUTBOL_7` | Autenticado |
| POST | `/api/reservas` · GET `/api/reservas/mis` · GET `/api/reservas/{id}` · PATCH `/api/reservas/{id}/cancelar` | Cliente |
| POST | `/api/reservas/{id}/pagos` | Cliente |
| GET | `/api/admin/dashboard`, `/api/admin/reportes?desde&hasta` | Admin |
| GET/POST/PUT/PATCH | `/api/admin/reservas[/{id}[/cancelar|/completar]]` | Admin |
| GET/PATCH | `/api/admin/pagos[/{id}/validar|/rechazar]` | Admin |
| GET/POST/PUT/PATCH/DELETE | `/api/admin/canchas[/{id}[/estado]]` | Admin |
| GET/POST/DELETE | `/api/admin/bloqueos` · GET `/api/admin/clientes?q=` · GET/PUT `/api/admin/parametros` | Admin |

## 11. Subir a GitHub

```bash
cd golazo-reservas
git init
git add .
git commit -m "GolazoReservas - entrega final"
git branch -M main
git remote add origin https://github.com/<usuario>/golazo-reservas.git
git push -u origin main
```
El `.gitignore` ya excluye `node_modules/`, `target/` y `dist/`.
