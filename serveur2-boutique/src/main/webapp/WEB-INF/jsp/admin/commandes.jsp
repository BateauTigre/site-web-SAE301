<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Suivi des commandes : expédition des commandes payées, annulation des commandes non payées. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Commandes"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Commandes</h1>

<c:choose>
    <c:when test="${empty commandes}">
        <div class="vide"><p>Aucune commande pour l'instant.</p></div>
    </c:when>
    <c:otherwise>
        <div class="tableau-conteneur">
            <table>
                <caption class="visuellement-cache">Toutes les commandes</caption>
                <thead>
                <tr>
                    <th scope="col">Numéro</th>
                    <th scope="col">Date</th>
                    <th scope="col">Client</th>
                    <th scope="col">Statut</th>
                    <th scope="col" class="nombre">Montant</th>
                    <th scope="col">Action</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${commandes}" var="commande">
                    <tr>
                        <th scope="row"><c:out value="${commande.numero}"/></th>
                        <td>${commande.dateTexte}</td>
                        <td><c:out value="${commande.client.nomAffiche}"/></td>
                        <td><%@ include file="/WEB-INF/jsp/fragments/statut-commande.jspf" %></td>
                        <td class="nombre"><fmt:formatNumber value="${commande.montantTotal}" type="currency" currencyCode="EUR"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${commande.statut == 'PAYEE'}">
                                    <form method="post" action="${ctx}/admin/commandes/${commande.numero}/expedition">
                                        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                                        <button class="bouton bouton-discret" type="submit">Marquer expédiée</button>
                                    </form>
                                </c:when>
                                <c:when test="${commande.statut == 'EN_COURS'}">
                                    <form method="post" action="${ctx}/admin/commandes/${commande.numero}/annulation">
                                        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                                        <button class="bouton bouton-discret" type="submit">Annuler (rendre le stock)</button>
                                    </form>
                                </c:when>
                                <c:otherwise>–</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
