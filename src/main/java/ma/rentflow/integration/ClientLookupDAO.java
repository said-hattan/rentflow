package ma.rentflow.integration;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Interface d'accès aux données clients pour le module Locations.
 * Implémentée par ClientLookupDAOImpl (ma.rentflow.integration.impl).
 */
public interface ClientLookupDAO {
    Optional<ClientInfo> findById(int id)  throws SQLException;
    List<ClientInfo>     findAll()         throws SQLException;
}
