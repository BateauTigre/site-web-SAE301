<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Contrôle des dons : réception du colis, puis validation (points selon la stratégie) ou refus. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Dons à traiter"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Dons</h1>
<p>Barème : jeu complet = 50 % du prix validé × 10 points par euro ; jeu incomplet = 50 points ; refus = 0 point.</p>

<c:choose>
    <c:when test="${empty dons}">
        <div class="vide"><p>Aucune fiche de don pour l'instant.</p></div>
    </c:when>
    <c:otherwise>
        <c:forEach items="${dons}" var="don">
            <article class="carton" id="don-${don.idDon}">
                <div class="entete-section sans-marge">
                    <h2><c:out value="${don.titreJeu}"/> <small>(<c:out value="${don.etiquetteSuivi}"/>)</small></h2>
                    <%@ include file="/WEB-INF/jsp/fragments/statut-don.jspf" %>
                </div>
                <p>
                    Donné par <c:out value="${don.client.nomAffiche}"/> le ${don.dateDepotTexte}.
                    État estimé : <c:out value="${don.etatJeuDon.libelle}"/>.
                    Déclaré ${don.estComplet ? 'complet' : 'incomplet'}<c:if test="${not empty don.piecesManquantes}"> (manque : <c:out value="${don.piecesManquantes}"/>)</c:if>.
                    <c:if test="${not empty don.prixAchat}">Prix d'achat déclaré : <fmt:formatNumber value="${don.prixAchat}" type="currency" currencyCode="EUR"/>.</c:if>
                </p>
                <c:if test="${not empty don.informationsComplementaires}"><p><c:out value="${don.informationsComplementaires}"/></p></c:if>
                <c:if test="${not empty don.nomsImages}">
                    <div class="photos">
                        <c:forEach items="${don.nomsImages}" var="nom" varStatus="etat">
                            <a href="${ctx}/admin/dons/${don.idDon}/photos/${nom}"><img src="${ctx}/admin/dons/${don.idDon}/photos/${nom}" alt="Photo ${etat.count} de « ${fn:escapeXml(don.titreJeu)} »" width="128" height="128"></a>
                        </c:forEach>
                    </div>
                </c:if>

                <c:choose>
                    <c:when test="${don.statut == 'DEPOSE'}">
                        <form method="post" action="${ctx}/admin/dons/${don.idDon}/reception" class="marge-haut">
                            <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                            <button class="bouton" type="submit">Colis reçu : commencer le contrôle</button>
                        </form>
                    </c:when>
                    <c:when test="${don.statut == 'EN_CONTROLE'}">
                        <div class="deux-colonnes marge-haut">
                            <form method="post" action="${ctx}/admin/dons/${don.idDon}/validation">
                                <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                                <fieldset class="choix">
                                    <legend>Après inventaire, le jeu est :</legend>
                                    <label class="case"><input type="radio" name="complet" value="oui" ${don.estComplet ? 'checked' : ''} required> complet</label>
                                    <label class="case"><input type="radio" name="complet" value="non" ${don.estComplet ? '' : 'checked'}> incomplet (forfait de 50 points)</label>
                                </fieldset>
                                <div class="champ">
                                    <label for="prix-${don.idDon}">Prix validé en euros (jeu complet)</label>
                                    <input type="text" id="prix-${don.idDon}" name="prixValide" inputmode="decimal" maxlength="10">
                                </div>
                                <button class="bouton" type="submit">Valider le don</button>
                            </form>
                            <form method="post" action="${ctx}/admin/dons/${don.idDon}/refus">
                                <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                                <p>Jeu inutilisable ou trop abîmé : aucun point n'est versé.</p>
                                <button class="bouton bouton-secondaire" type="submit">Refuser le don</button>
                            </form>
                        </div>
                    </c:when>
                    <c:when test="${don.statut == 'VALIDE'}">
                        <p><strong>${don.contrepartie} points crédités</strong><c:if test="${not empty don.prixValide}"> (prix validé : <fmt:formatNumber value="${don.prixValide}" type="currency" currencyCode="EUR"/>)</c:if>.</p>
                    </c:when>
                </c:choose>
            </article>
        </c:forEach>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
