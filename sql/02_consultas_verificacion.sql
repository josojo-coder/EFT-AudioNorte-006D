-- AudioNorte | Consultas de verificación
USE audionorte;

-- 1. Conteo por tipo y estado
SELECT t.nombre AS tipo, o.estado, COUNT(*) AS total
FROM orden_audio o
INNER JOIN tipo_orden t ON t.id_tipo = o.tipo_id
GROUP BY t.nombre, o.estado
ORDER BY t.nombre, o.estado;

-- 2. Valor calculado en SQL para contrastar con la aplicación
SELECT
    o.codigo,
    t.nombre AS tipo,
    a.nombre AS artista,
    o.estado,
    CASE t.nombre
        WHEN 'Grabacion' THEN o.cantidad_sesiones * o.pistas
            * CASE o.formato WHEN 'mono' THEN 50 ELSE 150 END
        WHEN 'Mezcla' THEN o.cantidad_sesiones
            * (CASE o.genero WHEN 'voz' THEN 2000 ELSE 3500 END
               + CASE o.entrega WHEN 'digital' THEN 0 ELSE 500 END)
    END AS valor_calculado
FROM orden_audio o
INNER JOIN tipo_orden t ON t.id_tipo = o.tipo_id
INNER JOIN artista a ON a.id_artista = o.artista_id
ORDER BY o.codigo;

-- 3. Verificar que no haya códigos duplicados
SELECT codigo, COUNT(*) AS repeticiones
FROM orden_audio
GROUP BY codigo
HAVING COUNT(*) > 1;

-- 4. Verificar coherencia entre tipo_id y los campos propios
SELECT codigo, tipo_id, pistas, formato, genero, entrega
FROM orden_audio
WHERE (tipo_id = 1 AND (pistas IS NULL OR formato IS NULL
        OR genero IS NOT NULL OR entrega IS NOT NULL))
   OR (tipo_id = 2 AND (genero IS NULL OR entrega IS NULL
        OR pistas IS NOT NULL OR formato IS NOT NULL));

-- 5. Estado de las solicitudes finalizadas (deben quedar bloqueadas en la app)
SELECT codigo, estado
FROM orden_audio
WHERE estado = 'Finalizada';
