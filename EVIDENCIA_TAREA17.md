# Evidencia · Tarea 17 · Edición de solicitudes

**Proyecto:** AudioNorte · Caso 04 (R1/I1)
**Rama de evidencia:** `tarea-17`
**Base:** commit `e601533`, que integra las tareas 15–19.
**Alcance de esta rama:** agrega únicamente este documento; no modifica el código.

## Requisitos

RF4: editar una solicitud con los datos precargados, código bloqueado y opción de
cancelar sin alterar la información. R1: una solicitud finalizada no se puede
editar.

## Implementación

| Aspecto | Detalle |
|---|---|
| Entrada | `onEditar()` rechaza solicitudes finalizadas antes de abrir el formulario |
| Precarga | `FormularioVista.setContexto(original, ...)` llena código, descripción, sesiones, tipo, artista y campos propios |
| Código bloqueado | `txtCodigo.setDisable(true)` y validación de inmutabilidad en el Repository |
| Tipo bloqueado | `cmbTipo.setDisable(true)` y comparación de clase en `OrdenAudioRepositoryImpl.actualizar` |
| Guardar | Conserva el id y el estado originales, valida y llama a `repositorio.actualizar(...)` |
| Cancelar | `cerrar()` sin tocar el Repository; no se modifica el objeto original |
| R1 | Una solicitud finalizada no se puede editar, aunque se invoque el método desde código |

## Pruebas

- Edición de una solicitud no finalizada.
- Rechazo de cambio de código.
- Rechazo de cambio de tipo.
- Rechazo de cambio de estado.
- Bloqueo de edición y eliminación de solicitudes finalizadas.

## Verificación

| Comando | Resultado |
|---|---|
| `mvn clean test` sin MySQL | `BUILD SUCCESS` · 17 pruebas, 2 omitidas |
| `mvn clean test` con `AUDIONORTE_MYSQL=true` | `BUILD SUCCESS` · 17 pruebas, 0 fallos |
| CRUD real en MariaDB 10.11 | Edición persistida y recuperada por `ConexionMySqlTest` |
