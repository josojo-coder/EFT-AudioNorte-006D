# Evidencia EFT · Caso 04 AudioNorte (R1 / I1)

Evaluación Final Transversal DSY1102 · sección 006D · grupo G05.
Este documento resume cómo el proyecto cumple el caso y qué se verificó de forma real.

## 1. Modelo y reglas (C1–C8)

| Criterio | Implementación | Verificación |
|---|---|---|
| C1 | `OrdenAudio` abstracta; `Grabacion` y `Mezcla` con dos atributos propios cada una. | Compila y se prueba en `PruebasModeloTest`. |
| C2 | `calcularValor()` redefinido por subtipo. | $3.000, $12.000, $200 y $4.000 comprobados. |
| C3 | Interfaz `Resumible` con `obtenerResumen()`. | Resúmenes por subtipo comprobados. |
| C4 | `Artista` con código `ENT-0000`, nombre y correo ficticios; relación 1:N. | MER, script SQL y pruebas de artista nuevo/existente. |
| C5 | Código `AUD-0000`, único e inmutable. | Validación de formato, duplicado y bloqueo en edición. |
| C6 | Estados `Pendiente`, `En proceso`, `Finalizada`. | Avance secuencial probado. |
| C7 | Validaciones de descripción, sesiones, rangos, opciones, artista y correo. | `ValidacionException` con mensajes descriptivos. |
| C8 | Datos ficticios; sin servicios externos. | Script SQL y artistas de ejemplo. |

## 2. Requisitos funcionales (RF1–RF8)

| Requisito | Implementación |
|---|---|
| RF1 | Formulario secundario con artista existente o alta en el momento; al guardar recarga la tabla. |
| RF2 | `TableView` con código, tipo, entidad, estado y valor calculado; `ObservableList` + `FilteredList`. |
| RF3 | Búsqueda en tiempo real por código o nombre de artista, sin botón; al limpiar se recuperan los registros. |
| RF4 | Edición precargada con código y tipo bloqueados; cancelar no altera datos. |
| RF5 | Eliminación con confirmación; avisa si no hay selección. |
| RF6 | Solo se habilitan los campos del tipo elegido; los deshabilitados no se procesan. |
| RF7 | `audionorte.css` aplicada a vista principal, formulario y diálogo de artista. |
| RF8 | Persistencia exclusiva en MySQL/MariaDB con JDBC y `PreparedStatement`. |

## 3. Variantes

- **R1:** avance solo al estado siguiente; una solicitud `Finalizada` no se edita, no se elimina y no avanza. Se aplica en modelo, Repository y controlador.
- **I1:** tema visual oscuro con acentos cálidos y tipografía propia en `audionorte.css`, aplicado a las tres vistas.

## 4. Persistencia y MER

- MER normalizado en `docs/MER.md` (1FN, 2FN y 3FN justificadas).
- Script `sql/01_crear_bd_y_datos.sql`: crea `tipo_orden`, `artista` y `orden_audio`, con PK, FK, `UNIQUE`, `CHECK` y datos ficticios.
- Script `sql/02_consultas_verificacion.sql`: agrupa por tipo/estado, recalcula valores, detecta códigos duplicados e incoherencias de subtipo.
- Ajuste técnico: `fk_orden_tipo` no usa `ON UPDATE CASCADE` porque MariaDB/MySQL no permite esa cascada sobre una columna que participa en `CHECK`.

## 5. Verificación ejecutada

| Comprobación | Resultado |
|---|---|
| `mvn clean test` sin base de datos | `BUILD SUCCESS` · 18 en total, 2 omitidas |
| `mvn clean test` con `AUDIONORTE_MYSQL=true` | `BUILD SUCCESS` · 18 ejecutadas, 0 fallos |
| Script SQL en MariaDB 10.11 | 3 artistas y 5 solicitudes creadas |
| Consultas de verificación | Valores $3.000, $12.000, $200, $4.000 y $2.500 correctos |
| Conexión JDBC real | `ConexionMySqlTest`: lectura y CRUD completo con limpieza |
| Carga de vistas FXML | `CargaVistasTest`: 3 vistas, `fx:controller` declarado, `fx:id` presentes, transferencia de datos y validación de controladores secundarios. |
| Controladores | `MainController`, `FormularioController` y `ArtistaDialogController`; las tres vistas declaran `fx:controller` y usan `@FXML`. |
| Separación de capas | El controlador solo depende de `OrdenAudioRepository`; `OrdenAudioRepositoryFactory` instancia el DAO MySQL. |
| Conexión JDBC | `DatabaseConnection` centraliza parámetros, `getConnection()`, `probarConexion()` y `cerrar(Connection)`. |

## 6. Entrega

El proyecto se entrega con `pom.xml`, `src/`, `sql/`, `docs/MER.md`, `README.md`
y este documento. Para ejecutar la integración real se debe aplicar el script SQL,
configurar `bd.properties` y definir `AUDIONORTE_MYSQL=true` antes de `mvn test`.

> Estado Git: los cambios están confirmados en `main` y publicados en el
> repositorio público `https://github.com/josojo-coder/EFT-AudioNorte-006D`.
> Las ramas `tarea-11` a `tarea-20` y `feature/eft-caso04` conservan su historial
> y también están publicadas. El ZIP de entrega incluye la carpeta `.git/` para
> preservar todas las ramas y commits.
