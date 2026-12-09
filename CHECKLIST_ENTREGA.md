# Checklist de entrega · Caso 04 AudioNorte (R1 / I1)

Estado verificado al 8 de diciembre de 2026. No se marca como hecho nada que no
haya sido ejecutado o comprobado.

## Modelo y requisitos

- [x] C1. `OrdenAudio` abstracta, `Grabacion` y `Mezcla` con atributos propios.
- [x] C2. Cálculo polimórfico: $3.000, $12.000, $200 y $4.000 comprobados.
- [x] C3. Interfaz `Resumible` con `obtenerResumen()`.
- [x] C4. `Artista` con relación 1:N, código `ENT-0000`, nombre y correo ficticios.
- [x] C5. Código `AUD-0000` único e inmutable.
- [x] C6. Estados y avance secuencial.
- [x] C7. Validaciones y excepciones específicas.
- [x] C8. Solo datos ficticios.
- [x] RF1. Registro en vista secundaria con artista existente o nuevo.
- [x] RF2. `TableView` con código, tipo, entidad, estado y valor.
- [x] RF3. Búsqueda en tiempo real por código o artista, sin botón y con recuperación al limpiar.
- [x] RF4. Edición precargada con código y tipo bloqueados; cancelar no altera datos.
- [x] RF5. Eliminación con confirmación, aviso sin selección y refresco posterior.
- [x] RF6. Solo se habilitan los campos del tipo elegido.
- [x] RF7. CSS propio aplicado a vista principal, formulario y diálogo.
- [x] RF8. Persistencia exclusiva en MySQL/MariaDB con JDBC y `PreparedStatement`.
- [x] R1. Finalizada no se edita, no se elimina y no avanza.
- [x] I1. Tema visual AudioNorte aplicado a las tres vistas.
- [x] MVC: `MainController`, `FormularioController` y `ArtistaDialogController` con `fx:controller` e inyección `@FXML`.
- [x] El controlador depende solo de `OrdenAudioRepository`; `OrdenAudioRepositoryFactory` instancia el DAO MySQL.
- [x] `DatabaseConnection` centraliza parámetros, conexión, prueba y cierre de `Connection`.

## Casos de prueba obligatorios

- [x] Código duplicado rechazado.
- [x] Código inválido rechazado.
- [x] Descripción y datos de artista vacíos rechazados.
- [x] Sesiones fuera de 1–100 rechazadas.
- [x] Pistas fuera de 1–500 rechazadas.
- [x] Artista nuevo y artista existente probados.
- [x] Edición con código bloqueado probada.
- [x] Eliminación cancelada y confirmada probada.
- [x] Bloqueo de solicitudes finalizadas probado.
- [x] Búsqueda dinámica y recuperación al limpiar probadas.
- [x] Persistencia real: datos recuperados después de volver a consultar la base.
- [x] Error de conexión informado sin mensaje de éxito falso.

## Base de datos y documentación

- [x] MER normalizado en `docs/MER.md`.
- [x] Script `sql/01_crear_bd_y_datos.sql` ejecutado en MariaDB 10.11.
- [x] Script `sql/02_consultas_verificacion.sql` ejecutado.
- [x] Claves primarias, foráneas, unicidad y restricciones coherentes.
- [x] JDBC con cierre de `Connection`, `PreparedStatement` y `ResultSet`.
- [x] CRUD con `PreparedStatement` y verificación de filas afectadas.
- [x] `README.md` y evidencias actualizadas.

## Pruebas

- [x] `mvn clean test` sin MySQL: `BUILD SUCCESS`, 18 pruebas, 2 omitidas.
- [x] `mvn clean test` con `AUDIONORTE_MYSQL=true`: `BUILD SUCCESS`, 18 pruebas, 0 fallos.
- [x] Carga de vistas, controladores FXML y transferencia de datos/validación cubiertas por `CargaVistasTest`.
- [x] ZIP extraído y compilado: `BUILD SUCCESS`.

## Git y entrega

- [x] Repositorio local con historial de más de 10 commits descriptivos.
- [x] Aportes de ambos integrantes en fechas distintas.
- [x] Rama adicional `feature/eft-caso04` integrada a `main` con merge.
- [x] `.gitignore` excluye `target/`, `.idea/`, compilados y archivos locales.
- [x] ZIP `AudioNorte_EFT_006D.zip` incluye `.git/`, `pom.xml`, `src/`, `sql/`, MER y evidencias.
- [x] ZIP sin `target/` ni `.idea/`.
- [x] ZIP regenerado después del merge e inspeccionado: incluye `.git/`, sin `target/` ni `.idea/`.
- [x] `.git` del ZIP contiene las ramas `main` y `feature/eft-caso04`.
- [x] ZIP extraído en carpeta temporal, compilado y probado: `BUILD SUCCESS`,
      17 pruebas, 2 omitidas.
- [x] Push de `main` y de las ramas `feature/eft-caso04` y `tarea-11` a `tarea-20` a GitHub.
- [x] Repositorio público verificado: `https://github.com/josojo-coder/EFT-AudioNorte-006D`.
- [x] Commit y push de la revisión EFT (controladores FXML, cierre de conexión y fábrica del Repository).
- [x] ZIP regenerado después de ese commit e inspeccionado de nuevo.
- [ ] Docente invitado como colaborador (si la entrega lo exige).
- [ ] ZIP subido a AVA antes del miércoles 9 de diciembre a las 12:00.
- [ ] Defensa ensayada y cronometrada en ≤10 minutos.

## Defensa

- [x] Guion de defensa preparado en `DEFENSA_10MIN.md` (EA1, EA2, EA3 y Git).
- [ ] Ensayo individual sin leer apuntes.
- [ ] Ensayo grupal completo con cronómetro.
