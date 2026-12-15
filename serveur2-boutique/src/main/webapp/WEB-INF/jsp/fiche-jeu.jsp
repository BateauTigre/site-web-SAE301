<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Fiche détaillée d'un jeu : caractéristiques, disponibilité, ajout au panier, extensions et avis. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${jeu.titre}"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<p class="fil"><a href="${ctx}/catalogue">Catalogue</a> / <c:out value="${jeu.titre}"/></p>

<div class="fiche">
    <div class="fiche-image">
        <img src="${ctx}/images/jeux/${fn:escapeXml(jeu.image())}" alt="Illustration de « ${fn:escapeXml(jeu.titre)} »" width="800" height="600">
    </div>

    <div>
        <h1><c:out value="${jeu.titre}"/></h1>
        <c:if test="${jeu.etat == 'OCCASION'}">
            <p><span class="statut statut-kraft">Occasion vérifiée</span></p>
        </c:if>
        <c:if test="${not empty jeu.distinctions}">
            <ul class="recompenses" aria-label="Récompenses">
                <c:forEach items="${jeu.distinctions}" var="d">
                    <li><svg class="icone" aria-hidden="true"><use href="#i-etoile"/></svg><c:out value="${d}"/></li>
                </c:forEach>
            </ul>
        </c:if>
        <c:if test="${not empty noteMoyenne}">
            <p>
                <a href="#avis">Note moyenne : <fmt:formatNumber value="${noteMoyenne}" maxFractionDigits="1"/> sur 5
                    (${fn:length(avis)} avis)</a>
            </p>
        </c:if>

        <p class="prix"><fmt:formatNumber value="${jeu.prix}" type="currency" currencyCode="EUR"/></p>
        <%@ include file="/WEB-INF/jsp/fragments/stock.jspf" %>

        <c:if test="${not jeu.enRupture() and not estAdmin}">
            <%-- On ne peut pas ajouter plus que le stock du magasin, moins ce qui est déjà dans le panier. --%>
            <c:set var="ajoutPossible" value="${jeu.quantiteStock - dansLePanier}"/>
            <c:choose>
                <c:when test="${ajoutPossible > 0}">
                    <form class="achat" method="post" action="${ctx}/panier/ajouter">
                        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                        <input type="hidden" name="idJeu" value="${jeu.idJeu}">
                        <div class="champ">
                            <label for="quantite">Quantité</label>
                            <input type="number" id="quantite" name="quantite" value="1" min="1"
                                   max="${ajoutPossible}" required inputmode="numeric">
                        </div>
                        <button class="bouton" type="submit">
                            <svg class="icone" aria-hidden="true"><use href="#i-panier"/></svg>
                            Ajouter au panier
                        </button>
                    </form>
                    <c:if test="${dansLePanier > 0}">
                        <p>Déjà ${dansLePanier} dans <a href="${ctx}/panier">votre panier</a>.</p>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <p class="carton carton-kraft">
                        Tous les exemplaires disponibles sont déjà dans <a href="${ctx}/panier">votre panier</a>.
                    </p>
                </c:otherwise>
            </c:choose>
        </c:if>

        <dl class="caracteristiques">
            <div><dt>Joueurs</dt><dd><c:out value="${jeu.joueursTexte()}"/></dd></div>
            <div><dt>Âge</dt><dd>Dès ${jeu.ageMinimum} ans</dd></div>
            <c:if test="${not empty jeu.dureePartie}">
                <div><dt>Durée d'une partie</dt><dd>${jeu.dureePartie} min</dd></div>
            </c:if>
            <div><dt>Éditeur</dt><dd><c:out value="${jeu.societe}"/></dd></div>
            <c:if test="${not empty jeu.dateParution}">
                <div><dt>Parution</dt><dd>${jeu.dateParution.year}</dd></div>
            </c:if>
            <div><dt>Thèmes</dt><dd><c:out value="${fn:join(jeu.categories.toArray(), ', ')}"/></dd></div>
        </dl>

        <c:if test="${not empty jeu.description}">
            <h2>Le jeu</h2>
            <p><c:out value="${jeu.description}"/></p>
        </c:if>

        <c:if test="${not empty jeu.jeuDeBase}">
            <p>Ceci est une extension : il faut le jeu de base
                <a href="${ctx}/jeux/${jeu.jeuDeBase.idJeu}"><c:out value="${jeu.jeuDeBase.titre}"/></a> pour y jouer.</p>
        </c:if>
        <c:if test="${not empty jeu.extensions}">
            <h2>Extensions</h2>
            <ul>
                <c:forEach items="${jeu.extensions}" var="ext">
                    <li><a href="${ctx}/jeux/${ext.idJeu}"><c:out value="${ext.titre}"/></a></li>
                </c:forEach>
            </ul>
        </c:if>
    </div>
</div>

<section id="avis" aria-labelledby="titre-avis">
    <div class="entete-section">
        <h2 id="titre-avis">Avis des joueurs</h2>
    </div>
    <div class="deux-colonnes">
        <div>
            <c:choose>
                <c:when test="${empty avis}">
                    <p>Pas encore d'avis sur ce jeu.</p>
                </c:when>
                <c:otherwise>
                    <ul class="liste-avis">
                        <c:forEach items="${avis}" var="a">
                            <li>
                                <span class="note" role="img" aria-label="${a.note} sur 5">
                                    <c:forEach begin="1" end="5" var="i">
                                        <svg class="${i <= a.note ? 'pleine' : 'vide-etoile'}" aria-hidden="true"><use href="#i-etoile"/></svg>
                                    </c:forEach>
                                </span>
                                <strong><c:out value="${a.client.nomAffiche}"/></strong>, le ${a.dateTexte}
                                <c:if test="${not empty a.commentaire}">
                                    <p><c:out value="${a.commentaire}"/></p>
                                </c:if>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </div>
        <div>
            <c:choose>
                <c:when test="${peutDonnerAvis}">
                    <form class="carton" method="post" action="${ctx}/avis">
                        <input type="hidden" name="_csrf" value="${sessionScope.jetonCsrf}">
                        <input type="hidden" name="idJeu" value="${jeu.idJeu}">
                        <h3>Donner votre avis</h3>
                        <fieldset class="choix">
                            <legend>Votre note</legend>
                            <div class="etoiles-saisie">
                                <c:forEach begin="1" end="5" var="i">
                                    <label><input type="radio" name="note" value="${i}" required> ${i}</label>
                                </c:forEach>
                            </div>
                        </fieldset>
                        <div class="champ">
                            <label for="commentaire">Commentaire (facultatif)</label>
                            <textarea id="commentaire" name="commentaire" maxlength="1000"><c:out value="${commentaireSaisi}"/></textarea>
                        </div>
                        <button class="bouton" type="submit">Publier mon avis</button>
                    </form>
                </c:when>
                <c:when test="${estClient}">
                    <p>Vous pourrez noter ce jeu après l'avoir acheté (un avis par jeu).</p>
                </c:when>
                <c:when test="${not estAdmin}">
                    <p><a href="${ctx}/connexion?retour=/jeux/${jeu.idJeu}">Connectez-vous</a> pour noter un jeu que vous avez acheté.</p>
                </c:when>
            </c:choose>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
