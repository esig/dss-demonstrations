
$('#selectSignatureLevel').empty();

loadSignatureLevels($('input[name=jwsSerializationType]:checked').val());

disableBase64UrlEncodedEtsiU(true);

$('input[name="jwsSerializationType"]:radio').change(
    function() {
    	loadSignatureLevels(this.value);
    });

$('#selectSignatureLevel').change(
    function() {
        loadBase64UrlEncodedEtsiU(this.value);
    });

function loadSignatureLevels(serializationType) {
	$('#selectSignatureLevel').empty();

    var process = $('#process').val();
    if ($('#nexu_ready_alert').is(':hidden')) {
        process += "_SERVER_SIGN";
    }

    $.ajax({
        type : "GET",
        url : "data/levelsBySerialization?serializationType=" + serializationType + "&process=" + process,
        dataType : "json",
        error : function(msg) {
            alert("Error !: " + msg);
        },
        success : function(data) {
            $.each(data, function(idx) {
                $('#selectSignatureLevel').append($('<option>', {
                    value: data[idx],
                    text: data[idx]
                }));
                loadBase64UrlEncodedEtsiU($('#selectSignatureLevel').val());
            });
        }
    });
}

function loadBase64UrlEncodedEtsiU(signatureLevel) {
    switch(signatureLevel) {
      case "JAdES-BASELINE-B":
        disableBase64UrlEncodedEtsiU(true);
        break;
      case "JAdES-BASELINE-T":
      case "JAdES-BASELINE-LT":
        case "JAdES-BASELINE-LTA":
        disableBase64UrlEncodedEtsiU(false);
        break;
      default:
        break;
    }
}

function disableBase64UrlEncodedEtsiU(disable) {
    var $base64UrlEncodedEtsiU = $('input[name="base64UrlEncodedEtsiU"][type="checkbox"]');
    var $base64UrlEncodedEtsiUHidden = $('input[name="base64UrlEncodedEtsiU"][type="hidden"]');
    if (disable) {
        $base64UrlEncodedEtsiU.prop('checked', true);
        $base64UrlEncodedEtsiU.prop("disabled", true);
        $base64UrlEncodedEtsiUHidden.prop("disabled", false);
    } else {
        $base64UrlEncodedEtsiU.prop("disabled", false);
        $base64UrlEncodedEtsiUHidden.prop("disabled", true);
    }
}