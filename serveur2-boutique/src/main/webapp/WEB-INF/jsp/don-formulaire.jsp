<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Fiche de don (étape 1 du circuit) : informations sur le jeu et photos facultatives.
     enctype="multipart/form-data" est obligatoire pour envoyer des fichiers. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Donner un jeu"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Donner un jeu</h1>

<div class="deux-colonnes">
    <form class="carton" method="post" action="${ctx}/dons" enctype="multipart/form-data">
        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">

        <c:set var="nomChamp" value="titreJeu"/>
        <div class="champ ${not empty erreurs.titreJeu ? 'champ-en-erreur' : ''}">
            <label for="titreJeu">Titre du jeu</label>
            <input type="text" id="titreJeu" name="titreJeu" required maxlength="150" value="<c:out value='${formulaire.titreJeu}'/>"
                   ${not empty erreurs.titreJeu ? 'aria-invalid="true" aria-describedby="erreur-titreJeu"' : ''}>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="editeur"/>
        <div class="champ ${not empty erreurs.editeur ? 'champ-en-erreur' : ''}">
            <label for="editeur">Éditeur (facultatif)</label>
            <input type="text" id="editeur" name="editeur" maxlength="120" value="<c:out value='${formulaire.editeur}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>

        <c:set var="nomChamp" value="etat"/>
        <fieldset class="choix ${not empty erreurs.etat ? 'champ-en-erreur' : ''}">
            <legend>État estimé</legend>
            <c:forEach items="${etats}" var="e">
                <label class="case"><input type="radio" name="etat" value="${e}" required ${formulaire.etat == e.name() ? 'checked' : ''}> <c:out value="${e.libelle}"/></label>
            </c:forEach>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </fieldset>

        <c:set var="nomChamp" value="complet"/>
        <fieldset class="choix ${not empty erreurs.complet ? 'champ-en-erreur' : ''}">
            <legend>Le jeu est-il complet ?</legend>
            <label class="case"><input type="radio" name="complet" value="oui" required ${formulaire.complet == 'oui' ? 'checked' : ''}> Oui, il ne manque rien</label>
            <label class="case"><input type="radio" name="complet" value="non" ${formulaire.complet == 'non' ? 'checked' : ''}> Non, il manque des éléments</label>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </fieldset>

        <c:set var="nomChamp" value="piecesManquantes"/>
        <div class="champ ${not empty erreurs.piecesManquantes ? 'champ-en-erreur' : ''}">
            <label for="piecesManquantes">Pièces manquantes (si le jeu est incomplet)</label>
            <textarea id="piecesManquantes" name="piecesManquantes" maxlength="500"><c:out value="${formulaire.piecesManquantes}"/></textarea>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>

        <c:set var="nomChamp" value="prixAchat"/>
        <div class="champ ${not empty erreurs.prixAchat ? 'champ-en-erreur' : ''}">
            <label for="prixAchat">Prix d'achat en euros (facultatif)</label>
            <input type="text" id="prixAchat" name="prixAchat" inputmode="decimal" maxlength="10" value="<c:out value='${formulaire.prixAchat}'/>"
                   aria-describedby="aide-prix">
            <span class="aide" id="aide-prix">Aide la boutique à estimer le jeu. Exemple : 29,90</span>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>

        <c:set var="nomChamp" value="description"/>
        <div class="champ ${not empty erreurs.description ? 'champ-en-erreur' : ''}">
            <label for="description">Informations complémentaires (facultatif)</label>
            <textarea id="description" name="description" maxlength="1000"><c:out value="${formulaire.description}"/></textarea>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>

        <c:set var="nomChamp" value="photos"/>
        <div class="champ ${not empty erreurs.photos ? 'champ-en-erreur' : ''}">
            <label for="photos">Photos (facultatif)</label>
            <input type="file" id="photos" name="photos" multiple accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                   aria-describedby="aide-photos">
            <span class="aide" id="aide-photos">${maxPhotos} photos au maximum, JPG, PNG ou WebP, 5 Mo maximum chacune.</span>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>

        <button class="bouton" type="submit">Enregistrer la fiche de don</button>
    </form>

    <div class="carton carton-kraft">
        <h2>Comment ça marche</h2>
        <ol>
            <li>Vous remplissez cette fiche.</li>
            <li>Vous imprimez l'étiquette de suivi et l'envoyez avec le jeu.</li>
            <li>La boutique vérifie le jeu à réception.</li>
            <li>Le don est validé ou refusé, et vos points sont crédités.</li>
        </ol>
        <h3>Points obtenus</h3>
        <ul>
            <li>Jeu complet : ${tauxComplet} % du prix validé par la boutique, à ${pointsParEuro} points par euro
                (un jeu estimé 30 € rapporte 150 points).</li>
            <li>Jeu incomplet : ${pointsIncomplet} points.</li>
            <li>Don refusé : aucun point.</li>
        </ul>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
