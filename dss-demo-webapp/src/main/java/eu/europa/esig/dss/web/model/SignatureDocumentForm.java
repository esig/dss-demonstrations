package eu.europa.esig.dss.web.model;

import eu.europa.esig.dss.enumerations.ASiCContainerType;
import eu.europa.esig.dss.enumerations.SignaturePackaging;
import eu.europa.esig.dss.web.validation.AssertMultipartFile;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class SignatureDocumentForm extends AbstractSignatureForm implements ContainerDocumentForm {

	@AssertMultipartFile
	private MultipartFile documentToSign;

	@NotNull(message = "{error.signature.packaging.mandatory}")
	private SignaturePackaging signaturePackaging;

	private ASiCContainerType containerType;

	private boolean useDefaultSigningCertificate = true;

	private String signingCertificateId;

	private boolean useDefaultTSP = true;

	private String tspName;

	public boolean isUseDefaultTSP() {
		return useDefaultTSP;
	}

	public void setUseDefaultTSP(boolean useDefaultTSP) {
		this.useDefaultTSP = useDefaultTSP;
	}

	public String getTspName() {
		return tspName;
	}

	public void setTspName(String tspName) {
		this.tspName = tspName;
	}

	public String getSigningCertificateId() {
		return signingCertificateId;
	}

	public void setSigningCertificateId(String signingCertificateId) {
		this.signingCertificateId = signingCertificateId;
	}

	public boolean isUseDefaultSigningCertificate() {
		return useDefaultSigningCertificate;
	}

	public void setUseDefaultSigningCertificate(boolean useDefaultSigningCertificate) {
		this.useDefaultSigningCertificate = useDefaultSigningCertificate;
	}

	public MultipartFile getDocumentToSign() {
		return documentToSign;
	}

	public void setDocumentToSign(MultipartFile documentToSign) {
		this.documentToSign = documentToSign;
	}

	public SignaturePackaging getSignaturePackaging() {
		return signaturePackaging;
	}

	public void setSignaturePackaging(SignaturePackaging signaturePackaging) {
		this.signaturePackaging = signaturePackaging;
	}

	@Override
	public ASiCContainerType getContainerType() {
		return containerType;
	}

	public void setContainerType(ASiCContainerType containerType) {
		this.containerType = containerType;
	}

	@AssertTrue(message = "{error.to.sign.file.mandatory}")
	public boolean isDocumentToSign() {
		return (documentToSign != null) && (!documentToSign.isEmpty());
	}

}
