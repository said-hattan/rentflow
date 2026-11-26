package ma.rentflow.integration.impl;

import ma.rentflow.integration.DBConnectionProvider;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Implémentation de {@link DBConnectionProvider} via un DataSource JNDI Tomcat.
 *
 * <p>Ajouter dans {@code src/main/webapp/META-INF/context.xml} :
 * <pre>
 * &lt;Context&gt;
 *   &lt;Resource name="jdbc/rentflow"
 *             auth="Container"
 *             type="javax.sql.DataSource"
 *             driverClassName="com.mysql.cj.jdbc.Driver"
 *             url="jdbc:mysql://localhost:3306/rentflow?useUnicode=true&amp;characterEncoding=UTF-8&amp;serverTimezone=Africa/Casablanca"
 *             username="rentflow_app"
 *             password="A_PERSONNALISER"
 *             maxTotal="20" maxIdle="10" maxWaitMillis="10000"/&gt;
 * &lt;/Context&gt;
 * </pre>
 *
 * <p>Ajouter dans {@code WEB-INF/web.xml} :
 * <pre>
 * &lt;resource-ref&gt;
 *   &lt;res-ref-name&gt;jdbc/rentflow&lt;/res-ref-name&gt;
 *   &lt;res-type&gt;javax.sql.DataSource&lt;/res-type&gt;
 *   &lt;res-auth&gt;Container&lt;/res-auth&gt;
 * &lt;/resource-ref&gt;
 * </pre>
 */
public class DBConnectionProviderImpl implements DBConnectionProvider {

    private static final String JNDI_NAME = "java:comp/env/jdbc/rentflow";
    private final DataSource dataSource;

    /** Constructeur standard : résolution JNDI au démarrage de l'application. */
    public DBConnectionProviderImpl() throws SQLException {
        try {
            Context ctx = new InitialContext();
            this.dataSource = (DataSource) ctx.lookup(JNDI_NAME);
        } catch (NamingException e) {
            throw new SQLException(
                    "DataSource JNDI introuvable : '" + JNDI_NAME
                            + "'. Vérifiez META-INF/context.xml et WEB-INF/web.xml.", e);
        }
    }

    /** Constructeur alternatif pour les tests unitaires (DataSource injecté). */
    public DBConnectionProviderImpl(DataSource dataSource) {
        this.dataSource = java.util.Objects.requireNonNull(dataSource);
    }


    @Override
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    private static <T> T Objects_requireNonNull(T obj) {
        if (obj == null) throw new NullPointerException();
        return obj;
    }
    // Utiliser java.util.Objects.requireNonNull à la place (ci-dessus pour compatibilité inline)
    static { } // supprime l'alerte inutilisé ci-dessus
}
