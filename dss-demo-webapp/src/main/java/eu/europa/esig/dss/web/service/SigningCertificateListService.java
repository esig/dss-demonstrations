package eu.europa.esig.dss.web.service;

import eu.europa.esig.dss.model.x509.CertificateToken;
import eu.europa.esig.dss.spi.DSSASN1Utils;
import eu.europa.esig.dss.token.KeyStoreSignatureTokenConnection;
import eu.europa.esig.dss.web.model.SigningCertificateOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;

@Service
public class SigningCertificateListService {

	private final Resource keystore;
	private final String keystoreType;
	private final String keystorePassword;

	public SigningCertificateListService(@Value("${dss.signing.certificate.list.keystore.location}") Resource keystore,
			@Value("${dss.signing.certificate.list.keystore.type}") String keystoreType,
			@Value("${dss.signing.certificate.list.keystore.password}") String keystorePassword) {
		this.keystore = keystore;
		this.keystoreType = keystoreType;
		this.keystorePassword = keystorePassword;
	}

	public List<String> getSubjectNames() throws IOException, GeneralSecurityException {
		List<String> subjectNames = new ArrayList<>();
		for (SigningCertificateOption certificate : getCertificates()) {
			subjectNames.add(certificate.getName());
		}
		return subjectNames;
	}

	public List<SigningCertificateOption> getCertificates() throws IOException, GeneralSecurityException {
		KeyStore store = KeyStore.getInstance(keystoreType);
		try (InputStream input = keystore.getInputStream()) {
			store.load(input, keystorePassword.toCharArray());
		}

		List<SigningCertificateOption> certificates = new ArrayList<>();
		Enumeration<String> aliases = store.aliases();
		while (aliases.hasMoreElements()) {
			String alias = aliases.nextElement();
			Certificate certificate = store.getCertificate(alias);
			if (!(certificate instanceof X509Certificate)) {
				throw new GeneralSecurityException("Keystore entry is not an X.509 certificate: " + alias);
			}
			CertificateToken token = new CertificateToken((X509Certificate) certificate);
			certificates.add(new SigningCertificateOption(token.getDSSIdAsString(), getCommonName(token)));
		}
		certificates.sort(Comparator.comparing(SigningCertificateOption::getName, String.CASE_INSENSITIVE_ORDER));
		return certificates;
	}

	public KeyStoreSignatureTokenConnection openToken() throws IOException {
		try (InputStream input = keystore.getInputStream()) {
			return new KeyStoreSignatureTokenConnection(input, keystoreType,
					new KeyStore.PasswordProtection(keystorePassword.toCharArray()));
		}
	}

	static String getCommonName(CertificateToken certificate) throws GeneralSecurityException {
		String commonName = DSSASN1Utils.getSubjectCommonName(certificate);
		if (commonName == null || commonName.isEmpty()) {
			throw new GeneralSecurityException("Certificate subject does not contain a CN");
		}
		return commonName;
	}
}
