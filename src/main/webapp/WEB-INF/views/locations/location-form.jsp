<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"  %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty location ? 'Nouvelle réservation' : 'Modifier la réservation'} — RentFlow</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/locations.css">
</head>
<body>
<div class="container">
    <h1>${empty location ? 'Nouvelle réservation' : 'Modifier la réservation #'.concat(location.id)}</h1>

    <c:if test="${not empty erreur}">
        <div class="alert alert-error"><c:out value="${erreur}"/></div>
    </c:if>

    <form method="post"
          action="${pageContext.request.contextPath}/front?action=${empty location ? 'ajouterLocation' : 'modifierLocation'}"
          id="locationForm" novalidate>

        <c:if test="${not empty location}">
            <input type="hidden" name="id" value="${location.id}">
        </c:if>

        <%-- Client --%>
        <div class="form-group">
            <label for="clientId">Client <span class="required">*</span></label>
            <select id="clientId" name="clientId" required>
                <option value="">— Sélectionnez un client —</option>
                <c:forEach var="c" items="${clients}">
                    <option value="${c.id}"
                        ${location.clientId == c.id ? 'selected' : ''}>
                        <c:out value="${c.nomComplet}"/> (<c:out value="${c.email}"/>)
                    </option>
                </c:forEach>
            </select>
        </div>

        <%-- Véhicule --%>
        <div class="form-group">
            <label for="vehiculeId">Véhicule <span class="required">*</span></label>
            <select id="vehiculeId" name="vehiculeId" required>
                <option value="">— Sélectionnez un véhicule —</option>
                <c:forEach var="v" items="${vehicules}">
                    <option value="${v.id}"
                            data-prix="${v.prixJournalier}"
                            ${location.vehiculeId == v.id ? 'selected' : ''}>
                        <c:out value="${v.libelle}"/> — <c:out value="${v.immatriculation}"/>
                        (<fmt:formatNumber value="${v.prixJournalier}" pattern="#,##0"/> MAD/jour)
                    </option>
                </c:forEach>
            </select>
        </div>

        <%-- Dates --%>
        <div class="form-row">
            <div class="form-group">
                <label for="dateDebut">Date de début <span class="required">*</span></label>
                <input type="date" id="dateDebut" name="dateDebut" required
                       value="${location.dateDebut}">
            </div>
            <div class="form-group">
                <label for="dateFin">Date de fin <span class="required">*</span></label>
                <input type="date" id="dateFin" name="dateFin" required
                       value="${location.dateFin}">
            </div>
        </div>

        <%-- Aperçu du prix (JS) — le serveur recalcule de toute façon --%>
        <div class="price-preview" id="pricePreview" style="display:none">
            <strong>Estimation :</strong>
            <span id="nbJoursDisplay">0</span> jour(s) ×
            <span id="prixJourDisplay">0</span> MAD/jour =
            <span id="prixTotalDisplay">0</span> MAD
            <small>(Le prix définitif est calculé côté serveur)</small>
        </div>

        <%-- Statut (modification uniquement) --%>
        <c:if test="${not empty location}">
            <div class="form-group">
                <label for="statut">Statut</label>
                <select id="statut" name="statut">
                    <option value="EN_ATTENTE"  ${location.statut == 'EN_ATTENTE'  ? 'selected' : ''}>En attente</option>
                    <option value="CONFIRMEE"   ${location.statut == 'CONFIRMEE'   ? 'selected' : ''}>Confirmée</option>
                    <option value="TERMINEE"    ${location.statut == 'TERMINEE'    ? 'selected' : ''}>Terminée</option>
                    <option value="ANNULEE"     ${location.statut == 'ANNULEE'     ? 'selected' : ''}>Annulée</option>
                </select>
            </div>
        </c:if>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">
                ${empty location ? 'Réserver' : 'Enregistrer les modifications'}
            </button>
            <a href="${pageContext.request.contextPath}/front?action=listerLocations"
               class="btn btn-secondary">Annuler</a>
        </div>
    </form>
</div>
<script src="${pageContext.request.contextPath}/assets/js/locations.js"></script>
</body>
</html>
