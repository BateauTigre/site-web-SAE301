<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Accueil administrateur : tâches à traiter, alertes de stock (Observer du serveur 1) et seuil d'alerte. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Administration"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Administration</h1>

<dl class="chiffres">
    <div><dt>Commandes à expédier</dt><dd>${commandesAExpedier}</dd><a href="${ctx}/admin/commandes">Voir les commandes</a></div>
    <div><dt>Commandes non payées</dt><dd>${commandesAPayer}</dd></div>
    <div><dt>Colis de dons attendus</dt><dd>${donsARecevoir}</dd><a href="${ctx}/admin/dons">Voir les dons</a></div>
    <div><dt>Dons à contrôler</dt><dd>${donsAControler}</dd></div>
</dl>

<c:choose>
    <c:when test="${not empty catalogueIndisponible}">
        <div class="message message-erreur" role="alert">
            <svg class="icone" aria-hidden="true"><use href="#i-alerte"/></svg>
            <p><c:out value="${catalogueIndisponible}"/></p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="deux-colonnes">
            <section class="carton" aria-labelledby="titre-alertes">
                <h2 id="titre-alertes">Alertes de stock</h2>
                <c:choose>
                    <c:when test="${empty alertes.notifications}">
                        <p>Aucune alerte : tous les jeux sont au-dessus du seuil.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="liste-alertes">
                            <c:forEach items="${alertes.notifications}" var="n">
                                <li class="${n.lue ? 'lue' : ''}">
                                    <span>
                                        <c:if test="${not n.lue}"><strong>Nouveau : </strong></c:if>
                                        <c:out value="${n.message}"/><br>
                                        <small>${n.dateTexte()}</small>
                                    </span>
                                    <span class="actions">
                                        <c:if test="${not empty n.idJeu}">
                                            <a href="${ctx}/admin/jeux#jeu-${n.idJeu}">Réapprovisionner</a>
                                        </c:if>
                                        <c:if test="${not n.lue}">
                                            <form method="post" action="${ctx}/admin/alertes/${n.id}/lue">
                                                <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                                                <button class="bouton bouton-discret" type="submit">Marquer comme lue</button>
                                            </form>
                                        </c:if>
                                    </span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>

            <form class="carton carton-kraft" method="post" action="${ctx}/admin/alertes/seuil">
                <h2>Seuil d'alerte</h2>
                <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                <p>Une alerte est créée (et un e-mail simulé est écrit dans le journal du serveur catalogue)
                    quand le stock d'un jeu passe sous ce seuil.</p>
                <div class="champ">
                    <label for="seuil">Seuil (exemplaires)</label>
                    <input type="number" id="seuil" name="seuil" min="0" max="1000" required value="${alertes.seuil}" inputmode="numeric">
                </div>
                <button class="bouton" type="submit">Enregistrer le seuil</button>
            </form>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
