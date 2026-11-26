package ma.rentflow.command;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.service.LocationService;

import java.io.IOException;

/**
 * POST /front?action=annulerLocation&id=X  → annulation + PRG
 * Accepte uniquement POST pour éviter l'annulation accidentelle via un lien.
 */
public class AnnulerLocation implements Command {

    private final LocationService locationService;

    public AnnulerLocation(LocationService locationService) {
        this.locationService = locationService;
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            locationService.annulerLocation(id);
            return "redirect:" + request.getContextPath() + "/front?action=listerLocations&msg=annulation_ok";
        } catch (NumberFormatException e) {
            return "redirect:" + request.getContextPath() + "/front?action=listerLocations&erreur=id_invalide";
        } catch (BusinessException e) {
            return "redirect:" + request.getContextPath()
                    + "/front?action=listerLocations&erreur=" + encode(e.getMessage());
        }
    }

    private String encode(String s) {
        try {
            return java.net.URLEncoder.encode(s, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            return s;
        }
    }
}
