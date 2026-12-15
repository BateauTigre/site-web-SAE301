<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Suivi des dons du client : statut de chaque fiche et points obtenus. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Mes dons"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<div class="entete-section sans-marge">
    <h1>Mes dons</h1>
    <a class="bouton" href="${ctx}/dons/nouveau">Donner un jeu</a>
</div>

<c:choose>
    <c:when test="${empty dons}">
        <div class="vide">
            <h2>Vous n'avez encore donné aucun jeu</h2>
            <p>Remplissez une fiche, envoyez le jeu avec l'étiquette fournie : après vérification, vous recevez des points.</p>
            <a class="bouton bouton-secondaire" href="${ctx}/dons/nouveau">Remplir une fiche de don</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="tableau-conteneur">
            <table>
                <caption class="visuellement-cache">Vos fiches de don</caption>
                <thead>
                <tr>
                    <th scope="col">Jeu</th>
                    <th scope="col">Étiquette</th>
                    <th scope="col">Déposé le</th>
                    <th scope="col">Statut</th>
                    <th scope="col" class="nombre">Points</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${dons}" var="don">
                    <tr>
                        <th scope="row"><a href="${ctx}/dons/${don.idDon}"><c:out value="${don.titreJeu}"/></a></th>
                        <td><c:out value="${don.etiquetteSuivi}"/></td>
                        <td>${don.dateDepotTexte}</td>
                        <td><%@ include file="/WEB-INF/jsp/fragments/statut-don.jspf" %></td>
                        <td class="nombre">${don.statut == 'VALIDE' ? don.contrepartie : '–'}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
