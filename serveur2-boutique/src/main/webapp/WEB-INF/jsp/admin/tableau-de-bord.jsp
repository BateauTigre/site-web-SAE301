<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Tableau de bord : ventes, stock et dons sur une période, avec export CSV. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Tableau de bord"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>
<c:set var="t" value="${tableau}"/>

<h1>Tableau de bord</h1>

<c:if test="${not empty messageFiltre}">
    <div class="message message-erreur" role="alert">
        <svg class="icone" aria-hidden="true"><use href="#i-alerte"/></svg>
        <p><c:out value="${messageFiltre}"/></p>
    </div>
</c:if>

<form class="formulaire-ligne" method="get" action="${ctx}/admin/tableau-de-bord">
    <label for="debut">Du</label>
    <input type="date" id="debut" name="debut" value="${t.debut}">
    <label for="fin">au</label>
    <input type="date" id="fin" name="fin" value="${t.fin}">
    <button class="bouton bouton-discret" type="submit">Afficher</button>
    <a class="bouton bouton-secondaire" href="${ctx}/admin/tableau-de-bord/export?debut=${t.debut}&amp;fin=${t.fin}">Exporter en CSV</a>
</form>

<h2 class="marge-haut">Ventes</h2>
<dl class="chiffres">
    <div><dt>Chiffre d'affaires</dt><dd><fmt:formatNumber value="${t.chiffreAffaires}" type="currency" currencyCode="EUR"/></dd></div>
    <div><dt>Commandes payées</dt><dd>${t.nombreCommandesPayees}</dd></div>
    <div><dt>Panier moyen</dt><dd><fmt:formatNumber value="${t.panierMoyen}" type="currency" currencyCode="EUR"/></dd></div>
    <div><dt>Articles vendus</dt><dd>${t.articlesVendus}</dd></div>
</dl>

<div class="deux-colonnes">
    <section class="carton">
        <h3>Jeux les plus vendus</h3>
        <c:choose>
            <c:when test="${empty t.jeuxLesPlusVendus}"><p>Aucune vente sur la période.</p></c:when>
            <c:otherwise>
                <c:set var="max" value="${t.jeuxLesPlusVendus[0].quantite}"/>
                <ul class="barres">
                    <c:forEach items="${t.jeuxLesPlusVendus}" var="l">
                        <li><span><c:out value="${l.libelle}"/></span><span class="barre" style="width: ${l.quantite * 100 / max}%"></span><strong>${l.quantite}</strong></li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
    <section class="carton">
        <h3>Commandes par statut</h3>
        <ul class="barres">
            <c:forEach items="${t.commandesParStatut}" var="e">
                <li><span><c:out value="${e.key}"/></span><span></span><strong>${e.value}</strong></li>
            </c:forEach>
        </ul>
        <h3 class="marge-haut">Catégories phares</h3>
        <c:choose>
            <c:when test="${empty t.categoriesPhares}"><p>Aucune donnée (ou catalogue indisponible).</p></c:when>
            <c:otherwise>
                <ul class="barres">
                    <c:forEach items="${t.categoriesPhares}" var="l">
                        <li><span><c:out value="${l.libelle}"/></span><span></span><strong>${l.quantite}</strong></li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<h2 class="marge-haut">Stock</h2>
<c:choose>
    <c:when test="${t.catalogueDisponible}">
        <dl class="chiffres">
            <div><dt>Valeur du stock</dt><dd><fmt:formatNumber value="${t.valeurStock}" type="currency" currencyCode="EUR"/></dd></div>
            <div><dt>Jeux en rupture</dt><dd>${t.nombreRuptures}</dd></div>
            <div><dt>Sous le seuil (${t.seuilAlerte})</dt><dd>${t.nombreSousSeuil}</dd></div>
        </dl>
    </c:when>
    <c:otherwise>
        <p>Le serveur catalogue ne répond pas : les indicateurs de stock ne sont pas disponibles.</p>
    </c:otherwise>
</c:choose>

<h2>Dons</h2>
<dl class="chiffres">
    <div><dt>Fiches reçues</dt><dd>${t.donsRecus}</dd></div>
    <div><dt>Validés</dt><dd>${t.donsValides}</dd></div>
    <div><dt>Refusés</dt><dd>${t.donsRefuses}</dd></div>
    <div><dt>Points distribués</dt><dd>${t.pointsDistribuesDons}</dd></div>
</dl>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>
