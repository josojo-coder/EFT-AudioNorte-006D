# Evidencia · Tarea 16 · Registro de solicitudes

**Proyecto:** AudioNorte · Caso 04 (R1/I1)
**Rama de evidencia:** `tarea-16`
**Base:** commit `e601533`, que integra las tareas 15–19.
**Alcance de esta rama:** agrega únicamente este documento; no modifica el código.

## Requisitos

RF1: registrar solicitudes desde una vista secundaria, con artista existente o
nuevo. RF6: habilitar solo los campos del tipo elegido.

## Implementación

| Aspecto | Detalle |
|---|---|
| Entrada | `onNueva()` abre el formulario con `abrirFormulario(null)` |
| Validación | `FormularioVista.construirSolicitud()` valida tipo, código, descripción, sesiones, artista y campos propios antes de llamar al Repository |
| Artista nuevo | El diálogo construye un `Artista` con id 0; `OrdenAudioMySqlDAO.insertar` lo inserta en la misma transacción que la solicitud |
| Artista existente | Se selecciona desde `cmbArtista`, cargado con `repositorio.listarArtistas()` |
| Guardado | `repositorio.registrar(solicitud)`; si falla, la ventana permanece abierta |
| Éxito | `guardado = true` solo después de que el Repository termina; la vista principal recarga la tabla solo si `isGuardado()` es verdadero |
| RF6 | `aplicarTipo(...)` muestra, habilita y limpia solo el panel del tipo elegido |

## Pruebas

- Cálculos de `Grabacion` y `Mezcla`.
- Validación de código, descripción, sesiones, pistas, formato, género, entrega y artista.
- Registro con artista nuevo.
- Rechazo de código duplicado.
- Rechazo de estado inicial distinto de `Pendiente`.

## Verificación

| Comando | Resultado |
|---|---|
| `mvn clean test` sin MySQL | `BUILD SUCCESS` · 17 pruebas, 2 omitidas |
| `mvn clean test` con `AUDIONORTE_MYSQL=true` | `BUILD SUCCESS` · 17 pruebas, 0 fallos |
| CRUD real en MariaDB 10.11 | Alta de solicitud y artista nuevo verificada por `ConexionMySqlTest` |
