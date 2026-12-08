package cl.duoc.audionorte.repository;

import cl.duoc.audionorte.dao.OrdenAudioMySqlDAO;

/**
 * Punto de composición de la capa de persistencia.
 *
 * <p>Es el único lugar que conoce la implementación concreta del DAO. El
 * {@link OrdenAudioRepositoryImpl} recibe la interfaz {@code OrdenAudioDAO},
 * por lo que su lógica no depende de MySQL. El controlador usa esta fábrica
 * para obtener el Repository y nunca referencia directamente al DAO.</p>
 */
public final class OrdenAudioRepositoryFactory {

    private OrdenAudioRepositoryFactory() {
    }

    public static OrdenAudioRepository crear() {
        return new OrdenAudioRepositoryImpl(new OrdenAudioMySqlDAO());
    }
}
