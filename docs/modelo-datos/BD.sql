-- ===================================================================
-- EATFIT RESTAURANT - ESQUEMA DE BASE DE DATOS Y DATOS SEMILLA
-- ===================================================================

CREATE DATABASE IF NOT EXISTS eatfit_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eatfit_db;

-- 1. Tabla: ALERGENO
CREATE TABLE IF NOT EXISTS alergenos (
    id_alergeno INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

-- 2. Tabla: ADMINISTRADOR
CREATE TABLE IF NOT EXISTS administradores (
    id_admin INT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL
);

-- 3. Tabla: INGREDIENTE
CREATE TABLE IF NOT EXISTS ingredientes (
    id_ingrediente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    categoria VARCHAR(50) NOT NULL,
    calorias_100g DECIMAL(6,2) NOT NULL CHECK (calorias_100g >= 0),
    proteinas_100g DECIMAL(5,2) NOT NULL CHECK (proteinas_100g >= 0),
    carbohidratos_100g DECIMAL(5,2) NOT NULL CHECK (carbohidratos_100g >= 0),
    grasas_100g DECIMAL(5,2) NOT NULL CHECK (grasas_100g >= 0),
    precio_100g DECIMAL(5,2) NOT NULL CHECK (precio_100g >= 0),
    stock_disponible_g INT NOT NULL CHECK (stock_disponible_g >= 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

-- 4. Tabla intermedia: INGREDIENTE_ALERGENO (N:M)
CREATE TABLE IF NOT EXISTS ingrediente_alergenos (
    id_ingrediente INT NOT NULL,
    id_alergeno INT NOT NULL,
    PRIMARY KEY (id_ingrediente, id_alergeno),
    FOREIGN KEY (id_ingrediente) REFERENCES ingredientes(id_ingrediente) ON DELETE CASCADE,
    FOREIGN KEY (id_alergeno) REFERENCES alergenos(id_alergeno) ON DELETE CASCADE
);

-- 5. Tabla: PLATO_FIJO
CREATE TABLE IF NOT EXISTS platos_fijos (
    id_plato_fijo INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    precio_base DECIMAL(6,2) NOT NULL CHECK (precio_base > 0),
    disponible BOOLEAN NOT NULL DEFAULT TRUE
);

-- 6. Tabla intermedia: PLATO_FIJO_INGREDIENTE (N:M)
CREATE TABLE IF NOT EXISTS plato_fijo_ingredientes (
    id_plato_fijo INT NOT NULL,
    id_ingrediente INT NOT NULL,
    cantidad_g_base INT NOT NULL CHECK (cantidad_g_base > 0),
    PRIMARY KEY (id_plato_fijo, id_ingrediente),
    FOREIGN KEY (id_plato_fijo) REFERENCES platos_fijos(id_plato_fijo) ON DELETE CASCADE,
    FOREIGN KEY (id_ingrediente) REFERENCES ingredientes(id_ingrediente) ON DELETE RESTRICT
);

-- 7. Tabla: COMANDA
CREATE TABLE IF NOT EXISTS comandas (
    id_comanda INT AUTO_INCREMENT PRIMARY KEY,
    numero_mesa INT NOT NULL CHECK (numero_mesa > 0),
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'EN_PREPARACION', 'SERVIDO', 'CANCELADO')),
    precio_total DECIMAL(6,2) NOT NULL CHECK (precio_total >= 0),
    oculto TINYINT(1) NOT NULL DEFAULT 0
);

-- 8. Tabla: BOL_PERSONALIZADO (1:N con Comanda)
CREATE TABLE IF NOT EXISTS boles_personalizados (
    id_bol INT AUTO_INCREMENT PRIMARY KEY,
    id_comanda INT NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    precio_total DECIMAL(6,2) NOT NULL CHECK (precio_total >= 0),
    calorias_totales DECIMAL(7,2) NOT NULL CHECK (calorias_totales >= 0),
    proteinas_totales DECIMAL(6,2) NOT NULL CHECK (proteinas_totales >= 0),
    carbohidratos_totales DECIMAL(6,2) NOT NULL CHECK (carbohidratos_totales >= 0),
    grasas_totales DECIMAL(6,2) NOT NULL CHECK (grasas_totales >= 0),
    FOREIGN KEY (id_comanda) REFERENCES comandas(id_comanda) ON DELETE CASCADE
);

-- 9. Tabla intermedia: BOL_INGREDIENTE (N:M - Máximo 8 por RN-01)
CREATE TABLE IF NOT EXISTS bol_ingredientes (
    id_bol INT NOT NULL,
    id_ingrediente INT NOT NULL,
    cantidad_g INT NOT NULL CHECK (cantidad_g BETWEEN 1 AND 500),
    PRIMARY KEY (id_bol, id_ingrediente),
    FOREIGN KEY (id_bol) REFERENCES boles_personalizados(id_bol) ON DELETE CASCADE,
    FOREIGN KEY (id_ingrediente) REFERENCES ingredientes(id_ingrediente) ON DELETE RESTRICT
);

-- 10. Tabla intermedia: COMANDA_PLATO_FIJO (N:M)
CREATE TABLE IF NOT EXISTS comanda_platos_fijos (
    id_comanda INT NOT NULL,
    id_plato_fijo INT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    PRIMARY KEY (id_comanda, id_plato_fijo),
    FOREIGN KEY (id_comanda) REFERENCES comandas(id_comanda) ON DELETE CASCADE,
    FOREIGN KEY (id_plato_fijo) REFERENCES platos_fijos(id_plato_fijo) ON DELETE RESTRICT
);

-- ===================================================================
-- DATOS SEMILLA (SEED DATA)
-- ===================================================================

-- 1. Inserción de 7 Alérgenos oficiales
INSERT INTO alergenos (id_alergeno, nombre, descripcion) VALUES
(1, 'Gluten', 'Cereales que contienen gluten (trigo, centeno, cebada, avena, espelta).'),
(2, 'Crustáceos', 'Cangrejos, langostas, gambas, langostinos y derivados.'),
(3, 'Huevos', 'Huevos y productos a base de huevo.'),
(4, 'Pescado', 'Pescados y productos a base de pescado.'),
(5, 'Cacahuetes', 'Cacahuetes, frutos con cáscara y derivados.'),
(6, 'Soja', 'Soja y productos a base de soja.'),
(7, 'Lácteos', 'Leche y sus derivados, incluida la lactosa.')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), descripcion = VALUES(descripcion);

-- 2. Inserción de 12 Ingredientes en 5 categorías (Base, Proteína, Vegetal, Topping, Salsa)
-- Nota: 'Ternera Magra Salteada' se introduce con stock_disponible_g = 0 para validar RN-03
INSERT INTO ingredientes (id_ingrediente, nombre, categoria, calorias_100g, proteinas_100g, carbohidratos_100g, grasas_100g, precio_100g, stock_disponible_g, activo) VALUES
-- BASES
(1, 'Arroz Jazmín', 'Base', 130.00, 2.70, 28.20, 0.30, 0.50, 10000, TRUE),
(2, 'Quinoa Real', 'Base', 120.00, 4.40, 21.30, 1.90, 0.85, 8000, TRUE),
(3, 'Mezcla de Lechugas y Brotes', 'Base', 17.00, 1.40, 2.20, 0.20, 0.60, 5000, TRUE),

-- PROTEÍNAS
(4, 'Pechuga de Pollo a la Plancha', 'Proteína', 165.00, 31.00, 0.00, 3.60, 1.80, 6000, TRUE),
(5, 'Salmón Noruego Fresco', 'Proteína', 208.00, 20.40, 0.00, 13.40, 2.90, 4500, TRUE),
(6, 'Tofu Marinado', 'Proteína', 144.00, 15.00, 3.00, 8.00, 1.40, 3500, TRUE),
(7, 'Ternera Magra Salteada', 'Proteína', 190.00, 28.00, 0.00, 8.50, 2.50, 0, TRUE), -- Agotado (RN-03)

-- VEGETALES
(8, 'Aguacate Hass', 'Vegetal', 160.00, 2.00, 8.50, 14.70, 1.50, 4000, TRUE),
(9, 'Edamame Cocido', 'Vegetal', 122.00, 11.00, 9.00, 5.00, 1.10, 3000, TRUE),
(10, 'Tomate Cherry', 'Vegetal', 18.00, 0.90, 3.90, 0.20, 0.70, 5000, TRUE),

-- TOPPINGS
(11, 'Nueces de California', 'Topping', 654.00, 15.20, 13.70, 65.20, 2.20, 2500, TRUE),

-- SALSAS
(12, 'Salsa de Soja y Sésamo', 'Salsa', 90.00, 5.50, 12.00, 2.50, 0.75, 4000, TRUE)
ON DUPLICATE KEY UPDATE
    categoria = VALUES(categoria),
    calorias_100g = VALUES(calorias_100g),
    proteinas_100g = VALUES(proteinas_100g),
    carbohidratos_100g = VALUES(carbohidratos_100g),
    grasas_100g = VALUES(grasas_100g),
    precio_100g = VALUES(precio_100g),
    stock_disponible_g = VALUES(stock_disponible_g),
    activo = VALUES(activo);

-- 3. Inserción de relaciones Ingrediente - Alérgeno (N:M)
INSERT INTO ingrediente_alergenos (id_ingrediente, id_alergeno) VALUES
(5, 4), -- Salmón -> Pescado
(6, 6), -- Tofu -> Soja
(9, 6), -- Edamame -> Soja
(11, 5), -- Nueces -> Cacahuetes/Frutos
(12, 1), -- Salsa de Soja -> Gluten
(12, 6)  -- Salsa de Soja -> Soja
ON DUPLICATE KEY UPDATE id_ingrediente = VALUES(id_ingrediente);

-- 4. Inserción de 3 Platos Fijos de la carta
INSERT INTO platos_fijos (id_plato_fijo, nombre, descripcion, precio_base, disponible) VALUES
(1, 'Bol Salmón Fitness', 'Arroz jazmín, salmón fresco, aguacate, edamame y salsa de soja con sésamo.', 12.50, TRUE),
(2, 'Bol Pollo Proteico', 'Base de quinoa real, pechuga de pollo asada, brotes tiernos y tomates cherry.', 10.90, TRUE),
(3, 'Bol Ternera Power', 'Arroz jazmín con ternera magra salteada y aguacate (Temporalmente no disponible por reposición).', 13.20, FALSE)
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    precio_base = VALUES(precio_base),
    disponible = VALUES(disponible);

-- 5. Inserción de la composición de recetas de Platos Fijos
INSERT INTO plato_fijo_ingredientes (id_plato_fijo, id_ingrediente, cantidad_g_base) VALUES
-- Receta Bol Salmón Fitness
(1, 1, 150), -- 150g Arroz Jazmín
(1, 5, 120), -- 120g Salmón Noruego
(1, 8, 60),  -- 60g Aguacate Hass
(1, 9, 50),  -- 50g Edamame Cocido
(1, 12, 30), -- 30g Salsa de Soja y Sésamo

-- Receta Bol Pollo Proteico
(2, 2, 150), -- 150g Quinoa Real
(2, 4, 150), -- 150g Pechuga de Pollo
(2, 3, 50),  -- 50g Mezcla de Lechugas
(2, 10, 60), -- 60g Tomate Cherry

-- Receta Bol Ternera Power
(3, 1, 150), -- 150g Arroz Jazmín
(3, 7, 150), -- 150g Ternera Magra Salteada
(3, 8, 60)   -- 60g Aguacate Hass
ON DUPLICATE KEY UPDATE cantidad_g_base = VALUES(cantidad_g_base);

-- 6. Administrador inicial (Contraseña: '1234' cifrada con jBCrypt)
INSERT INTO administradores (id_admin, usuario, password_hash, nombre_completo) VALUES
(1, 'admin', '$2a$10$NMEB/A1ZDc5xD7l8SwI.aeAWyminglKMQCvbqagIpwDjoP4/1zqaC', 'Administrador Principal')
ON DUPLICATE KEY UPDATE
    password_hash = VALUES(password_hash),
    nombre_completo = VALUES(nombre_completo);
