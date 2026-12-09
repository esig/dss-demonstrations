var signingCertificateSelect = $('#selectSigningCertificate');
var useDefaultSigningCertificate = $('#useDefaultSigningCertificate');
var digestAlgorithmInputs = $('input[name="digestAlgorithm"]');

function updateSigningCertificateSelection() {
    var useDefault = useDefaultSigningCertificate.prop('checked');
    $('#signingCertificateList').toggle(!useDefault);
    signingCertificateSelect.prop('disabled', useDefault);
    signingCertificateSelect.prop('required', !useDefault);
    updateDigestAlgorithmSelection();
}

function requiredCertificateDigest() {
    var name = signingCertificateSelect.find('option:selected').text();
    if (useDefaultSigningCertificate.prop('checked') || !name || name === 'self-signed-rsa') {
        return null;
    }
    return name === 'self-signed-ed448' ? 'SHAKE256_512' : 'SHA512';
}

function updateDigestAlgorithmSelection() {
    var locked = requiredCertificateDigest() !== null;
    digestAlgorithmInputs.prop('disabled', locked);
    if (locked) {
        digestAlgorithmInputs.filter('[value="SHA512"]').prop('checked', true);
    }
}

signingCertificateSelect.closest('form').on('formdata', function(event) {
    var digest = requiredCertificateDigest();
    if (digest) {
        event.originalEvent.formData.set('digestAlgorithm', digest);
    }
});

useDefaultSigningCertificate.on('change', updateSigningCertificateSelection);
signingCertificateSelect.on('change', updateDigestAlgorithmSelection);
updateSigningCertificateSelection();
useDefaultSigningCertificate.closest('form').on('reset', function() {
    setTimeout(updateSigningCertificateSelection, 0);
});

$('#signingCertificateSelection').on('loadSigningCertificates', function() {
    $.ajax({
        type: "GET",
        url: signingCertificateSelect.data('url'),
        dataType: "json",
        error: function(msg) {
            alert("Error loading signing certificates: " + msg.statusText);
        },
        success: function(data) {
            signingCertificateSelect.empty();
            $.each(data.certificates, function(idx, certificate) {
                signingCertificateSelect.append($('<option>', {
                    value: certificate.id,
                    text: certificate.name
                }));
            });
            signingCertificateSelect.val(signingCertificateSelect.data('selected') || signingCertificateSelect.find('option:first').val());
            updateDigestAlgorithmSelection();
        }
    });
});
