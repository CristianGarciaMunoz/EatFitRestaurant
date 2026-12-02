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
(12, 'Salsa de Soja y Sésamo', 'Salsa', 90.00, 5.50, 12.00, 2.50, 0.75, 4000, TRUE),

-- 50 INGREDIENTES ADICIONALES (IDs 13 a 62)
-- BASES (13-22)
(13, 'Arroz Integral', 'Base', 111.00, 2.60, 23.00, 0.90, 0.55, 9000, TRUE),
(14, 'Arroz Basmati', 'Base', 121.00, 3.50, 25.20, 0.40, 0.55, 8500, TRUE),
(15, 'Espinacas Frescas Baby', 'Base', 23.00, 2.90, 3.60, 0.40, 0.65, 4500, TRUE),
(16, 'Rúcula Silvestre', 'Base', 25.00, 2.60, 3.70, 0.70, 0.70, 4000, TRUE),
(17, 'Boniato Asado', 'Base', 86.00, 1.60, 20.10, 0.10, 0.65, 7000, TRUE),
(18, 'Patata Cocida al Vapor', 'Base', 77.00, 2.00, 17.50, 0.10, 0.45, 8000, TRUE),
(19, 'Pasta Integral Fusilli', 'Base', 124.00, 5.30, 25.00, 0.90, 0.60, 7500, TRUE),
(20, 'Cuscús Integral', 'Base', 112.00, 3.80, 23.20, 0.20, 0.65, 6500, TRUE),
(21, 'Tallarines de Arroz', 'Base', 109.00, 1.80, 24.90, 0.20, 0.75, 6000, TRUE),
(22, 'Kale Masajeado', 'Base', 35.00, 2.90, 4.40, 1.50, 0.75, 4000, TRUE),

-- PROTEÍNAS (23-32)
(23, 'Pavo Braseado en Tiras', 'Proteína', 135.00, 29.00, 0.50, 1.50, 1.75, 5500, TRUE),
(24, 'Atún Rojo Tataki', 'Proteína', 144.00, 24.00, 0.00, 4.90, 3.10, 4000, TRUE),
(25, 'Langostinos Cocidos', 'Proteína', 99.00, 24.00, 0.20, 0.30, 2.80, 3500, TRUE),
(26, 'Huevo Cocido Campero', 'Proteína', 155.00, 13.00, 1.10, 11.00, 0.90, 5000, TRUE),
(27, 'Claras de Huevo Pasteurizadas', 'Proteína', 52.00, 11.00, 0.70, 0.20, 0.85, 4500, TRUE),
(28, 'Tempeh de Soja Ecológico', 'Proteína', 192.00, 20.30, 7.60, 10.80, 1.65, 3000, TRUE),
(29, 'Seitán a la Plancha', 'Proteína', 145.00, 25.00, 7.00, 1.80, 1.55, 3500, TRUE),
(30, 'Queso Fresco Batido 0%', 'Proteína', 47.00, 8.00, 3.50, 0.10, 0.95, 4000, TRUE),
(31, 'Queso Feta Desmenuzado', 'Proteína', 264.00, 14.20, 4.10, 21.30, 1.70, 3000, TRUE),
(32, 'Bacalao al Vapor', 'Proteína', 82.00, 18.00, 0.00, 0.70, 2.40, 3500, TRUE),

-- VEGETALES (33-42)
(33, 'Brócoli al Vapor', 'Vegetal', 34.00, 2.80, 6.60, 0.40, 0.65, 5500, TRUE),
(34, 'Pepino Holandés', 'Vegetal', 15.00, 0.70, 3.60, 0.10, 0.45, 6000, TRUE),
(35, 'Zanahoria Rallada', 'Vegetal', 41.00, 0.90, 9.60, 0.20, 0.40, 6000, TRUE),
(36, 'Maíz Dulce Cocido', 'Vegetal', 86.00, 3.20, 19.00, 1.20, 0.55, 5000, TRUE),
(37, 'Pimiento Rojo Asado', 'Vegetal', 31.00, 1.00, 6.00, 0.30, 0.60, 4500, TRUE),
(38, 'Cebolla Morada Encurtida', 'Vegetal', 40.00, 1.10, 9.30, 0.10, 0.50, 4000, TRUE),
(39, 'Calabacín a la Plancha', 'Vegetal', 17.00, 1.20, 3.10, 0.30, 0.55, 5000, TRUE),
(40, 'Champiñones Salteados', 'Vegetal', 22.00, 3.10, 3.30, 0.30, 0.75, 4500, TRUE),
(41, 'Remolacha Cocida', 'Vegetal', 43.00, 1.60, 9.60, 0.20, 0.50, 4000, TRUE),
(42, 'Mango Fresco en Dados', 'Vegetal', 60.00, 0.80, 15.00, 0.40, 0.95, 3500, TRUE),

-- TOPPINGS (43-52)
(43, 'Almendras Tostadas', 'Topping', 579.00, 21.20, 21.60, 49.90, 2.10, 2500, TRUE),
(44, 'Cacahuetes Tostados', 'Topping', 567.00, 25.80, 16.10, 49.20, 1.50, 2500, TRUE),
(45, 'Anacardos Naturales', 'Topping', 553.00, 18.20, 30.20, 43.90, 2.30, 2500, TRUE),
(46, 'Semillas de Chía', 'Topping', 486.00, 16.50, 42.10, 30.70, 1.80, 2000, TRUE),
(47, 'Semillas de Sésamo Tostado', 'Topping', 573.00, 17.70, 23.40, 49.70, 1.40, 2000, TRUE),
(48, 'Pipas de Calabaza', 'Topping', 559.00, 30.20, 10.70, 49.00, 1.70, 2500, TRUE),
(49, 'Garbanzos Crujientes Especiados', 'Topping', 364.00, 19.00, 61.00, 6.00, 1.20, 3000, TRUE),
(50, 'Alga Wakame Hidratada', 'Topping', 45.00, 3.00, 9.10, 0.60, 1.60, 2000, TRUE),
(51, 'Picatostes Integrales', 'Topping', 407.00, 11.90, 73.50, 6.80, 0.90, 2500, TRUE),
(52, 'Arándanos Deshidratados', 'Topping', 308.00, 0.20, 82.80, 1.10, 1.65, 2000, TRUE),

-- SALSAS (53-62)
(53, 'Aceite de Oliva Virgen Extra', 'Salsa', 884.00, 0.00, 0.00, 100.00, 1.10, 4000, TRUE),
(54, 'Vinagreta de Limón y Hierbas', 'Salsa', 180.00, 0.20, 4.50, 18.00, 0.70, 3500, TRUE),
(55, 'Salsa Yogur y Eneldo', 'Salsa', 95.00, 4.50, 5.00, 6.20, 0.80, 3500, TRUE),
(56, 'Salsa Teriyaki Ligera', 'Salsa', 89.00, 5.90, 15.60, 0.00, 0.85, 3500, TRUE),
(57, 'Mayonesa Ligera de Aguacate', 'Salsa', 260.00, 1.00, 3.50, 26.50, 0.95, 3000, TRUE),
(58, 'Salsa Sriracha Picante', 'Salsa', 93.00, 2.00, 19.00, 0.90, 0.75, 3000, TRUE),
(59, 'Pesto de Albahaca Fit', 'Salsa', 320.00, 4.80, 6.20, 30.50, 1.30, 2500, TRUE),
(60, 'Hummus Cremoso', 'Salsa', 166.00, 7.90, 14.30, 9.60, 0.90, 3500, TRUE),
(61, 'Salsa Tahini Limón', 'Salsa', 295.00, 8.50, 11.00, 24.50, 1.10, 3000, TRUE),
(62, 'Salsa Mostaza y Miel', 'Salsa', 145.00, 2.20, 22.00, 5.10, 0.80, 3500, TRUE)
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
(12, 6), -- Salsa de Soja -> Soja
(19, 1), -- Pasta Integral -> Gluten
(20, 1), -- Cuscús Integral -> Gluten
(24, 4), -- Atún Rojo -> Pescado
(25, 2), -- Langostinos -> Crustáceos
(26, 3), -- Huevo Cocido -> Huevos
(27, 3), -- Claras de Huevo -> Huevos
(28, 6), -- Tempeh -> Soja
(29, 1), -- Seitán -> Gluten
(30, 7), -- Queso Fresco Batido -> Lácteos
(31, 7), -- Queso Feta -> Lácteos
(32, 4), -- Bacalao -> Pescado
(43, 5), -- Almendras -> Frutos/Cacahuetes
(44, 5), -- Cacahuetes -> Cacahuetes
(45, 5), -- Anacardos -> Frutos/Cacahuetes
(51, 1), -- Picatostes -> Gluten
(55, 7), -- Salsa Yogur -> Lácteos
(56, 1), -- Teriyaki -> Gluten
(56, 6), -- Teriyaki -> Soja
(57, 3), -- Mayonesa Ligera -> Huevos
(59, 5), -- Pesto -> Frutos/Cacahuetes
(59, 7)  -- Pesto -> Lácteos
ON DUPLICATE KEY UPDATE id_ingrediente = VALUES(id_ingrediente);

-- 4. Inserción de 18 Platos Fijos de la carta (3 iniciales + 15 adicionales)
INSERT INTO platos_fijos (id_plato_fijo, nombre, descripcion, precio_base, disponible) VALUES
(1, 'Bol Salmón Fitness', 'Arroz jazmín, salmón fresco, aguacate, edamame y salsa de soja con sésamo.', 12.50, TRUE),
(2, 'Bol Pollo Proteico', 'Base de quinoa real, pechuga de pollo asada, brotes tiernos y tomates cherry.', 10.90, TRUE),
(3, 'Bol Ternera Power', 'Arroz jazmín con ternera magra salteada y aguacate (Temporalmente no disponible por reposición).', 13.20, FALSE),
(4, 'Poke Langostinos Tropical', 'Arroz basmati, langostinos cocidos, mango fresco, pepino y salsa sriracha picante.', 13.40, TRUE),
(5, 'Bol Pavo & Boniato', 'Boniato asado, pavo braseado en tiras, brócoli al vapor y vinagreta de limón.', 11.20, TRUE),
(6, 'Bol Atún Tataki Zen', 'Arroz integral, atún rojo tataki, alga wakame, edamame y sésamo tostado.', 14.50, TRUE),
(7, 'Bol Vegano Tempeh Power', 'Quinoa real, tempeh ecológico, garbanzos crujientes, aguacate y salsa tahini limón.', 11.50, TRUE),
(8, 'Ensalada Proteica Pollo & Feta', 'Espinacas frescas, pechuga de pollo, queso feta, tomate cherry y nueces.', 11.90, TRUE),
(9, 'Bol Bacalao Ligero', 'Patata cocida al vapor, bacalao al vapor, pimiento asado y vinagreta de hierbas.', 12.90, TRUE),
(10, 'Bol Pasta Integral Fitness', 'Pasta integral fusilli, pechuga de pollo, champiñones salteados y pesto de albahaca.', 10.80, TRUE),
(11, 'Bol Definición Claras & Pavo', 'Mezcla de lechugas, pavo braseado, claras de huevo, pepino y queso fresco batido.', 10.50, TRUE),
(12, 'Bol Mediterráneo Hummus', 'Cuscús integral, calabacín a la plancha, remolacha, tomate cherry y hummus cremoso.', 10.20, TRUE),
(13, 'Bol Seitán Teriyaki', 'Tallarines de arroz, seitán a la plancha, brócoli, zanahoria y salsa teriyaki ligera.', 11.40, TRUE),
(14, 'Bol Salmón & Mango Fresh', 'Rúcula silvestre, salmón noruego, mango en dados, aguacate y semillas de chía.', 13.80, TRUE),
(15, 'Bol Cuscús & Pollo Hierbas', 'Cuscús integral, pechuga de pollo, pimiento asado, cebolla encurtida y salsa yogur.', 11.10, TRUE),
(16, 'Bol Tofu & Brócoli Detox', 'Arroz integral, tofu marinado, brócoli al vapor, zanahoria y salsa de soja.', 10.40, TRUE),
(17, 'Bol Atleta Doble Proteína', 'Arroz jazmín, pechuga de pollo, huevo cocido campero, maíz dulce y salsa mostaza.', 14.20, TRUE),
(18, 'Bol Verde Kale & Aguacate', 'Kale masajeado, aguacate hass, edamame, pipas de calabaza y aceite de oliva virgen.', 9.90, TRUE)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre),
    descripcion = VALUES(descripcion),
    precio_base = VALUES(precio_base),
    disponible = VALUES(disponible);

-- 5. Inserción de la composición de recetas de Platos Fijos
INSERT INTO plato_fijo_ingredientes (id_plato_fijo, id_ingrediente, cantidad_g_base) VALUES
-- Receta 1: Bol Salmón Fitness
(1, 1, 150), (1, 5, 120), (1, 8, 60), (1, 9, 50), (1, 12, 30),
-- Receta 2: Bol Pollo Proteico
(2, 2, 150), (2, 4, 150), (2, 3, 50), (2, 10, 60),
-- Receta 3: Bol Ternera Power
(3, 1, 150), (3, 7, 150), (3, 8, 60),
-- Receta 4: Poke Langostinos Tropical
(4, 14, 150), (4, 25, 130), (4, 42, 70), (4, 34, 50), (4, 58, 25),
-- Receta 5: Bol Pavo & Boniato
(5, 17, 160), (5, 23, 140), (5, 33, 80), (5, 54, 25),
-- Receta 6: Bol Atún Tataki Zen
(6, 13, 150), (6, 24, 130), (6, 50, 30), (6, 9, 50), (6, 47, 15),
-- Receta 7: Bol Vegano Tempeh Power
(7, 2, 140), (7, 28, 120), (7, 49, 40), (7, 8, 60), (7, 61, 30),
-- Receta 8: Ensalada Proteica Pollo & Feta
(8, 15, 80), (8, 4, 140), (8, 31, 50), (8, 10, 60), (8, 11, 20),
-- Receta 9: Bol Bacalao Ligero
(9, 18, 160), (9, 32, 150), (9, 37, 70), (9, 54, 20),
-- Receta 10: Bol Pasta Integral Fitness
(10, 19, 150), (10, 4, 130), (10, 40, 70), (10, 59, 30),
-- Receta 11: Bol Definición Claras & Pavo
(11, 3, 80), (11, 23, 130), (11, 27, 120), (11, 34, 60), (11, 30, 50),
-- Receta 12: Bol Mediterráneo Hummus
(12, 20, 140), (12, 39, 80), (12, 41, 60), (12, 10, 60), (12, 60, 45),
-- Receta 13: Bol Seitán Teriyaki
(13, 21, 150), (13, 29, 130), (13, 33, 70), (13, 35, 50), (13, 56, 30),
-- Receta 14: Bol Salmón & Mango Fresh
(14, 16, 70), (14, 5, 130), (14, 42, 70), (14, 8, 60), (14, 46, 15),
-- Receta 15: Bol Cuscús & Pollo Hierbas
(15, 20, 140), (15, 4, 140), (15, 37, 60), (15, 38, 30), (15, 55, 35),
-- Receta 16: Bol Tofu & Brócoli Detox
(16, 13, 150), (16, 6, 130), (16, 33, 80), (16, 35, 50), (16, 12, 25),
-- Receta 17: Bol Atleta Doble Proteína
(17, 1, 160), (17, 4, 150), (17, 26, 100), (17, 36, 50), (17, 62, 30),
-- Receta 18: Bol Verde Kale & Aguacate
(18, 22, 90), (18, 8, 80), (18, 9, 60), (18, 48, 25), (18, 53, 15)
ON DUPLICATE KEY UPDATE cantidad_g_base = VALUES(cantidad_g_base);

-- 6. Administrador inicial (Contraseña: '1234' cifrada con jBCrypt)
INSERT INTO administradores (id_admin, usuario, password_hash, nombre_completo) VALUES
(1, 'admin', '$2a$10$NMEB/A1ZDc5xD7l8SwI.aeAWyminglKMQCvbqagIpwDjoP4/1zqaC', 'Administrador Principal')
ON DUPLICATE KEY UPDATE
    password_hash = VALUES(password_hash),
    nombre_completo = VALUES(nombre_completo);
