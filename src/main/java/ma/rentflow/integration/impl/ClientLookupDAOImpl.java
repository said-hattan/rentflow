package ma.rentflow.integration.impl;

import ma.rentflow.integration.ClientInfo;
import ma.rentflow.integration.ClientLookupDAO;
import ma.rentflow.integration.DBConnectionProvider;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implémentation JDBC de {@link ClientLookupDAO}.
 * Table : clients(id, nom, prenom, telephone, email, ...)
 */
public class ClientLookupDAOImpl implements ClientLookupDAO {

    private final DBConnectionProvider connectionProvider;

    public ClientLookupDAOImpl(DBConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider,
                "DBConnectionProvider ne doit pas être null");
    }

    @Override
    public Optional<ClientInfo> findById(int id) throws SQLException {
        String sql = "SELECT id, nom, prenom, telephone, email FROM clients WHERE id = ?";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<ClientInfo> findAll() throws SQLException {
        String sql = "SELECT id, nom, prenom, telephone, email FROM clients ORDER BY nom, prenom";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ClientInfo> liste = new ArrayList<>();
            while (rs.next()) { liste.add(mapRow(rs)); }
            return liste;
        }
    }

    private ClientInfo mapRow(ResultSet rs) throws SQLException {
        return new ClientInfo(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("telephone"),
                rs.getString("email")
        );
    }
}
