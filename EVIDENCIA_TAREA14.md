# Evidencia · Tarea 14

## Objetivo

Implementar el **controlador principal** de AudioNorte y dejar la aplicación con
el flujo completo de gestión de solicitudes:

- `initialize()` como punto de entrada de JavaFX.
- Una `ObservableList<OrdenAudio>` llenada desde `OrdenAudioRepository`.
- Las columnas de la `TableView` configuradas con `setCellValueFactory(...)`.
- La vista principal de la Tarea 11 conectada al controlador.
- Formulario secundario para registrar y editar solicitudes.
- Diálogo de alta de artista.
- Eliminación con confirmación y avance secuencial de estado.
- **Controladores FXML separados**: `MainController` para la vista principal,
  `FormularioController` para el alta/edición y `ArtistaDialogController` para
  el alta de artistas, con transferencia explícita de datos entre ellos.

> **Actualización EFT:** la entrega original de la Tarea 14 concentraba el
> formulario y el diálogo en `MainController`. La versión final declara
> `fx:controller` en las tres vistas y usa inyección `@FXML`, manteniendo el
> mismo flujo y los mismos nombres de campos.

## Dependencias utilizadas

| Dependencia | Uso en esta tarea |
|---|---|
| #9 `OrdenAudioRepository` | `repositorio.listar()` entrega las solicitudes persistidas en MySQL. |
| #11 Vista principal (`main-view.fxml`) | `TableView` con las columnas código, tipo, entidad, estado y valor, más buscador y botones. |
| #12 Formulario (`formulario-view.fxml`) | Alta y edición de solicitudes con validaciones del modelo. |
| #13 Tema CSS (`audionorte.css`) | Estilos compartidos por la vista principal, el formulario y el diálogo de artista. |

## Archivos incorporados o modificados

| Archivo | Cambio |
|---|---|
| `src/main/java/cl/duoc/audionorte/controller/MainController.java` | Controlador principal: `initialize()`, `ObservableList`, columnas, filtro, carga desde el repositorio, CRUD y navegación modal. |
| `src/main/java/cl/duoc/audionorte/controller/FormularioController.java` | Controlador del formulario: campos `@FXML`, vista previa, validación, alta/edición y diálogo de artista. |
| `src/main/java/cl/duoc/audionorte/controller/ArtistaDialogController.java` | Controlador del diálogo de artista: campos `@FXML`, validación y construcción del `Artista`. |
| `src/main/java/cl/duoc/audionorte/repository/OrdenAudioRepository.java` | Interfaz del repositorio con la regla de búsqueda compartida. |
| `src/main/java/cl/duoc/audionorte/repository/OrdenAudioRepositoryImpl.java` | Implementación de las reglas de negocio y de la regla R1. |
| `src/main/java/cl/duoc/audionorte/exception/ValidacionException.java` | Ahora extiende `IllegalArgumentException`, igual que las validaciones de las bases. |
| `src/main/resources/cl/duoc/audionorte/view/main-view.fxml` | Vista principal de la Tarea 14 con `fx:controller="...MainController"`. |
| `src/main/resources/cl/duoc/audionorte/view/formulario-view.fxml` | Vista de alta y edición con `fx:controller="...FormularioController"` e inyección `@FXML`. |
| `src/main/resources/cl/duoc/audionorte/view/artista-dialog.fxml` | Diálogo de artista con `fx:controller="...ArtistaDialogController"`; el controlador agrega los botones y valida. |
| `src/main/resources/cl/duoc/audionorte/css/audionorte.css` | Tema visual de la tabla, estados, formulario, diálogo y botones. |
| `src/main/java/cl/duoc/audionorte/App.java` | Carga la vista principal, el formulario y aplica la hoja de estilos. |
| `src/main/java/module-info.java` | Exporta y abre `cl.duoc.audionorte.controller` a `javafx.fxml`. |
| `src/test/java/cl/duoc/audionorte/PruebasModeloTest.java` | Pruebas JUnit 5 del modelo y del repositorio. |
| `pom.xml` | Dependencias JUnit 5 y configuración de Maven Surefire. |

## Cómo funciona el controlador

```java
@FXML
public void initialize() {
    configurarColumnas();
    configurarFiltro();
    cargarSolicitudes();
    actualizarResumen();
    actualizarBotones(null);
}
```

La carga real se hace en `cargarSolicitudes()`:

```java
List<OrdenAudio> lista = repositorio.listar();
solicitudes.setAll(lista);
```

La lista observable se asigna a la tabla a través de una `FilteredList`, de modo
que el buscador de la Tarea 11 sigue funcionando:

```java
solicitudesFiltradas = new FilteredList<>(solicitudes, solicitud -> true);
tablaSolicitudes.setItems(solicitudesFiltradas);
```

El filtro reutiliza `OrdenAudioRepository.coincide(...)`, por lo que la vista y
el repositorio aplican exactamente la misma regla de búsqueda.

### Controladores FXML separados

`MainController` gobierna la vista principal y abre las ventanas secundarias. El
formulario y el diálogo declaran su controlador en el FXML y reciben sus datos
por métodos explícitos:

```java
FXMLLoader loader = new FXMLLoader(getClass().getResource(App.VISTA_FORMULARIO));
Parent root = loader.load();
FormularioController controlador = loader.getController();
controlador.setContexto(original, siguienteCodigo(), repositorio);
```

`FormularioController` guarda las referencias inyectadas con `@FXML` y concentra
las operaciones del formulario (tipo, artista, vista previa, validación y
guardado). Al cerrarse, `MainController` consulta `isGuardado()` para recargar la
tabla. El diálogo sigue el mismo patrón: `ArtistaDialogController` recibe el
código sugerido con `setCodigoSugerido(...)`, valida y expone el `Artista` con
`getArtista()`. Los datos viajan entre controladores, no por variables globales.

### Columnas configuradas

| Columna | Origen |
|---|---|
| Código | `OrdenAudio.getCodigo()` |
| Tipo | `OrdenAudio.getTipo()` (`Grabacion` / `Mezcla`) |
| Entidad | `OrdenAudio.getArtista().getNombre()` |
| Estado | `OrdenAudio.getEstado()` con color según `Pendiente`, `En proceso` o `Finalizada` |
| Valor | `OrdenAudio.calcularValor()` formateado en pesos chilenos |

## Flujo CRUD

| Acción | Comportamiento |
|---|---|
| Nueva solicitud | Abre el formulario con código sugerido `AUD-0000`, artista desde MySQL y campos según el tipo. Al guardar llama a `repositorio.registrar(...)`. |
| Editar | Abre el formulario con los datos de la fila. Código y tipo quedan bloqueados; al guardar llama a `repositorio.actualizar(...)`. |
| Eliminar | Pide confirmación y llama a `repositorio.eliminar(id)`. Una solicitud finalizada no se elimina (R1). |
| Avanzar estado | Pide confirmación, calcula el estado siguiente y llama a `repositorio.avanzarEstado(id)`. |
| Actualizar | Vuelve a cargar la tabla desde MySQL. |

El formulario valida con los constructores del modelo (`ValidacionException`) y
muestra los errores en la barra de mensajes sin cerrar la ventana. El alta de
artista construye un `Artista` con id 0; el DAO lo inserta en la misma
transacción que la solicitud.

## Puesta en marcha

1. Importar el proyecto en IntelliJ IDEA como proyecto Maven.
2. Ejecutar `sql/01_crear_bd_y_datos.sql` en MySQL/MariaDB.
3. Revisar `src/main/resources/cl/duoc/audionorte/config/bd.properties`.
4. Compilar y probar:

   ```powershell
   mvn clean test
   ```

5. Ejecutar `cl.duoc.audionorte.Launcher` desde IntelliJ o con:

   ```powershell
   mvn javafx:run
   ```

La tabla debe mostrar las cinco solicitudes de ejemplo (`AUD-0001` a `AUD-0005`)
cargadas desde la base de datos. Si MySQL no está disponible, la aplicación se
abre igualmente, muestra la tabla vacía y explica el error en la barra inferior.

### Resultado esperado con los datos de ejemplo

| Código | Tipo | Entidad | Estado | Valor |
|---|---|---|---|---|
| AUD-0001 | Grabacion | Luz Austral | Pendiente | $3.000 |
| AUD-0002 | Mezcla | Quinta Sur | En proceso | $12.000 |
| AUD-0003 | Grabacion | Voz de Cobre | Finalizada | $200 |
| AUD-0004 | Mezcla | Luz Austral | Pendiente | $4.000 |
| AUD-0005 | Mezcla | Voz de Cobre | En proceso | $2.500 |

## Verificación realizada

| Comprobación | Resultado |
|---|---|
| `mvn clean test` (sin MySQL) | `BUILD SUCCESS` · `Tests run: 17, Failures: 0, Errors: 0, Skipped: 2` |
| `mvn clean test` con `AUDIONORTE_MYSQL=true` | `BUILD SUCCESS` · `Tests run: 17, Failures: 0, Errors: 0` |
| `mvn clean compile` | `BUILD SUCCESS` · 20 archivos Java de producción |
| Script `01_crear_bd_y_datos.sql` en MariaDB 10.11 | Ejecutado; 3 artistas y 5 solicitudes creadas |
| Consultas de `02_consultas_verificacion.sql` | Valores $3.000, $12.000, $200, $4.000 y $2.500 correctos |
| Conexión JDBC y CRUD reales | Verificados por `ConexionMySqlTest` (alta, edición, borrado y limpieza) |
| Controladores en el proyecto | `MainController`, `FormularioController` y `ArtistaDialogController` |
| `module-info.java` en la raíz de `src/main/java` | Correcto; requiere `mysql.connector.j` para resolver el driver JDBC |
| FXML bien formado, `fx:controller` declarado y `fx:id` presentes en el namespace | Correcto (las 3 vistas) |
| Carga de las tres vistas FXML con JavaFX | Correcta (`CargaVistasTest`) y transferencia de datos/validación de los controladores secundarios comprobada |
| Clases CSS usadas en las vistas | Presentes en `audionorte.css` |

## Alcance

La entrega cubre la Tarea 14 y el CRUD de integración sobre MySQL. La
persistencia sigue siendo exclusivamente MySQL mediante `PreparedStatement` y
transacciones; las pruebas unitarias usan un DAO en memoria y no requieren
servidor de base de datos.
