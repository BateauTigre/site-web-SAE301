<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Catalogue avec filtres multicritères (Composite côté serveur 1) et tri (Strategy).
     Le formulaire est en GET : l'adresse de la page garde les filtres (lien partageable, bouton retour). --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Catalogue"/>
<c:set var="scriptPage" value="curseur.js"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>
<c:set var="requete" value="${requestScope['jakarta.servlet.forward.query_string']}"/>
<c:set var="retourCarte" value="/catalogue${empty requete ? '' : '?'}${requete}"/>

<h1>Catalogue</h1>

<div class="catalogue">
    <form class="filtres tapis" method="get" action="${ctx}/catalogue" aria-labelledby="titre-filtres">
        <h2 id="titre-filtres">Filtrer</h2>

        <%-- Les champs sont pré-remplis avec les bornes du catalogue entier (prix le plus bas / le plus haut,
             nombre de joueurs minimum / maximum), calculées par le serveur 1. --%>
        <fieldset>
            <legend>Prix (€)</legend>
            <div class="paire">
                <div>
                    <label for="prixMin">De</label>
                    <input type="number" id="prixMin" name="prixMin" min="${prixPlancher}" max="${prixPlafond}" step="0.01" inputmode="decimal"
                           value="<c:out value='${empty recherche.prixMin ? prixPlancher : recherche.prixMin}'/>">
                </div>
                <div>
                    <label for="prixMax">À</label>
                    <input type="number" id="prixMax" name="prixMax" min="${prixPlancher}" max="${prixPlafond}" step="0.01" inputmode="decimal"
                           value="<c:out value='${empty recherche.prixMax ? prixPlafond : recherche.prixMax}'/>">
                </div>
            </div>
            <%-- Double curseur : affiché seulement si JavaScript fonctionne (curseur.js) --%>
            <div class="curseur-double" data-min="prixMin" data-max="prixMax" hidden>
                <div class="piste"></div>
                <input type="range" min="${prixPlancher}" max="${prixPlafond}" step="1" aria-label="Prix minimum" tabindex="-1">
                <input type="range" min="${prixPlancher}" max="${prixPlafond}" step="1" aria-label="Prix maximum" tabindex="-1">
            </div>
        </fieldset>

        <fieldset>
            <legend>Nombre de joueurs</legend>
            <div class="paire">
                <div>
                    <label for="joueursMin">Au moins</label>
                    <input type="number" id="joueursMin" name="joueursMin" min="${joueursPlancher}" max="${joueursPlafond}" inputmode="numeric"
                           value="<c:out value='${empty recherche.joueursMin ? joueursPlancher : recherche.joueursMin}'/>">
                </div>
                <div>
                    <label for="joueursMax">Au plus</label>
                    <input type="number" id="joueursMax" name="joueursMax" min="${joueursPlancher}" max="${joueursPlafond}" inputmode="numeric"
                           value="<c:out value='${empty recherche.joueursMax ? joueursPlafond : recherche.joueursMax}'/>">
                </div>
            </div>
            <div class="curseur-double" data-min="joueursMin" data-max="joueursMax" hidden>
                <div class="piste"></div>
                <input type="range" min="${joueursPlancher}" max="${joueursPlafond}" step="1" aria-label="Nombre minimum de joueurs" tabindex="-1">
                <input type="range" min="${joueursPlancher}" max="${joueursPlafond}" step="1" aria-label="Nombre maximum de joueurs" tabindex="-1">
            </div>
        </fieldset>

        <fieldset>
            <legend>État</legend>
            <div class="jetons">
                <label class="jeton">
                    <input type="checkbox" name="etat" value="NEUF" ${recherche.etatCoche('NEUF') ? 'checked' : ''}>
                    <span>Neuf</span>
                </label>
                <label class="jeton">
                    <input type="checkbox" name="etat" value="OCCASION" ${recherche.etatCoche('OCCASION') ? 'checked' : ''}>
                    <span>Occasion</span>
                </label>
            </div>
        </fieldset>

        <div class="champ">
            <label for="theme">Thème</label>
            <select id="theme" name="theme">
                <option value="">Tous les thèmes</option>
                <c:forEach items="${categories}" var="categorie">
                    <option value="<c:out value='${categorie}'/>" ${recherche.theme == categorie ? 'selected' : ''}><c:out value="${categorie}"/></option>
                </c:forEach>
            </select>
        </div>

        <div class="champ">
            <label for="format">Type de jeu</label>
            <select id="format" name="format">
                <option value="">Tous les types</option>
                <c:forEach items="${formats}" var="f">
                    <option value="${f}" ${recherche.format == f ? 'selected' : ''}>${fn:substring(f, 0, 1)}${fn:toLowerCase(fn:substring(f, 1, fn:length(f)))}</option>
                </c:forEach>
            </select>
        </div>

        <div class="champ">
            <label for="age">Âge du plus jeune joueur</label>
            <select id="age" name="age">
                <option value="">Tous les âges</option>
                <c:forEach items="${ages}" var="a">
                    <option value="${a}" ${recherche.age == a ? 'selected' : ''}>${a} ans</option>
                </c:forEach>
            </select>
        </div>

        <input type="hidden" name="tri" value="<c:out value='${recherche.tri}'/>">
        <div class="actions">
            <button class="bouton" type="submit">Afficher les jeux</button>
            <c:if test="${recherche.filtreActif}">
                <a href="${ctx}/catalogue">Effacer les filtres</a>
            </c:if>
        </div>
    </form>

    <section aria-labelledby="titre-resultats">
        <c:if test="${not empty messageFiltre}">
            <div class="message message-erreur" role="alert">
                <svg class="icone" aria-hidden="true"><use href="#i-alerte"/></svg>
                <p><c:out value="${messageFiltre}"/> Tout le catalogue est affiché.</p>
            </div>
        </c:if>
        <div class="resultats-entete">
            <p id="titre-resultats" role="status">${fn:length(jeux)} jeu${fn:length(jeux) > 1 ? 'x' : ''}</p>
            <form class="formulaire-ligne formulaire-tri" method="get" action="${ctx}/catalogue">
                <%-- On recopie les filtres pour que le changement de tri les garde. --%>
                <c:forEach items="${paramValues}" var="p">
                    <c:if test="${p.key != 'tri'}">
                        <c:forEach items="${p.value}" var="v">
                            <input type="hidden" name="<c:out value='${p.key}'/>" value="<c:out value='${v}'/>">
                        </c:forEach>
                    </c:if>
                </c:forEach>
                <label for="tri">Trier par</label>
                <select id="tri" name="tri">
                    <option value="date" ${empty recherche.tri or recherche.tri == 'date' ? 'selected' : ''}>Nouveautés d'abord</option>
                    <option value="prix" ${recherche.tri == 'prix' ? 'selected' : ''}>Prix croissant</option>
                    <option value="prix-desc" ${recherche.tri == 'prix-desc' ? 'selected' : ''}>Prix décroissant</option>
                    <option value="titre" ${recherche.tri == 'titre' ? 'selected' : ''}>Titre (A à Z)</option>
                </select>
                <button class="bouton bouton-discret" type="submit">Trier</button>
            </form>
        </div>

        <c:choose>
            <c:when test="${empty jeux}">
                <div class="vide">
                    <h2>Aucun jeu ne correspond à ces critères</h2>
                    <p>Élargissez la tranche de prix ou le nombre de joueurs, ou effacez les filtres.</p>
                    <a class="bouton bouton-secondaire" href="${ctx}/catalogue">Effacer les filtres</a>
                </div>
            </c:when>
            <c:otherwise>
                <ul class="boites">
                    <c:forEach items="${jeux}" var="jeu">
                        <li><%@ include file="/WEB-INF/jsp/fragments/carte-jeu.jspf" %></li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
