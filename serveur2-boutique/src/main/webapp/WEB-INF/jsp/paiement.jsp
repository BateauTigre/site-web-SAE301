<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Paiement SIMULÉ : aucune donnée bancaire n'est demandée (projet pédagogique). --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Paiement"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Paiement de la commande <c:out value="${commande.numero}"/></h1>
<p>Vos jeux sont réservés. Vérifiez le détail puis confirmez le paiement.</p>

<%@ include file="/WEB-INF/jsp/fragments/lignes-commande.jspf" %>

<div class="deux-colonnes marge-haut">
    <div>
        <p><strong>Livraison :</strong> <c:out value="${commande.adresseLivraison}"/></p>
        <p>Points gagnés à la confirmation : <strong>${pointsAGagner}</strong>.</p>
    </div>
    <div class="carton carton-kraft">
        <h2>Paiement simulé</h2>
        <p>Ce site est un projet étudiant : aucun paiement réel n'est effectué et aucune carte n'est demandée.</p>
        <div class="actions">
            <form method="post" action="${ctx}/commande/${commande.numero}/paiement">
                <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                <button class="bouton" type="submit">Confirmer le paiement de
                    <fmt:formatNumber value="${commande.montantTotal}" type="currency" currencyCode="EUR"/></button>
            </form>
            <form method="post" action="${ctx}/commande/${commande.numero}/annulation">
                <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                <button class="bouton bouton-discret" type="submit">Annuler la commande</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
