# MER · AudioNorte

Modelo relacional con **tabla principal + catálogo de tipos**, siguiendo el patrón
del proyecto base: `orden_audio` concentra los datos comunes y los campos de ambos
subtipos; `tipo_orden` define si la solicitud es `Grabacion` o `Mezcla`.
`artista` se mantiene como entidad relacionada obligatoria del caso.

## Diagrama

```mermaid
erDiagram
    ARTISTA ||--o{ ORDEN_AUDIO : "realiza"
    TIPO_ORDEN ||--o{ ORDEN_AUDIO : "clasifica"

    TIPO_ORDEN {
        INT id_tipo PK
        VARCHAR nombre UK "Grabacion | Mezcla"
    }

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
        INT artista_id FK
        INT tipo_id FK
        INT pistas "NULL si es Mezcla"
        VARCHAR formato "NULL si es Mezcla"
        VARCHAR genero "NULL si es Grabacion"
        VARCHAR entrega "NULL si es Grabacion"
    }
```

## Tablas

| Tabla | Rol |
|---|---|
| `tipo_orden` | Catálogo con los dos tipos permitidos: `Grabacion` y `Mezcla`. |
| `artista` | Entidad relacionada; una solicitud pertenece a exactamente un artista. |
| `orden_audio` | Tabla principal con datos comunes y campos propios de cada tipo. |

## Decisiones de diseño

1. **Una sola tabla principal.** `orden_audio` guarda todos los datos de la solicitud.
   El campo `tipo_id` indica si corresponde a `Grabacion` o `Mezcla`.
2. **Catálogo de tipos.** `tipo_orden` evita repetir el nombre del tipo y permite
   validarlo con una clave foránea. El id 1 es `Grabacion` y el id 2 es `Mezcla`.
3. **Campos propios nullable.** `pistas` y `formato` solo se usan en grabaciones;
   `genero` y `entrega` solo en mezclas. La restricción `ck_orden_campos_tipo`
   obliga a que los campos correspondientes al tipo estén informados y los otros
   queden en `NULL`.
4. **Relación 1:N.** Un artista puede tener cero o muchas solicitudes; cada solicitud
   tiene un `artista_id` obligatorio (`ON DELETE RESTRICT`).
5. **Código único e inmutable.** `orden_audio.codigo` y `artista.codigo` tienen
   `UNIQUE` y validación de formato. El código no se actualiza desde la aplicación.
6. **Valor calculado, no almacenado.** El costo se obtiene con `calcularValor()` en
   Java según el subtipo. No se persiste para evitar inconsistencias.
7. **Integridad del tipo.** Tanto la base como el Repository impiden que una fila
   cambie de tipo después de registrada.

## Normalización

- **1FN:** todos los atributos son atómicos. Las opciones se restringen con `CHECK`.
- **2FN:** la PK es simple (`id_orden`); todos los atributos dependen de ella.
- **3FN:** el nombre y correo del artista dependen de `id_artista`, no de la orden;
  el nombre del tipo depende de `id_tipo`. No hay dependencias transitivas.
- Los campos nullable de los subtipos son una consecuencia del patrón de tabla
  única; la restricción `ck_orden_campos_tipo` evita filas incoherentes.

## Restricciones principales

| Tabla | Restricción |
|---|---|
| `tipo_orden` | `nombre` único y limitado a `Grabacion` o `Mezcla`. |
| `artista` | `codigo` único con formato `ENT-0000`; `correo` único y válido; nombre no vacío. |
| `orden_audio` | `codigo` único con formato `AUD-0000`; sesiones 1–100; estado permitido; pistas 1–500 o `NULL`; formato/género/entrega permitidos o `NULL`; coherencia entre `tipo_id` y campos propios. |

> En la base se usa `estereo` sin tilde para evitar problemas de codificación.
> La interfaz muestra `estéreo` y el modelo Java acepta ambas formas.
