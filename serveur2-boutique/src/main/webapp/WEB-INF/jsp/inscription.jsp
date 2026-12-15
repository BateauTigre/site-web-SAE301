<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Inscription d'un client avec consentement RGPD explicite (case non cochée par défaut).
     Validation dans le navigateur (required, type, maxlength) ET sur le serveur (InscriptionFormulaire). --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Créer un compte"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<form class="carton formulaire-large" method="post" action="${ctx}/inscription">
    <h1>Créer un compte</h1>
    <p>Tous les champs sont obligatoires, sauf le téléphone.</p>
    <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
    <input type="hidden" name="retour" value="<c:out value='${retour}'/>">

    <div class="grille-champs">
        <c:set var="nomChamp" value="prenom"/>
        <div class="champ ${not empty erreurs.prenom ? 'champ-en-erreur' : ''}">
            <label for="prenom">Prénom</label>
            <input type="text" id="prenom" name="prenom" autocomplete="given-name" required maxlength="80"
                   value="<c:out value='${formulaire.prenom}'/>" ${not empty erreurs.prenom ? 'aria-invalid="true" aria-describedby="erreur-prenom"' : ''}>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="nom"/>
        <div class="champ ${not empty erreurs.nom ? 'champ-en-erreur' : ''}">
            <label for="nom">Nom</label>
            <input type="text" id="nom" name="nom" autocomplete="family-name" required maxlength="80"
                   value="<c:out value='${formulaire.nom}'/>" ${not empty erreurs.nom ? 'aria-invalid="true" aria-describedby="erreur-nom"' : ''}>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="email"/>
        <div class="champ pleine-largeur ${not empty erreurs.email ? 'champ-en-erreur' : ''}">
            <label for="email">Adresse e-mail</label>
            <input type="email" id="email" name="email" autocomplete="email" required maxlength="150"
                   value="<c:out value='${formulaire.email}'/>" ${not empty erreurs.email ? 'aria-invalid="true" aria-describedby="erreur-email"' : ''}>
            <span class="aide">Elle servira d'identifiant de connexion.</span>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="motDePasse"/>
        <div class="champ ${not empty erreurs.motDePasse ? 'champ-en-erreur' : ''}">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" autocomplete="new-password" required minlength="8" maxlength="72"
                   aria-describedby="aide-mdp${not empty erreurs.motDePasse ? ' erreur-motDePasse' : ''}">
            <span class="aide" id="aide-mdp">8 caractères minimum, avec au moins une lettre et un chiffre.</span>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="confirmation"/>
        <div class="champ ${not empty erreurs.confirmation ? 'champ-en-erreur' : ''}">
            <label for="confirmation">Confirmation du mot de passe</label>
            <input type="password" id="confirmation" name="confirmation" autocomplete="new-password" required maxlength="72"
                   ${not empty erreurs.confirmation ? 'aria-invalid="true" aria-describedby="erreur-confirmation"' : ''}>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="adresse"/>
        <div class="champ pleine-largeur ${not empty erreurs.adresse ? 'champ-en-erreur' : ''}">
            <label for="adresse">Adresse de livraison</label>
            <input type="text" id="adresse" name="adresse" autocomplete="street-address" required maxlength="255"
                   value="<c:out value='${formulaire.adresse}'/>" ${not empty erreurs.adresse ? 'aria-invalid="true" aria-describedby="erreur-adresse"' : ''}>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="telephone"/>
        <div class="champ ${not empty erreurs.telephone ? 'champ-en-erreur' : ''}">
            <label for="telephone">Téléphone (facultatif)</label>
            <input type="tel" id="telephone" name="telephone" autocomplete="tel" maxlength="20"
                   value="<c:out value='${formulaire.telephone}'/>" ${not empty erreurs.telephone ? 'aria-invalid="true" aria-describedby="erreur-telephone"' : ''}>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
    </div>

    <c:set var="nomChamp" value="consentement"/>
    <div class="champ ${not empty erreurs.consentement ? 'champ-en-erreur' : ''}">
        <label class="case">
            <input type="checkbox" name="consentement" value="oui" required ${formulaire.consentement == 'oui' ? 'checked' : ''}>
            <span>J'accepte que La Ludothèque conserve mes données (nom, adresse, e-mail, téléphone) pour gérer mon compte
                et mes commandes, comme décrit dans la <a href="${ctx}/confidentialite">politique de confidentialité</a>.
                Je peux demander leur suppression à tout moment depuis mon compte.</span>
        </label>
        <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
    </div>

    <button class="bouton" type="submit">Créer mon compte</button>
    <p class="marge-haut">Déjà inscrit ? <a href="${ctx}/connexion?retour=<c:out value='${retour}'/>">Se connecter</a></p>
</form>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
