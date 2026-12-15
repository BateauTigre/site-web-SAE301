<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Page d'erreur aux couleurs du site (404, 503 serveur catalogue arrêté, 500...).
     Aucun détail technique n'est montré à l'utilisateur : il est seulement écrit dans le journal du serveur. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${status == 404 ? 'Page introuvable' : 'Service momentanément indisponible'}"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<section class="erreur-page">
    <svg class="icone de-erreur" aria-hidden="true"><use href="#i-de"/></svg>
    <c:choose>
        <c:when test="${status == 404}">
            <h1>Cette page n'existe pas</h1>
            <p>Le lien est peut-être ancien ou mal recopié. Le catalogue, lui, est toujours là.</p>
        </c:when>
        <c:when test="${status == 503}">
            <h1>Le catalogue ne répond pas</h1>
            <p><c:out value="${message}"/></p>
        </c:when>
        <c:otherwise>
            <h1>Un problème est survenu</h1>
            <p>Votre action n'a pas pu aboutir. Votre panier est conservé : réessayez dans un instant.</p>
        </c:otherwise>
    </c:choose>
    <div class="actions">
        <a class="bouton" href="${ctx}/">Retour à l'accueil</a>
        <a class="bouton bouton-secondaire" href="${ctx}/catalogue">Voir le catalogue</a>
    </div>
</section>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
