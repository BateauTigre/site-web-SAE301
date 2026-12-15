<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Connexion (client ou administrateur). En cas d'erreur, le formulaire est réaffiché avec l'adresse saisie. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Connexion"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<div class="deux-colonnes">
    <form class="carton formulaire" method="post" action="${ctx}/connexion" novalidate>
        <h1>Connexion</h1>
        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
        <input type="hidden" name="retour" value="<c:out value='${retour}'/>">

        <c:if test="${not empty messageConnexion}">
            <div class="message message-erreur" role="alert">
                <svg class="icone" aria-hidden="true"><use href="#i-alerte"/></svg>
                <p><c:out value="${messageConnexion}"/></p>
            </div>
        </c:if>

        <div class="champ">
            <label for="login">Adresse e-mail</label>
            <input type="email" id="login" name="login" autocomplete="username" required maxlength="150"
                   value="<c:out value='${login}'/>">
        </div>
        <div class="champ">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" autocomplete="current-password" required maxlength="72">
        </div>
        <c:if test="${cookie.consentementCookies.value == 'accepte'}">
            <label class="case champ">
                <input type="checkbox" name="seSouvenir" value="oui" ${seSouvenir ? 'checked' : ''}>
                Retenir mon adresse e-mail sur cet appareil
            </label>
        </c:if>
        <button class="bouton" type="submit">Se connecter</button>
    </form>

    <div class="carton carton-kraft">
        <h2>Pas encore de compte ?</h2>
        <p>Le compte sert à commander, suivre vos commandes, cumuler des points de fidélité et donner vos jeux.</p>
        <a class="bouton bouton-secondaire" href="${ctx}/inscription?retour=<c:out value='${retour}'/>">Créer un compte</a>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
