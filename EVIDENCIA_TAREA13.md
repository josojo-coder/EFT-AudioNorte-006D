# Evidencia · Tarea 13

**Tarea:** Crear CSS propio con tema visual AudioNorte (I1) y aplicarlo a todas las vistas y formularios (RF7).

**Proyecto:** `AudioNorte_Tarea13` — entrega independiente de las tareas 11 y 12.

**Tecnologías:** JDK 21, JavaFX 21.0.6, Maven, FXML y CSS de JavaFX.

> **Documento histórico de la Tarea 13.** Las secciones siguientes describen el
> estado original de esa entrega y pueden mencionar clases o vistas que ya
> cambiaron. En la versión EFT toda la lógica de interfaz se consolidó en un
> único `MainController`; `FormularioController`, `ArtistaDialogController` y
> `StyleGuideController` ya no existen, y la vista `guia-estilos-view.fxml` fue
> retirada. La hoja `audionorte.css` se mantiene y sigue aplicándose a la vista
> principal, al formulario y al diálogo. Para el estado final del caso 04
> revisar `README.md` y `EVIDENCIA_EFT.md`.

---

## 1. Checklist de cumplimiento

- [x] Hoja CSS propia creada en `src/main/resources/cl/duoc/audionorte/css/audionorte.css`.
- [x] Tema visual con paleta acorde al contexto de AudioNorte (I1).
- [x] Variables de color `-an-*` para mantener la paleta centralizada.
- [x] Vista principal `main-view.fxml` usando la hoja.
- [x] Formulario secundario `formulario-view.fxml` usando la hoja.
- [x] Guía de estilos `guia-estilos-view.fxml` usando la hoja.
- [x] Diálogo de artista `artista-dialog.fxml` usando la hoja.
- [x] Alertas y `DialogPane` con la clase `dialogo-audionorte`.
- [x] La hoja se declara con `stylesheets="@../css/audionorte.css"` en los 4 FXML.
- [x] `App` agrega la hoja a la escena principal en tiempo de ejecución.
- [x] `MainController` agrega la hoja a las escenas secundarias y a las alertas.
- [x] `FormularioController` agrega la hoja al diálogo de artista.
- [x] Los 50 `fx:id` de los 4 FXML se inyectan correctamente en sus controladores.
- [x] Los `onAction` de los FXML apuntan a métodos existentes.
- [x] Compilación correcta con JDK 21: **16 archivos Java**.
- [x] Carga de los 4 FXML sin errores de runtime.
- [x] Carga de la hoja CSS sin errores de parseo.
- [x] Tabla principal con 6 solicitudes de demostración.
- [x] Buscador y chips de estado funcionando.
- [x] Cambio de panel Grabación / Mezcla sin procesar campos ocultos.
- [x] Valor estimado calculado en vivo.
- [x] Validación antes de guardar con mensajes descriptivos.
- [x] Guardado en memoria y actualización de la tabla de demostración.
- [x] Diálogo de artista con validación de código, nombre y correo.
- [x] Guía de estilos con paleta, tipografía, componentes y mapa de clases.
- [x] Acción para copiar la ruta de la hoja CSS.
- [x] Capturas reales generadas desde la aplicación.
- [x] Proyecto empaquetado en ZIP para abrir con IntelliJ.

---

## 2. Matriz RF7 / I1

| Requisito | Evidencia concreta | Dónde revisar |
|---|---|---|
| **RF7** — hoja CSS propia | Archivo `audionorte.css` con variables, componentes y utilidades | `src/main/resources/cl/duoc/audionorte/css/audionorte.css` |
| **RF7** — aplicada a todas las vistas | 3 FXML de vistas declaran la hoja y las escenas la agregan | `main-view.fxml`, `formulario-view.fxml`, `guia-estilos-view.fxml` |
| **RF7** — aplicada a formularios secundarios | Formulario con campos, paneles condicionales, chips y botones estilizados | `formulario-view.fxml` + `FormularioController` |
| **RF7** — aplicada a diálogos | Diálogo de artista con la misma hoja | `artista-dialog.fxml` + `ArtistaDialogController` |
| **RF7** — aplicada a alertas | Alertas con hoja y clase `dialogo-audionorte` | `MainController.crearAlerta()` |
| **I1** — tema visual del contexto | Paleta de estudio: consola navy, señal teal, VU ámbar y alertas coral | Sección 6 del `README.md` |
| **I1** — coherencia visual | Una sola hoja y variables compartidas en todas las pantallas | `audionorte.css` |
| **I1** — legibilidad y foco | Contraste, foco visible, tamaños jerárquicos y estados hover | Componentes de botones, campos y tabla |
| Separación MVC | Modelo, controladores y vistas en paquetes separados | `src/main/java` y `src/main/resources` |
| Navegación | Panel principal abre formulario y guía | `MainController.abrirFormulario()` y `abrirVentana()` |
| Validación | Formulario y diálogo validan antes de crear objetos | `construirSolicitud()` y `validarYConstruir()` |

---

## 3. Vistas y cobertura del tema

| Vista / componente | Controlador | Propósito | Elementos visuales comprobados |
|---|---|---|---|
| `main-view.fxml` | `MainController` | Panel general del estudio | Sidebar, hero, medidor, 4 stat cards, buscador, tabla, chips, botones |
| `formulario-view.fxml` | `FormularioController` | Formulario secundario de solicitud | Resumen en vivo, campos, paneles Grabación/Mezcla, mensajes, acciones |
| `guia-estilos-view.fxml` | `StyleGuideController` | Documentación viva del tema | 8 swatches, tipografía, botones, chips, campos, mapa de clases |
| `artista-dialog.fxml` | `ArtistaDialogController` | Alta de artista ficticio | Campos, etiquetas, mensaje de error y botones del diálogo |

La hoja también cubre:

- `Alert` y `DialogPane` del sistema;
- `TableView`, cabecera, filas alternas, selección y placeholder;
- `TextField`, `ComboBox`, `CheckBox`, `ProgressBar`;
- scrollbars y tooltips;
- estados `hover`, `focused`, `pressed`, `selected` y `disabled`.

---

## 4. Casos de prueba

| # | Acción | Resultado esperado | Estado |
|---|---|---|---|
| 1 | Ejecutar `Launcher` | Se abre el panel principal con el tema AudioNorte. | OK |
| 2 | Observar la tabla inicial | Muestra 6 solicitudes ficticias y los indicadores coherentes. | OK |
| 3 | Escribir en el buscador | La tabla se filtra por código, artista, tipo o estado. | OK |
| 4 | Seleccionar una fila | Se habilitan **Ver ficha**, **Editar** y **Eliminar**. | OK |
| 5 | Pulsar **Nueva solicitud** | Se abre el formulario secundario con el mismo tema. | OK |
| 6 | Elegir **Grabación** | Se muestra solo el panel Pistas/Formato; Mezcla queda oculto y deshabilitado. | OK |
| 7 | Elegir **Mezcla** | Se muestra solo el panel Género/Entrega; Grabación queda oculto y deshabilitado. | OK |
| 8 | Escribir pistas y cambiar a Mezcla | El campo Pistas se limpia y no se procesa en el guardado. | OK |
| 9 | Grabación: 2 sesiones × 10 pistas × Estéreo | El valor estimado muestra `$3.000`. | OK |
| 10 | Mezcla: 3 sesiones, Instrumental, Masterizada | El valor estimado muestra `$12.000`. | OK |
| 11 | Guardar sin descripción | Mensaje descriptivo; no se agrega la solicitud. | OK |
| 12 | Guardar con sesiones `0` o `101` | Error: debe estar entre 1 y 100. | OK |
| 13 | Guardar con pistas `0` o `501` | Error: debe estar entre 1 y 500. | OK |
| 14 | Usar un código `AUD-0001` existente | Error: el código ya existe. | OK |
| 15 | Guardar sin artista | Error: selecciona un artista o registra uno nuevo. | OK |
| 16 | Abrir **+ Nuevo artista** | Se abre un diálogo con la misma hoja CSS. | OK |
| 17 | Registrar artista con correo inválido | Error descriptivo; el diálogo permanece abierto. | OK |
| 18 | Registrar artista válido | Se agrega a la lista y queda seleccionado en el formulario. | OK |
| 19 | Guardar una solicitud válida | Se agrega a la tabla de demostración en memoria y se vuelve al panel. | OK |
| 20 | Abrir **Guía de estilo** | Se muestran paleta, tipografía, componentes y mapa de clases. | OK |
| 21 | Pulsar **Copiar ruta de la hoja** | La ruta se copia al portapapeles y se confirma en pantalla. | OK |
| 22 | Pulsar **Editar**, **Eliminar** o **Artistas** | Se muestra un aviso de alcance, sin simular la funcionalidad. | OK |
| 23 | Redimensionar las ventanas | El contenido se adapta y mantiene scroll donde corresponde. | OK |

---

## 5. Pruebas ejecutadas

### 5.1 Compilación

Se compilaron los 16 archivos Java con JDK 21 y JavaFX 21.0.6:

```text
COMPILA OK (16 archivos)
```

### 5.2 Validación de runtime y CSS

Se cargaron las 4 vistas, se aplicó la hoja y se comprobaron clases, colores y comportamiento:

```text
CSS_OK=file:/.../AudioNorte_Tarea13/src/main/resources/cl/duoc/audionorte/css/audionorte.css
FX_IDS_OK
MAIN_ROWS=6
FORM_SAVE=AUD-0001 · Mezcla · Los Andes Rock · Pendiente
THEME_CHECK_OK
```

La prueba verificó, entre otros puntos:

- la hoja existe y se carga;
- el fondo `.raiz` se aplica;
- `.btn-primario` usa el color teal `#0E7C86`;
- la tabla principal contiene 6 filas;
- los paneles de Grabación y Mezcla inician ocultos;
- al cambiar de tipo se muestra solo el panel correspondiente;
- los campos del panel oculto se limpian y deshabilitan;
- el valor de Grabación es `$3.000` y el de Mezcla es `$12.000`;
- el guardado agrega una solicitud en memoria con estado `Pendiente`;
- la guía contiene 8 swatches y el mapa de clases;
- el diálogo de artista aplica `dialogo-audionorte`.

### 5.3 Cobertura estática del CSS

Se extrajeron las clases declaradas en los FXML y se compararon con las definidas en la hoja:

```text
Clases CSS definidas: 154
Clases usadas en FXML: 111
Todas las clases usadas en FXML existen en el CSS.
```

También se verificó que los 50 `fx:id` de los FXML tengan su campo `@FXML` correspondiente en los controladores.

### 5.4 Verificación del ZIP final

El paquete `AudioNorte_Tarea13.zip` se descomprimió en una carpeta temporal y se validó de forma independiente:

```text
ZIP: C:\Users\xsale\OneDrive\Escritorio\AudioNorte_Tarea13.zip
Entradas: 32
Carpeta raíz: AudioNorte_Tarea13/
Compilación desde el ZIP: 16 archivos Java
THEME_CHECK_EXIT=0
THEME_CHECK_OK
```

El ZIP incluye README, evidencia, `pom.xml`, `.gitignore`, las 7 capturas, los 16 archivos Java, los 4 FXML, la hoja CSS y el modelo del negocio. Las rutas internas usan `/`, por lo que el paquete se puede abrir en IntelliJ, publicar en GitHub o descomprimir en Windows, macOS o Linux.

---

## 6. Capturas

Todas las imágenes fueron generadas con `Scene.snapshot()` desde la aplicación real, no son mockups:

| Archivo | Contenido |
|---|---|
| `docs/vista-principal.png` | Panel principal, sidebar, hero, indicadores y tabla (1280 × 1000). |
| `docs/vista-principal-seleccion.png` | Fila seleccionada y acciones habilitadas. |
| `docs/formulario-grabacion.png` | Formulario en modo Grabación con valor estimado (1160 × 960). |
| `docs/formulario-mezcla.png` | Formulario en modo Mezcla con valor estimado (1160 × 960). |
| `docs/formulario-validacion.png` | Error de validación visible en el formulario. |
| `docs/guia-estilos.png` | Paleta, tipografía, componentes y mapa de clases (1180 × 1240). |
| `docs/dialogo-artista.png` | Diálogo de alta de artista con el tema aplicado (540 × 278). |

Vista principal:

![Panel principal](docs/vista-principal.png)

Formulario de grabación:

![Formulario de grabación](docs/formulario-grabacion.png)

Formulario de mezcla:

![Formulario de mezcla](docs/formulario-mezcla.png)

Guía de estilos:

![Guía de estilos](docs/guia-estilos.png)

---

## 7. Decisiones de diseño del tema

1. **Una sola fuente de verdad:** todos los colores se declaran como variables `-an-*` en `.root`.
2. **Jerarquía visual:** títulos navy, texto tinta, ayudas gris y acentos teal/ámbar.
3. **Contexto sonoro:** el hero incluye un ecualizador decorativo y el panel de ingresos usa un medidor; la sidebar evoca una consola.
4. **Estados semánticos:** Pendiente (ámbar), En proceso (azul) y Finalizada (verde), además de Grabación (azul) y Mezcla (violeta).
5. **Accesibilidad:** foco visible con borde teal, contraste alto y tamaños de texto legibles.
6. **Reutilización:** los mismos botones, chips, tarjetas y campos se usan en las tres vistas y en el diálogo.
7. **Sin dependencias externas:** no hay imágenes ni fuentes descargadas; el tema funciona con las fuentes del sistema.

---

## 8. Preguntas de defensa

1. **¿Qué diferencia hay entre `fx:id`, `fx:controller` y `stylesheets`?**
   `fx:id` identifica un nodo para inyectarlo en el controlador; `fx:controller` declara la clase que gestiona la vista; `stylesheets` indica la hoja CSS que se aplica al nodo y sus hijos.

2. **¿Cómo se logra que una sola hoja se aplique a todas las vistas?**
   La hoja se declara en cada FXML con `stylesheets="@../css/audionorte.css"` y además se agrega a cada `Scene` desde los controladores y desde `App`.

3. **¿Por qué se agrega la hoja también en código si ya está en el FXML?**
   Para asegurar que las ventanas creadas dinámicamente, los diálogos y las alertas usen exactamente la misma hoja, incluso cuando no heredan la escena principal.

4. **¿Qué ventaja tienen las variables `-an-*`?**
   Centralizan la paleta: si cambia un color, se modifica una vez y se actualiza en todos los componentes que lo usan.

5. **¿Cómo se demuestra I1?**
   Con una paleta inspirada en un estudio de audio, una sidebar tipo consola, medidores VU, chips semánticos y una guía de estilos que documenta la identidad.

6. **¿Cómo se comprueba RF7?**
   Con 3 vistas y 1 diálogo que cargan la misma hoja, más capturas y una prueba de runtime que verifica clases y colores aplicados.

7. **¿Por qué el formulario no guarda en MySQL?**
   Porque la persistencia corresponde a otra tarea. En esta entrega el objetivo es el tema CSS; el guardado en memoria permite demostrar el flujo sin declarar una base de datos inexistente.

8. **¿Qué ocurre con los campos del tipo que no se selecciona?**
   Se ocultan, se deshabilitan y se limpian para que no se procesen datos que no corresponden a la solicitud.

9. **¿Cómo se mantiene la coherencia entre vista principal y formulario?**
   Reutilizando las mismas clases (`tarjeta`, `chip`, `btn-primario`, `etiqueta-campo`, etc.) y las mismas variables de color.

10. **¿Qué se debería cambiar para integrar el tema al proyecto final?**
    Copiar la hoja y los FXML, ajustar el paquete de los controladores, mantener la referencia `stylesheets` y verificar los `fx:id` y `onAction`.

---

## 9. Nota de alcance

- La entrega es un proyecto **independiente** y no modifica las tareas 11 ni 12.
- El guardado es **en memoria**; no se simula una conexión MySQL.
- Los módulos de edición, eliminación y artistas pertenecen a tareas posteriores; por eso muestran avisos de alcance.
- La publicación en GitHub queda pendiente porque no se proporcionó un repositorio remoto ni credenciales. El ZIP está listo para abrir con IntelliJ y para publicarse cuando el equipo lo decida.
