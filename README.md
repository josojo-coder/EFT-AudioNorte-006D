# AudioNorte · EFT DSY1102 (006D)

Sistema de gestión de estudio de producción sonora. Caso 04, variantes **R1** e **I1**.
Evaluación Final Transversal 2026-2, sección 006D, modalidad parejas.

## Datos del equipo

| Campo | Dato |
|---|---|
| Grupo | G05 |
| Sección | 006D |
| Sesión | 006 |
| Caso asignado | 04 – AudioNorte |
| Integrantes | José Sojo, Benjamin Rojas |
| Correo institucional | jo.sojo@duocuc.cl, benj.rojasl@duocuc.cl |

## Stack

- Java 21 (compilado con `maven.compiler.release=21`)
- JavaFX 21.0.6 + FXML + CSS propio
- Maven
- MySQL 8 / MariaDB mediante JDBC (`PreparedStatement`)
- Arquitectura MVC + DAO + Repository

## Estructura

```
pom.xml                         Configuración Maven
docs/MER.md                     Modelo entidad-relación y normalización
sql/                            Script de creación, datos ficticios y verificación
src/main/java/cl/duoc/audionorte/
  App.java / Launcher.java      Arranque JavaFX
  controller/                   MainController, FormularioController, StyleGuideController, ArtistaDialogController
  model/                        Artista, OrdenAudio, Grabacion, Mezcla, Resumible
  dao/                          Contrato DAO e implementación MySQL
  repository/                   Fachada de negocio e inyección del DAO
  database/                     Conexión JDBC centralizada
  exception/                    Excepciones de negocio
src/main/resources/cl/duoc/audionorte/
  css/audionorte.css            Hoja de estilos única del tema (T13)
  view/                         main-view, formulario-view, guia-estilos-view, artista-dialog
  config/bd.properties          Configuración de conexión
src/test/java/                  Pruebas de modelo sin frameworks externos
docs/                           MER, checklist P1 y capturas de evidencia (T11-T13)
```

## Base de datos

El esquema usa el patrón de **tabla principal + catálogo de tipos**:

- `tipo_orden`: catálogo con `Grabacion` (id 1) y `Mezcla` (id 2).
- `artista`: entidad relacionada; cada solicitud pertenece a un artista.
- `orden_audio`: tabla principal con los datos comunes, `tipo_id` y los campos
  propios de cada subtipo (`pistas`/`formato` o `genero`/`entrega`), en `NULL`
  cuando no corresponden.

## Puesta en marcha

1. Abrir la carpeta del proyecto en IntelliJ IDEA y sincronizar Maven.
2. Iniciar MySQL/MariaDB (XAMPP, Laragon o servicio local).
3. Ejecutar `sql/01_crear_bd_y_datos.sql` en phpMyAdmin o consola.
4. Ajustar `src/main/resources/cl/duoc/audionorte/config/bd.properties` si el puerto no es 3306.
5. Compilar: `mvn clean compile`.
6. Ejecutar la app: clase `cl.duoc.audionorte.Launcher`.

## Estado del plan

### Participante 1 (modelo y datos)

- [x] T1. Repositorio, `.gitignore` y lineamientos.
- [x] T2. Maven, `module-info.java` y arranque JavaFX.
- [x] T3. MER normalizado y script SQL.
- [x] T4. `Artista` y `OrdenAudio`.
- [x] T5. `Grabacion`, `Mezcla` y cálculo polimórfico.
- [x] T6. `Resumible`, resúmenes y sobrecarga de búsqueda.
- [x] T7. Conexión JDBC centralizada.
- [x] T8. DAO con CRUD parametrizado y mapeo de subtipos.
- [x] T9. `Repository` y regla R1.
- [x] T10. Pruebas de cálculos, validaciones y bloqueo R1.

### Participante 2 (interfaz, controladores y entrega)

- [x] T11. Vista principal FXML con `TableView`, columnas, botones y búsqueda.
- [x] T12. Vista secundaria FXML con campos comunes, paneles por tipo y alta de artista.
- [x] T13. Hoja CSS única, guía de estilos, diálogo y evidencias visuales.

Pendiente: T14 en adelante (integración DAO/Repository en los controladores,
edición/eliminación/avance de estados y empaquetado final).

## Pruebas del modelo

`PruebasModelo` no requiere MySQL ni frameworks externos. Verifica los ejemplos
de cálculo del enunciado ($3.000 y $12.000), las validaciones y el bloqueo R1.

Desde IntelliJ IDEA: abrir `src/test/java/cl/duoc/audionorte/PruebasModelo.java`
y ejecutar su método `main`.

Desde PowerShell, en la raíz del proyecto:

```powershell
mvn clean test-compile
java -cp "target\test-classes;target\classes" cl.duoc.audionorte.PruebasModelo
```

Resultado esperado: `Pruebas aprobadas: 35`, `Pruebas fallidas: 0`.

## Reglas de negocio clave

- `OrdenAudio` es abstracta; `Grabacion` y `Mezcla` redefinen `calcularValor()`.
- Código de solicitud `AUD-0000`, único e inmutable. Código de artista `ENT-0000`.
- Estados: `Pendiente → En proceso → Finalizada`. Una solicitud finalizada no se edita ni elimina (R1).
- Persistencia exclusiva en MySQL. Sin JSON, texto ni memoria como almacenamiento permanente.
- Datos ficticios. No subir credenciales reales.
