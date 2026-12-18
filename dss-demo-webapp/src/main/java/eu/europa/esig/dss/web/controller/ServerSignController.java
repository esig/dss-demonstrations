package eu.europa.esig.dss.web.controller;

import eu.europa.esig.dss.enumerations.DigestAlgorithm;
import eu.europa.esig.dss.enumerations.EncryptionAlgorithm;
import eu.europa.esig.dss.enumerations.SignatureAlgorithm;
import eu.europa.esig.dss.model.ToBeSigned;
import eu.europa.esig.dss.model.x509.CertificateToken;
import eu.europa.esig.dss.token.DSSPrivateKeyEntry;
import eu.europa.esig.dss.token.KeyStoreSignatureTokenConnection;
import eu.europa.esig.dss.web.exception.InternalServerException;
import eu.europa.esig.dss.web.model.SignResponse;
import eu.europa.esig.dss.web.model.serversign.TokenId;
import eu.europa.esig.dss.web.model.serversign.SignRequest;
import eu.europa.esig.dss.web.model.serversign.CertificatesResponse;
import eu.europa.esig.dss.web.model.serversign.ServerSignResponse;
import eu.europa.esig.dss.web.service.SigningCertificateListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping(value = "/server-sign")
public class ServerSignController {

    @Autowired
    protected KeyStoreSignatureTokenConnection remoteToken;

    @Autowired
    private SigningCertificateListService signingCertificateListService;

    @RequestMapping(value = "/certificates", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ServerSignResponse certificates(@RequestParam(value = "selectedCertificateId", required = false) String selectedCertificateId) throws IOException {
        if (selectedCertificateId != null) {
            try (KeyStoreSignatureTokenConnection token = signingCertificateListService.openToken()) {
                return certificatesFor(getSelectedKey(token, selectedCertificateId));
            }
        }
        return certificatesFor(getKey());
    }

    private ServerSignResponse certificatesFor(DSSPrivateKeyEntry key) {
        ServerSignResponse serverSignResponse = new ServerSignResponse();

        CertificatesResponse certificatesResponse = new CertificatesResponse();
        certificatesResponse.setTokenId(new TokenId());

        CertificateToken signingCertificate = key.getCertificate();
        certificatesResponse.setKeyId(signingCertificate.getDSSIdAsString());
        certificatesResponse.setCertificate(signingCertificate.getEncoded());
        certificatesResponse.setCertificateChain(Arrays.stream(key.getCertificateChain()).map(CertificateToken::getEncoded).collect(Collectors.toList()));
        certificatesResponse.setEncryptionAlgorithm(key.getEncryptionAlgorithm());

        serverSignResponse.setResponse(certificatesResponse);

        return serverSignResponse;
    }

    @RequestMapping(value = "/sign", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ServerSignResponse sign(@RequestBody SignRequest signRequest,
            @RequestParam(value = "selectedCertificateId", required = false) String selectedCertificateId) throws IOException {

        if (selectedCertificateId != null) {
            if (!selectedCertificateId.equals(signRequest.getKeyId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Signing certificate does not match the requested key");
            }
            try (KeyStoreSignatureTokenConnection token = signingCertificateListService.openToken()) {
                DSSPrivateKeyEntry key = getSelectedKey(token, selectedCertificateId);
                return signWith(token, key, signRequest);
            }
        }
        return signWith(remoteToken, getKey(), signRequest);
    }

    private ServerSignResponse signWith(KeyStoreSignatureTokenConnection token, DSSPrivateKeyEntry key, SignRequest signRequest) {
        ServerSignResponse serverSignResponse = new ServerSignResponse();

        SignResponse signResponse = new SignResponse();
        signResponse.setTokenId(signRequest.getTokenId());
        if (key.getEncryptionAlgorithm().isPQCAlgorithm()) {
            SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.forKey(key.getCertificate().getPublicKey());
            signResponse.setSignatureValue(token.sign(signRequest.getToBeSigned(), signatureAlgorithm, key).getValue());
        } else {
            signResponse.setSignatureValue(token.sign(signRequest.getToBeSigned(), signRequest.getDigestAlgorithm(), key).getValue());
        }

        serverSignResponse.setResponse(signResponse);

        return serverSignResponse;
    }

    protected CertificateToken getSigningCertificate() {
        return getKey().getCertificate();
    }

    protected List<byte[]> getCertificateChain() {
        return Arrays.stream(getKey().getCertificateChain()).map(CertificateToken::getEncoded).collect(Collectors.toList());
    }

    protected EncryptionAlgorithm getEncryptionAlgorithm() {
        return getKey().getEncryptionAlgorithm();
    }

    protected byte[] sign(ToBeSigned dtbs, DigestAlgorithm digestAlgorithm) {
        return remoteToken.sign(dtbs, digestAlgorithm, getKey()).getValue();
    }

    private DSSPrivateKeyEntry getKey() {
        return remoteToken.getKeys().iterator().next();
    }

    private DSSPrivateKeyEntry getSelectedKey(KeyStoreSignatureTokenConnection token, String certificateId) {
        return token.getKeys().stream()
                .filter(key -> key.getCertificate().getDSSIdAsString().equals(certificateId))
                .findFirst()
                .orElseThrow(() -> new InternalServerException("The selected certificate has no available private key in the signing certificate keystore"));
    }

}
