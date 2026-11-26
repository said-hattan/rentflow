package ma.rentflow.integration.impl;

import ma.rentflow.integration.DBConnectionProvider;
import ma.rentflow.integration.VehiculeInfo;
import ma.rentflow.integration.VehiculeLookupDAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implémentation JDBC de {@link VehiculeLookupDAO}.
 * Table : vehicules(id, marque, modele, immatriculation, prix_journalier, statut)
 * Statuts physiques : DISPONIBLE | EN_MAINTENANCE | HORS_SERVICE
 */
public class VehiculeLookupDAOImpl implements VehiculeLookupDAO {

    private static final String SELECT_BASE =
            "SELECT id, marque, modele, immatriculation, prix_journalier, statut FROM vehicules ";

    private final DBConnectionProvider connectionProvider;

    public VehiculeLookupDAOImpl(DBConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider,
                "DBConnectionProvider ne doit pas être null");
    }

    @Override
    public Optional<VehiculeInfo> findById(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE id = ?";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<VehiculeInfo> findAll() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY marque, modele";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<VehiculeInfo> liste = new ArrayList<>();
            while (rs.next()) { liste.add(mapRow(rs)); }
            return liste;
        }
    }

    @Override
    public List<VehiculeInfo> findDisponibles() throws SQLException {
        String sql = SELECT_BASE + "WHERE statut = 'DISPONIBLE' ORDER BY marque, modele";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<VehiculeInfo> liste = new ArrayList<>();
            while (rs.next()) { liste.add(mapRow(rs)); }
            return liste;
        }
    }

    private VehiculeInfo mapRow(ResultSet rs) throws SQLException {
        return new VehiculeInfo(
                rs.getInt("id"),
                rs.getString("marque"),
                rs.getString("modele"),
                rs.getString("immatriculation"),
                rs.getBigDecimal("prix_journalier"),
                "DISPONIBLE".equals(rs.getString("statut"))
        );
    }
}
