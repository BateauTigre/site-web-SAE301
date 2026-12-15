<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Validation de la commande : adresse de livraison et palier de points facultatif.
     Le bouton déclenche la réservation du stock sur le serveur 1. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Valider la commande"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>
<c:set var="panier" value="${sessionScope.panier}"/>

<p class="fil"><a href="${ctx}/panier">Panier</a> / Validation</p>
<h1>Valider la commande</h1>

<c:if test="${not empty messageCommande}">
    <div class="message message-erreur" role="alert">
        <svg class="icone" aria-hidden="true"><use href="#i-alerte"/></svg>
        <p><c:out value="${messageCommande}"/></p>
    </div>
</c:if>

<div class="deux-colonnes">
    <form class="carton" method="post" action="${ctx}/commande/validation">
        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
        <div class="champ">
            <label for="adresse">Adresse de livraison</label>
            <input type="text" id="adresse" name="adresse" required maxlength="255" autocomplete="street-address"
                   value="<c:out value='${adresse}'/>">
        </div>

        <fieldset class="choix">
            <legend>Points de fidélité : vous avez ${client.pointsFidelite} points</legend>
            <label class="case"><input type="radio" name="palier" value="0" checked> Ne pas utiliser de points</label>
            <label class="case">
                <input type="radio" name="palier" value="${palier1}" ${palier1Possible ? '' : 'disabled'}>
                <span>${palier1} points pour <fmt:formatNumber value="${reduction1}" type="currency" currencyCode="EUR"/> de réduction
                    <c:if test="${not palier1Possible}">(pas assez de points ou panier trop petit)</c:if></span>
            </label>
            <label class="case">
                <input type="radio" name="palier" value="${palier2}" ${palier2Possible ? '' : 'disabled'}>
                <span>${palier2} points pour <fmt:formatNumber value="${reduction2}" type="currency" currencyCode="EUR"/> de réduction
                    <c:if test="${not palier2Possible}">(pas assez de points ou panier trop petit)</c:if></span>
            </label>
        </fieldset>

        <p>En validant, les jeux sont réservés pour vous. Vous passerez ensuite au paiement.</p>
        <div class="actions">
            <button class="bouton" type="submit">Réserver et passer au paiement</button>
            <a href="${ctx}/panier">Modifier le panier</a>
        </div>
    </form>

    <div class="carton carton-kraft">
        <h2>Votre panier</h2>
        <ul>
            <c:forEach items="${panier.lignes}" var="ligne">
                <li>${ligne.quantite} × <c:out value="${ligne.titre}"/> :
                    <fmt:formatNumber value="${ligne.sousTotal}" type="currency" currencyCode="EUR"/></li>
            </c:forEach>
        </ul>
        <p><strong>Total avant réduction : <fmt:formatNumber value="${panier.total}" type="currency" currencyCode="EUR"/></strong></p>
        <p>Points gagnés une fois la commande payée : environ ${pointsEstimes} (10 points par euro payé, arrondi à l'euro supérieur).</p>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
