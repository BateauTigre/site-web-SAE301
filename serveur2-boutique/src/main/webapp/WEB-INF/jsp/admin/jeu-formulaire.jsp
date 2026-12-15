<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Formulaire d'ajout ou de modification d'un jeu (idJeu vide = ajout). Suppression par POST uniquement. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${empty idJeu ? 'Ajouter un jeu' : 'Modifier un jeu'}"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<p class="fil"><a href="${ctx}/admin/jeux">Jeux et stock</a> / ${empty idJeu ? 'Ajout' : 'Modification'}</p>

<c:if test="${not empty messageFormulaire}">
    <div class="message message-erreur" role="alert">
        <svg class="icone" aria-hidden="true"><use href="#i-alerte"/></svg>
        <p><c:out value="${messageFormulaire}"/></p>
    </div>
</c:if>

<form class="carton formulaire-large" method="post" action="${ctx}/admin/jeux${empty idJeu ? '' : '/'}${idJeu}">
    <h1>${empty idJeu ? 'Ajouter un jeu' : 'Modifier le jeu'}</h1>
    <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
    <div class="grille-champs">
        <c:set var="nomChamp" value="titre"/>
        <div class="champ pleine-largeur ${not empty erreurs.titre ? 'champ-en-erreur' : ''}">
            <label for="titre">Titre</label>
            <input type="text" id="titre" name="titre" required maxlength="150" value="<c:out value='${formulaire.titre}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="description"/>
        <div class="champ pleine-largeur ${not empty erreurs.description ? 'champ-en-erreur' : ''}">
            <label for="description">Description</label>
            <textarea id="description" name="description" maxlength="2000"><c:out value="${formulaire.description}"/></textarea>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="prix"/>
        <div class="champ ${not empty erreurs.prix ? 'champ-en-erreur' : ''}">
            <label for="prix">Prix (€)</label>
            <input type="text" id="prix" name="prix" required inputmode="decimal" maxlength="10" value="<c:out value='${formulaire.prix}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="quantiteStock"/>
        <div class="champ ${not empty erreurs.quantiteStock ? 'champ-en-erreur' : ''}">
            <label for="quantiteStock">Stock</label>
            <input type="number" id="quantiteStock" name="quantiteStock" required min="0" max="100000" value="<c:out value='${formulaire.quantiteStock}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="etat"/>
        <div class="champ ${not empty erreurs.etat ? 'champ-en-erreur' : ''}">
            <label for="etat">État</label>
            <select id="etat" name="etat" required>
                <option value="NEUF" ${formulaire.etat == 'NEUF' ? 'selected' : ''}>Neuf</option>
                <option value="OCCASION" ${formulaire.etat == 'OCCASION' ? 'selected' : ''}>Occasion</option>
            </select>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="format"/>
        <div class="champ ${not empty erreurs.format ? 'champ-en-erreur' : ''}">
            <label for="format">Format</label>
            <select id="format" name="format" required>
                <option value="">Choisir</option>
                <c:forEach items="${referentiel.formats}" var="f">
                    <option value="${f}" ${formulaire.format == f ? 'selected' : ''}>${f}</option>
                </c:forEach>
            </select>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="ageMinimum"/>
        <div class="champ ${not empty erreurs.ageMinimum ? 'champ-en-erreur' : ''}">
            <label for="ageMinimum">Âge minimum</label>
            <input type="number" id="ageMinimum" name="ageMinimum" required min="0" max="99" value="<c:out value='${formulaire.ageMinimum}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="dureePartie"/>
        <div class="champ ${not empty erreurs.dureePartie ? 'champ-en-erreur' : ''}">
            <label for="dureePartie">Durée d'une partie (min, facultatif)</label>
            <input type="number" id="dureePartie" name="dureePartie" min="1" max="1000" value="<c:out value='${formulaire.dureePartie}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="nbJoueursMin"/>
        <div class="champ ${not empty erreurs.nbJoueursMin ? 'champ-en-erreur' : ''}">
            <label for="nbJoueursMin">Joueurs minimum</label>
            <input type="number" id="nbJoueursMin" name="nbJoueursMin" required min="1" max="99" value="<c:out value='${formulaire.nbJoueursMin}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="nbJoueursMax"/>
        <div class="champ ${not empty erreurs.nbJoueursMax ? 'champ-en-erreur' : ''}">
            <label for="nbJoueursMax">Joueurs maximum</label>
            <input type="number" id="nbJoueursMax" name="nbJoueursMax" required min="1" max="99" value="<c:out value='${formulaire.nbJoueursMax}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="idSociete"/>
        <div class="champ ${not empty erreurs.idSociete ? 'champ-en-erreur' : ''}">
            <label for="idSociete">Éditeur</label>
            <select id="idSociete" name="idSociete">
                <option value="">Non renseigné</option>
                <c:forEach items="${referentiel.societes}" var="s">
                    <option value="${s.idSociete}" ${formulaire.idSociete == s.idSociete.toString() ? 'selected' : ''}><c:out value="${s.nom}"/></option>
                </c:forEach>
            </select>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="dateParution"/>
        <div class="champ ${not empty erreurs.dateParution ? 'champ-en-erreur' : ''}">
            <label for="dateParution">Date de parution (facultatif)</label>
            <input type="date" id="dateParution" name="dateParution" value="<c:out value='${formulaire.dateParution}'/>">
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="nomImage"/>
        <div class="champ ${not empty erreurs.nomImage ? 'champ-en-erreur' : ''}">
            <label for="nomImage">Fichier image (facultatif)</label>
            <input type="text" id="nomImage" name="nomImage" maxlength="80" value="<c:out value='${formulaire.nomImage}'/>" aria-describedby="aide-image">
            <span class="aide" id="aide-image">Fichier placé dans static/images/jeux, par exemple azul.svg.</span>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
        <c:set var="nomChamp" value="idJeuDeBase"/>
        <div class="champ ${not empty erreurs.idJeuDeBase ? 'champ-en-erreur' : ''}">
            <label for="idJeuDeBase">Extension de (facultatif)</label>
            <select id="idJeuDeBase" name="idJeuDeBase">
                <option value="">Ce n'est pas une extension</option>
                <c:forEach items="${referentiel.jeux}" var="j">
                    <c:if test="${j.idJeu != idJeu}">
                        <option value="${j.idJeu}" ${formulaire.idJeuDeBase == j.idJeu.toString() ? 'selected' : ''}><c:out value="${j.titre}"/> (${j.etat == 'NEUF' ? 'neuf' : 'occasion'})</option>
                    </c:if>
                </c:forEach>
            </select>
            <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
        </div>
    </div>
    <c:set var="nomChamp" value="categories"/>
    <fieldset class="choix ${not empty erreurs.categories ? 'champ-en-erreur' : ''}">
        <legend>Thématiques</legend>
        <div class="grille-champs">
            <c:forEach items="${referentiel.categories}" var="cat">
                <label class="case"><input type="checkbox" name="categories" value="<c:out value='${cat}'/>" ${formulaire.categorieCochee(cat) ? 'checked' : ''}> <c:out value="${cat}"/></label>
            </c:forEach>
        </div>
        <%@ include file="/WEB-INF/jsp/fragments/erreur-champ.jspf" %>
    </fieldset>
    <div class="actions">
        <button class="bouton" type="submit">${empty idJeu ? 'Ajouter le jeu' : 'Enregistrer les modifications'}</button>
        <a href="${ctx}/admin/jeux">Annuler</a>
    </div>
</form>

<c:if test="${not empty idJeu}">
    <form class="carton zone-danger marge-haut formulaire-large" method="post" action="${ctx}/admin/jeux/${idJeu}/suppression">
        <h2>Retirer ce jeu du catalogue</h2>
        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
        <p>Les commandes passées gardent le titre et le prix du jeu. Ses extensions éventuelles deviennent des jeux indépendants.</p>
        <label class="case champ"><input type="checkbox" name="confirmation" value="oui" required> Je confirme la suppression</label>
        <button class="bouton bouton-secondaire" type="submit">Supprimer le jeu</button>
    </form>
</c:if>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
