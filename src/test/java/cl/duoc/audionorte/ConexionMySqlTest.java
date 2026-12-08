package cl.duoc.audionorte;

import cl.duoc.audionorte.database.DatabaseConnection;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.OrdenAudio;
import cl.duoc.audionorte.repository.OrdenAudioRepository;
import cl.duoc.audionorte.repository.OrdenAudioRepositoryFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verificación de integración con MySQL/MariaDB real.
 *
 * <p>Se ejecuta solo cuando la variable de entorno {@code AUDIONORTE_MYSQL=true}
 * está definida, para no hacer fallar la compilación en equipos sin base de
 * datos. Requiere haber ejecutado {@code sql/01_crear_bd_y_datos.sql}.</p>
 */
@EnabledIfEnvironmentVariable(named = "AUDIONORTE_MYSQL", matches = "true")
class ConexionMySqlTest {

    @Test
    void conectaYRecuperaDatosPersistidos() throws Exception {
        try (Connection conexion = DatabaseConnection.getConnection()) {
            assertTrue(conexion.isValid(5), "La conexión MySQL no es válida.");
        }

        OrdenAudioRepository repositorio = OrdenAudioRepositoryFactory.crear();
        List<OrdenAudio> ordenes = repositorio.listar();
        List<Artista> artistas = repositorio.listarArtistas();

        assertTrue(ordenes.size() >= 5, "Faltan los datos ficticios del script.");
        assertTrue(artistas.size() >= 3, "Faltan los artistas ficticios del script.");

        assertEquals(3_000.0, ordenes.stream()
                .filter(o -> o.getCodigo().equals("AUD-0001"))
                .findFirst().orElseThrow().calcularValor());
    }

    @Test
    void ejecutaCrudCompletoContraLaBase() throws Exception {
        OrdenAudioRepository repositorio = OrdenAudioRepositoryFactory.crear();
        Artista nuevo = new Artista(0, "ENT-9001", "Prueba Integración",
                "prueba.integracion@correo-ficticio.cl");
        Grabacion orden = new Grabacion(0, "AUD-9001", "CRUD de integración", 1,
                nuevo, 2, Grabacion.MONO);

        try {
            repositorio.registrar(orden);
            assertTrue(orden.getId() > 0, "El INSERT no devolvió el id.");
            assertTrue(orden.getArtista().getId() > 0, "El artista nuevo no se persistió.");

            Grabacion editada = new Grabacion(orden.getId(), "AUD-9001",
                    "CRUD de integración editado", 2, OrdenAudio.PENDIENTE,
                    orden.getArtista(), 4, Grabacion.ESTEREO);
            repositorio.actualizar(editada);
            assertEquals("CRUD de integración editado",
                    repositorio.obtenerPorCodigo("AUD-9001").orElseThrow().getDescripcion());

            repositorio.eliminar(orden.getId());
            assertTrue(repositorio.obtenerPorCodigo("AUD-9001").isEmpty(),
                    "El DELETE no eliminó la solicitud de prueba.");
        } finally {
            limpiar(orden.getCodigo(), nuevo.getCodigo());
        }
    }

    private static void limpiar(String codigoOrden, String codigoArtista) throws Exception {
        try (Connection conexion = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conexion.prepareStatement(
                    "DELETE FROM orden_audio WHERE codigo = ?")) {
                ps.setString(1, codigoOrden);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conexion.prepareStatement(
                    "DELETE FROM artista WHERE codigo = ?")) {
                ps.setString(1, codigoArtista);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conexion.prepareStatement(
                    "SELECT COUNT(*) FROM orden_audio WHERE codigo = ?")) {
                ps.setString(1, codigoOrden);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    assertEquals(0, rs.getInt(1));
                }
            }
        }
    }
}
