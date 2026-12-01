# Checklist de evidencias · Participante 1

Mapeo de las tareas T1–T10 a los archivos entregados. Sirve como guía para la
defensa técnica y para que el participante 2 integre su trabajo.

| Tarea | Evidencia principal | Cómo demostrarlo |
|---|---|---|
| T1. Repositorio y lineamientos | `.gitignore`, `README.md` | Historial de commits y ramas. |
| T2. Maven y JavaFX | `pom.xml`, `module-info.java`, `App.java`, `Launcher.java` | `mvn clean package` genera el JAR. |
| T3. MER y SQL | `docs/MER.md`, `sql/01_crear_bd_y_datos.sql` | Ejecutar el script en MySQL y revisar el diagrama. |
| T4. Artista y OrdenAudio | `model/Artista.java`, `model/OrdenAudio.java` (estados y validaciones) | Encapsulamiento, código inmutable y validaciones. |
| T5. Subtipos y cálculo | `model/Grabacion.java`, `model/Mezcla.java` (tarifas y opciones) | Ejemplos $3.000 y $12.000. |
| T6. Resumible y sobrecarga | `model/Resumible.java`, `obtenerResumen()`, `repository/OrdenAudioRepository.java` | Dos sobrecargas de `buscar(...)`. |
| T7. Conexión JDBC | `database/DatabaseConnection.java`, `config/bd.properties` | Ejecutar `TestConexion`. |
| T8. DAO MySQL | `dao/OrdenAudioDAO.java`, `dao/OrdenAudioMySqlDAO.java` | CRUD con `PreparedStatement`, transacciones y cierre de recursos. |
| T9. Repository y R1 | `repository/OrdenAudioRepository.java` | Avance secuencial y bloqueo de finalizadas. |
| T10. Pruebas | `src/test/java/.../PruebasModelo.java` | 35 pruebas sin MySQL. |

## Puntos para la defensa EA1

- `OrdenAudio` es abstracta y concentra los atributos comunes; `Grabacion` y `Mezcla` heredan.
- `calcularValor()` se redefine en cada subtipo: polimorfismo sobre una lista tipada `List<OrdenAudio>`.
- `Resumible` es una interfaz de negocio; no se confunde con `OrdenAudioDAO`.
- El código se guarda en un atributo `final` y no tiene setter: es inmutable tras el registro.
- Las validaciones lanzan `ValidacionException` con mensajes descriptivos.

## Puntos para la defensa EA3

- MER con tabla principal `orden_audio`, catálogo `tipo_orden` y tabla relacionada `artista`.
- `artista_id` es FK obligatoria; el artista se registra en la misma transacción si aún no existe.
- El DAO usa `PreparedStatement`, verifica filas afectadas y cierra `Connection`, `PreparedStatement` y `ResultSet`.
- El Repository depende de la interfaz `OrdenAudioDAO`; el controlador solo verá `OrdenAudioRepository`.
- El valor no se persiste: se calcula para evitar inconsistencias.

## Pendiente para el participante 2

- Vistas FXML y CSS con tema AudioNorte (I1).
- Controladores de registro, listado, búsqueda, edición, eliminación y avance de estado.
- Navegación entre ventanas y transferencia de datos.
- Empaquetado final del ZIP con `.git`, SQL y MER.
