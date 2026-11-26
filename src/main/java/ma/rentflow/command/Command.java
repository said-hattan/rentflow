package ma.rentflow.command;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Interface du pattern Front Controller + Command.
 * Chaque commande retourne :
 *  - un chemin JSP relatif au dossier WEB-INF/views (pour RequestDispatcher.forward)
 *  - ou "redirect:<url>" pour un redirect PRG (Post/Redirect/Get)
 */
public interface Command {
    String execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException;
}
