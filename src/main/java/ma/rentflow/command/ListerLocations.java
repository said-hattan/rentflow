package ma.rentflow.command;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.service.LocationService;

import java.io.IOException;

/**
 * Affiche toutes les locations (vue admin).
 * URL : /front?action=listerLocations
 */
public class ListerLocations implements Command {

    private final LocationService locationService;

    public ListerLocations(LocationService locationService) {
        this.locationService = locationService;
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("locations", locationService.listerLocations());
        } catch (BusinessException e) {
            request.setAttribute("erreur", e.getMessage());
        }
        return "/WEB-INF/views/locations/locations.jsp";
    }
}
