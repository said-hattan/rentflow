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
import java.util.Optional;

/**
 * GET  /front?action=modifierLocation&id=X  → formulaire pré-rempli
 * POST /front?action=modifierLocation        → traitement + PRG
 */
public class ModifierLocation implements Command {

    private final LocationService   locationService;
    private final ClientLookupDAO   clientLookupDAO;
    private final VehiculeLookupDAO vehiculeLookupDAO;

    public ModifierLocation(LocationService locationService,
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
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Optional<Location> opt = locationService.getLocationById(id);
                if (opt.isEmpty()) {
                    request.setAttribute("erreur", "Location introuvable.");
                    return "redirect:" + request.getContextPath() + "/front?action=listerLocations";
                }
                request.setAttribute("location",  opt.get());
                request.setAttribute("clients",   clientLookupDAO.findAll());
                request.setAttribute("vehicules", vehiculeLookupDAO.findAll());
            } catch (BusinessException | NumberFormatException e) {
                request.setAttribute("erreur", "Identifiant invalide.");
            } catch (SQLException e) {
                request.setAttribute("erreur", "Erreur de chargement : " + e.getMessage());
            }
            return "/WEB-INF/views/locations/location-form.jsp";
        }

        // POST
        try {
            Location location = parseForm(request);
            locationService.modifierLocation(location);
            return "redirect:" + request.getContextPath() + "/front?action=listerLocations&msg=modif_ok";
        } catch (BusinessException e) {
            request.setAttribute("erreur", e.getMessage());
            chargerListes(request);
            return "/WEB-INF/views/locations/location-form.jsp";
        }
    }

    private Location parseForm(HttpServletRequest request) {
        Location loc = new Location();
        try { loc.setId(Integer.parseInt(request.getParameter("id"))); }
        catch (NumberFormatException e) { throw new BusinessException("Identifiant invalide."); }
        try { loc.setClientId(Integer.parseInt(request.getParameter("clientId"))); }
        catch (NumberFormatException e) { throw new BusinessException("Client invalide."); }
        try { loc.setVehiculeId(Integer.parseInt(request.getParameter("vehiculeId"))); }
        catch (NumberFormatException e) { throw new BusinessException("Véhicule invalide."); }
        try { loc.setDateDebut(LocalDate.parse(request.getParameter("dateDebut"))); }
        catch (DateTimeParseException | NullPointerException e) { throw new BusinessException("Date de début invalide."); }
        try { loc.setDateFin(LocalDate.parse(request.getParameter("dateFin"))); }
        catch (DateTimeParseException | NullPointerException e) { throw new BusinessException("Date de fin invalide."); }
        String statut = request.getParameter("statut");
        if (statut != null && !statut.isBlank()) loc.setStatut(statut.trim());
        return loc;
    }

    private void chargerListes(HttpServletRequest request) {
        try {
            request.setAttribute("clients",   clientLookupDAO.findAll());
            request.setAttribute("vehicules", vehiculeLookupDAO.findAll());
        } catch (SQLException e) {
            request.setAttribute("erreur", "Erreur de chargement : " + e.getMessage());
        }
    }
}
