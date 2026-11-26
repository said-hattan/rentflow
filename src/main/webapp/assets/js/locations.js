/**
 * RentFlow — Module Locations — JavaScript écrit à la main
 * Rôle : aperçu du prix côté client + validation côté client des dates.
 * IMPORTANT : Le serveur recalcule toujours le prix définitif.
 */
(function () {
    'use strict';

    var vehiculeSelect  = document.getElementById('vehiculeId');
    var dateDebutInput  = document.getElementById('dateDebut');
    var dateFinInput    = document.getElementById('dateFin');
    var pricePreview    = document.getElementById('pricePreview');
    var nbJoursDisplay  = document.getElementById('nbJoursDisplay');
    var prixJourDisplay = document.getElementById('prixJourDisplay');
    var prixTotalDisplay= document.getElementById('prixTotalDisplay');
    var form            = document.getElementById('locationForm');

    /* ----------------------------------------------------------------
       Fixer la date minimum à aujourd'hui pour le date picker
    ---------------------------------------------------------------- */
    var today = new Date().toISOString().split('T')[0];
    if (dateDebutInput && !dateDebutInput.value) {
        dateDebutInput.min = today;
    }

    /* ----------------------------------------------------------------
       Mettre à jour le minimum de dateFin quand dateDebut change
    ---------------------------------------------------------------- */
    if (dateDebutInput && dateFinInput) {
        dateDebutInput.addEventListener('change', function () {
            var debut = this.value;
            if (debut) {
                // dateFin doit être > dateDebut (intervalle semi-ouvert)
                // On force au lendemain au minimum
                var minFin = new Date(debut);
                minFin.setDate(minFin.getDate() + 1);
                dateFinInput.min = minFin.toISOString().split('T')[0];
                if (dateFinInput.value && dateFinInput.value <= debut) {
                    dateFinInput.value = '';
                }
            }
            updatePricePreview();
        });
        dateFinInput.addEventListener('change', updatePricePreview);
    }

    if (vehiculeSelect) {
        vehiculeSelect.addEventListener('change', updatePricePreview);
    }

    /* ----------------------------------------------------------------
       Calcul de l'aperçu du prix
    ---------------------------------------------------------------- */
    function updatePricePreview() {
        if (!pricePreview) return;

        var prixJour  = getPrixJournalier();
        var dateDebut = dateDebutInput ? dateDebutInput.value : null;
        var dateFin   = dateFinInput   ? dateFinInput.value   : null;

        if (!prixJour || !dateDebut || !dateFin) {
            pricePreview.style.display = 'none';
            return;
        }

        var debut  = new Date(dateDebut);
        var fin    = new Date(dateFin);
        var diff   = fin - debut;         // millisecondes
        var nbJours = Math.floor(diff / (1000 * 60 * 60 * 24));

        if (nbJours <= 0) {
            pricePreview.style.display = 'none';
            return;
        }

        var total = (prixJour * nbJours).toFixed(2);
        nbJoursDisplay.textContent   = nbJours;
        prixJourDisplay.textContent  = prixJour.toLocaleString('fr-MA');
        prixTotalDisplay.textContent = parseFloat(total).toLocaleString('fr-MA');
        pricePreview.style.display   = 'block';
    }

    function getPrixJournalier() {
        if (!vehiculeSelect) return null;
        var opt = vehiculeSelect.options[vehiculeSelect.selectedIndex];
        if (!opt) return null;
        var val = opt.getAttribute('data-prix');
        return val ? parseFloat(val) : null;
    }

    /* ----------------------------------------------------------------
       Validation côté client à la soumission (le serveur revalide aussi)
    ---------------------------------------------------------------- */
    if (form) {
        form.addEventListener('submit', function (e) {
            var dateDebut = dateDebutInput ? dateDebutInput.value : null;
            var dateFin   = dateFinInput   ? dateFinInput.value   : null;

            if (dateDebut && dateFin && dateFin <= dateDebut) {
                e.preventDefault();
                alert('La date de fin doit être strictement postérieure à la date de début.');
                dateFinInput.focus();
                return false;
            }
        });
    }

}());
