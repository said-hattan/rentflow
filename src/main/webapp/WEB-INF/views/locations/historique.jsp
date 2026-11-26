<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"  %>
<%@ taglib prefix="fn"  uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Historique des locations — RentFlow</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/locations.css">
</head>
<body>
<div class="container">
    <h1>Historique des locations</h1>

    <c:if test="${not empty erreur}">
        <div class="alert alert-error"><c:out value="${erreur}"/></div>
    </c:if>

    <%-- Formulaire de filtres --%>
    <form method="get" action="${pageContext.request.contextPath}/front" class="filter-form">
        <input type="hidden" name="action" value="historiqueLocations">
        <div class="filter-row">
            <div class="form-group">
                <label for="filtreClient">Client</label>
                <select id="filtreClient" name="clientId">
                    <option value="">Tous les clients</option>
                    <c:forEach var="c" items="${clients}">
                        <option value="${c.id}" ${filtreClientId == c.id ? 'selected' : ''}>
                            <c:out value="${c.nomComplet}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="filtreVehicule">Véhicule</label>
                <select id="filtreVehicule" name="vehiculeId">
                    <option value="">Tous les véhicules</option>
                    <c:forEach var="v" items="${vehicules}">
                        <option value="${v.id}" ${filtreVehiculeId == v.id ? 'selected' : ''}>
                            <c:out value="${v.libelle}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="filtreStatut">Statut</label>
                <select id="filtreStatut" name="statut">
                    <option value="">Tous les statuts</option>
                    <option value="EN_ATTENTE" ${filtreStatut == 'EN_ATTENTE' ? 'selected' : ''}>En attente</option>
                    <option value="CONFIRMEE"  ${filtreStatut == 'CONFIRMEE'  ? 'selected' : ''}>Confirmée</option>
                    <option value="TERMINEE"   ${filtreStatut == 'TERMINEE'   ? 'selected' : ''}>Terminée</option>
                    <option value="ANNULEE"    ${filtreStatut == 'ANNULEE'    ? 'selected' : ''}>Annulée</option>
                </select>
            </div>
            <div class="form-group filter-actions">
                <button type="submit" class="btn btn-primary">Filtrer</button>
                <a href="${pageContext.request.contextPath}/front?action=historiqueLocations"
                   class="btn btn-secondary">Réinitialiser</a>
            </div>
        </div>
    </form>

    <%-- Tableau de résultats --%>
    <c:choose>
        <c:when test="${empty locations}">
            <p class="empty-state">Aucune location trouvée pour ces critères.</p>
        </c:when>
        <c:otherwise>
            <p class="result-count"><strong>${locations.size()}</strong> location(s) trouvée(s)</p>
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
                        <th>Créée le</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="loc" items="${locations}">
                    <tr class="row-statut-${fn:toLowerCase(loc.statut)}">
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
                        <td><fmt:formatDate value="${loc.dateCreation}" pattern="dd/MM/yyyy HH:mm" type="both"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <div class="page-footer">
        <a href="${pageContext.request.contextPath}/front?action=listerLocations">← Retour aux locations</a>
    </div>
</div>
</body>
</html>
