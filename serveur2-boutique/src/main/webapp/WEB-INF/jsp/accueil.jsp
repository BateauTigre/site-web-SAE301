<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Page d'accueil : présentation, nouveautés et tendances (une seule requête au serveur 1). --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Jeux de société neufs et d'occasion"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>
<c:set var="retourCarte" value="/"/>

<section class="vitrine" aria-labelledby="titre-accueil">
    <div>
        <h1 id="titre-accueil">Des jeux de société neufs et d'occasion, prêts à sortir de la boîte.</h1>
        <p>
            Classiques de famille, jeux d'ambiance ou grands jeux de stratégie : trouvez le jeu qui convient
            à votre tablée, puis cumulez des points à chaque commande. Un jeu ne sert plus chez vous ?
            Donnez-le : il retrouvera des joueurs et vous gagnerez des points.
        </p>
        <div class="actions">
            <a class="bouton" href="${ctx}/catalogue">Parcourir le catalogue</a>
            <a class="bouton bouton-secondaire" href="${ctx}/dons/nouveau">Donner un jeu</a>
        </div>
    </div>
    <c:if test="${not empty nouveautes}">
        <div class="pile" aria-hidden="true">
            <c:forEach items="${nouveautes}" var="jeu" end="2">
                <img src="${ctx}/images/jeux/${fn:escapeXml(jeu.image())}" alt="" width="400" height="300">
            </c:forEach>
        </div>
    </c:if>
</section>

<c:choose>
    <c:when test="${not empty catalogueIndisponible}">
        <div class="message message-erreur" role="alert">
            <svg class="icone" aria-hidden="true"><use href="#i-alerte"/></svg>
            <p><c:out value="${catalogueIndisponible}"/></p>
        </div>
    </c:when>
    <c:otherwise>
        <section aria-labelledby="titre-nouveautes">
            <div class="entete-section">
                <h2 id="titre-nouveautes">Nouveautés</h2>
                <a href="${ctx}/catalogue?tri=date">Voir les dernières sorties</a>
            </div>
            <ul class="boites">
                <c:forEach items="${nouveautes}" var="jeu">
                    <li><%@ include file="/WEB-INF/jsp/fragments/carte-jeu.jspf" %></li>
                </c:forEach>
            </ul>
        </section>

        <section aria-labelledby="titre-tendances">
            <div class="entete-section">
                <h2 id="titre-tendances">Tendances</h2>
                <a href="${ctx}/catalogue">Tout le catalogue</a>
            </div>
            <ul class="boites">
                <c:forEach items="${tendances}" var="jeu">
                    <li><%@ include file="/WEB-INF/jsp/fragments/carte-jeu.jspf" %></li>
                </c:forEach>
            </ul>
        </section>
    </c:otherwise>
</c:choose>

<ul class="engagements">
    <li><strong>10 points par euro</strong> 2 000 points vous offrent 10 € de réduction, 5 000 points en offrent 40.</li>
    <li><strong>Des jeux qui circulent</strong> Chaque jeu donné est vérifié avant d'être remis en vente.</li>
    <li><strong>Paiement simulé</strong> Projet étudiant : aucune donnée bancaire n'est demandée.</li>
</ul>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
