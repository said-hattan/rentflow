package ma.rentflow.command;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.integration.ClientLookupDAO;
import ma.rentflow.integration.VehiculeLookupDAO;
import ma.rentflow.model.Location;
import ma.rentflow.service.LocationService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * GET  /front?action=ajouterLocation        → formulaire vide
 * POST /front?action=ajouterLocation        → traitement + PRG
 */
public class AjouterLocation implements Command {

    private final LocationService   locationService;
    private final ClientLookupDAO   clientLookupDAO;
    private final VehiculeLookupDAO vehiculeLookupDAO;

    public AjouterLocation(LocationService locationService,
                           ClientLookupDAO clientLookupDAO,
                           VehiculeLookupDAO vehiculeLookupDAO) {
        this.locationService   = locationService;
        this.clientLookupDAO   = clientLookupDAO;
        this.vehiculeLookupDAO = vehiculeLookupDAO;
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            chargerListes(request);
            return "/WEB-INF/views/locations/location-form.jsp";
        }

        // POST — traitement du formulaire
        try {
            Location location = parseForm(request);
            locationService.creerLocation(location);
            // PRG : redirection pour éviter le double-submit
            return "redirect:" + request.getContextPath() + "/front?action=listerLocations&msg=reservation_ok";
        } catch (BusinessException e) {
            request.setAttribute("erreur", e.getMessage());
            chargerListes(request);
            return "/WEB-INF/views/locations/location-form.jsp";
        }
    }

    private Location parseForm(HttpServletRequest request) {
        Location loc = new Location();
        try {
            loc.setClientId(Integer.parseInt(request.getParameter("clientId")));
        } catch (NumberFormatException e) {
            throw new BusinessException("Client invalide.");
        }
        try {
            loc.setVehiculeId(Integer.parseInt(request.getParameter("vehiculeId")));
        } catch (NumberFormatException e) {
            throw new BusinessException("Véhicule invalide.");
        }
        try {
            loc.setDateDebut(LocalDate.parse(request.getParameter("dateDebut")));
        } catch (DateTimeParseException | NullPointerException e) {
            throw new BusinessException("Date de début invalide (format attendu : AAAA-MM-JJ).");
        }
        try {
            loc.setDateFin(LocalDate.parse(request.getParameter("dateFin")));
        } catch (DateTimeParseException | NullPointerException e) {
            throw new BusinessException("Date de fin invalide (format attendu : AAAA-MM-JJ).");
        }
        // prixTotal ignoré — recalculé côté serveur dans LocationServiceImpl
        loc.setStatut(Location.STATUT_EN_ATTENTE);
        return loc;
    }

    private void chargerListes(HttpServletRequest request) {
        try {
            request.setAttribute("clients",   clientLookupDAO.findAll());
            request.setAttribute("vehicules", vehiculeLookupDAO.findDisponibles());
        } catch (SQLException e) {
            request.setAttribute("erreur", "Erreur de chargement des données : " + e.getMessage());
        }
    }
}
