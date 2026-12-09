# AudioNorte · EFT DSY1102 (006D)

Sistema de gestión de estudio de producción sonora. Caso 04, variantes **R1** e **I1**.
Evaluación Final Transversal 2026-2, sección 006D, modalidad parejas.

## Datos del equipo

| Campo | Dato |
|---|---|
| Grupo | G05 |
| Sección | 006D |
| Sesión | 006 |
| Caso asignado | 04 – AudioNorte |
| Integrantes | José Sojo, Benjamin Rojas |
| Correo institucional | jo.sojo@duocuc.cl, benj.rojasl@duocuc.cl |

## Stack

- Java 21 (compilado con `maven.compiler.release=21`)
- JavaFX 21.0.6 + FXML + CSS propio
- Maven
- MySQL 8 / MariaDB mediante JDBC (`PreparedStatement`)
- Arquitectura MVC + DAO + Repository

## Estructura

```
pom.xml                         Configuración Maven
docs/MER.md                     Modelo entidad-relación y normalización
sql/                            Script de creación, datos ficticios y verificación
src/main/java/cl/duoc/audionorte/
  App.java / Launcher.java      Arranque JavaFX
  controller/                   MainController, FormularioController y ArtistaDialogController
  model/                        Artista, OrdenAudio, Grabacion, Mezcla, Resumible
  dao/                          Contrato DAO e implementación MySQL
  repository/                   Interfaz OrdenAudioRepository, implementación y fábrica
  database/                     Conexión JDBC centralizada
  exception/                    Excepciones de negocio
src/main/resources/cl/duoc/audionorte/
  css/audionorte.css            Hoja de estilos única (vista principal, formulario y diálogo)
  view/                         main-view, formulario-view y artista-dialog
  config/bd.properties          Configuración de conexión
src/test/java/                  Pruebas JUnit 5 del modelo y del repositorio
docs/                           MER y checklist P1 (las capturas viven en el repositorio)
```

Cada vista declara su controlador en el FXML y usa inyección `@FXML`.
`MainController` gobierna la vista principal y abre las ventanas secundarias;
`FormularioController` atiende el alta/edición de solicitudes y
`ArtistaDialogController` el alta de artistas. Los datos se transfieren entre
controladores con métodos explícitos (`setContexto`, `setCodigoSugerido`,
`getArtista`, `isGuardado`), sin variables globales. El controlador solo conoce
el contrato `OrdenAudioRepository`; `OrdenAudioRepositoryFactory` es el único
punto que instancia el DAO MySQL.

## Base de datos

El esquema usa el patrón de **tabla principal + catálogo de tipos**:

- `tipo_orden`: catálogo con `Grabacion` (id 1) y `Mezcla` (id 2).
- `artista`: entidad relacionada; cada solicitud pertenece a un artista.
- `orden_audio`: tabla principal con los datos comunes, `tipo_id` y los campos
  propios de cada subtipo (`pistas`/`formato` o `genero`/`entrega`), en `NULL`
  cuando no corresponden.

## Puesta en marcha

1. Abrir la carpeta del proyecto en IntelliJ IDEA y sincronizar Maven.
2. Iniciar MySQL/MariaDB (XAMPP, Laragon o servicio local).
3. Ejecutar `sql/01_crear_bd_y_datos.sql` en phpMyAdmin o consola.
4. Ajustar `src/main/resources/cl/duoc/audionorte/config/bd.properties` si el puerto no es 3306.
5. Compilar: `mvn clean compile`.
6. Ejecutar la app: clase `cl.duoc.audionorte.Launcher`.

## Estado del plan

### Participante 1 (modelo y datos)

- [x] T1. Repositorio, `.gitignore` y lineamientos.
- [x] T2. Maven, `module-info.java` y arranque JavaFX.
- [x] T3. MER normalizado y script SQL.
- [x] T4. `Artista` y `OrdenAudio`.
- [x] T5. `Grabacion`, `Mezcla` y cálculo polimórfico.
- [x] T6. `Resumible`, resúmenes y sobrecarga de búsqueda.
- [x] T7. Conexión JDBC centralizada.
- [x] T8. DAO con CRUD parametrizado y mapeo de subtipos.
- [x] T9. `Repository` y regla R1.
- [x] T10. Pruebas de cálculos, validaciones y bloqueo R1.

### Participante 2 (interfaz, controladores y entrega)

- [x] T11. Vista principal FXML con `TableView`, columnas, botones y búsqueda.
- [x] T12. Formulario secundario para registrar solicitudes y artistas (`FormularioController` + `ArtistaDialogController`).
- [x] T13. Hoja de estilos única aplicada a la vista principal, el formulario y el diálogo.
- [x] T14. `MainController` con `initialize()`, `ObservableList` desde el repositorio y columnas configuradas.
- [x] T15. Registro de solicitudes con validaciones del modelo y persistencia MySQL.
- [x] T16. Edición de solicitudes con código y tipo bloqueados.
- [x] T17. Eliminación con confirmación y respeto de la regla R1.
- [x] T18. Avance secuencial de estado y recarga de la tabla.
- [x] T19. Navegación modal, transferencia de datos y errores descriptivos sin éxito falso.
- [x] T20. Merge de la rama, ZIP con `.git`, checklist y guion de defensa.

La aplicación integra el CRUD completo sobre MySQL. Si la base no está
disponible, la vista principal se abre con la tabla vacía y muestra el error en
la barra inferior.

## Pruebas

Las pruebas están escritas con **JUnit 5** y se ejecutan con Maven Surefire.

| Prueba | Cobertura | Requiere MySQL |
|---|---|---|
| `PruebasModeloTest` | Cálculos C2, validaciones C5–C7, estados C6, regla R1, búsqueda RF3 y CRUD del Repository. | No (DAO en memoria) |
| `CargaVistasTest` | Las tres vistas FXML cargan, declaran su controlador, todos los `fx:id` existen y se comprueba la transferencia de datos/validación de los controladores secundarios. | No |
| `ConexionMySqlTest` | Conexión JDBC real, lectura de datos ficticios y CRUD completo con limpieza. | Sí (gated) |

```powershell
mvn clean test
```

Resultado esperado sin MySQL: `Tests run: 18, Failures: 0, Errors: 0, Skipped: 2`
(las dos de integración se omiten) y `BUILD SUCCESS`.

Para ejecutar también la integración real, con el script SQL ya aplicado:

```powershell
$env:AUDIONORTE_MYSQL="true"
mvn clean test
```

Resultado esperado: `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0` y
`BUILD SUCCESS`.

## Cumplimiento del caso 04 (R1 / I1)

| Requisito | Dónde se cumple |
|---|---|
| C1. `OrdenAudio` abstracta + `Grabacion`/`Mezcla` | `model/OrdenAudio.java`, `model/Grabacion.java`, `model/Mezcla.java`. |
| C2. `calcularValor()` polimórfico | Redefinido en ambos subtipos; probado con los ejemplos $3.000, $12.000, $200 y $4.000. |
| C3. Interfaz `Resumible` | `model/Resumible.java`; implementada por los dos subtipos. |
| C4. `Artista` 1:N y datos ficticios | `model/Artista.java`, tabla `artista`, datos del script SQL. |
| C5. Código `AUD-0000` único e inmutable | Validación en el modelo y en `OrdenAudioRepositoryImpl`. |
| C6. Estados y avance secuencial | `OrdenAudio.PENDIENTE/EN_PROCESO/FINALIZADA`. |
| C7. Validaciones y excepciones específicas | Constructores, `Setters` y `ValidacionException`; errores mostrados en la UI. |
| C8. Datos ficticios, sin servicios externos | Script SQL y artistas de ejemplo. |
| RF1. Registro en vista secundaria | `formulario-view.fxml` + `FormularioController`; artista existente o nuevo mediante `ArtistaDialogController`. |
| RF2. `TableView` con cinco columnas | `main-view.fxml` + `configurarColumnas()`. |
| RF3. Búsqueda en tiempo real por código o artista | `filtrar()` llama a `repositorio.buscar(texto)` y `FilteredList` decide las filas visibles; al limpiar se recuperan todas. |
| RF4. Edición precargada con código bloqueado | `abrirFormulario(original)`; código y tipo no editables. |
| RF5. Eliminación con confirmación | `onEliminar()` con `Alert` de confirmación. |
| RF6. Campos según el tipo | `aplicarTipo()` habilita solo los campos del subtipo. |
| RF7. CSS propio en todas las vistas | `audionorte.css` aplicada también al formulario y al diálogo. |
| RF8. Persistencia exclusiva en MySQL | DAO JDBC con `PreparedStatement`; sin almacenamiento en memoria permanente. |
| R1. Bloqueo de finalizadas | Modelo, Repository y controlador (editar, eliminar y avanzar). |
| I1. Tema visual AudioNorte | Paleta oscura con acentos cálidos en `audionorte.css`. |

## Reglas de negocio clave

- `OrdenAudio` es abstracta; `Grabacion` y `Mezcla` redefinen `calcularValor()`.
- Código de solicitud `AUD-0000`, único e inmutable. Código de artista `ENT-0000`.
- Estados: `Pendiente → En proceso → Finalizada`. Una solicitud finalizada no se edita ni elimina (R1).
- Persistencia exclusiva en MySQL. Sin JSON, texto ni memoria como almacenamiento permanente.
- Datos ficticios. No subir credenciales reales.

## Documentos de entrega

- `EVIDENCIA_EFT.md`: cumplimiento C1–C8, RF1–RF8, R1 e I1.
- `EVIDENCIA_TAREAS15-19.md`: detalle de búsqueda, registro, edición, eliminación y navegación.
- `CHECKLIST_ENTREGA.md`: checklist final con lo verificado y lo pendiente.
- `DEFENSA_10MIN.md`: guion cronometrado para EA1, EA2, EA3 y Git.
