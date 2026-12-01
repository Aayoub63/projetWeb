// Petites améliorations progressives : la page fonctionne aussi sans JavaScript.
// Aucun script en ligne (la politique CSP l'interdit) : tout passe par ce fichier.
(function () {
    "use strict";

    // Demande une confirmation avant les actions irréversibles (formulaires data-confirmer).
    document.addEventListener("submit", function (evenement) {
        var formulaire = evenement.target;
        var question = formulaire.getAttribute("data-confirmer");
        if (question && !window.confirm(question)) {
            evenement.preventDefault();
        }
    });

    // Marque la conversation affichée comme lue par un PATCH explicite :
    // le GET de la page reste sans effet de bord, comme l'exige HTTP.
    var cible = document.querySelector("[data-marquer-lu]");
    var entete = document.querySelector("meta[name=csrf-entete]");
    var jeton = document.querySelector("meta[name=csrf-jeton]");
    if (cible && entete && jeton) {
        var entetes = {
            "Content-Type": "application/merge-patch+json",
            "Accept": "application/json"
        };
        entetes[entete.content] = jeton.content;
        fetch(cible.getAttribute("data-marquer-lu"), {
            method: "PATCH",
            headers: entetes,
            credentials: "same-origin",
            body: JSON.stringify({ lu: true })
        });
    }
})();
