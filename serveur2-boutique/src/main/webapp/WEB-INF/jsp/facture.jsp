<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Facture d'une commande du client connecté (imprimable : le CSS d'impression masque la navigation). --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Facture ${commande.numero}"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<p class="fil"><a href="${ctx}/compte">Mon compte</a> / Commande <c:out value="${commande.numero}"/></p>

<div class="carton">
    <div class="entete-section sans-marge">
        <h1>Facture <c:out value="${commande.numero}"/></h1>
        <%@ include file="/WEB-INF/jsp/fragments/statut-commande.jspf" %>
    </div>
    <div class="deux-colonnes">
        <p><strong>La Ludothèque</strong><br>Boutique de jeux de société (projet SAE 3.01)<br>IUT de Nantes</p>
        <p><strong>Client :</strong> <c:out value="${commande.client.nomAffiche}"/><br>
            <strong>Livraison :</strong> <c:out value="${empty commande.adresseLivraison ? 'adresse supprimée' : commande.adresseLivraison}"/><br>
            <strong>Date :</strong> ${commande.dateTexte}</p>
    </div>
    <%@ include file="/WEB-INF/jsp/fragments/lignes-commande.jspf" %>
    <p class="marge-haut">Points gagnés avec cette commande : ${commande.pointsGagnes}.
        Prix TTC ; paiement simulé dans le cadre d'un projet pédagogique.</p>
    <div class="actions">
        <a class="bouton bouton-secondaire" href="${ctx}/compte">Retour à mon compte</a>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
