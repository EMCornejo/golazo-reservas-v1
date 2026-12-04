package pe.golazo.reservas.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.golazo.reservas.entity.Usuario;
import pe.golazo.reservas.enums.Rol;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByDni(String dni);
    Page<Usuario> findByRol(Rol rol, Pageable pageable);
    long countByRol(Rol rol);

    /** Usa la Named Query Usuario.buscarClientes con parametros nombrados (previene inyeccion SQL). */
    @Query(name = "Usuario.buscarClientes",
           countQuery = "SELECT COUNT(u) FROM Usuario u WHERE u.rol = pe.golazo.reservas.enums.Rol.CLIENTE AND " +
                "(LOWER(u.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR LOWER(u.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) " +
                "OR u.dni LIKE CONCAT('%', :texto, '%') OR LOWER(u.correo) LIKE LOWER(CONCAT('%', :texto, '%')))")
    Page<Usuario> buscarClientes(@Param("texto") String texto, Pageable pageable);
}
