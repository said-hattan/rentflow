package ma.rentflow.integration;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Fournisseur de connexion JDBC.
 * L'implémentation standard utilise un DataSource JNDI (context.xml Tomcat).
 * Une implémentation de test peut utiliser un DataSource en mémoire.
 */
public interface DBConnectionProvider {
    /**
     * Retourne une connexion JDBC prête à l'emploi.
     * L'appelant doit la fermer (try-with-resources).
     */
    Connection getConnection() throws SQLException;
}
