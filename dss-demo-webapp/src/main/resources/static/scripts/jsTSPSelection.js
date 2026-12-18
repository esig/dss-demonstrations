var useDefaultTSP = $('#useDefaultTSP');
var tspSelect = $('#selectTSP');

function isTSPSelectionAvailable() {
    var signatureLevel = $('#selectSignatureLevel').val() || '';
    return /[-_]BASELINE[-_](T|LT|LTA)$/.test(signatureLevel);
}

function updateTSPSelection() {
    var available = isTSPSelectionAvailable();
    var useDefault = useDefaultTSP.prop('checked');

    $('#tspSelection').toggle(available);
    $('#tspList').toggle(available && !useDefault);
    tspSelect.prop('disabled', !available || useDefault);
    tspSelect.prop('required', available && !useDefault);

    if (!available) {
        useDefaultTSP.prop('checked', true);
    }
}

useDefaultTSP.on('change', updateTSPSelection);
tspSelect.closest('form').on('reset', function() {
    setTimeout(updateTSPSelection, 0);
});
$('#selectSignatureLevel').on('change', updateTSPSelection);

var tspLevelObserver = new MutationObserver(updateTSPSelection);
tspLevelObserver.observe($('#selectSignatureLevel')[0], { childList: true });

updateTSPSelection();
