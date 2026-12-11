# Peluquería JAJAS

Aplicación de escritorio para gestionar las citas de una peluquería: registrar cortes, coloraciones y tratamientos, asociarlos a un cliente, seguir su estado y calcular el precio de cada servicio.

Proyecto de la Evaluación Final Transversal de Programación Orientada a Objetos (DSY1102), DuocUC.

**Integrantes:** Fernando De Rodt Acosta y Benjamin Sepulveda.

## Tecnologías

- Java 21 y JavaFX 21 (interfaz con FXML y CSS)
- Arquitectura MVC con patrón DAO y Repository
- MySQL 8 con JDBC (sentencias parametrizadas)
- Maven

## Cómo ejecutarlo

1. Ejecutar `scripts/peluqueria_jajas.sql` en MySQL. Crea la base de datos `peluqueria_jajas`, sus tablas y datos de ejemplo.
2. Ingresar el usuario y la clave de MySQL en `conexion/ConexionBD.java`.
3. Ejecutar la clase `cl.duoc.jajas.Launcher` (o `mvn javafx:run`).

## Qué hace

- Registra citas de tres tipos: **Corte**, **Coloración** y **Tratamiento**, cada una con sus datos propios y su regla de precio.
- Asocia cada cita a un **cliente** existente o permite registrar uno nuevo desde el mismo formulario.
- Cada cita tiene un código único con formato `CT-NNNN` y un estado: Agendada, En atención, Finalizada o Pagada.
- Muestra todas las citas en una tabla y permite buscarlas en tiempo real por código o por datos del cliente.
- Permite editar una cita (el código y el tipo quedan bloqueados) y eliminarla con confirmación.
- Valida todos los datos del formulario y muestra mensajes que indican qué corregir.

## Cálculo del precio

| Tipo | Regla |
|---|---|
| Corte | $8.000, más $3.000 si el estilo es degradé |
| Coloración | $20.000, más $50 por cada mililitro de tinte |
| Tratamiento | $15.000 por cada sesión |

## Estructura del proyecto

Paquete base: `cl.duoc.jajas`

| Carpeta | Contenido |
|---|---|
| `model/` | `Cita` (abstracta), `Corte`, `Coloracion`, `Tratamiento`, `Cliente` y la interfaz `Reagendable` |
| `dao/` | Interfaces `CitaDAO` y `ClienteDAO`, sus implementaciones con JDBC y `PersistenciaException` |
| `repository/` | `CitaRepository`, único punto de acceso a datos para los controladores |
| `conexion/` | `ConexionBD`, datos y creación de la conexión |
| `controller/` | `PrincipalController` y `FormularioController` |
| `resources/.../view/` | `principal.fxml`, `formulario.fxml` y `estilos.css` |
| `scripts/` | Script SQL de la base de datos |
| `docs/` | Modelo entidad-relación (`MER_peluqueria_jajas.png`) |

## Base de datos

Tablas: `cliente` (1) — (N) `cita`, más los catálogos `tipo_cita` y `estado_cita`. El modelo entidad-relación está en `docs/MER_peluqueria_jajas.png`.
