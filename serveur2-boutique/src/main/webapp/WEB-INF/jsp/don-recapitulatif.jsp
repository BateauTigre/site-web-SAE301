<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Récapitulatif d'une fiche de don avec l'étiquette de suivi à coller sur le colis (étape 2). --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Fiche de don"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<p class="fil"><a href="${ctx}/dons">Mes dons</a> / <c:out value="${don.titreJeu}"/></p>

<div class="deux-colonnes">
    <div class="carton">
        <div class="entete-section sans-marge">
            <h1><c:out value="${don.titreJeu}"/></h1>
            <%@ include file="/WEB-INF/jsp/fragments/statut-don.jspf" %>
        </div>
        <dl class="caracteristiques">
            <div><dt>Déposé le</dt><dd>${don.dateDepotTexte}</dd></div>
            <div><dt>État estimé</dt><dd><c:out value="${don.etatJeuDon.libelle}"/></dd></div>
            <div><dt>Complet</dt><dd>${don.estComplet ? 'Oui' : 'Non'}</dd></div>
            <c:if test="${not empty don.editeur}"><div><dt>Éditeur</dt><dd><c:out value="${don.editeur}"/></dd></div></c:if>
            <c:if test="${not empty don.prixAchat}"><div><dt>Prix d'achat</dt><dd><fmt:formatNumber value="${don.prixAchat}" type="currency" currencyCode="EUR"/></dd></div></c:if>
            <c:if test="${don.statut == 'VALIDE'}"><div><dt>Points crédités</dt><dd>${don.contrepartie}</dd></div></c:if>
        </dl>
        <c:if test="${not empty don.piecesManquantes}">
            <p><strong>Pièces manquantes :</strong> <c:out value="${don.piecesManquantes}"/></p>
        </c:if>
        <c:if test="${not empty don.informationsComplementaires}">
            <p><c:out value="${don.informationsComplementaires}"/></p>
        </c:if>
        <c:if test="${not empty don.nomsImages}">
            <div class="photos">
                <c:forEach items="${don.nomsImages}" var="nom" varStatus="etat">
                    <img src="${ctx}/dons/${don.idDon}/photos/${nom}" alt="Photo ${etat.count} du jeu donné" width="128" height="128">
                </c:forEach>
            </div>
        </c:if>
    </div>

    <div class="carton carton-kraft">
        <h2>Étiquette de suivi</h2>
        <p>Imprimez cette étiquette (ou recopiez le code) et collez-la sur le colis.</p>
        <p class="etiquette-colis"><svg class="icone" aria-hidden="true"><use href="#i-colis"/></svg> <c:out value="${don.etiquetteSuivi}"/></p>
        <p class="marge-haut">Adresse d'envoi : La Ludothèque, service des dons (adresse fictive, projet étudiant).</p>
        <div class="actions">
            <a class="bouton bouton-secondaire" href="${ctx}/dons">Voir tous mes dons</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
