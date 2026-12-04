# Evidencia · Tarea 11

**Tarea:** Diseñar FXML de la vista principal con `TableView` (código, tipo, entidad, estado y valor) y botones de acciones, usando `fx:id`.
**Dependencia:** #2 (modelo del negocio).

---

## 1. Checklist de cumplimiento

- [x] Archivo FXML creado en `src/main/resources/cl/duoc/audionorte/view/main-view.fxml`.
- [x] `fx:controller` declarado y apuntando a `MainController`.
- [x] `TableView` con `fx:id="tablaSolicitudes"`.
- [x] Columna **Código** con `fx:id="colCodigo"`.
- [x] Columna **Tipo** con `fx:id="colTipo"`.
- [x] Columna **Entidad** con `fx:id="colEntidad"`.
- [x] Columna **Estado** con `fx:id="colEstado"`.
- [x] Columna **Valor** con `fx:id="colValor"`.
- [x] Botón **Nueva solicitud** con `fx:id="btnNueva"` y `onAction="#onNueva"`.
- [x] Botón **Editar** con `fx:id="btnEditar"` y `onAction="#onEditar"`.
- [x] Botón **Eliminar** con `fx:id="btnEliminar"` y `onAction="#onEliminar"`.
- [x] Botón **Avanzar estado** con `fx:id="btnAvanzar"` y `onAction="#onAvanzar"`.
- [x] Botón **Actualizar** con `fx:id="btnRefrescar"` y `onAction="#onRefrescar"`.
- [x] Campo de búsqueda `fx:id="txtBuscar"` (base para RF3).
- [x] Etiquetas de resumen y mensajes (`lblResumen`, `lblMensaje`).
- [x] Todos los `fx:id` existen como campos `@FXML` en el controlador.
- [x] El modelo de la dependencia #2 compila con las reglas del caso.
- [x] La aplicación abre y muestra 6 filas de ejemplo.
- [x] La hoja CSS carga sin errores.
- [x] La tabla se adapta al ancho de la ventana.
- [x] Los botones se deshabilitan cuando no hay selección.
- [x] Los botones de edición/eliminación/avance se deshabilitan para una solicitud Finalizada.

---

## 2. Casos de prueba

| # | Acción | Resultado esperado |
|---|---|---|
| 1 | Ejecutar `Launcher` | Se abre la ventana “AudioNorte · Gestión de solicitudes”. |
| 2 | Observar la tabla | 6 filas con las 5 columnas completas. |
| 3 | Escribir `AUD-0001` en el buscador | Solo queda la fila `AUD-0001`. |
| 4 | Escribir `Banda` en el buscador | Solo queda la fila de `Banda Solar`. |
| 5 | Borrar el texto del buscador | Vuelven a aparecer las 6 filas. |
| 6 | No seleccionar nada | Editar, Eliminar y Avanzar estado están deshabilitados. |
| 7 | Seleccionar `AUD-0001` | Se habilitan las tres acciones y se muestra su resumen y valor. |
| 8 | Seleccionar `AUD-0004` (Finalizada) | Las tres acciones se deshabilitan y aparece el aviso de R1. |
| 9 | Pulsar “Nueva solicitud” | Aviso que indica que el formulario corresponde a la tarea 12/16 (no simula un registro exitoso). |
| 10 | Pulsar “Actualizar” | Se recargan los 6 registros de demostración. |
| 11 | Redimensionar la ventana | La tabla y las columnas se adaptan sin romper el layout. |

---

## 3. Capturas

En `docs/` ya vienen dos capturas generadas desde la aplicación:

- `docs/vista-principal.png`: vista principal con las 6 filas de demostración.
- `docs/vista-finalizada.png`: fila `AUD-0004` seleccionada, con las acciones restringidas por R1.

Capturas adicionales sugeridas para el informe:

1. **Jerarquía FXML en Scene Builder:** `BorderPane → top/center/bottom`, con el `TableView` y sus 5 columnas visibles.
2. **Inspector de propiedades:** mostrar el `fx:id` de `tablaSolicitudes` y de una columna.
3. **Aplicación en ejecución:** tabla con las 6 filas y los botones de acciones.
4. **Búsqueda dinámica:** captura escribiendo `Banda` y mostrando el filtro aplicado.
5. **Estado Finalizada:** fila `AUD-0004` seleccionada y botones de edición/eliminación/avance deshabilitados.
6. **Aviso de alcance:** diálogo al pulsar “Nueva solicitud”, evidenciando que no se declara un éxito falso.

---

## 4. Preguntas de defensa relacionadas

- ¿Qué diferencia hay entre `fx:id` y `fx:controller`?
- ¿Por qué la tabla usa `ObservableList` y no una lista común?
- ¿Cómo se conecta cada columna con el modelo?
- ¿Dónde se ve el polimorfismo en la columna Valor?
- ¿Qué ventaja tiene separar el FXML del controlador (MVC)?
- ¿Por qué una solicitud Finalizada no debe poder editarse ni eliminarse?
- ¿Qué parte de esta entrega es diseño y qué parte se completará en las tareas 14 a 18?

---

## 5. Nota sobre el alcance

La tarea 11 es **diseño de la vista principal**. Por eso:

- La tabla se llena con datos ficticios de demostración.
- Los botones de negocio muestran un aviso de alcance, no un mensaje de éxito.
- La persistencia real (MySQL/DAO/Repository) llega con #9 y la tarea 14.
- El CSS es una base; la tarea 13 lo convierte en el tema definitivo de todas las vistas.
