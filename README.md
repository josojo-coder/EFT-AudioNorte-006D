# AudioNorte · EFT DSY1102 (006D)

Sistema de gestión de estudio de producción sonora. Caso 04, variantes **R1** e **I1**.
Evaluación Final Transversal 2026-2, sección 006D, modalidad parejas.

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
  model/                        Artista, OrdenAudio, Grabacion, Mezcla, enums
  dao/                          Contrato DAO e implementación MySQL
  repository/                   Fachada de negocio e inyección del DAO
  database/                     Conexión JDBC centralizada
  exception/                    Excepciones de negocio
src/main/resources/             Configuración y vistas FXML (P2)
src/test/java/                  Pruebas de modelo sin frameworks externos
```

## Puesta en marcha

1. Abrir la carpeta del proyecto en IntelliJ IDEA y sincronizar Maven.
2. Iniciar MySQL/MariaDB (XAMPP, Laragon o servicio local).
3. Ejecutar `sql/01_crear_bd_y_datos.sql` en phpMyAdmin o consola.
4. Ajustar `src/main/resources/cl/duoc/audionorte/config/bd.properties` si el puerto no es 3306.
5. Compilar: `mvn clean compile`.
6. Ejecutar la app: clase `cl.duoc.audionorte.Launcher` (requiere las vistas de la tarea P2).

## Estado del plan

### Participante 1 (modelo y datos)

- [x] T1. Repositorio, `.gitignore` y lineamientos.
- [ ] T2. Maven, `module-info.java` y arranque JavaFX.
- [ ] T3. MER normalizado y script SQL.
- [ ] T4. `Artista` y `OrdenAudio`.
- [ ] T5. `Grabacion`, `Mezcla` y cálculo polimórfico.
- [ ] T6. `Resumible`, resúmenes y sobrecarga de búsqueda.
- [ ] T7. Conexión JDBC centralizada.
- [ ] T8. DAO con CRUD parametrizado y mapeo de subtipos.
- [ ] T9. `Repository` y regla R1.
- [ ] T10. Pruebas de cálculos, validaciones y bloqueo R1.

### Participante 2 (interfaz, controladores y entrega)

Pendiente: FXML, CSS, controladores, navegación, búsqueda dinámica, integración final y ZIP.

## Reglas de negocio clave

- `OrdenAudio` es abstracta; `Grabacion` y `Mezcla` redefinen `calcularValor()`.
- Código de solicitud `AUD-0000`, único e inmutable. Código de artista `ENT-0000`.
- Estados: `Pendiente → En proceso → Finalizada`. Una solicitud finalizada no se edita ni elimina (R1).
- Persistencia exclusiva en MySQL. Sin JSON, texto ni memoria como almacenamiento permanente.
- Datos ficticios. No subir credenciales reales.
