# Defensa oral · AudioNorte · máximo 10 minutos

Guion corto para ensayar sin leer. Los tiempos son objetivos, no texto literal.
Adaptar las respuestas a las palabras de cada integrante.

## 0. Apertura (30 s)

- Caso 04 AudioNorte, variantes R1 e I1.
- Aplicación JavaFX para registrar solicitudes de `Grabacion` y `Mezcla`, calcular su valor y persistirlas en MySQL.
- Arquitectura: modelo → Repository → DAO → MySQL; vistas FXML con controladores separados (`MainController`, `FormularioController`, `ArtistaDialogController`).

## 1. EA1 · Modelo y POO (2 min 30 s)

1. **¿Por qué `OrdenAudio` es abstracta?**
   Porque representa la solicitud común y no existe una solicitud “genérica”: siempre es Grabación o Mezcla. La clase base concentra código, descripción, sesiones, estado y artista; cada subtipo agrega sus campos y redefine `calcularValor()`.

2. **¿Dónde está el polimorfismo?**
   En `calcularValor()` y `obtenerResumen()`. La tabla y el total recorren `List<OrdenAudio>` sin preguntar el tipo; Java ejecuta la versión de `Grabacion` o `Mezcla`.

3. **Ejemplos:**
   - `AUD-0001`: 2 sesiones × 10 pistas × $150 = $3.000.
   - `AUD-0002`: 3 sesiones × ($3.500 + $500) = $12.000.

4. **Encapsulamiento y validaciones:**
   Atributos privados, constructores y setters validan; `ValidacionException` corta el flujo antes de persistir. `Artista` valida código `ENT-0000`, nombre no vacío y correo con formato.

5. **`Resumible` no es DAO:**
   `Resumible` es contrato de negocio para describir una solicitud. El DAO es persistencia. Mezclarlos rompería la separación de responsabilidades.

## 2. EA2 · JavaFX y MVC (2 min 30 s)

1. **Responsabilidades:**
   - Modelo: reglas y cálculos.
   - Vista FXML: estructura y `fx:id`.
   - `MainController`: eventos, navegación, estado de la tabla y mensajes de la vista principal.
   - `FormularioController` y `ArtistaDialogController`: eventos, validación y datos de las vistas secundarias.
   - Repository/DAO: negocio de persistencia y acceso a datos.

2. **`initialize()`:**
   Configura columnas, crea la `FilteredList`, carga la `ObservableList` desde el Repository, actualiza el resumen y deshabilita botones sin selección.

3. **Eventos y navegación:**
   Los `onAction` del FXML llaman a métodos del controlador. “Nueva” y “Editar” abren un `Stage` modal; al volver, si `guardado` es verdadero, se recarga la tabla. El formulario y el diálogo declaran su `fx:controller`; `MainController` les transfiere el contexto y consulta el resultado (`isGuardado()`, `getArtista()`).

4. **Búsqueda RF3:**
   Listener sobre `txtBuscar`; se llama a `repositorio.buscar(texto)`, que aplica la sobrecarga del Repository. Al limpiar, el predicado deja pasar todo y se recuperan los registros.

5. **R1 en la interfaz:**
   Si la solicitud está finalizada, Editar, Eliminar y Avanzar quedan deshabilitados; además el Repository vuelve a validar la regla aunque se invoque por código.

## 3. EA3 · Persistencia y recorrido (3 min)

1. **Recorrido de un clic:**
   Botón Guardar → `FormularioController.onGuardar()` → `construirSolicitud()` valida → `repositorio.registrar(...)` → `OrdenAudioMySqlDAO.insertar(...)` → `PreparedStatement` → MySQL → `commit` → se marca `guardado` → se cierra la ventana → la vista principal recarga la tabla.

2. **Transacción del artista nuevo:**
   Si el artista tiene id 0, el DAO lo inserta y obtiene la clave generada; luego inserta la solicitud. Si algo falla, `rollback` deja la base consistente.

3. **Consultas parametrizadas:**
   Todos los INSERT, UPDATE, DELETE y SELECT usan `?` y `PreparedStatement`; no se concatenan valores. Se verifica `executeUpdate() == 1` y se cierran los recursos con try-with-resources.

4. **MER:**
   `tipo_orden` es catálogo; `artista` es la entidad relacionada 1:N; `orden_audio` guarda los datos comunes y los campos propios, con `CHECK` que obliga a informar solo los del tipo correspondiente. Está en 1FN, 2FN y 3FN.

5. **Valor calculado:**
   No se guarda en la base: se calcula en Java para evitar inconsistencias. El script de verificación lo recalcula con SQL para comparar.

## 4. Git y cierre (1 min 30 s)

- Rama `feature/eft-caso04` creada e integrada a `main` con `merge --no-ff`.
- Más de 10 commits descriptivos y aportes de ambos integrantes en fechas distintas.
- `.gitignore` excluye `target/` y `.idea/`.
- ZIP con `.git`, código, FXML, CSS, `pom.xml`, SQL, MER y evidencias.
- Cierre: “La aplicación compila, conecta a MySQL, aplica R1 e I1 y deja evidencia de las pruebas”.

## Preguntas de repaso rápido

| Pregunta | Respuesta breve |
|---|---|
| ¿Por qué no guardar el valor? | Se recalcula con el modelo y cambia si cambian sesiones, pistas u opciones; almacenarlo duplicaría la verdad. |
| ¿Qué pasa si MySQL no está disponible? | La vista se abre, la tabla queda vacía y se muestra el error; no se informa un guardado exitoso. |
| ¿Cómo se evita un código duplicado? | Validación en el Repository con `existeCodigo` y restricción `UNIQUE` en la base. |
| ¿Cómo se impide editar una finalizada? | Botones deshabilitados, rechazo en el controlador y validación final en el Repository. |
| ¿Dónde está la sobrecarga? | `buscar(String)` y `buscar(Artista)` en `OrdenAudioRepository`; también `coincide(...)` con dos firmas. |
| ¿Qué se transfiere entre ventanas? | La solicitud original, el código sugerido y el Repository al formulario; el formulario devuelve `guardado` y el diálogo devuelve el `Artista`. |
