<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Panier (stocké dans la session HTTP) : modification des quantités, total, passage à la commande. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Votre panier"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>
<c:set var="panier" value="${sessionScope.panier}"/>

<h1>Votre panier</h1>

<c:choose>
    <c:when test="${empty panier or panier.vide}">
        <div class="vide">
            <h2>Votre panier est vide</h2>
            <p>Ajoutez des jeux depuis le catalogue : le panier est gardé pendant votre visite, même sans compte.</p>
            <a class="bouton" href="${ctx}/catalogue">Parcourir le catalogue</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="tableau-conteneur">
            <table>
                <caption class="visuellement-cache">Jeux du panier</caption>
                <thead>
                <tr>
                    <th scope="col">Jeu</th>
                    <th scope="col" class="nombre">Prix</th>
                    <th scope="col">Quantité</th>
                    <th scope="col" class="nombre">Sous-total</th>
                    <th scope="col"><span class="visuellement-cache">Retirer</span></th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${panier.lignes}" var="ligne">
                    <tr>
                        <th scope="row">
                            <div class="cellule-jeu">
                                <img class="miniature" src="${ctx}/images/jeux/${fn:escapeXml(ligne.nomImage)}" alt="" width="64" height="48">
                                <span>
                                    <a href="${ctx}/jeux/${ligne.idJeu}"><c:out value="${ligne.titre}"/></a>
                                    <c:if test="${ligne.etat == 'OCCASION'}"><br><span class="statut statut-kraft">Occasion</span></c:if>
                                </span>
                            </div>
                        </th>
                        <td class="nombre"><fmt:formatNumber value="${ligne.prixUnitaire}" type="currency" currencyCode="EUR"/></td>
                        <td>
                            <form class="formulaire-ligne" method="post" action="${ctx}/panier/modifier">
                                <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                                <input type="hidden" name="idJeu" value="${ligne.idJeu}">
                                <label class="visuellement-cache" for="q-${ligne.idJeu}">Quantité de <c:out value="${ligne.titre}"/></label>
                                <%-- max = stock du jeu dans le magasin : impossible d'en demander plus. --%>
                                <input type="number" id="q-${ligne.idJeu}" name="quantite" value="${ligne.quantite}" min="0" max="${ligne.quantiteMax}" required inputmode="numeric"
                                       aria-describedby="aide-q-${ligne.idJeu}">
                                <button class="bouton bouton-discret" type="submit">Mettre à jour</button>
                                <%-- Le chiffre exact du stock n'est montré que sous 5 exemplaires (règle du dossier). --%>
                                <span class="quantite-aide" id="aide-q-${ligne.idJeu}">
                                    <c:choose>
                                        <c:when test="${ligne.quantiteMax == 1}">Exemplaire unique</c:when>
                                        <c:when test="${ligne.quantiteMax < 5}">${ligne.quantiteMax} exemplaires au maximum</c:when>
                                        <c:when test="${ligne.quantite >= ligne.quantiteMax}">Tout le stock est dans votre panier</c:when>
                                    </c:choose>
                                </span>
                            </form>
                        </td>
                        <td class="nombre"><fmt:formatNumber value="${ligne.sousTotal}" type="currency" currencyCode="EUR"/></td>
                        <td>
                            <form method="post" action="${ctx}/panier/retirer">
                                <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                                <input type="hidden" name="idJeu" value="${ligne.idJeu}">
                                <button class="bouton bouton-discret" type="submit">Retirer<span class="visuellement-cache"> <c:out value="${ligne.titre}"/></span></button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>

        <div class="deux-colonnes marge-haut">
            <div>
                <%-- Confirmation avant de vider : <details> s'ouvre au clic, sans JavaScript. --%>
                <details class="confirmation">
                    <summary class="bouton bouton-discret">Vider le panier</summary>
                    <div class="confirmation-boite">
                        <p>Retirer les ${panier.nombreArticles} article${panier.nombreArticles > 1 ? 's' : ''} du panier ?</p>
                        <form class="formulaire-ligne" method="post" action="${ctx}/panier/vider">
                            <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                            <button class="bouton" type="submit">Oui, vider le panier</button>
                            <a class="bouton bouton-discret" href="${ctx}/panier">Non, garder mes jeux</a>
                        </form>
                    </div>
                </details>
                <p class="marge-haut">Les prix et la disponibilité sont confirmés au moment de la validation :
                    le stock est réservé pour vous à cette étape.</p>
            </div>
            <div class="carton recapitulatif">
                <dl>
                    <dt>Articles</dt>
                    <dd>${panier.nombreArticles}</dd>
                    <dt class="total">Total</dt>
                    <dd class="total"><fmt:formatNumber value="${panier.total}" type="currency" currencyCode="EUR"/></dd>
                </dl>
                <p>Cette commande vous rapportera environ <strong>${pointsEstimes} points</strong>.</p>
                <a class="bouton" href="${ctx}/commande/validation">Valider la commande</a>
                <c:if test="${not estClient}">
                    <p class="marge-haut">Vous devrez vous connecter ou créer un compte ; votre panier est conservé.</p>
                </c:if>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
