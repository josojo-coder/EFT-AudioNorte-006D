# Evidencia · Tareas 15 a 19 (AudioNorte)

Implementación de las tareas 15–19 sobre el código base del proyecto, manteniendo
los nombres y contratos existentes: `OrdenAudioRepository`, `listar()`,
`buscar(...)`, `registrar(...)`, `actualizar(...)`, `eliminar(...)` y
`avanzarEstado(...)`.

## Tarea 15 · Búsqueda dinámica (RF3)

| Aspecto | Implementación |
|---|---|
| Archivo | `src/main/java/cl/duoc/audionorte/controller/MainController.java` |
| Métodos | `configurarFiltro()` y `filtrar(String)` |
| Disparador | Listener sobre `txtBuscar.textProperty()`; no hay botón de confirmación |
| Regla | Código de la solicitud o nombre del artista |
| Sobrecarga (#6) | `filtrar` llama a `repositorio.buscar(texto)`; el Repository expone `buscar(String)` y `buscar(Artista)` |
| Limpiar | Si el texto queda vacío, el predicado pasa a `solicitud -> true` y reaparecen todos los registros |
| Error de base | Se muestra el mensaje en `lblMensaje`; no se oculta el fallo |

La lista completa se conserva en `solicitudes`, y `FilteredList` solo decide qué
filas se ven. Así el código sugerido para una nueva solicitud no se calcula sobre
resultados filtrados.

**Prueba automatizada:** `PruebasModeloTest.buscaSoloPorCodigoONombreDeArtista`
verifica búsqueda por código exacto, código en minúsculas, nombre de artista,
texto con espacios, recuperación con texto en blanco y rechazo de coincidencias
por tipo o estado.

## Tarea 16 · Registro (RF1 + RF6)

| Aspecto | Implementación |
|---|---|
| Entrada | `onNueva()` abre el formulario con `abrirFormulario(null)` |
| Validación | `FormularioController.construirSolicitud()` valida tipo, código, descripción, sesiones, artista y campos propios antes de llamar al Repository |
| Artista nuevo | El diálogo construye un `Artista` con id 0; `OrdenAudioMySqlDAO.insertar` lo inserta en la misma transacción que la solicitud |
| Artista existente | Se selecciona desde `cmbArtista`, cargado con `repositorio.listarArtistas()` |
| Guardado | `repositorio.registrar(solicitud)`; si falla, la ventana permanece abierta |
| Éxito | `guardado = true` solo después de que el Repository termina; la vista principal recarga la tabla únicamente si `isGuardado()` es verdadero |
| RF6 | `aplicarTipo(...)` muestra, habilita y limpia solo el panel del tipo elegido |

**Pruebas automatizadas:** cálculos de ambos subtipos, validaciones de código,
descripción, sesiones, pistas, formato, género, entrega y artista; registro con
artista nuevo; rechazo de código duplicado y de estado inicial distinto de
`Pendiente`.

## Tarea 17 · Edición (RF4 + R1)

| Aspecto | Implementación |
|---|---|
| Entrada | `onEditar()` rechaza solicitudes finalizadas antes de abrir el formulario |
| Precarga | `FormularioController.setContexto(original, ...)` llena código, descripción, sesiones, tipo, artista y campos propios |
| Código bloqueado | `txtCodigo.setDisable(true)` y validación de inmutabilidad en el Repository |
| Tipo bloqueado | `cmbTipo.setDisable(true)` y comparación de clase en `OrdenAudioRepositoryImpl.actualizar` |
| Guardar | Conserva el id y el estado originales, valida y llama a `repositorio.actualizar(...)` |
| Cancelar | `cerrar()` sin tocar el Repository; no se modifica el objeto original |
| R1 | Una solicitud finalizada no se puede editar, aunque se invoque el método desde código |

**Pruebas automatizadas:** edición de una solicitud no finalizada, rechazo de
cambio de código, rechazo de cambio de tipo, rechazo de cambio de estado y
bloqueo de edición/eliminación de finalizadas.

## Tarea 18 · Eliminación y avance (RF5 + R1)

| Aspecto | Implementación |
|---|---|
| Sin selección | `onEliminar()` y `onAvanzar()` muestran un aviso y no llaman al Repository |
| Finalizada | Ambos métodos rechazan la operación antes de confirmar |
| Confirmación | `confirmar(...)` usa un `Alert` de confirmación con botones de acción y cancelar |
| Persistencia | `repositorio.eliminar(id)` o `repositorio.avanzarEstado(id)` |
| Refresco | `cargarSolicitudes()` solo después de que la operación termina |
| Botones | `actualizarBotones(...)` deshabilita Editar, Eliminar y Avanzar para finalizadas |
| Secuencia | `Pendiente → En proceso → Finalizada`; el estado siguiente lo calcula el modelo |

**Pruebas automatizadas:** eliminación de no finalizada, bloqueo de eliminación
de finalizada, avance secuencial, rechazo de avance desde `Finalizada` y rechazo
de estados no reconocidos.

## Tarea 19 · Navegación, datos y errores (EA2)

| Aspecto | Implementación |
|---|---|
| Navegación | `abrirFormulario(...)` crea un `Stage` modal con `initOwner(...)` y `showAndWait()` |
| Estilo | `App.aplicarEstilo(escena)` aplica la misma hoja CSS a la ventana secundaria |
| Transferencia | `FormularioController` recibe la solicitud original, el código sugerido y el Repository; devuelve el resultado mediante `isGuardado()` |
| Diálogo de artista | `ArtistaDialogController` declara sus campos `@FXML`, recibe el código sugerido y expone el `Artista` construido con `getArtista()` |
| Error de apertura | `catch (IOException)` informa que no se pudo abrir el formulario |
| Error de negocio | `ValidacionException` y `PersistenciaException` se muestran como `Alert.ERROR` o en la barra del formulario |
| Sin éxito falso | La recarga y el mensaje de éxito ocurren solo después de confirmar la persistencia |

**Prueba automatizada:** `CargaVistasTest` carga las tres vistas, comprueba que
declaran `fx:controller`, que el controlador corresponde a la vista, que todos
los `fx:id` existen y que los controladores secundarios reciben el contexto
(código sugerido, artistas, solicitud en edición) y rechazan datos inválidos.

## Verificación ejecutada

| Comando | Resultado |
|---|---|
| `mvn clean test` sin MySQL | `BUILD SUCCESS` · 17 pruebas, 2 omitidas |
| `mvn clean test` con `AUDIONORTE_MYSQL=true` | `BUILD SUCCESS` · 17 pruebas, 0 fallos |
| CRUD real en MariaDB 10.11 | Alta, edición, búsqueda y eliminación verificadas por `ConexionMySqlTest` |
