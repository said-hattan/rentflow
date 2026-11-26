package ma.rentflow.service;

import ma.rentflow.dao.impl.InMemoryLocationDAO;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.integration.ClientInfo;
import ma.rentflow.integration.ClientLookupDAO;
import ma.rentflow.integration.DBConnectionProvider;
import ma.rentflow.integration.VehiculeInfo;
import ma.rentflow.integration.VehiculeLookupDAO;
import ma.rentflow.model.Location;
import ma.rentflow.service.impl.LocationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires de {@link LocationServiceImpl} sans base de données réelle.
 * Couvre : réservation normale + calcul du prix, chevauchement, période invalide,
 * et libération de disponibilité après annulation.
 */
class LocationServiceTest {

    private LocationService service;

    @BeforeEach
    void setUp() {
        InMemoryLocationDAO dao = new InMemoryLocationDAO();

        ClientLookupDAO clientDAO = new ClientLookupDAO() {
            private final ClientInfo client = new ClientInfo(1, "Alami", "Sara", "0600000001", "sara@rentflow.ma");

            @Override
            public Optional<ClientInfo> findById(int id) {
                return id == 1 ? Optional.of(client) : Optional.empty();
            }

            @Override
            public List<ClientInfo> findAll() {
                return List.of(client);
            }
        };

        VehiculeLookupDAO vehiculeDAO = new VehiculeLookupDAO() {
            private final VehiculeInfo vehicule = new VehiculeInfo(
                    1, "Dacia", "Duster", "12345-A-1", new BigDecimal("300.00"), true);

            @Override
            public Optional<VehiculeInfo> findById(int id) {
                return id == 1 ? Optional.of(vehicule) : Optional.empty();
            }

            @Override
            public List<VehiculeInfo> findAll() {
                return List.of(vehicule);
            }

            @Override
            public List<VehiculeInfo> findDisponibles() {
                return List.of(vehicule);
            }
        };

        DBConnectionProvider noOpConnectionProvider = () -> (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("isClosed".equals(method.getName())) return false;
                    return null;
                }
        );

        service = new LocationServiceImpl(dao, clientDAO, vehiculeDAO, noOpConnectionProvider);
    }

    @Test
    void testReservationNormaleEtCalculPrixServeur() {
        Location loc = new Location();
        loc.setClientId(1);
        loc.setVehiculeId(1);
        loc.setDateDebut(LocalDate.of(2026, 12, 1));
        loc.setDateFin(LocalDate.of(2026, 12, 5)); // 4 jours * 300 DH = 1200 DH
        loc.setPrixTotal(new BigDecimal("1.00"));   // Valeur falsifiée ignorée par le serveur

        Location created = service.creerLocation(loc);

        assertTrue(created.getId() > 0);
        assertEquals(Location.STATUT_EN_ATTENTE, created.getStatut());
        assertEquals(0, new BigDecimal("1200.00").compareTo(created.getPrixTotal()));
    }

    @Test
    void testChevauchementInterdit() {
        Location first = new Location();
        first.setClientId(1);
        first.setVehiculeId(1);
        first.setDateDebut(LocalDate.of(2026, 12, 1));
        first.setDateFin(LocalDate.of(2026, 12, 5));
        service.creerLocation(first);

        Location overlapping = new Location();
        overlapping.setClientId(1);
        overlapping.setVehiculeId(1);
        overlapping.setDateDebut(LocalDate.of(2026, 12, 3));
        overlapping.setDateFin(LocalDate.of(2026, 12, 7));

        assertThrows(BusinessException.class, () -> service.creerLocation(overlapping));
    }

    @Test
    void testPeriodeInvalide() {
        Location sameDay = new Location();
        sameDay.setClientId(1);
        sameDay.setVehiculeId(1);
        sameDay.setDateDebut(LocalDate.of(2026, 12, 5));
        sameDay.setDateFin(LocalDate.of(2026, 12, 5));

        assertThrows(BusinessException.class, () -> service.creerLocation(sameDay));

        Location reversed = new Location();
        reversed.setClientId(1);
        reversed.setVehiculeId(1);
        reversed.setDateDebut(LocalDate.of(2026, 12, 10));
        reversed.setDateFin(LocalDate.of(2026, 12, 5));

        assertThrows(BusinessException.class, () -> service.creerLocation(reversed));
    }

    @Test
    void testReservationAnnuleeNeBloquePlus() {
        Location first = new Location();
        first.setClientId(1);
        first.setVehiculeId(1);
        first.setDateDebut(LocalDate.of(2026, 12, 1));
        first.setDateFin(LocalDate.of(2026, 12, 5));
        Location created = service.creerLocation(first);

        service.annulerLocation(created.getId());

        Location second = new Location();
        second.setClientId(1);
        second.setVehiculeId(1);
        second.setDateDebut(LocalDate.of(2026, 12, 1));
        second.setDateFin(LocalDate.of(2026, 12, 5));

        Location rebooked = service.creerLocation(second);
        assertTrue(rebooked.getId() > created.getId());
        assertEquals(Location.STATUT_EN_ATTENTE, rebooked.getStatut());
    }
}
