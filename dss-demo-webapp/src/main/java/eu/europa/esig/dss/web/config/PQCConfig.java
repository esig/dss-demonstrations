package eu.europa.esig.dss.web.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import eu.europa.esig.dss.utils.Utils;
import jakarta.annotation.PostConstruct;

@Configuration
public class PQCConfig {

    private static final Logger LOG = LoggerFactory.getLogger(PQCConfig.class);

    @Value("${pqc.enable_draft_eastlake_rfc9231bis_xmlsec_uris:}")
    private String enableDraftEastlakeRfc9231bisXmlsecUris;

    @Value("${pqc.enable_draft_ietf_cose_sphincs_plus:}")
    private String enableDraftIetfCoseSphincsPlus;

    @PostConstruct
    public void init() {
        if (Utils.isStringNotEmpty(enableDraftEastlakeRfc9231bisXmlsecUris)) {
            LOG.info("Set eu.europa.esig.dss.xades.pqc.enable_ietf_draft_eastlake_rfc9231bis_xmlsec_uris : {}", enableDraftEastlakeRfc9231bisXmlsecUris);
            System.setProperty("eu.europa.esig.dss.xades.pqc.enable_ietf_draft_eastlake_rfc9231bis_xmlsec_uris", enableDraftEastlakeRfc9231bisXmlsecUris);
        }
        if (Utils.isStringNotEmpty(enableDraftIetfCoseSphincsPlus)) {
            LOG.info("Set eu.europa.esig.dss.jades.pqc.enable_draft-ietf-cose-sphincs-plus : {}", enableDraftEastlakeRfc9231bisXmlsecUris);
            System.setProperty("eu.europa.esig.dss.jades.pqc.enable_draft-ietf-cose-sphincs-plus", enableDraftIetfCoseSphincsPlus);
        }
    }
}
