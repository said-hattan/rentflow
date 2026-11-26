package ma.rentflow.command;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.integration.ClientLookupDAO;
import ma.rentflow.integration.VehiculeLookupDAO;
import ma.rentflow.service.LocationService;

import java.io.IOException;
import java.sql.SQLException;

/**
 * GET /front?action=historiqueLocations[&clientId=X][&vehiculeId=Y][&statut=Z]
 * Affiche l'historique filtrable des locations.
 */
public class HistoriqueLocations implements Command {

    private final LocationService   locationService;
    private final ClientLookupDAO   clientLookupDAO;
    private final VehiculeLookupDAO vehiculeLookupDAO;

    public HistoriqueLocations(LocationService locationService,
                               ClientLookupDAO clientLookupDAO,
                               VehiculeLookupDAO vehiculeLookupDAO) {
        this.locationService   = locationService;
        this.clientLookupDAO   = clientLookupDAO;
        this.vehiculeLookupDAO = vehiculeLookupDAO;
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer clientId   = parseIntParam(request, "clientId");
        Integer vehiculeId = parseIntParam(request, "vehiculeId");
        String  statut     = request.getParameter("statut");
        if (statut != null && statut.isBlank()) statut = null;

        try {
            request.setAttribute("locations",
                    locationService.getHistoriqueByFilters(clientId, vehiculeId, statut));
            request.setAttribute("clients",        clientLookupDAO.findAll());
            request.setAttribute("vehicules",      vehiculeLookupDAO.findAll());
            request.setAttribute("statutsValides", ma.rentflow.model.Location.STATUTS_VALIDES);
            // Remonter les filtres sélectionnés pour pré-remplir le formulaire
            request.setAttribute("filtreClientId",   clientId);
            request.setAttribute("filtreVehiculeId", vehiculeId);
            request.setAttribute("filtreStatut",     statut);
        } catch (BusinessException e) {
            request.setAttribute("erreur", e.getMessage());
        } catch (SQLException e) {
            request.setAttribute("erreur", "Erreur de chargement des filtres : " + e.getMessage());
        }
        return "/WEB-INF/views/locations/historique.jsp";
    }

    private Integer parseIntParam(HttpServletRequest request, String name) {
        String v = request.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try { return Integer.parseInt(v.trim()); }
        catch (NumberFormatException e) { return null; }
    }
}
