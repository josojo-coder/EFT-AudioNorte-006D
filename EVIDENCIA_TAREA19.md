# Evidencia · Tarea 19 · Navegación, transferencia de datos y errores

**Proyecto:** AudioNorte · Caso 04 (R1/I1)
**Rama de evidencia:** `tarea-19`
**Base:** commit `e601533`, que integra las tareas 15–19.
**Alcance de esta rama:** agrega únicamente este documento; no modifica el código.

## Requisito

EA2: navegar entre la vista principal, el formulario y el diálogo de artista;
transferir los datos necesarios; informar errores de forma descriptiva y no mostrar
un éxito falso.

## Implementación

| Aspecto | Detalle |
|---|---|
| Navegación | `abrirFormulario(...)` crea un `Stage` modal con `initOwner(...)` y `showAndWait()` |
| Estilo | `App.aplicarEstilo(escena)` aplica la misma hoja CSS a la ventana secundaria |
| Transferencia | El formulario recibe la solicitud original y el código sugerido; devuelve el resultado mediante el indicador `guardado` |
| Diálogo de artista | `abrirDialogoArtista(...)` carga el FXML, obtiene sus nodos por namespace y devuelve el `Artista` construido |
| Error de apertura | `catch (IOException)` informa que no se pudo abrir el formulario |
| Error de negocio | `ValidacionException` y `PersistenciaException` se muestran como `Alert.ERROR` o en la barra del formulario |
| Sin éxito falso | La recarga y el mensaje de éxito ocurren solo después de confirmar la persistencia |

## Prueba

`CargaVistasTest` carga las tres vistas y comprueba que todos los `fx:id` usados
por `MainController` existen en el namespace.

## Verificación

| Comando | Resultado |
|---|---|
| `mvn clean test` sin MySQL | `BUILD SUCCESS` · 17 pruebas, 2 omitidas |
| `mvn clean test` con `AUDIONORTE_MYSQL=true` | `BUILD SUCCESS` · 17 pruebas, 0 fallos |
| ZIP final extraído y compilado | `BUILD SUCCESS` · 17 pruebas, 2 omitidas |
