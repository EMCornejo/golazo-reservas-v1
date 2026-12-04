-- Datos de referencia. El backend los inserta automaticamente al primer arranque
-- (DataInitializer), incluidos los usuarios con contrasena cifrada en BCrypt.
USE golazo_reservas;
INSERT IGNORE INTO parametros (clave, valor, descripcion) VALUES
 ('adelanto_pct','50','Adelanto requerido (% del total de la reserva)'),
 ('retencion_min','30','Tiempo de retencion de una reserva Pendiente de pago (minutos)'),
 ('anticipacion_max_dias','30','Anticipacion maxima para reservar (dias)'),
 ('cancelacion_horas','24','Plazo minimo de cancelacion por el cliente (horas antes del inicio)'),
 ('recargo_nocturno_pct','0','Recargo por iluminacion nocturna (% por hora)'),
 ('hora_nocturna','18:00','Hora desde la que aplica el recargo nocturno (HH:mm)');
INSERT IGNORE INTO canchas (nombre, tipo, capacidad, tarifa_hora, hora_apertura, hora_cierre, estado, descripcion) VALUES
 ('Cancha 1','FUTBOL_7',14,80.00,'08:00','23:00','ACTIVA','Grass sintetico, iluminacion LED'),
 ('Cancha 2','FUTBOL_7',14,80.00,'08:00','23:00','ACTIVA','Grass sintetico, tribuna lateral'),
 ('Cancha 3','FUTBOL_7',14,75.00,'08:00','23:00','ACTIVA','Grass sintetico'),
 ('Cancha 4','FUTBOL_5',10,60.00,'08:00','23:00','ACTIVA','Grass sintetico, techada'),
 ('Cancha 5','FUTBOL_5',10,60.00,'08:00','23:00','ACTIVA','Grass sintetico'),
 ('Losa Multiusos','LOSA_MULTIUSOS',12,50.00,'08:00','23:00','ACTIVA','Futsal, voley y basquet');
