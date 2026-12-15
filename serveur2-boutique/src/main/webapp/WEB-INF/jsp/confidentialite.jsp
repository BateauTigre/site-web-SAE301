<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Politique de confidentialité et cookies (RGPD). Texte à faire relire par l'équipe. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Confidentialité et cookies"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<article class="texte-legal">
    <h1>Confidentialité et cookies</h1>
    <p>Ce site est un projet pédagogique (SAE 3.01, BUT Informatique, IUT de Nantes). Les données saisies servent
        uniquement à faire fonctionner la démonstration.</p>

    <h2>Données collectées</h2>
    <ul>
        <li>Compte client : adresse e-mail, nom, prénom, adresse de livraison, téléphone (facultatif),
            date d'inscription et date de votre consentement.</li>
        <li>Mot de passe : jamais conservé en clair, seulement son empreinte BCrypt (impossible à relire).</li>
        <li>Commandes : jeux achetés, montants, points de fidélité.</li>
        <li>Dons : description du jeu et photos que vous choisissez d'envoyer.</li>
        <li>Avis : note et commentaire, publiés avec votre prénom et votre nom.</li>
    </ul>

    <h2>Pourquoi</h2>
    <p>Gérer votre compte, préparer et suivre vos commandes, calculer vos points de fidélité et traiter vos dons.
        La base légale est votre consentement, donné à l'inscription, et l'exécution de vos commandes.
        Aucune donnée n'est vendue ni transmise à un tiers.</p>

    <h2>Vos droits</h2>
    <p>Vous pouvez consulter et corriger vos coordonnées dans <a href="${ctx}/compte">votre compte</a>.
        Le bouton « Supprimer définitivement mes données » applique le droit à l'oubli : vos données personnelles
        sont effacées immédiatement. Les commandes déjà passées sont gardées sans nom, sans adresse et sans e-mail,
        car une boutique doit conserver ses factures.</p>

    <h2>Cookies</h2>
    <ul>
        <li><strong>JSESSIONID</strong> (indispensable) : identifie votre visite pour garder le panier et la connexion.
            Il disparaît à la fermeture du navigateur.</li>
        <li><strong>consentementCookies</strong> (indispensable) : retient votre choix dans le bandeau, 6 mois.</li>
        <li><strong>dernierLogin</strong> (confort, seulement si vous acceptez) : retient votre adresse e-mail
            pour pré-remplir la connexion, 30 jours. Il ne permet pas de se connecter sans mot de passe.</li>
    </ul>
    <p>Aucun cookie publicitaire ni de mesure d'audience. Les polices de caractères sont hébergées sur le site :
        aucune requête n'est envoyée à un service extérieur.</p>
    <form method="post" action="${ctx}/cookies" class="actions">
        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
        <input type="hidden" name="retour" value="/confidentialite">
        <button class="bouton bouton-secondaire" type="submit" name="choix" value="refuser">Refuser le cookie de confort</button>
        <button class="bouton bouton-discret" type="submit" name="choix" value="accepter">Accepter le cookie de confort</button>
    </form>
</article>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
