/*
 * Petit script commun à toutes les pages. Le site fonctionne sans lui ; il améliore seulement le confort.
 *
 * 1. Garder la position dans la page : après un formulaire (ajout au panier, quantité, filtres...),
 *    le serveur renvoie une redirection et le navigateur réaffiche la page tout en haut.
 *    Juste avant l'envoi, on note la position de défilement ; si la page suivante est la même page,
 *    on y revient. (sessionStorage : mémoire de l'onglet, effacée à sa fermeture.)
 * 2. Bulles de message : bouton Fermer, et disparition des confirmations après 6 secondes
 *    (les messages d'erreur restent jusqu'à ce qu'on les ferme).
 */
(function () {
    var CLE = 'positionAvantEnvoi';

    // 1a. Avant chaque envoi de formulaire : mémoriser la page et la position.
    document.addEventListener('submit', function () {
        try {
            sessionStorage.setItem(CLE, JSON.stringify({
                chemin: location.pathname,
                y: window.scrollY,
                heure: Date.now()
            }));
        } catch (e) {
            // stockage indisponible (navigation privée stricte) : on ne fait rien
        }
    });

    // 1b. Au chargement : revenir à la position si on est revenu sur la même page juste après l'envoi.
    try {
        var memoire = JSON.parse(sessionStorage.getItem(CLE) || 'null');
        sessionStorage.removeItem(CLE);
        if (memoire && memoire.chemin === location.pathname && Date.now() - memoire.heure < 15000 && !location.hash) {
            window.scrollTo(0, memoire.y);
        }
    } catch (e) {
        // mémoire illisible : on reste en haut de la page
    }

    // 2. Bulles de message.
    var bulles = document.querySelector('.bulles');
    if (!bulles) {
        return;
    }
    // Si le bandeau des cookies est affiché en bas, les bulles se placent au-dessus.
    var bandeau = document.querySelector('.bandeau-cookies');
    if (bandeau) {
        bulles.style.bottom = (bandeau.offsetHeight + 16) + 'px';
    }
    bulles.querySelectorAll('.bulle').forEach(function (bulle) {
        var fermer = function () {
            bulle.classList.add('bulle-sortie');
            setTimeout(function () { bulle.remove(); }, 250);
        };
        var bouton = bulle.querySelector('.bulle-fermer');
        bouton.hidden = false;
        bouton.addEventListener('click', fermer);
        if (bulle.dataset.disparait === 'oui') {
            var minuterie = setTimeout(fermer, 6000);
            // On laisse le temps de lire : pas de disparition tant que la souris ou le clavier est dessus.
            bulle.addEventListener('mouseenter', function () { clearTimeout(minuterie); });
            bulle.addEventListener('focusin', function () { clearTimeout(minuterie); });
        }
    });
})();
