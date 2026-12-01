package cl.duoc.audionorte.dao;

import cl.duoc.audionorte.database.DatabaseConnection;
import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Entrega;
import cl.duoc.audionorte.model.Estado;
import cl.duoc.audionorte.model.Formato;
import cl.duoc.audionorte.model.Genero;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación MySQL del contrato DAO. Usa una tabla principal
 * ({@code orden_audio}) con un catálogo de tipos ({@code tipo_orden});
 * los campos propios de cada subtipo se guardan en la misma fila y quedan
 * en NULL cuando no corresponden.
 */
public class OrdenAudioMySqlDAO implements OrdenAudioDAO {

    private static final String SELECT_BASE = """
            SELECT o.id_orden, o.codigo, o.descripcion, o.cantidad_sesiones,
                   o.estado, o.pistas, o.formato, o.genero, o.entrega,
                   t.nombre AS tipo,
                   a.id_artista, a.codigo AS artista_codigo,
                   a.nombre AS artista_nombre, a.correo AS artista_correo
            FROM orden_audio o
            INNER JOIN artista a ON a.id_artista = o.artista_id
            INNER JOIN tipo_orden t ON t.id_tipo = o.tipo_id
            """;

    @Override
    public List<OrdenAudio> obtenerTodos() {
        List<OrdenAudio> ordenes = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY o.codigo";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
            return ordenes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las solicitudes.", e);
        }
    }

    @Override
    public List<Artista> obtenerArtistas() {
        List<Artista> artistas = new ArrayList<>();
        String sql = "SELECT id_artista, codigo, nombre, correo FROM artista ORDER BY codigo";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                artistas.add(mapearArtista(rs));
            }
            return artistas;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los artistas.", e);
        }
    }

    @Override
    public Optional<OrdenAudio> obtenerPorCodigo(String codigo) {
        String sql = SELECT_BASE + " WHERE o.codigo = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearOrden(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la solicitud " + codigo + ".", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) {
        String sql = "SELECT 1 FROM orden_audio WHERE codigo = ? LIMIT 1";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar el código " + codigo + ".", e);
        }
    }

    @Override
    public void insertar(OrdenAudio orden) {
        try (Connection conexion = DatabaseConnection.getConnection()) {
            boolean autoCommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);
            try {
                Artista artista = orden.getArtista();
                if (artista.getId() == 0) {
                    artista.setId(insertarArtista(conexion, artista));
                } else if (!existeArtista(conexion, artista.getId())) {
                    throw new PersistenciaException(
                            "El artista asociado no existe (id " + artista.getId() + ").");
                }
                orden.setId(insertarOrden(conexion, orden));
                conexion.commit();
            } catch (SQLException e) {
                rollback(conexion);
                throw new PersistenciaException(
                        "No se pudo registrar la solicitud " + orden.getCodigo() + ".", e);
            } catch (RuntimeException e) {
                rollback(conexion);
                throw e;
            } finally {
                restaurarAutoCommit(conexion, autoCommit);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error de conexión al registrar la solicitud " + orden.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(OrdenAudio orden) {
        String sql = """
                UPDATE orden_audio
                SET descripcion = ?, cantidad_sesiones = ?, estado = ?, artista_id = ?,
                    tipo_id = ?, pistas = ?, formato = ?, genero = ?, entrega = ?
                WHERE id_orden = ?
                """;
        try (Connection conexion = DatabaseConnection.getConnection()) {
            boolean autoCommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, orden.getDescripcion());
                ps.setInt(2, orden.getCantidadSesiones());
                ps.setString(3, orden.getEstado().getEtiqueta());
                ps.setInt(4, orden.getArtista().getId());
                ps.setInt(5, obtenerTipoId(conexion, orden.getTipo()));
                escribirCamposTipo(ps, orden, 6);
                ps.setInt(10, orden.getId());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException(
                            "No existe la solicitud con id " + orden.getId() + ".");
                }
                conexion.commit();
            } catch (SQLException e) {
                rollback(conexion);
                throw new PersistenciaException(
                        "No se pudo actualizar la solicitud " + orden.getCodigo() + ".", e);
            } catch (RuntimeException e) {
                rollback(conexion);
                throw e;
            } finally {
                restaurarAutoCommit(conexion, autoCommit);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error de conexión al actualizar la solicitud " + orden.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM orden_audio WHERE id_orden = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No existe la solicitud con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud con id " + id + ".", e);
        }
    }

    private OrdenAudio mapearOrden(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        try {
            Artista artista = new Artista(
                    rs.getInt("id_artista"),
                    rs.getString("artista_codigo"),
                    rs.getString("artista_nombre"),
                    rs.getString("artista_correo"));
            int id = rs.getInt("id_orden");
            String descripcion = rs.getString("descripcion");
            int sesiones = rs.getInt("cantidad_sesiones");
            Estado estado = Estado.desde(rs.getString("estado"));
            String tipo = rs.getString("tipo");

            if ("Grabacion".equals(tipo)) {
                int pistas = rs.getInt("pistas");
                boolean pistasNulas = rs.wasNull();
                String formatoValor = rs.getString("formato");
                if (pistasNulas || formatoValor == null) {
                    throw new PersistenciaException(
                            "La grabación " + codigo + " no tiene pistas o formato informados.");
                }
                Formato formato = Formato.desde(formatoValor);
                return new Grabacion(id, codigo, descripcion, sesiones, estado,
                        artista, pistas, formato);
            }
            if ("Mezcla".equals(tipo)) {
                String generoValor = rs.getString("genero");
                String entregaValor = rs.getString("entrega");
                if (generoValor == null || entregaValor == null) {
                    throw new PersistenciaException(
                            "La mezcla " + codigo + " no tiene género o entrega informados.");
                }
                Genero genero = Genero.desde(generoValor);
                Entrega entrega = Entrega.desde(entregaValor);
                return new Mezcla(id, codigo, descripcion, sesiones, estado,
                        artista, genero, entrega);
            }
            throw new PersistenciaException("Tipo de solicitud desconocido: " + tipo);
        } catch (ValidacionException e) {
            throw new PersistenciaException(
                    "Datos inválidos en la base para la solicitud " + codigo + ": "
                            + e.getMessage(), e);
        }
    }

    private Artista mapearArtista(ResultSet rs) throws SQLException {
        try {
            return new Artista(
                    rs.getInt("id_artista"),
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("correo"));
        } catch (ValidacionException e) {
            throw new PersistenciaException(
                    "Datos inválidos de artista en la base: " + e.getMessage(), e);
        }
    }

    private int insertarArtista(Connection conexion, Artista artista) throws SQLException {
        String sql = "INSERT INTO artista (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, artista.getCodigo());
            ps.setString(2, artista.getNombre());
            ps.setString(3, artista.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo insertar el artista.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new PersistenciaException("No se obtuvo el id del artista insertado.");
    }

    private int insertarOrden(Connection conexion, OrdenAudio orden) throws SQLException {
        String sql = """
                INSERT INTO orden_audio
                (codigo, descripcion, cantidad_sesiones, estado, artista_id, tipo_id,
                 pistas, formato, genero, entrega)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getDescripcion());
            ps.setInt(3, orden.getCantidadSesiones());
            ps.setString(4, orden.getEstado().getEtiqueta());
            ps.setInt(5, orden.getArtista().getId());
            ps.setInt(6, obtenerTipoId(conexion, orden.getTipo()));
            escribirCamposTipo(ps, orden, 7);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException(
                        "No se pudo insertar la solicitud " + orden.getCodigo() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new PersistenciaException("No se obtuvo el id de la solicitud insertada.");
    }

    /** Escribe pistas/formato o genero/entrega, dejando en NULL los del otro tipo. */
    private void escribirCamposTipo(PreparedStatement ps, OrdenAudio orden, int inicio)
            throws SQLException {
        if (orden instanceof Grabacion grabacion) {
            ps.setInt(inicio, grabacion.getPistas());
            ps.setString(inicio + 1, grabacion.getFormato().getValorBd());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
            return;
        }
        if (orden instanceof Mezcla mezcla) {
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, mezcla.getGenero().getValorBd());
            ps.setString(inicio + 3, mezcla.getEntrega().getValorBd());
            return;
        }
        throw new PersistenciaException("Subtipo de solicitud no soportado.");
    }

    private int obtenerTipoId(Connection conexion, String tipo) throws SQLException {
        String sql = "SELECT id_tipo FROM tipo_orden WHERE nombre = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new PersistenciaException(
                "El tipo '" + tipo + "' no está registrado en tipo_orden.");
    }

    private boolean existeArtista(Connection conexion, int idArtista) throws SQLException {
        String sql = "SELECT 1 FROM artista WHERE id_artista = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idArtista);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void rollback(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException ignored) {
            // El error original es más relevante.
        }
    }

    private void restaurarAutoCommit(Connection conexion, boolean autoCommit) {
        try {
            conexion.setAutoCommit(autoCommit);
        } catch (SQLException ignored) {
            // La conexión se cierra de todos modos.
        }
    }
}
