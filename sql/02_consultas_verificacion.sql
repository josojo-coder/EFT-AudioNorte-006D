-- AudioNorte | Consultas de verificación
USE audionorte;

-- 1. Conteo por tipo y estado
SELECT tipo, estado, COUNT(*) AS total
FROM orden_audio
GROUP BY tipo, estado
ORDER BY tipo, estado;

-- 2. Valor calculado en SQL para contrastar con la aplicación
SELECT
    o.codigo,
    o.tipo,
    a.nombre AS artista,
    o.estado,
    CASE o.tipo
        WHEN 'Grabacion' THEN o.cantidad_sesiones * g.pistas
            * CASE g.formato WHEN 'mono' THEN 50 ELSE 150 END
        WHEN 'Mezcla' THEN o.cantidad_sesiones
            * (CASE m.genero WHEN 'voz' THEN 2000 ELSE 3500 END
               + CASE m.entrega WHEN 'digital' THEN 0 ELSE 500 END)
    END AS valor_calculado
FROM orden_audio o
INNER JOIN artista a ON a.id_artista = o.artista_id
LEFT JOIN grabacion g ON g.id_orden = o.id_orden
LEFT JOIN mezcla m ON m.id_orden = o.id_orden
ORDER BY o.codigo;

-- 3. Verificar que no haya códigos duplicados ni huérfanos
SELECT codigo, COUNT(*) AS repeticiones
FROM orden_audio
GROUP BY codigo
HAVING COUNT(*) > 1;

SELECT o.codigo
FROM orden_audio o
LEFT JOIN grabacion g ON g.id_orden = o.id_orden
LEFT JOIN mezcla m ON m.id_orden = o.id_orden
WHERE (o.tipo = 'Grabacion' AND g.id_orden IS NULL)
   OR (o.tipo = 'Mezcla' AND m.id_orden IS NULL);

-- 4. Estado de las solicitudes finalizadas (deben quedar bloqueadas en la app)
SELECT codigo, estado
FROM orden_audio
WHERE estado = 'Finalizada';
