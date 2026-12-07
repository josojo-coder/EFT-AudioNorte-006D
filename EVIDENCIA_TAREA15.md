# Evidencia · Tarea 15 · Búsqueda dinámica

**Proyecto:** AudioNorte · Caso 04 (R1/I1)
**Rama de evidencia:** `tarea-15`
**Base:** commit `e601533`, que integra las tareas 15–19.
**Alcance de esta rama:** agrega únicamente este documento; no modifica el código.

## Requisito

RF3: buscar solicitudes en tiempo real por código o nombre de artista, sin botón
de confirmación y recuperando todos los registros al limpiar el campo.

## Implementación

| Aspecto | Detalle |
|---|---|
| Archivo | `src/main/java/cl/duoc/audionorte/controller/MainController.java` |
| Métodos | `configurarFiltro()` y `filtrar(String)` |
| Disparador | Listener sobre `txtBuscar.textProperty()` |
| Regla | Código de la solicitud o nombre del artista |
| Sobrecarga | `filtrar` llama a `repositorio.buscar(texto)`; el contrato expone `buscar(String)` y `buscar(Artista)` |
| Limpiar | Si el texto queda vacío, el predicado pasa a `solicitud -> true` |
| Error de base | Se informa en `lblMensaje`; no se oculta el fallo |

La lista completa se conserva en `solicitudes` y `FilteredList` solo decide qué
filas se ven. Así el código sugerido para una nueva solicitud no se calcula sobre
resultados filtrados.

## Prueba

`PruebasModeloTest.buscaSoloPorCodigoONombreDeArtista` verifica:

- búsqueda por código exacto;
- búsqueda por código en minúsculas;
- búsqueda por nombre de artista;
- texto con espacios;
- recuperación con texto en blanco;
- rechazo de coincidencias por tipo o estado.

## Verificación

| Comando | Resultado |
|---|---|
| `mvn clean test` sin MySQL | `BUILD SUCCESS` · 17 pruebas, 2 omitidas |
| `mvn clean test` con `AUDIONORTE_MYSQL=true` | `BUILD SUCCESS` · 17 pruebas, 0 fallos |
