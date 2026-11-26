<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"  %>
<%@ taglib prefix="fn"  uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Locations — RentFlow</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/locations.css">
</head>
<body>
<div class="container">
    <div class="page-header">
        <h1>Gestion des locations</h1>
        <a href="${pageContext.request.contextPath}/front?action=ajouterLocation" class="btn btn-primary">
            + Nouvelle réservation
        </a>
    </div>

    <%-- Messages flash --%>
    <c:if test="${not empty param.msg}">
        <div class="alert alert-success">
            <c:choose>
                <c:when test="${param.msg == 'reservation_ok'}">Réservation créée avec succès.</c:when>
                <c:when test="${param.msg == 'modif_ok'}">Réservation modifiée avec succès.</c:when>
                <c:when test="${param.msg == 'annulation_ok'}">Réservation annulée.</c:when>
                <c:otherwise><c:out value="${param.msg}"/></c:otherwise>
            </c:choose>
        </div>
    </c:if>
    <c:if test="${not empty param.erreur}">
        <div class="alert alert-error"><c:out value="${param.erreur}"/></div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-error"><c:out value="${erreur}"/></div>
    </c:if>

    <c:choose>
        <c:when test="${empty locations}">
            <p class="empty-state">Aucune location enregistrée.</p>
        </c:when>
        <c:otherwise>
            <table class="table">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Client</th>
                        <th>Véhicule</th>
                        <th>Immatriculation</th>
                        <th>Début</th>
                        <th>Fin</th>
                        <th>Jours</th>
                        <th>Prix total (MAD)</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="loc" items="${locations}">
                    <tr>
                        <td><c:out value="${loc.id}"/></td>
                        <td><c:out value="${loc.clientNom}"/></td>
                        <td><c:out value="${loc.vehiculeModele}"/></td>
                        <td><c:out value="${loc.vehiculeImmatriculation}"/></td>
                        <td><fmt:formatDate value="${loc.dateDebut}" pattern="dd/MM/yyyy" type="date"/></td>
                        <td><fmt:formatDate value="${loc.dateFin}"   pattern="dd/MM/yyyy" type="date"/></td>
                        <td><c:out value="${loc.nbJours}"/></td>
                        <td><fmt:formatNumber value="${loc.prixTotal}" pattern="#,##0.00"/></td>
                        <td>
                            <span class="badge badge-${fn:toLowerCase(loc.statut)}">
                                <c:out value="${loc.statut}"/>
                            </span>
                        </td>
                        <td class="actions">
                            <a href="${pageContext.request.contextPath}/front?action=modifierLocation&id=${loc.id}"
                               class="btn btn-sm btn-secondary">Modifier</a>
                            <c:if test="${loc.statut != 'ANNULEE' && loc.statut != 'TERMINEE'}">
                                <form method="post"
                                      action="${pageContext.request.contextPath}/front?action=annulerLocation"
                                      style="display:inline"
                                      onsubmit="return confirm('Annuler cette réservation ?');">
                                    <input type="hidden" name="id" value="${loc.id}">
                                    <button type="submit" class="btn btn-sm btn-danger">Annuler</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <div class="page-footer">
        <a href="${pageContext.request.contextPath}/front?action=historiqueLocations">
            Voir l'historique complet →
        </a>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/locations.js"></script>
</body>
</html>
