/*
 * Doubles curseurs de la page catalogue (prix et nombre de joueurs).
 *
 * Amélioration facultative : sans JavaScript, les deux champs nombre ("De" / "À", "Au moins" / "Au plus")
 * suffisent. Avec JavaScript, on affiche deux curseurs superposés, synchronisés avec ces deux champs
 * (ce sont toujours les champs nombre qui sont envoyés au serveur).
 * Les bornes (min / max des curseurs) sont celles du catalogue entier, écrites par la JSP.
 */
document.querySelectorAll('.curseur-double').forEach(function (bloc) {
    var champMin = document.getElementById(bloc.dataset.min);
    var champMax = document.getElementById(bloc.dataset.max);
    var curseurs = bloc.querySelectorAll('input[type="range"]');
    var curseurMin = curseurs[0];
    var curseurMax = curseurs[1];
    var borneMin = Number(curseurMin.min);
    var borneMax = Number(curseurMin.max);

    curseurMin.value = champMin.value || borneMin;
    curseurMax.value = champMax.value || borneMax;
    bloc.hidden = false;

    // Curseur -> champ : un curseur ne peut pas dépasser l'autre.
    curseurMin.addEventListener('input', function () {
        if (Number(curseurMin.value) > Number(curseurMax.value)) {
            curseurMin.value = curseurMax.value;
        }
        champMin.value = curseurMin.value;
    });
    curseurMax.addEventListener('input', function () {
        if (Number(curseurMax.value) < Number(curseurMin.value)) {
            curseurMax.value = curseurMin.value;
        }
        champMax.value = curseurMax.value;
    });

    // Champ -> curseur : la saisie au clavier reste possible.
    champMin.addEventListener('input', function () {
        curseurMin.value = champMin.value || borneMin;
    });
    champMax.addEventListener('input', function () {
        curseurMax.value = champMax.value || borneMax;
    });
});
