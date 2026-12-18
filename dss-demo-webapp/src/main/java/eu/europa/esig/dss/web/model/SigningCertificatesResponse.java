package eu.europa.esig.dss.web.model;

import java.util.List;

public class SigningCertificatesResponse {

    private List<SigningCertificateOption> certificates;

    public SigningCertificatesResponse(List<SigningCertificateOption> certificates) {
        this.certificates = certificates;
    }

    public List<SigningCertificateOption> getCertificates() {
        return certificates;
    }
}
