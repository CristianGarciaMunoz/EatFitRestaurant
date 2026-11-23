# EatFit Restaurant 🥗🏋️‍♂️

> Aplicación de gestión gastronómica y comercialización orientada al sector de la restauración saludable (*fitness / wellness*). Permite a los comensales consultar platos fijos de la carta o diseñar boles personalizados con recálculo dinámico de macronutrientes en tiempo real, gestión de stock, alérgenos, integración con Inteligencia Artificial (Google Gemini) y panel de administración protegido.

* **Autor:** Cristian García Muñoz
* **Módulo:** Desarrollo Asistido por Inteligencia Artificial (DAIA) - 2º DAM
* **Arquitectura:** MVC por capas desacopladas (`model`, `dao`, `service`, `controller`, `view`, `util`)
* **Versión:** 1.0 (Paso 1: Estructura, Seguridad y Base de Datos)

---

## 🛠️ Tecnologías y Decisiones de Diseño

* **Lenguaje:** Java 17 LTS.
* **Gestor de dependencias:** Apache Maven.
* **Base de datos:** MySQL 8.x con persistencia mediante **JDBC puro** (`DriverManager`, `PreparedStatement` y transacciones manuales, sin ORMs).
* **Seguridad:** Cifrado de credenciales administrativas mediante `jBCrypt` (`RNF-05`).
* **Inteligencia Artificial:** Google Gemini REST API (`gemini-2.5-flash`) consumida de forma asíncrona mediante `java.net.http.HttpClient` y `Gson`, con modo degradado tolerante a fallos (`RNF-09`).
* **Interfaz de Usuario:** Java Swing en resolución panorámica fija de 1280x720 simulando la tablet de mesa en modo kiosco (`P01` a `P08`).

---

## 📋 Requisitos Previos

1. **Java Development Kit (JDK):** Versión 17 o superior.
2. **Apache Maven:** Versión 3.8+ instalada y accesible en el sistema.
3. **MySQL Server:** Versión 8.0 o superior en ejecución (puerto por defecto: `3306`).

---

## 🚀 Puesta en Marcha

### 1. Inicialización de la Base de Datos
Ejecuta el script SQL en tu gestor de base de datos preferido (MySQL Workbench, DBeaver o línea de comandos MySQL):

```bash
mysql -u root -p < docs/modelo-datos/BD.sql
```

El script creará automáticamente la base de datos `eatfit_db`, las 10 tablas relacionales con sus restricciones de integridad (`CHECK`, `FOREIGN KEY`, `UNIQUE`) e insertará los datos semilla (7 alérgenos, 12 ingredientes en las 5 categorías, 3 platos fijos, recetas base y el administrador inicial `admin` con PIN/contraseña `1234`).

### 2. Configuración de Credenciales
Crea una copia del archivo de ejemplo en el directorio de recursos:

* **Origen:** `src/main/resources/config.properties.example`
* **Destino:** `src/main/resources/config.properties`

Ajusta tus credenciales locales en `src/main/resources/config.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/eatfit_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=tu_contraseña

gemini.api.key=tu_api_key_de_gemini
gemini.model=gemini-2.5-flash
```
> ⚠️ **Nota de Seguridad:** El archivo `config.properties` contiene credenciales sensibles y se encuentra ignorado en `.gitignore`. Nunca lo subas al repositorio remoto.

### 3. Compilación del Proyecto
Para compilar las fuentes y verificar las dependencias con Maven:

```bash
mvn compile
```

---

## 📁 Estructura del Repositorio

```text
EatFitRestaurant/
├── docs/                      # Documentación completa de análisis y diseño
│   ├── analisis-diseno.md     # Documento general de especificación
│   ├── casos-uso.md           # Casos de uso expandidos
│   ├── requisitos.md          # Requisitos funcionales (RF), no funcionales (RNF) y reglas (RN)
│   ├── modelo-datos/          # Diagrama E-R y script SQL maestro (BD.sql)
│   ├── uml/                   # Diagrama de clases y arquitectura MVC
│   └── wireframes/            # Especificación de pantallas P01 a P08 y enlaces a Figma
├── src/
│   ├── main/
│   │   ├── java/com/eatfit/
│   │   │   └── util/          # ConfigLoader y DatabaseConnection
│   │   └── resources/
│   │       └── config.properties.example # Plantilla de configuración
│   └── test/java/             # Pruebas (Fase posterior)
├── pom.xml                    # Configuración de build Maven y dependencias
├── .gitignore                 # Filtro de artefactos compilados y credenciales
└── README.md                  # Este documento
```

---

## 🗺️ Plan de Desarrollo Incremental

- [x] **Paso 1: Entorno, Seguridad y Base de Datos** (Maven, utilidades de conexión, script SQL y configuración).
- [x] **Paso 2: Capa del Modelo (`com.eatfit.model`)** (POJOs del dominio, `LineaBol`, alérgenos y reglas de cálculo).
- [x] **Paso 3: Capa de Acceso a Datos (`com.eatfit.dao`)** (Interfaces e implementaciones JDBC puro con `PreparedStatement`).
- [x] **Paso 4: Capa de Servicios (`com.eatfit.service`)** (Lógica de negocio, validaciones RN-01/RN-03 y cliente Gemini AI).
- [x] **Paso 5: Capa de Controladores (`com.eatfit.controller`)** (Coordinación de eventos y orquestación de flujos).
- [x] **Paso 6: Capa de Vista (`com.eatfit.view`) y Main** (Pantallas Swing táctiles 1280x720, P01 a P10, modo Claro/Oscuro y punto de entrada).
