# Evidencia · Tarea 18 · Eliminación y avance de estado

**Proyecto:** AudioNorte · Caso 04 (R1/I1)
**Rama de evidencia:** `tarea-18`
**Base:** commit `e601533`, que integra las tareas 15–19.
**Alcance de esta rama:** agrega únicamente este documento; no modifica el código.

## Requisitos

RF5: eliminar una solicitud con confirmación, avisar cuando no hay selección y
actualizar la tabla. R1: una solicitud finalizada no se elimina ni avanza.

## Implementación

| Aspecto | Detalle |
|---|---|
| Sin selección | `onEliminar()` y `onAvanzar()` muestran un aviso y no llaman al Repository |
| Finalizada | Ambos métodos rechazan la operación antes de confirmar |
| Confirmación | `confirmar(...)` usa un `Alert` de confirmación con botones de acción y cancelar |
| Persistencia | `repositorio.eliminar(id)` o `repositorio.avanzarEstado(id)` |
| Refresco | `cargarSolicitudes()` solo después de que la operación termina |
| Botones | `actualizarBotones(...)` deshabilita Editar, Eliminar y Avanzar para finalizadas |
| Secuencia | `Pendiente → En proceso → Finalizada`; el estado siguiente lo calcula el modelo |

## Pruebas

- Eliminación de una solicitud no finalizada.
- Bloqueo de eliminación de una solicitud finalizada.
- Avance secuencial de estado.
- Rechazo de avance desde `Finalizada`.
- Rechazo de estados no reconocidos.

## Verificación

| Comando | Resultado |
|---|---|
| `mvn clean test` sin MySQL | `BUILD SUCCESS` · 17 pruebas, 2 omitidas |
| `mvn clean test` con `AUDIONORTE_MYSQL=true` | `BUILD SUCCESS` · 17 pruebas, 0 fallos |
| CRUD real en MariaDB 10.11 | Eliminación y avance de estado verificados por `ConexionMySqlTest` |
