package ma.rentflow.dao.impl;

import ma.rentflow.dao.LocationDAO;
import ma.rentflow.integration.DBConnectionProvider;
import ma.rentflow.model.Location;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implémentation JDBC (MySQL 8) de {@link LocationDAO}.
 *
 * <p>Convention de période : [dateDebut, dateFin) semi-ouvert.
 * Requête d'overlap : date_debut &lt; dateFin AND date_fin &gt; dateDebut
 * Statuts bloquants : EN_ATTENTE, CONFIRMEE (ANNULEE et TERMINEE ignorés).
 */
public class LocationDAOImpl implements LocationDAO {

    private static final String SELECT_BASE =
            "SELECT l.id, l.client_id, l.vehicule_id, l.date_debut, l.date_fin, " +
            "l.prix_total, l.statut, l.date_creation, " +
            "CONCAT(c.nom, ' ', c.prenom)   AS client_nom, " +
            "CONCAT(v.marque, ' ', v.modele) AS vehicule_modele, " +
            "v.immatriculation               AS vehicule_immatriculation, " +
            "v.prix_journalier               AS prix_journalier " +
            "FROM locations l " +
            "INNER JOIN clients   c ON c.id = l.client_id " +
            "INNER JOIN vehicules v ON v.id = l.vehicule_id ";

    private static final String ORDER_DEFAULT = " ORDER BY l.date_debut DESC, l.id DESC";

    private final DBConnectionProvider connectionProvider;

    public LocationDAOImpl(DBConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider,
                "DBConnectionProvider ne doit pas être null");
    }

    // ---- findById -------------------------------------------------------

    @Override
    public Optional<Location> findById(int id) throws SQLException {
        try (Connection conn = connectionProvider.getConnection()) {
            return findById(conn, id);
        }
    }

    @Override
    public Optional<Location> findById(Connection conn, int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE l.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // ---- findAll / by filters -------------------------------------------

    @Override public List<Location> findAll()                       throws SQLException { return findByFilters(null, null, null); }
    @Override public List<Location> findByClientId(int c)          throws SQLException { return findByFilters(c, null, null); }
    @Override public List<Location> findByVehiculeId(int v)        throws SQLException { return findByFilters(null, v, null); }
    @Override public List<Location> findByStatut(String s)         throws SQLException { return findByFilters(null, null, s); }

    @Override
    public List<Location> findByFilters(Integer clientId, Integer vehiculeId, String statut)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (clientId   != null) { sql.append(" AND l.client_id = ?");   params.add(clientId); }
        if (vehiculeId != null) { sql.append(" AND l.vehicule_id = ?");  params.add(vehiculeId); }
        if (statut     != null && !statut.isBlank()) {
            sql.append(" AND l.statut = ?"); params.add(statut.trim());
        }
        sql.append(ORDER_DEFAULT);

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Location> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    // ---- Overlap / Lock -------------------------------------------------

    @Override
    public boolean hasOverlap(int vehiculeId, LocalDate dateDebut, LocalDate dateFin,
                               Integer excludeLocationId) throws SQLException {
        try (Connection conn = connectionProvider.getConnection()) {
            return hasOverlap(conn, vehiculeId, dateDebut, dateFin, excludeLocationId);
        }
    }

    @Override
    public boolean hasOverlap(Connection conn, int vehiculeId,
                               LocalDate dateDebut, LocalDate dateFin,
                               Integer excludeLocationId) throws SQLException {
        // Intervalle [dateDebut, dateFin) : conflit si date_debut < dateFin AND date_fin > dateDebut
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM locations " +
                "WHERE vehicule_id = ? " +
                "  AND date_debut  < ? " +   // existant.debut < nouvelle.fin
                "  AND date_fin    > ? " +   // existant.fin   > nouvelle.debut
                "  AND statut NOT IN ('ANNULEE', 'TERMINEE')");
        if (excludeLocationId != null) sql.append(" AND id <> ?");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, vehiculeId);
            ps.setDate(2, Date.valueOf(dateFin));    // borne droite de la NOUVELLE période
            ps.setDate(3, Date.valueOf(dateDebut));  // borne gauche de la NOUVELLE période
            if (excludeLocationId != null) ps.setInt(4, excludeLocationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public boolean lockVehicule(Connection conn, int vehiculeId) throws SQLException {
        String sql = "SELECT id FROM vehicules WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehiculeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ---- Insert ---------------------------------------------------------

    @Override
    public Location insert(Location location) throws SQLException {
        try (Connection conn = connectionProvider.getConnection()) {
            return insert(conn, location);
        }
    }

    @Override
    public Location insert(Connection conn, Location location) throws SQLException {
        String sql = "INSERT INTO locations (client_id, vehicule_id, date_debut, date_fin, prix_total, statut) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, location.getClientId());
            ps.setInt(2, location.getVehiculeId());
            ps.setDate(3, Date.valueOf(location.getDateDebut()));
            ps.setDate(4, Date.valueOf(location.getDateFin()));
            ps.setBigDecimal(5, location.getPrixTotal());
            ps.setString(6, location.getStatut());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) location.setId(keys.getInt(1));
            }
            return location;
        }
    }

    // ---- Update ---------------------------------------------------------

    @Override
    public boolean update(Location location) throws SQLException {
        try (Connection conn = connectionProvider.getConnection()) {
            return update(conn, location);
        }
    }

    @Override
    public boolean update(Connection conn, Location location) throws SQLException {
        String sql = "UPDATE locations SET client_id=?, vehicule_id=?, date_debut=?, " +
                     "date_fin=?, prix_total=?, statut=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, location.getClientId());
            ps.setInt(2, location.getVehiculeId());
            ps.setDate(3, Date.valueOf(location.getDateDebut()));
            ps.setDate(4, Date.valueOf(location.getDateFin()));
            ps.setBigDecimal(5, location.getPrixTotal());
            ps.setString(6, location.getStatut());
            ps.setInt(7, location.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateStatut(int id, String statut) throws SQLException {
        try (Connection conn = connectionProvider.getConnection()) {
            return updateStatut(conn, id, statut);
        }
    }

    @Override
    public boolean updateStatut(Connection conn, int id, String statut) throws SQLException {
        String sql = "UPDATE locations SET statut = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ---- Mapping --------------------------------------------------------

    private Location mapRow(ResultSet rs) throws SQLException {
        Location loc = new Location();
        loc.setId(rs.getInt("id"));
        loc.setClientId(rs.getInt("client_id"));
        loc.setVehiculeId(rs.getInt("vehicule_id"));
        Date d = rs.getDate("date_debut"); if (d != null) loc.setDateDebut(d.toLocalDate());
        Date f = rs.getDate("date_fin");   if (f != null) loc.setDateFin(f.toLocalDate());
        loc.setPrixTotal(rs.getBigDecimal("prix_total"));
        loc.setStatut(rs.getString("statut"));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) loc.setDateCreation(ts.toLocalDateTime());
        loc.setClientNom(rs.getString("client_nom"));
        loc.setVehiculeModele(rs.getString("vehicule_modele"));
        loc.setVehiculeImmatriculation(rs.getString("vehicule_immatriculation"));
        loc.setPrixJournalier(rs.getBigDecimal("prix_journalier"));
        return loc;
    }
}
