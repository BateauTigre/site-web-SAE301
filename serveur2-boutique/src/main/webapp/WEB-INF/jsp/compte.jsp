<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Espace client : points de fidélité, historique des commandes, dons, coordonnées et droit à l'oubli. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Mon compte"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Bonjour <c:out value="${client.prenom}"/></h1>

<dl class="chiffres">
    <div>
        <dt>Points de fidélité</dt>
        <dd>${client.pointsFidelite}</dd>
    </div>
    <div>
        <dt>Commandes</dt>
        <dd>${fn:length(commandes)}</dd>
    </div>
    <div>
        <dt>Dons</dt>
        <dd>${fn:length(dons)}</dd>
    </div>
</dl>

<section class="carton" aria-labelledby="titre-points">
    <h2 id="titre-points">Vos points</h2>
    <c:choose>
        <c:when test="${client.pointsFidelite >= palier2}">
            <p>Vous pouvez utiliser ${palier2} points pour <fmt:formatNumber value="${reduction2}" type="currency" currencyCode="EUR"/>
                de réduction (ou ${palier1} points pour <fmt:formatNumber value="${reduction1}" type="currency" currencyCode="EUR"/>) à votre prochaine commande.</p>
        </c:when>
        <c:when test="${client.pointsFidelite >= palier1}">
            <p>Vous pouvez utiliser ${palier1} points pour <fmt:formatNumber value="${reduction1}" type="currency" currencyCode="EUR"/>
                de réduction. Encore ${palier2 - client.pointsFidelite} points pour le palier à
                <fmt:formatNumber value="${reduction2}" type="currency" currencyCode="EUR"/>.</p>
        </c:when>
        <c:otherwise>
            <p>Encore ${palier1 - client.pointsFidelite} points avant votre première réduction de
                <fmt:formatNumber value="${reduction1}" type="currency" currencyCode="EUR"/>.</p>
        </c:otherwise>
    </c:choose>
    <div class="jauge" role="img" aria-label="${client.pointsFidelite} points sur ${palier2}">
        <span style="width: ${client.pointsFidelite >= palier2 ? 100 : client.pointsFidelite * 100 / palier2}%"></span>
    </div>
    <p>10 points par euro payé (montant arrondi à l'euro supérieur) ; les dons de jeux rapportent aussi des points.</p>
</section>

<section aria-labelledby="titre-commandes">
    <div class="entete-section">
        <h2 id="titre-commandes">Historique des commandes</h2>
    </div>
    <c:choose>
        <c:when test="${empty commandes}">
            <div class="vide">
                <p>Vous n'avez pas encore passé de commande.</p>
                <a class="bouton bouton-secondaire" href="${ctx}/catalogue">Découvrir le catalogue</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="tableau-conteneur">
                <table>
                    <caption class="visuellement-cache">Vos commandes</caption>
                    <thead>
                    <tr>
                        <th scope="col">Numéro</th>
                        <th scope="col">Date</th>
                        <th scope="col">Statut</th>
                        <th scope="col" class="nombre">Montant</th>
                        <th scope="col"><span class="visuellement-cache">Actions</span></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${commandes}" var="commande">
                        <tr>
                            <th scope="row"><c:out value="${commande.numero}"/></th>
                            <td>${commande.dateTexte}</td>
                            <td><%@ include file="/WEB-INF/jsp/fragments/statut-commande.jspf" %></td>
                            <td class="nombre"><fmt:formatNumber value="${commande.montantTotal}" type="currency" currencyCode="EUR"/></td>
                            <td>
                                <div class="actions">
                                    <c:choose>
                                        <c:when test="${commande.statut == 'EN_COURS'}">
                                            <a href="${ctx}/commande/${commande.numero}/paiement">Payer</a>
                                        </c:when>
                                        <c:otherwise>
                                            <a href="${ctx}/compte/commandes/${commande.numero}">Facture<span class="visuellement-cache"> ${commande.numero}</span></a>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section aria-labelledby="titre-dons">
    <div class="entete-section">
        <h2 id="titre-dons">Vos dons</h2>
        <a href="${ctx}/dons/nouveau">Donner un jeu</a>
    </div>
    <c:choose>
        <c:when test="${empty dons}">
            <p>Aucun don pour l'instant.</p>
        </c:when>
        <c:otherwise>
            <p><a href="${ctx}/dons">Suivre vos ${fn:length(dons)} dons</a></p>
        </c:otherwise>
    </c:choose>
</section>

<div class="deux-colonnes marge-haut">
    <form class="carton" method="post" action="${ctx}/compte/coordonnees">
        <h2>Vos coordonnées</h2>
        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
        <p>Adresse e-mail : <strong><c:out value="${client.login}"/></strong><br>
            Inscrit le ${client.dateInscriptionTexte} ; consentement donné le ${client.dateConsentementTexte}.</p>
        <div class="champ">
            <label for="adresse">Adresse de livraison</label>
            <input type="text" id="adresse" name="adresse" required maxlength="255" autocomplete="street-address"
                   value="<c:out value='${client.adresseLivraison}'/>">
        </div>
        <div class="champ">
            <label for="telephone">Téléphone (facultatif)</label>
            <input type="tel" id="telephone" name="telephone" maxlength="20" autocomplete="tel"
                   value="<c:out value='${client.telephone}'/>">
        </div>
        <button class="bouton" type="submit">Enregistrer</button>
    </form>

    <form class="carton zone-danger" method="post" action="${ctx}/compte/suppression">
        <h2>Supprimer mes données</h2>
        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
        <p>Droit à l'oubli (RGPD) : votre nom, adresse, téléphone et e-mail sont effacés et vous ne pourrez plus vous connecter.
            Vos commandes restent enregistrées sans données personnelles, pour la comptabilité de la boutique.
            Vos points sont perdus.</p>
        <div class="champ">
            <label for="motDePasseSuppression">Confirmez avec votre mot de passe</label>
            <input type="password" id="motDePasseSuppression" name="motDePasse" required autocomplete="current-password" maxlength="72">
        </div>
        <button class="bouton bouton-secondaire" type="submit">Supprimer définitivement mes données</button>
    </form>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
