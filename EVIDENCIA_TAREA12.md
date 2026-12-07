# Evidencia · Tarea 12

**Tarea:** Diseñar FXML de la vista secundaria con campos comunes + campos propios de Grabación/Mezcla + selección o registro de Artista.
**Requisitos:** RF1 y RF6.
**Dependencia:** #2 (modelo del negocio).

> **Documento histórico de la Tarea 12.** Las secciones siguientes describen el
> estado original de esa entrega y pueden mencionar clases o comportamientos que
> ya cambiaron. En la versión EFT toda la lógica de interfaz se consolidó en un
> único `MainController`; `FormularioController` ya no existe. El archivo
> `formulario-view.fxml` se conserva como layout sin `fx:controller` y sus
> controles se cablean desde `MainController`. Para el estado final del caso 04
> revisar `README.md` y `EVIDENCIA_EFT.md`.

---

## 1. Checklist de cumplimiento

- [x] Archivo FXML creado en `src/main/resources/cl/duoc/audionorte/view/formulario-view.fxml`.
- [x] `fx:controller` apunta a `cl.duoc.audionorte.controller.FormularioController`.
- [x] Campos comunes: `txtCodigo`, `txtDescripcion`, `txtSesiones`, `cmbEstado`.
- [x] Selección de tipo con `cmbTipo` y `onAction="#onTipoCambiado"`.
- [x] Panel de **Grabación** con `txtPistas` y `cmbFormato`.
- [x] Panel de **Mezcla** con `cmbGenero` y `cmbEntrega`.
- [x] RF6: al cambiar el tipo se oculta, deshabilita y limpia el panel que no corresponde.
- [x] RF1: `cmbArtista` permite seleccionar un artista existente.
- [x] RF1: `chkArtistaNuevo` + `panelArtistaNuevo` permiten registrar un artista nuevo.
- [x] `btnRegistrarArtista` valida código `ENT-0000`, nombre y correo, y agrega el artista a la lista de la sesión.
- [x] `btnGuardar` valida antes de crear la solicitud.
- [x] Los errores se muestran en `lblMensaje` y en un `Alert` descriptivo.
- [x] `lblValor` se actualiza con el cálculo del modelo.
- [x] La solicitud guardada vuelve a la tabla principal en memoria.
- [x] El botón **Nueva solicitud** de la vista principal abre la vista secundaria.
- [x] Todos los `fx:id` del FXML existen como campos `@FXML` en el controlador.
- [x] El proyecto compila con JDK 21.
- [x] El FXML carga en tiempo de ejecución sin errores.
- [x] La hoja CSS carga correctamente.
- [x] Se generaron capturas reales de la aplicación.

---

## 2. Casos de prueba

| # | Acción | Resultado esperado |
|---|---|---|
| 1 | Ejecutar `Launcher` | Se abre la vista principal con 6 solicitudes. |
| 2 | Pulsar **+ Nueva solicitud** | Se abre el formulario de la tarea 12. |
| 3 | Sin elegir tipo | Ambos paneles de campos propios están ocultos y deshabilitados. |
| 4 | Elegir **Grabación** | Se muestra solo el panel de Pistas/Formato; Mezcla queda oculto y deshabilitado. |
| 5 | Elegir **Mezcla** | Se muestra solo el panel de Género/Entrega; Grabación queda oculto y deshabilitado. |
| 6 | Poner `999` en Pistas y cambiar a Mezcla | Pistas se limpia; no se procesa al guardar una Mezcla. |
| 7 | Completar Grabación con 2 sesiones, 10 pistas y Estéreo | El valor estimado muestra `$3.000`. |
| 8 | Completar Mezcla con 3 sesiones, Instrumental y Masterizada | El valor estimado muestra `$12.000`. |
| 9 | Guardar sin descripción | Error descriptivo; no se crea la solicitud. |
| 10 | Guardar con sesiones `0` o `101` | Error: debe estar entre 1 y 100. |
| 11 | Guardar con pistas `0` o `501` | Error: debe estar entre 1 y 500. |
| 12 | Usar un código `AUD-0001` ya existente | Error: el código ya existe. |
| 13 | Guardar sin artista seleccionado | Error: selecciona un artista o registra uno nuevo. |
| 14 | Marcar **Registrar un artista nuevo** | Se oculta la selección existente y aparece el panel de datos del artista. |
| 15 | Registrar artista con correo inválido | Error descriptivo; no se agrega. |
| 16 | Registrar artista con código `ENT-0004` válido | Se agrega a la lista y queda seleccionado. |
| 17 | Guardar una solicitud válida | Se agrega a la tabla principal en memoria y la fila queda seleccionada. |
| 18 | Pulsar **Volver sin guardar** | Se cierra el formulario sin agregar filas. |
| 19 | Redimensionar la ventana | El formulario se adapta y mantiene el scroll. |

---

## 3. Capturas

En `docs/` vienen capturas reales generadas desde la aplicación:

- `docs/vista-principal.png`: vista principal con el tema visual actualizado.
- `docs/vista-finalizada.png`: solicitud `AUD-0004` Finalizada seleccionada (R1).
- `docs/formulario-grabacion.png`: formulario en modo Grabación, con 2 sesiones × 10 pistas × $150 = **$3.000**.
- `docs/formulario-mezcla.png`: formulario en modo Mezcla, con 3 sesiones × ($3.500 + $500) = **$12.000**.
- `docs/formulario-artista-nuevo.png`: formulario con el panel de registro de artista nuevo visible.

Capturas adicionales sugeridas para el informe:

1. **Scene Builder:** jerarquía `BorderPane → top/center/bottom`, con el `ScrollPane` y las tarjetas.
2. **Inspector de propiedades:** mostrar `fx:id="txtCodigo"` y `fx:id="panelGrabacion"`.
3. **RF6:** captura con Grabación seleccionada y Mezcla oculta/deshabilitada.
4. **RF1:** captura con el `ComboBox` de artistas y otra con el panel de artista nuevo.
5. **Validación:** captura del mensaje de error al dejar la descripción vacía o usar un código repetido.
6. **Vista principal actualizada:** captura después de guardar, con la nueva fila seleccionada.

---

## 4. Pruebas ejecutadas

Validación realizada con JDK 21 y JavaFX 21.0.6:

```text
COMPILA OK (14 archivos)
FX_IDS_OK
SAVE_OK=AUD-0003 · Mezcla · Trío Pacífico · Pendiente
FORM_CHECK_OK
SNAPSHOTS_TAREA12_OK
```

La prueba de runtime verificó:

- Carga del FXML y de la hoja CSS.
- Inyección de los `fx:id` usados por el controlador.
- Cambio de panel al seleccionar Grabación/Mezcla.
- Limpieza de los campos del panel oculto.
- Registro de un artista nuevo y selección automática en el `ComboBox`.
- Creación de una `Mezcla` con valor calculado `$12.000`.
- Actualización de la tabla principal mediante el callback.

---

## 5. Preguntas de defensa relacionadas

- ¿Qué diferencia hay entre `fx:id` y `fx:controller`?
- ¿Cómo se logra que solo se habiliten los campos del tipo seleccionado?
- ¿Por qué se limpian los campos ocultos antes de guardar?
- ¿Cómo se valida que el artista exista o se registre durante el ingreso?
- ¿Dónde se aplica el polimorfismo al calcular el valor?
- ¿Por qué el formulario no guarda directamente en la base de datos en esta tarea?
- ¿Qué parte corresponde al diseño FXML y qué parte se completará en la tarea 16?
- ¿Qué ventaja tiene separar la vista, el controlador y el modelo?

---

## 6. Nota sobre el alcance

La tarea 12 es **diseño de la vista secundaria**. Por eso:

- El formulario guarda en una lista en memoria y actualiza la tabla de demostración.
- No se declara una persistencia real que todavía no existe.
- La conexión DAO/Repository/MySQL corresponde a la tarea 16.
- Los botones de edición, eliminación y avance de estado siguen fuera del alcance de esta entrega.
- El CSS es una base visual alineada con la guía 2026-2; la tarea 13 lo convierte en el tema definitivo de todas las vistas.
