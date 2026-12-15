<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Mentions légales (à compléter par l'équipe : responsables, hébergement). --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Mentions légales"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<article class="texte-legal">
    <h1>Mentions légales</h1>
    <h2>Éditeur du site</h2>
    <p>La Ludothèque est une boutique fictive réalisée dans le cadre de la SAE 3.01 du BUT Informatique
        de l'IUT de Nantes. Aucune vente réelle n'a lieu sur ce site.</p>
    <h2>Responsables du projet</h2>
    <p>Équipe étudiante de la SAE 3.01 (noms à compléter par l'équipe).</p>
    <h2>Hébergement</h2>
    <p>Application exécutée sur les serveurs de l'IUT ou sur le poste des étudiants pendant la démonstration.</p>
    <h2>Propriété intellectuelle</h2>
    <p>Les noms de jeux cités appartiennent à leurs éditeurs respectifs. Les illustrations des jeux sont des
        visuels provisoires dessinés pour le projet. Les crédits des polices sont détaillés dans le fichier CREDITS.md du projet.</p>
    <h2>Données personnelles</h2>
    <p>Voir la page <a href="${ctx}/confidentialite">Confidentialité et cookies</a>.</p>
</article>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
