# MER normalizado · AudioNorte

Modelo relacional para solicitudes de producción sonora (`Grabacion` y `Mezcla`) y su artista solicitante.

## Diagrama

```mermaid
erDiagram
    ARTISTA ||--o{ ORDEN_AUDIO : "realiza"
    ORDEN_AUDIO ||--o| GRABACION : "se especializa"
    ORDEN_AUDIO ||--o| MEZCLA : "se especializa"

    ARTISTA {
        INT id_artista PK
        VARCHAR codigo UK "ENT-0001"
        VARCHAR nombre
        VARCHAR correo UK
    }

    ORDEN_AUDIO {
        INT id_orden PK
        VARCHAR codigo UK "AUD-0001"
        VARCHAR descripcion
        INT cantidad_sesiones "1..100"
        VARCHAR estado "Pendiente | En proceso | Finalizada"
        VARCHAR tipo "Grabacion | Mezcla"
        INT artista_id FK
    }

    GRABACION {
        INT id_orden PK, FK
        INT pistas "1..500"
        VARCHAR formato "mono | estereo"
    }

    MEZCLA {
        INT id_orden PK, FK
        VARCHAR genero "voz | instrumental"
        VARCHAR entrega "digital | masterizada"
    }
```

## Decisiones de diseño

1. **Herencia representada con tabla base + subtablas.** `orden_audio` concentra los atributos comunes y el discriminador `tipo`; `grabacion` y `mezcla` comparten la PK de `orden_audio` como FK 1:1. Así no se pierde información y se evita repetir columnas nulas.
2. **Código único e inmutable.** `orden_audio.codigo` y `artista.codigo` tienen restricción `UNIQUE` y validación de formato. El código no se actualiza desde la aplicación.
3. **Relación 1:N.** Un artista puede tener cero o muchas solicitudes; cada solicitud referencia exactamente un artista mediante `artista_id` (`NOT NULL`, `ON DELETE RESTRICT`).
4. **Estados acotados.** `estado` se restringe a `Pendiente`, `En proceso` y `Finalizada`. El avance secuencial y el bloqueo de solicitudes finalizadas se controlan en la capa de negocio (R1); la base solo garantiza valores válidos.
5. **Valor calculado, no almacenado.** El costo se obtiene con `calcularValor()` según el subtipo. No se persiste para evitar inconsistencias cuando cambian sesiones, pistas, tarifas o recargos.
6. **Integridad referencial.** Las subtablas usan `ON DELETE CASCADE`: al eliminar una orden se elimina su fila especializada. Los artistas no se eliminan en cascada.

## Normalización

- **1FN:** todos los atributos son atómicos; no hay listas ni valores multivaluados. Las opciones (`estado`, `formato`, `genero`, `entrega`, `tipo`) son valores simples restringidos con `CHECK`.
- **2FN:** la PK de `grabacion` y `mezcla` es simple (`id_orden`), por lo que no existen dependencias parciales. En `orden_audio`, todos los atributos dependen de `id_orden`.
- **3FN:** no hay dependencias transitivas. El nombre y correo del artista dependen de `id_artista`, no de la orden; por eso viven en `artista`. El valor total es derivado y se calcula en la aplicación.

## Restricciones principales

| Tabla | Restricción |
|---|---|
| `artista` | `codigo` único con formato `ENT-0000`; `correo` único y con formato válido; nombre no vacío. |
| `orden_audio` | `codigo` único con formato `AUD-0000`; `cantidad_sesiones` entre 1 y 100; `estado` y `tipo` en listas permitidas. |
| `grabacion` | `pistas` entre 1 y 500; `formato` en `mono` o `estereo`. |
| `mezcla` | `genero` en `voz` o `instrumental`; `entrega` en `digital` o `masterizada`. |

> En la base se usa `estereo` sin tilde para evitar problemas de codificación. La interfaz muestra `estéreo` y el modelo Java mapea ambos valores.
