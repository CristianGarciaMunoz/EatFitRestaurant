# 6.10. Modelo de datos

En este apartado se define la estructura conceptual y relacional de la información que almacenará de forma persistente la aplicación **EatFit Restaurant**. El modelo permite dar soporte al catálogo de alimentos, platos fijos, boles personalizados a medida, control de stock en almacén, alérgenos y comandas enviadas desde las tablets de mesa.

---

### 6.10.1. Entidades

A continuación se enumeran las entidades núcleo del sistema y su finalidad funcional dentro del dominio del restaurante:

1. **INGREDIENTE:** Almacena la información de cada alimento individual del catálogo. Registra sus valores nutricionales de referencia por cada $100\text{g}$ (calorías, proteínas, carbohidratos, grasas), su coste comercial, la disponibilidad de stock en almacén (`stock_disponible_g`) y su estado activo.
2. **ALERGENO:** Registra los alérgenos alimentarios oficialmente catalogados (gluten, lácteos, frutos de cáscara, huevo, sésamo, etc.) para ser asociados a los ingredientes del catálogo y advertir de su presencia al cliente en tiempo real.
3. **PLATO_FIJO:** Representa los platos predefinidos y recetas fijas de la carta del restaurante (boles de la casa, ensaladas preparadas), compuestos por una combinación cerrada de ingredientes.
4. **BOL_PERSONALIZADO:** Representa un plato configurado a medida por el cliente en la tablet de mesa, integrado por una selección de $1$ a $8$ ingredientes (cumpliendo la regla de negocio **RN-01**) y especificando el pesaje exacto en gramos ($g$) para cada uno.
5. **COMANDA:** Registra la orden global emitida desde la tablet de una mesa. Agrupa uno o varios platos (fijos o personalizados), indicando el importe total a pagar, las métricas nutricionales acumuladas, la fecha/hora de emisión y el estado de preparación del pedido en cocina.
6. **ADMINISTRADOR:** Almacena las credenciales cifradas y el PIN de seguridad del personal del restaurante para autorizar el acceso privado al Módulo de Administración.

---

### 6.10.2. Atributos

A continuación se detallan los atributos que componen cada una de las entidades del modelo de datos, especificando claves primarias (PK), claves foráneas (FK) y restricciones de unicidad (UK):

* **INGREDIENTE:**
    * `id_ingrediente` (PK, Entero)
    * `nombre` (UK, Cadena)
    * `categoria` (Cadena)
    * `calorias_100g` (Decimal)
    * `proteinas_100g` (Decimal)
    * `carbohidratos_100g` (Decimal)
    * `grasas_100g` (Decimal)
    * `precio_100g` (Decimal)
    * `stock_disponible_g` (Entero)
    * `activo` (Booleano)

* **ALERGENO:**
    * `id_alergeno` (PK, Entero)
    * `nombre` (UK, Cadena)
    * `descripcion` (Cadena)

* **PLATO_FIJO:**
    * `id_plato_fijo` (PK, Entero)
    * `nombre` (UK, Cadena)
    * `descripcion` (Cadena)
    * `precio_base` (Decimal)
    * `disponible` (Booleano)

* **BOL_PERSONALIZADO:**
    * `id_bol` (PK, Entero)
    * `id_comanda` (FK, Entero)
    * `fecha_creacion` (Timestamp)
    * `precio_total` (Decimal)
    * `calorias_totales` (Decimal)
    * `proteinas_totales` (Decimal)
    * `carbohidratos_totales` (Decimal)
    * `grasas_totales` (Decimal)

* **COMANDA:**
    * `id_comanda` (PK, Entero)
    * `numero_mesa` (Entero)
    * `fecha_hora` (Timestamp)
    * `estado` (Cadena)
    * `precio_total` (Decimal)

* **ADMINISTRADOR:**
    * `id_admin` (PK, Entero)
    * `usuario` (UK, Cadena)
    * `password_hash` (Cadena)
    * `nombre_completo` (Cadena)

---

### 6.10.3. Relaciones

1. **INGREDIENTE – ALERGENO (Contención de alérgenos):** Relación de tipo muchos a muchos ($N:M$). Un ingrediente puede contener cero o varios alérgenos. Un alérgeno puede estar presente en cero o múltiples ingredientes.
2. **PLATO_FIJO – INGREDIENTE (Composición de recetas fijas):** Relación de tipo muchos a muchos ($N:M$). Un plato predefinido está compuesto por una combinación fija de uno o varios ingredientes. La entidad intermedia almacena los gramos base (`cantidad_g_base`) de cada ingrediente en la receta.
3. **BOL_PERSONALIZADO – INGREDIENTE (Diseño a medida por el cliente):** Relación de tipo muchos a muchos ($N:M$). Un bol personalizado está integrado por una selección de $1$ a $8$ ingredientes (**RN-01**). La entidad intermedia almacena la cantidad exacta en gramos (`cantidad_g`) elegida por el cliente.
4. **COMANDA – PLATO_FIJO (Inclusión de platos fijos en pedidos):** Relación de tipo muchos a muchos ($N:M$). Una comanda puede incluir cero o múltiples platos fijos. Un plato fijo puede ser solicitado en cero o múltiples comandas. La entidad intermedia almacena las unidades solicitadas (`cantidad`).
5. **BOL_PERSONALIZADO – COMANDA (Pertenencia a comanda):** Relación de tipo uno a muchos ($1:N$). Cada bol personalizado pertenece de forma exclusiva a una única comanda emitida por una mesa. Una comanda agrupa de cero a varios boles personalizados.
6. **ADMINISTRADOR – INGREDIENTE / PLATO_FIJO (Gestión administrativa):** Un administrador gestiona de cero a varios ingredientes y platos de la carta. Cada entidad es administrada por el personal autorizado.

---

### 6.10.4. Cardinalidades

| Entidad A | Entidad B | Tipo | Explicación / Regla de Negocio |
| :--- | :--- | :--- | :--- |
| **ALERGENO** | **INGREDIENTE** | $N:M$ | Un alérgeno puede estar en $0..N$ ingredientes; un ingrediente puede poseer $0..N$ alérgenos. |
| **PLATO_FIJO** | **INGREDIENTE** | $N:M$ | Un plato predefinido se compone de $1..N$ ingredientes; un ingrediente puede formar parte de $0..N$ platos fijos. |
| **BOL_PERSONALIZADO** | **INGREDIENTE** | $N:M$ | Un bol a medida integra entre $1$ y $8$ ingredientes (**RN-01**); un ingrediente se utiliza en $0..N$ boles. |
| **PLATO_FIJO** | **COMANDA** | $N:M$ | Un plato fijo puede incluirse en $0..N$ comandas; una comanda puede solicitar $0..N$ platos fijos. |
| **BOL_PERSONALIZADO** | **COMANDA** | $1:N$ | Un bol pertenece de forma única a $1..1$ comanda; una comanda agrupa $0..N$ boles personalizados. |
| **ADMINISTRADOR** | **INGREDIENTE** | $1:N$ | Un administrador gestiona $0..N$ ingredientes; cada ingrediente es administrado por $1..1$ usuario autorizado. |
| **ADMINISTRADOR** | **PLATO_FIJO** | $1:N$ | Un administrador gestiona $0..N$ platos fijos; cada plato es administrado por $1..1$ usuario autorizado. |

---

### 6.10.5. Diagrama Entidad-Relación

![img.png](../img/diagramaER.png)

---

### 6.10.6. Esquema relacional inicial

Estructura lógica de las tablas y claves primarias/foráneas resultantes de la transformación del modelo Entidad-Relación:

1. **TABLA: ALERGENOS**
    * `id_alergeno`: Clave Primaria (PK), Autoincremental.
    * `nombre`: Cadena, Obligatorio, Único (UK).
    * `descripcion`: Cadena, Opcional.

2. **TABLA: ADMINISTRADORES**
    * `id_admin`: Clave Primaria (PK), Autoincremental.
    * `usuario`: Cadena, Obligatorio, Único (UK).
    * `password_hash`: Cadena, Obligatorio.
    * `nombre_completo`: Cadena, Obligatorio.

3. **TABLA: INGREDIENTES**
    * `id_ingrediente`: Clave Primaria (PK), Autoincremental.
    * `nombre`: Cadena, Obligatorio, Único (UK).
    * `categoria`: Cadena, Obligatorio.
    * `calorias_100g`: Decimal, Obligatorio ($\ge 0$).
    * `proteinas_100g`: Decimal, Obligatorio ($\ge 0$).
    * `carbohidratos_100g`: Decimal, Obligatorio ($\ge 0$).
    * `grasas_100g`: Decimal, Obligatorio ($\ge 0$).
    * `precio_100g`: Decimal, Obligatorio ($\ge 0$).
    * `stock_disponible_g`: Entero, Obligatorio ($\ge 0$).
    * `activo`: Booleano, Por defecto Verdadero.

4. **TABLA INTERMEDIA: INGREDIENTE_ALERGENOS**
    * `id_ingrediente`: Clave Primaria Colectiva (PK), Clave Foránea (FK) referencia a `INGREDIENTES(id_ingrediente)`.
    * `id_alergeno`: Clave Primaria Colectiva (PK), Clave Foránea (FK) referencia a `ALERGENOS(id_alergeno)`.

5. **TABLA: PLATOS_FIJOS**
    * `id_plato_fijo`: Clave Primaria (PK), Autoincremental.
    * `nombre`: Cadena, Obligatorio, Único (UK).
    * `descripcion`: Cadena, Opcional.
    * `precio_base`: Decimal, Obligatorio ($> 0$).
    * `disponible`: Booleano, Por defecto Verdadero.

6. **TABLA INTERMEDIA: PLATO_FIJO_INGREDIENTES**
    * `id_plato_fijo`: Clave Primaria Colectiva (PK), Clave Foránea (FK) referencia a `PLATOS_FIJOS(id_plato_fijo)`.
    * `id_ingrediente`: Clave Primaria Colectiva (PK), Clave Foránea (FK) referencia a `INGREDIENTES(id_ingrediente)`.
    * `cantidad_g_base`: Entero, Obligatorio ($> 0$).

7. **TABLA: COMANDAS**
    * `id_comanda`: Clave Primaria (PK), Autoincremental.
    * `numero_mesa`: Entero, Obligatorio ($> 0$).
    * `fecha_hora`: Timestamp, Por defecto fecha/hora actual.
    * `estado`: Cadena, Obligatorio ('PENDIENTE', 'EN_PREPARACION', 'SERVIDO', 'CANCELADO').
    * `precio_total`: Decimal, Obligatorio ($\ge 0$).

8. **TABLA: BOLES_PERSONALIZADOS**
    * `id_bol`: Clave Primaria (PK), Autoincremental.
    * `id_comanda`: Clave Foránea (FK) referencia a `COMANDAS(id_comanda)`.
    * `fecha_creacion`: Timestamp, Por defecto fecha/hora actual.
    * `precio_total`: Decimal, Obligatorio ($\ge 0$).
    * `calorias_totales`: Decimal, Obligatorio ($\ge 0$).
    * `proteinas_totales`: Decimal, Obligatorio ($\ge 0$).
    * `carbohidratos_totales`: Decimal, Obligatorio ($\ge 0$).
    * `grasas_totales`: Decimal, Obligatorio ($\ge 0$).

9. **TABLA INTERMEDIA: BOL_INGREDIENTES**
    * `id_bol`: Clave Primaria Colectiva (PK), Clave Foránea (FK) referencia a `BOLES_PERSONALIZADOS(id_bol)`.
    * `id_ingrediente`: Clave Primaria Colectiva (PK), Clave Foránea (FK) referencia a `INGREDIENTES(id_ingrediente)`.
    * `cantidad_g`: Entero, Obligatorio (Rango $1\text{g}$ a $500\text{g}$).

10. **TABLA INTERMEDIA: COMANDA_PLATOS_FIJOS**
    * `id_comanda`: Clave Primaria Colectiva (PK), Clave Foránea (FK) referencia a `COMANDAS(id_comanda)`.
    * `id_plato_fijo`: Clave Primaria Colectiva (PK), Clave Foránea (FK) referencia a `PLATOS_FIJOS(id_plato_fijo)`.
    * `cantidad`: Entero, Obligatorio ($> 0$).