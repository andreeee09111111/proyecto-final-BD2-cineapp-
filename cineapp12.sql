-- ============================================================
-- PROYECTO FINAL CINEAPP - SCRIPT COMPLETO CON VENTAS Y REPORTES
-- ============================================================

-- 1) Crear base de datos
DROP DATABASE IF EXISTS cineapp12;
CREATE DATABASE cineapp12;
USE cineapp12;

-- 2) Tablas principales (las mismas que tenías)
CREATE TABLE usuarios (
  id_usuario BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  ap_paterno VARCHAR(100),
  ap_materno VARCHAR(100),
  email VARCHAR(150) NOT NULL UNIQUE,
  telefono VARCHAR(30),
  password VARCHAR(255) NOT NULL,
  fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE peliculas (
  id_pelicula BIGINT PRIMARY KEY AUTO_INCREMENT,
  titulo VARCHAR(200) NOT NULL,
  director VARCHAR(100),
  fecha_estreno DATE,
  clasificacion VARCHAR(10)
);

CREATE TABLE salas (
  id_sala BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  capacidad INT NOT NULL
);

CREATE TABLE funciones (
  id_funcion BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_pelicula BIGINT NOT NULL,
  id_sala BIGINT NOT NULL,
  fecha DATETIME NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (id_pelicula) REFERENCES peliculas(id_pelicula),
  FOREIGN KEY (id_sala) REFERENCES salas(id_sala)
);

CREATE TABLE compras (
  id_compra BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_usuario BIGINT NOT NULL,
  id_funcion BIGINT NOT NULL,
  cantidad INT NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  canal VARCHAR(20) NOT NULL,
  fecha_compra DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
  FOREIGN KEY (id_funcion) REFERENCES funciones(id_funcion)
);

CREATE TABLE pagos (
  id_pago BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_compra BIGINT NOT NULL,
  fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  monto DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (id_compra) REFERENCES compras(id_compra)
);

CREATE TABLE seguimiento_clientes(
  id_seguimiento BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_compra BIGINT NOT NULL,
  id_usuario BIGINT NOT NULL,
  canal VARCHAR(20) NOT NULL,
  nombre_cliente VARCHAR(150) NOT NULL,
  fecha_evento DATETIME NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3) Datos de ejemplo (los mismos que tenías)
INSERT INTO usuarios(nombre, ap_paterno, ap_materno, email, telefono, password)
VALUES
('Juan','Perez','Lopez','juan@example.com','555111222','1234'),
('Maria','Gomez','Santos','maria@example.com','555333444','abcd'),
('Luis','Martinez','Diaz','luis@example.com','555666777','qwerty'),
('Ana','Rodriguez','Garcia','ana@example.com','555888999','pass123'),
('Carlos','Hernandez','Luna','carlos@example.com','555000111','clave456');

INSERT INTO peliculas(titulo,director,fecha_estreno,clasificacion)
VALUES
('Avengers: Endgame','Anthony Russo','2019-04-26','B'),
('Titanic','James Cameron','1997-12-19','B15'),
('Super Mario Bros','Aaron Horvath','2023-04-07','AA'),
('Spider-Man: No Way Home','Jon Watts','2021-12-17','B'),
('The Batman','Matt Reeves','2022-03-04','B15'),
('Avatar: The Way of Water','James Cameron','2022-12-16','B');

INSERT INTO salas(nombre,capacidad) VALUES
('Sala 1 - Premium',120),
('Sala 2 - 3D',100),
('Sala 3 - IMAX',150),
('Sala 4 - Standard',80),
('Sala 5 - VIP',60);

INSERT INTO funciones(id_pelicula,id_sala,fecha,precio) VALUES
(1,1,'2025-10-10 18:00:00',95.00),
(1,1,'2025-10-10 21:00:00',95.00),
(2,2,'2025-10-10 17:30:00',85.00),
(3,3,'2025-10-10 16:00:00',75.00),
(3,3,'2025-10-10 19:00:00',75.00),
(4,4,'2025-10-11 18:30:00',65.00),
(5,5,'2025-10-11 20:00:00',110.00),
(6,1,'2025-10-11 17:00:00',90.00),
(6,2,'2025-10-12 19:30:00',90.00);

INSERT INTO compras(id_usuario,id_funcion,cantidad,total,canal,fecha_compra) VALUES
(1,1,2,190.00,'web','2025-10-01 10:30:00'),
(2,1,3,285.00,'app','2025-10-01 11:00:00'),
(3,1,1,95.00,'taquilla','2025-10-01 15:00:00'),
(4,2,4,380.00,'web','2025-10-02 12:00:00'),
(5,2,2,190.00,'app','2025-10-02 14:30:00'),
(1,3,2,170.00,'taquilla','2025-10-02 16:00:00'),
(3,3,3,255.00,'web','2025-10-03 09:00:00'),
(2,4,5,375.00,'app','2025-10-03 11:30:00'),
(4,4,2,150.00,'web','2025-10-03 13:00:00'),
(5,5,3,225.00,'taquilla','2025-10-04 10:00:00'),
(1,5,4,300.00,'app','2025-10-04 14:00:00'),
(3,6,2,130.00,'web','2025-10-04 16:30:00'),
(2,6,1,65.00,'taquilla','2025-10-05 12:00:00'),
(4,7,2,220.00,'app','2025-10-05 15:00:00'),
(5,7,3,330.00,'web','2025-10-06 10:30:00'),
(1,8,4,360.00,'taquilla','2025-10-06 13:00:00'),
(3,8,2,180.00,'app','2025-10-07 11:00:00'),
(2,9,3,270.00,'web','2025-10-07 14:30:00'),
(4,9,1,90.00,'taquilla','2025-10-08 16:00:00'),
(5,9,2,180.00,'app','2025-10-08 18:00:00');

INSERT INTO pagos(id_compra, monto)
SELECT id_compra, total FROM compras;

-- ============================================================
-- 4) PROCEDIMIENTOS ALMACENADOS - REPORTES COMPLETOS
-- ============================================================

-- 4.1 REPORTE DE VENTAS POR FECHA (Existente)
DROP PROCEDURE IF EXISTS reporte_ventas_por_fecha;
DELIMITER $$
CREATE PROCEDURE reporte_ventas_por_fecha(IN p_fecha DATE)
BEGIN
  SELECT c.id_compra, u.nombre AS cliente, p.titulo, s.nombre AS sala, 
         c.cantidad, c.total, c.canal, c.fecha_compra
  FROM compras c
  JOIN usuarios u ON u.id_usuario = c.id_usuario
  JOIN funciones f ON f.id_funcion = c.id_funcion
  JOIN peliculas p ON p.id_pelicula = f.id_pelicula
  JOIN salas s ON s.id_sala = f.id_sala
  WHERE DATE(c.fecha_compra) = p_fecha
  ORDER BY c.fecha_compra;

  SELECT p_fecha AS fecha, 
         IFNULL(SUM(total),0) AS total_ventas, 
         COUNT(*) AS n_compras,
         IFNULL(SUM(cantidad),0) AS total_boletos
  FROM compras
  WHERE DATE(fecha_compra) = p_fecha;
END$$
DELIMITER ;

-- 4.2 REPORTE DE CLIENTES FRECUENTES POR MES (Existente)
DROP PROCEDURE IF EXISTS clientes_frecuentes_mes;
DELIMITER $$
CREATE PROCEDURE clientes_frecuentes_mes(IN p_mes INT)
BEGIN
  SELECT u.id_usuario, 
         CONCAT(u.nombre, ' ', u.ap_paterno) AS nombre_completo, 
         COUNT(c.id_compra) AS compras,
         SUM(c.total) AS total_gastado
  FROM compras c
  JOIN usuarios u ON u.id_usuario = c.id_usuario
  WHERE MONTH(c.fecha_compra) = p_mes
  GROUP BY u.id_usuario, u.nombre, u.ap_paterno
  HAVING COUNT(c.id_compra) >= 3
  ORDER BY compras DESC;
END$$
DELIMITER ;

-- 4.3 REPORTE DE CLIENTES POR TRIMESTRE (Existente)
DROP PROCEDURE IF EXISTS reporte_clientes_trimestre;
DELIMITER $$
CREATE PROCEDURE reporte_clientes_trimestre(IN p_anio INT, IN p_trimestre INT)
BEGIN
  DECLARE v_ini DATE; 
  DECLARE v_fin DATE;

  IF p_trimestre = 1 THEN
    SET v_ini = STR_TO_DATE(CONCAT(p_anio,'-01-01'),'%Y-%m-%d');
    SET v_fin = STR_TO_DATE(CONCAT(p_anio,'-03-31'),'%Y-%m-%d');
  ELSEIF p_trimestre = 2 THEN
    SET v_ini = STR_TO_DATE(CONCAT(p_anio,'-04-01'),'%Y-%m-%d');
    SET v_fin = STR_TO_DATE(CONCAT(p_anio,'-06-30'),'%Y-%m-%d');
  ELSEIF p_trimestre = 3 THEN
    SET v_ini = STR_TO_DATE(CONCAT(p_anio,'-07-01'),'%Y-%m-%d');
    SET v_fin = STR_TO_DATE(CONCAT(p_anio,'-09-30'),'%Y-%m-%d');
  ELSE
    SET v_ini = STR_TO_DATE(CONCAT(p_anio,'-10-01'),'%Y-%m-%d');
    SET v_fin = STR_TO_DATE(CONCAT(p_anio,'-12-31'),'%Y-%m-%d');
  END IF;

  SELECT u.id_usuario, 
         CONCAT(u.nombre, ' ', u.ap_paterno) AS nombre_completo, 
         u.email,
         SUM(c.cantidad) AS total_boletos,
         SUM(c.total) AS total_gastado,
         COUNT(c.id_compra) AS total_compras
  FROM compras c
  JOIN usuarios u ON u.id_usuario = c.id_usuario
  WHERE c.fecha_compra BETWEEN v_ini AND v_fin
  GROUP BY u.id_usuario, u.nombre, u.ap_paterno, u.email
  ORDER BY total_gastado DESC;
END$$
DELIMITER ;

-- 4.4 REPORTE DE DISPONIBILIDAD (Existente)
DROP PROCEDURE IF EXISTS reporte_disponibilidad;
DELIMITER $$
CREATE PROCEDURE reporte_disponibilidad()
BEGIN
  SELECT f.id_funcion, 
         p.titulo AS pelicula,
         s.nombre AS sala,
         f.fecha,
         f.precio,
         s.capacidad AS capacidad_total,
         (s.capacidad - COALESCE(SUM(c.cantidad), 0)) AS asientos_disponibles,
         CONCAT(ROUND((COALESCE(SUM(c.cantidad), 0) / s.capacidad) * 100, 1), '%') AS ocupacion
  FROM funciones f
  JOIN peliculas p ON p.id_pelicula = f.id_pelicula
  JOIN salas s ON s.id_sala = f.id_sala
  LEFT JOIN compras c ON c.id_funcion = f.id_funcion
  WHERE f.fecha > NOW()
  GROUP BY f.id_funcion, p.titulo, s.nombre, f.fecha, f.precio, s.capacidad
  ORDER BY f.fecha;
END$$
DELIMITER ;

-- 4.5 NUEVO: REPORTE DE TOP PELÍCULAS MÁS VENDIDAS
DROP PROCEDURE IF EXISTS reporte_top_peliculas;
DELIMITER $$
CREATE PROCEDURE reporte_top_peliculas(IN p_limite INT)
BEGIN
  SELECT 
    p.titulo AS pelicula,
    COUNT(c.id_compra) AS total_ventas,
    SUM(c.cantidad) AS total_boletos,
    SUM(c.total) AS recaudacion_total,
    ROUND(AVG(c.total), 2) AS promedio_venta,
    ROUND((SUM(c.total) / (SELECT SUM(total) FROM compras)) * 100, 2) AS porcentaje_recaudacion
  FROM compras c
  JOIN funciones f ON f.id_funcion = c.id_funcion
  JOIN peliculas p ON p.id_pelicula = f.id_pelicula
  GROUP BY p.titulo
  ORDER BY recaudacion_total DESC
  LIMIT p_limite;
END$$
DELIMITER ;

-- 4.6 NUEVO: REPORTE DE SALAS MÁS POPULARES
DROP PROCEDURE IF EXISTS reporte_salas_populares;
DELIMITER $$
CREATE PROCEDURE reporte_salas_populares()
BEGIN
  SELECT 
    s.nombre AS sala,
    s.capacidad,
    COUNT(c.id_compra) AS total_funciones_vendidas,
    SUM(c.cantidad) AS total_boletos_vendidos,
    SUM(c.total) AS recaudacion_total,
    ROUND((SUM(c.cantidad) / s.capacidad) * 100, 2) AS tasa_ocupacion
  FROM compras c
  JOIN funciones f ON f.id_funcion = c.id_funcion
  JOIN salas s ON s.id_sala = f.id_sala
  GROUP BY s.id_sala, s.nombre, s.capacidad
  ORDER BY recaudacion_total DESC;
END$$
DELIMITER ;

-- 4.7 NUEVO: REPORTE DE TENDENCIA DE VENTAS MENSUAL
DROP PROCEDURE IF EXISTS reporte_tendencia_ventas_mensual;
DELIMITER $$
CREATE PROCEDURE reporte_tendencia_ventas_mensual(IN p_anio INT)
BEGIN
  SELECT 
    MONTH(fecha_compra) AS mes,
    YEAR(fecha_compra) AS anio,
    COUNT(*) AS total_compras,
    SUM(cantidad) AS total_boletos,
    SUM(total) AS recaudacion_mensual,
    ROUND(AVG(total), 2) AS ticket_promedio
  FROM compras
  WHERE YEAR(fecha_compra) = p_anio
  GROUP BY YEAR(fecha_compra), MONTH(fecha_compra)
  ORDER BY mes;
END$$
DELIMITER ;

-- 4.8 NUEVO: REPORTE DE MEJORES CLIENTES
DROP PROCEDURE IF EXISTS reporte_mejores_clientes;
DELIMITER $$
CREATE PROCEDURE reporte_mejores_clientes(IN p_limite INT)
BEGIN
  SELECT 
    u.id_usuario,
    CONCAT(u.nombre, ' ', COALESCE(u.ap_paterno, '')) AS nombre_completo,
    u.email,
    COUNT(c.id_compra) AS total_compras,
    SUM(c.cantidad) AS total_boletos,
    SUM(c.total) AS total_gastado,
    ROUND(AVG(c.total), 2) AS promedio_compra,
    MAX(c.fecha_compra) AS ultima_compra
  FROM compras c
  JOIN usuarios u ON u.id_usuario = c.id_usuario
  GROUP BY u.id_usuario, u.nombre, u.ap_paterno, u.email
  ORDER BY total_gastado DESC
  LIMIT p_limite;
END$$
DELIMITER ;

-- 4.9 NUEVO: REPORTE DE HORARIOS MÁS SOLICITADOS
DROP PROCEDURE IF EXISTS reporte_horarios_solicitados;
DELIMITER $$
CREATE PROCEDURE reporte_horarios_solicitados()
BEGIN
  SELECT 
    HOUR(f.fecha) AS hora,
    COUNT(c.id_compra) AS total_compras,
    SUM(c.cantidad) AS total_boletos,
    SUM(c.total) AS recaudacion_horaria,
    ROUND(AVG(c.total), 2) AS promedio_venta
  FROM compras c
  JOIN funciones f ON f.id_funcion = c.id_funcion
  GROUP BY HOUR(f.fecha)
  ORDER BY total_compras DESC;
END$$
DELIMITER ;

-- 4.10 NUEVO: REPORTE DE RESUMEN FINANCIERO
DROP PROCEDURE IF EXISTS reporte_resumen_financiero;
DELIMITER $$
CREATE PROCEDURE reporte_resumen_financiero(IN p_fecha_inicio DATE, IN p_fecha_fin DATE)
BEGIN
  SELECT 
    'TOTAL_VENTAS' AS concepto,
    COUNT(*) AS cantidad,
    SUM(total) AS monto
  FROM compras
  WHERE DATE(fecha_compra) BETWEEN p_fecha_inicio AND p_fecha_fin
  
  UNION ALL
  
  SELECT 
    'TOTAL_BOLETOS' AS concepto,
    SUM(cantidad) AS cantidad,
    0 AS monto
  FROM compras
  WHERE DATE(fecha_compra) BETWEEN p_fecha_inicio AND p_fecha_fin
  
  UNION ALL
  
  SELECT 
    'TICKET_PROMEDIO' AS concepto,
    ROUND(AVG(total), 2) AS cantidad,
    0 AS monto
  FROM compras
  WHERE DATE(fecha_compra) BETWEEN p_fecha_inicio AND p_fecha_fin
  
  UNION ALL
  
  SELECT 
    'VENTA_MAXIMA' AS concepto,
    MAX(total) AS cantidad,
    0 AS monto
  FROM compras
  WHERE DATE(fecha_compra) BETWEEN p_fecha_inicio AND p_fecha_fin;
END$$
DELIMITER ;

-- 4.11 NUEVO: REPORTE DE ESTADÍSTICAS GENERALES
DROP PROCEDURE IF EXISTS reporte_estadisticas_generales;
DELIMITER $$
CREATE PROCEDURE reporte_estadisticas_generales()
BEGIN
  -- Estadísticas de ventas
  SELECT 
    'VENTAS_TOTALES' AS estadistica,
    COUNT(*) AS valor
  FROM compras
  
  UNION ALL
  
  SELECT 
    'BOLETOS_VENDIDOS',
    SUM(cantidad)
  FROM compras
  
  UNION ALL
  
  SELECT 
    'RECAUDACION_TOTAL',
    SUM(total)
  FROM compras
  
  UNION ALL
  
  SELECT 
    'TICKET_PROMEDIO',
    ROUND(AVG(total), 2)
  FROM compras
  
  UNION ALL
  
  SELECT 
    'USUARIOS_REGISTRADOS',
    COUNT(*)
  FROM usuarios
  
  UNION ALL
  
  SELECT 
    'PELICULAS_CARTELERA',
    COUNT(*)
  FROM peliculas
  
  UNION ALL
  
  SELECT 
    'SALAS_DISPONIBLES',
    COUNT(*)
  FROM salas
  
  UNION ALL
  
  SELECT 
    'FUNCIONES_PROGRAMADAS',
    COUNT(*)
  FROM funciones
  WHERE fecha > NOW();
END$$
DELIMITER ;

-- 4.12 NUEVO: REPORTE DE CANALES DE VENTA
DROP PROCEDURE IF EXISTS reporte_canales_venta;
DELIMITER $$
CREATE PROCEDURE reporte_canales_venta()
BEGIN
  SELECT 
    canal,
    COUNT(*) AS total_ventas,
    SUM(cantidad) AS total_boletos,
    SUM(total) AS recaudacion_canal,
    ROUND((COUNT(*) / (SELECT COUNT(*) FROM compras)) * 100, 2) AS porcentaje_ventas,
    ROUND(AVG(total), 2) AS ticket_promedio
  FROM compras
  GROUP BY canal
  ORDER BY recaudacion_canal DESC;
END$$
DELIMITER ;

-- 4.13 PROCEDIMIENTO PARA CREAR VENTA (Existente)
DROP PROCEDURE IF EXISTS crear_venta;
DELIMITER $$
CREATE PROCEDURE crear_venta(
  IN p_id_usuario BIGINT,
  IN p_id_funcion BIGINT,
  IN p_cantidad INT,
  IN p_canal VARCHAR(20),
  OUT p_id_compra BIGINT,
  OUT p_mensaje VARCHAR(100)
)
BEGIN
  DECLARE v_precio DECIMAL(10,2);
  DECLARE v_total DECIMAL(10,2);
  DECLARE v_capacidad INT;
  DECLARE v_ocupados INT;
  
  SELECT precio INTO v_precio FROM funciones WHERE id_funcion = p_id_funcion;
  
  IF v_precio IS NULL THEN
    SET p_mensaje = 'ERROR: Función no encontrada';
    SET p_id_compra = -1;
  ELSE
    SET v_total = v_precio * p_cantidad;
    
    SELECT s.capacidad INTO v_capacidad 
    FROM funciones f 
    JOIN salas s ON f.id_sala = s.id_sala 
    WHERE f.id_funcion = p_id_funcion;
    
    SELECT COALESCE(SUM(cantidad), 0) INTO v_ocupados 
    FROM compras 
    WHERE id_funcion = p_id_funcion;
    
    IF (v_ocupados + p_cantidad) > v_capacidad THEN
      SET p_mensaje = CONCAT('ERROR: No hay suficientes asientos. Disponibles: ', (v_capacidad - v_ocupados));
      SET p_id_compra = -1;
    ELSE
      INSERT INTO compras(id_usuario, id_funcion, cantidad, total, canal, fecha_compra)
      VALUES (p_id_usuario, p_id_funcion, p_cantidad, v_total, p_canal, NOW());
      
      SET p_id_compra = LAST_INSERT_ID();
      SET p_mensaje = CONCAT('VENTA EXITOSA: ID ', p_id_compra, ' - Total: $', v_total);
      
      INSERT INTO pagos(id_compra, monto) VALUES (p_id_compra, v_total);
    END IF;
  END IF;
END$$
DELIMITER ;

-- 4.14 ALTA DE USUARIO (Existente)
DROP PROCEDURE IF EXISTS agregar_usuario;
DELIMITER $$
CREATE PROCEDURE agregar_usuario(
  IN p_nombre VARCHAR(100),
  IN p_ap_paterno VARCHAR(100),
  IN p_ap_materno VARCHAR(100),
  IN p_email VARCHAR(150),
  IN p_telefono VARCHAR(30),
  IN p_password VARCHAR(255),
  OUT p_mensaje VARCHAR(30)
)
BEGIN
  DECLARE EXIT HANDLER FOR 1062
  BEGIN
    SET p_mensaje = 'DUPLICADO';
  END;

  INSERT INTO usuarios(nombre, ap_paterno, ap_materno, email, telefono, password, fecha_registro)
  VALUES(p_nombre, p_ap_paterno, p_ap_materno, p_email, p_telefono, p_password, NOW());

  SET p_mensaje = 'OK';
END$$
DELIMITER ;

-- ============================================================
-- 5) TRIGGERS (Los mismos que tenías)
-- ============================================================

DROP TRIGGER IF EXISTS trg_funciones_no_duplicadas;
DELIMITER $$
CREATE TRIGGER trg_funciones_no_duplicadas
BEFORE INSERT ON funciones
FOR EACH ROW
BEGIN
  IF EXISTS (
    SELECT 1 FROM funciones
    WHERE id_sala = NEW.id_sala AND TIMESTAMP(fecha) = TIMESTAMP(NEW.fecha)
  ) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Función duplicada en la misma sala y hora';
  END IF;
END$$
DELIMITER ;

DROP TRIGGER IF EXISTS trg_compra_seguimiento;
DELIMITER $$
CREATE TRIGGER trg_compra_seguimiento
AFTER INSERT ON compras
FOR EACH ROW
BEGIN
  IF NEW.canal IN ('web','app') THEN
    INSERT INTO seguimiento_clientes(id_compra,id_usuario,canal,nombre_cliente,fecha_evento)
    SELECT NEW.id_compra, u.id_usuario, NEW.canal, CONCAT(u.nombre, ' ', u.ap_paterno), NEW.fecha_compra
    FROM usuarios u WHERE u.id_usuario = NEW.id_usuario;
  END IF;
END$$
DELIMITER ;

DROP TRIGGER IF EXISTS trg_actualizar_seguimiento;
DELIMITER $$
CREATE TRIGGER trg_actualizar_seguimiento
AFTER UPDATE ON compras
FOR EACH ROW
BEGIN
  IF NEW.canal IN ('web','app') THEN
    UPDATE seguimiento_clientes 
    SET canal = NEW.canal, fecha_evento = NEW.fecha_compra
    WHERE id_compra = NEW.id_compra;
  END IF;
END$$
DELIMITER ;

-- ============================================================
-- 6) PRUEBAS DE TODOS LOS REPORTES NUEVOS
-- ============================================================

-- Probar todos los reportes nuevos
SELECT '=== PRUEBA DE REPORTE TOP PELÍCULAS (Top 5) ===' AS info;
CALL reporte_top_peliculas(5);

SELECT '=== PRUEBA DE REPORTE SALAS POPULARES ===' AS info;
CALL reporte_salas_populares();

SELECT '=== PRUEBA DE REPORTE TENDENCIA VENTAS 2025 ===' AS info;
CALL reporte_tendencia_ventas_mensual(2025);

SELECT '=== PRUEBA DE REPORTE MEJORES CLIENTES (Top 5) ===' AS info;
CALL reporte_mejores_clientes(5);

SELECT '=== PRUEBA DE REPORTE HORARIOS SOLICITADOS ===' AS info;
CALL reporte_horarios_solicitados();

SELECT '=== PRUEBA DE REPORTE RESUMEN FINANCIERO OCTUBRE 2025 ===' AS info;
CALL reporte_resumen_financiero('2025-10-01', '2025-10-31');

SELECT '=== PRUEBA DE REPORTE ESTADÍSTICAS GENERALES ===' AS info;
CALL reporte_estadisticas_generales();

SELECT '=== PRUEBA DE REPORTE CANALES DE VENTA ===' AS info;
CALL reporte_canales_venta();

-- Probar reportes existentes
SELECT '=== PRUEBA DE REPORTE VENTAS POR FECHA ===' AS info;
CALL reporte_ventas_por_fecha('2025-10-01');

SELECT '=== PRUEBA DE REPORTE CLIENTES FRECUENTES MES 10 ===' AS info;
CALL clientes_frecuentes_mes(10);

SELECT '=== PRUEBA DE REPORTE CLIENTES TRIMESTRE 4 2025 ===' AS info;
CALL reporte_clientes_trimestre(2025, 4);

SELECT '=== PRUEBA DE DISPONIBILIDAD ===' AS info;
CALL reporte_disponibilidad();

-- Resumen de todos los procedimientos creados
SELECT 
  'REPORTES DISPONIBLES' AS categoria,
  ROUTINE_NAME AS procedimiento,
  ROUTINE_COMMENT AS descripcion
FROM information_schema.ROUTINES 
WHERE ROUTINE_SCHEMA = 'cineapp12' 
AND ROUTINE_TYPE = 'PROCEDURE'
ORDER BY ROUTINE_NAME;