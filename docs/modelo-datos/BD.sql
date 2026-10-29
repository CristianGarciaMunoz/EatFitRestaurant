-- 1. Tabla: ALERGENO
CREATE TABLE alergenos (
                           id_alergeno INT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(50) NOT NULL UNIQUE,
                           descripcion VARCHAR(255)
);

-- 2. Tabla: ADMINISTRADOR
CREATE TABLE administradores (
                                 id_admin INT AUTO_INCREMENT PRIMARY KEY,
                                 usuario VARCHAR(50) NOT NULL UNIQUE,
                                 password_hash VARCHAR(255) NOT NULL,
                                 nombre_completo VARCHAR(100) NOT NULL
);

-- 3. Tabla: INGREDIENTE
CREATE TABLE ingredientes (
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
CREATE TABLE ingrediente_alergenos (
                                       id_ingrediente INT NOT NULL,
                                       id_alergeno INT NOT NULL,
                                       PRIMARY KEY (id_ingrediente, id_alergeno),
                                       FOREIGN KEY (id_ingrediente) REFERENCES ingredientes(id_ingrediente) ON DELETE CASCADE,
                                       FOREIGN KEY (id_alergeno) REFERENCES alergenos(id_alergeno) ON DELETE CASCADE
);

-- 5. Tabla: PLATO_FIJO
CREATE TABLE platos_fijos (
                              id_plato_fijo INT AUTO_INCREMENT PRIMARY KEY,
                              nombre VARCHAR(100) NOT NULL UNIQUE,
                              descripcion VARCHAR(255),
                              precio_base DECIMAL(6,2) NOT NULL CHECK (precio_base > 0),
                              disponible BOOLEAN NOT NULL DEFAULT TRUE
);

-- 6. Tabla intermedia: PLATO_FIJO_INGREDIENTE (N:M)
CREATE TABLE plato_fijo_ingredientes (
                                         id_plato_fijo INT NOT NULL,
                                         id_ingrediente INT NOT NULL,
                                         cantidad_g_base INT NOT NULL CHECK (cantidad_g_base > 0),
                                         PRIMARY KEY (id_plato_fijo, id_ingrediente),
                                         FOREIGN KEY (id_plato_fijo) REFERENCES platos_fijos(id_plato_fijo) ON DELETE CASCADE,
                                         FOREIGN KEY (id_ingrediente) REFERENCES ingredientes(id_ingrediente) ON DELETE RESTRICT
);

-- 7. Tabla: COMANDA
CREATE TABLE comandas (
                          id_comanda INT AUTO_INCREMENT PRIMARY KEY,
                          numero_mesa INT NOT NULL CHECK (numero_mesa > 0),
                          fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'EN_PREPARACION', 'SERVIDO', 'CANCELADO')),
                          precio_total DECIMAL(6,2) NOT NULL CHECK (precio_total >= 0)
);

-- 8. Tabla: BOL_PERSONALIZADO (1:N con Comanda)
CREATE TABLE boles_personalizados (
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
CREATE TABLE bol_ingredientes (
                                  id_bol INT NOT NULL,
                                  id_ingrediente INT NOT NULL,
                                  cantidad_g INT NOT NULL CHECK (cantidad_g BETWEEN 1 AND 500),
                                  PRIMARY KEY (id_bol, id_ingrediente),
                                  FOREIGN KEY (id_bol) REFERENCES boles_personalizados(id_bol) ON DELETE CASCADE,
                                  FOREIGN KEY (id_ingrediente) REFERENCES ingredientes(id_ingrediente) ON DELETE RESTRICT
);

-- 10. Tabla intermedia: COMANDA_PLATO_FIJO (N:M)
CREATE TABLE comanda_platos_fijos (
                                      id_comanda INT NOT NULL,
                                      id_plato_fijo INT NOT NULL,
                                      cantidad INT NOT NULL CHECK (cantidad > 0),
                                      PRIMARY KEY (id_comanda, id_plato_fijo),
                                      FOREIGN KEY (id_comanda) REFERENCES comandas(id_comanda) ON DELETE CASCADE,
                                      FOREIGN KEY (id_plato_fijo) REFERENCES platos_fijos(id_plato_fijo) ON DELETE RESTRICT
);
