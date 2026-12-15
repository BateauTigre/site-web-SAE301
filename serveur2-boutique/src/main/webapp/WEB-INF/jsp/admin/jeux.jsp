<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Gestion du catalogue et du stock : l'administrateur voit le stock exact de chaque jeu. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Jeux et stock"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<div class="entete-section sans-marge">
    <h1>Jeux et stock</h1>
    <a class="bouton" href="${ctx}/admin/jeux/nouveau">Ajouter un jeu</a>
</div>

<div class="tableau-conteneur">
    <table>
        <caption class="visuellement-cache">Jeux du catalogue avec stock et prix</caption>
        <thead>
        <tr>
            <th scope="col">Jeu</th>
            <th scope="col" class="nombre">Stock</th>
            <th scope="col">Réapprovisionner</th>
            <th scope="col">Prix</th>
            <th scope="col"><span class="visuellement-cache">Actions</span></th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${jeux}" var="jeu">
            <tr id="jeu-${jeu.idJeu}">
                <th scope="row">
                    <a href="${ctx}/jeux/${jeu.idJeu}"><c:out value="${jeu.titre}"/></a>
                    <c:if test="${jeu.etat == 'OCCASION'}"> <span class="statut statut-kraft">Occasion</span></c:if>
                </th>
                <td class="nombre">
                    <c:choose>
                        <c:when test="${jeu.enRupture()}"><span class="statut statut-plein">0 : rupture</span></c:when>
                        <c:when test="${jeu.stockLimite()}"><span class="statut statut-kraft">${jeu.quantiteStock}</span></c:when>
                        <c:otherwise>${jeu.quantiteStock}</c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <form class="formulaire-ligne" method="post" action="${ctx}/admin/jeux/${jeu.idJeu}/reapprovisionnement">
                        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                        <label class="visuellement-cache" for="q-${jeu.idJeu}">Quantité à ajouter pour <c:out value="${jeu.titre}"/></label>
                        <input type="number" id="q-${jeu.idJeu}" name="quantite" min="1" max="10000" value="10" required inputmode="numeric">
                        <button class="bouton bouton-discret" type="submit">Ajouter</button>
                    </form>
                </td>
                <td>
                    <form class="formulaire-ligne" method="post" action="${ctx}/admin/jeux/${jeu.idJeu}/prix">
                        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                        <label class="visuellement-cache" for="p-${jeu.idJeu}">Prix de <c:out value="${jeu.titre}"/> en euros</label>
                        <input type="text" id="p-${jeu.idJeu}" name="prix" inputmode="decimal" required maxlength="10"
                               value="<fmt:formatNumber value='${jeu.prix}' minFractionDigits='2' maxFractionDigits='2' groupingUsed='false'/>">
                        <button class="bouton bouton-discret" type="submit">Changer</button>
                    </form>
                </td>
                <td><a href="${ctx}/admin/jeux/${jeu.idJeu}/modifier">Modifier<span class="visuellement-cache"> <c:out value="${jeu.titre}"/></span></a></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
