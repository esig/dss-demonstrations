package eu.europa.esig.dss.standalone.controller;

import eu.europa.esig.dss.spi.DSSSecurityProvider;
import eu.europa.esig.dss.standalone.source.PropertyReader;
import eu.europa.esig.dss.standalone.source.TLValidationJobExecutor;
import eu.europa.esig.dss.standalone.task.RefreshLOTLTask;
import eu.europa.esig.dss.tsl.job.TLValidationJob;
import eu.europa.esig.dss.utils.Utils;
import javafx.concurrent.WorkerStateEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.bouncycastle.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainController extends AbstractController {

    private static final Logger LOG = LoggerFactory.getLogger(MainController.class);

    public static final String NUMBER_OF_TRUSTED_CERTIFICATES = "Number of Trusted Certificates : ";

    @FXML
    public TabPane tabPane;

    @FXML
    private VBox signatureTab;

    @FXML
    private SignatureController signatureTabController;

    @FXML
    private VBox extensionTab;

    @FXML
    private ExtensionController extensionTabController;

    @FXML
    private VBox validationTab;

    @FXML
    private ValidationController validationTabController;

    @FXML
    private Button refreshLOTL;

    @FXML
    private HBox refreshBox;

    @FXML
    private Label nbCertificates;

    @FXML
    private Label warningLabel;

    private ProgressIndicator progressRefreshLOTL;

    private TLValidationJobExecutor jobBuilder;

    private TLValidationJob tlValidationJob;

    static {
        // Fix a freeze in Windows 10, JDK 8 and touchscreen
        System.setProperty("glass.accessible.force", "false");

        String bcRsaValidation = PropertyReader.getProperty("bc.rsa.max_mr_tests");
        if (Utils.isStringNotEmpty(bcRsaValidation)) {
            LOG.info("Set org.bouncycastle.rsa.max_mr_tests : {}", bcRsaValidation);
            System.setProperty("org.bouncycastle.rsa.max_mr_tests", bcRsaValidation);
        }
        String bcAllowWrongOidEncoding = PropertyReader.getProperty("bc.allow.wrong.oid.enc");
        if (Utils.isStringNotEmpty(bcAllowWrongOidEncoding)) {
            LOG.info("Set org.bouncycastle.asn1.allow_wrong_oid_enc : {}", bcAllowWrongOidEncoding);
            System.setProperty("org.bouncycastle.asn1.allow_wrong_oid_enc", bcAllowWrongOidEncoding);
        }
        String bcAsn1MaxConsDepth = PropertyReader.getProperty("bc.asn1.max_cons_depth");
        if (Utils.isStringNotEmpty(bcAsn1MaxConsDepth)) {
            LOG.info("Set {} : {}", Properties.ASN1_MAX_CONS_DEPTH, bcAsn1MaxConsDepth);
            System.setProperty(Properties.ASN1_MAX_CONS_DEPTH, bcAsn1MaxConsDepth);
        }
        String bcAllowZonelessUtctime = PropertyReader.getProperty("bc.asn1.allow_zoneless_utctime");
        if (Utils.isStringNotEmpty(bcAllowZonelessUtctime)) {
            LOG.info("Set {} : {}", Properties.ASN1_ALLOW_ZONELESS_UTCTIME, bcAllowZonelessUtctime);
            System.setProperty(Properties.ASN1_ALLOW_ZONELESS_UTCTIME, bcAllowZonelessUtctime);
        }
        String bcPkcs1StrictDigestInfo = PropertyReader.getProperty("bc.pkcs1.strict_digestinfo");
        if (Utils.isStringNotEmpty(bcPkcs1StrictDigestInfo)) {
            LOG.info("Set {} : {}", Properties.PKCS1_STRICT_DIGESTINFO, bcPkcs1StrictDigestInfo);
            System.setProperty(Properties.PKCS1_STRICT_DIGESTINFO, bcPkcs1StrictDigestInfo);
        }
        String bcTspAllowInconsistentSigningTime = PropertyReader.getProperty("bc.tsp.allow_inconsistent_signing_time");
        if (Utils.isStringNotEmpty(bcTspAllowInconsistentSigningTime)) {
            LOG.info("Set {} : {}", Properties.TSP_ALLOW_INCONSISTENT_SIGNING_TIME, bcTspAllowInconsistentSigningTime);
            System.setProperty(Properties.TSP_ALLOW_INCONSISTENT_SIGNING_TIME, bcTspAllowInconsistentSigningTime);
        }

        String xmlsecManifestMaxRefsCount = PropertyReader.getProperty("xmlsec.manifest.max.references");
        if (Utils.isStringNotEmpty(xmlsecManifestMaxRefsCount)) {
            LOG.info("Set org.apache.xml.security.maxReferences : {}", xmlsecManifestMaxRefsCount);
            System.setProperty("org.apache.xml.security.maxReferences", xmlsecManifestMaxRefsCount);
        }

        String securityProvider = PropertyReader.getProperty("security.provider");
        if (Utils.isStringNotEmpty(securityProvider)) {
            LOG.info("Security provider set : {}", securityProvider);
            DSSSecurityProvider.setSecurityProvider(securityProvider);
        }
        List<String> alternativeSecurityProviders = PropertyReader.getPropertyAsList("alternative.security.providers");
        if (Utils.isCollectionNotEmpty(alternativeSecurityProviders)) {
            LOG.info("Alternative security providers added : {}", alternativeSecurityProviders);
            DSSSecurityProvider.setAlternativeSecurityProviders(alternativeSecurityProviders.toArray(new String[0]));
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        signatureTabController.setStage(stage);
        extensionTabController.setStage(stage);
        validationTabController.setStage(stage);

        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getSelectionModel().selectFirst();

        //Create JobBuilder && TLValidationJob
        jobBuilder = TLValidationJobExecutor.getInstance();
        tlValidationJob = jobBuilder.job();
        tlValidationJob.offlineRefresh();
        warningLabel.setVisible(false);
        updateLabelText();

        refreshLOTL.setOnAction(event -> {
            final RefreshLOTLTask task = new RefreshLOTLTask(tlValidationJob);
            task.setOnRunning(new EventHandler<>() {
                @Override
                public void handle(WorkerStateEvent event) {
                    warningLabel.setVisible(false);
                    addLoader();
                }
            });

            task.setOnSucceeded(new EventHandler<>() {
                @Override
                public void handle(WorkerStateEvent event) {
                    removeLoader();
                    updateLabelText();
                }
            });

            task.setOnFailed(new EventHandler<>() {
                @Override
                public void handle(WorkerStateEvent event) {
                    removeLoader();
                    warningLabel.setVisible(true);
                }
            });

            //start Task
            Thread readValThread = new Thread(task);
            readValThread.setDaemon(true);
            readValThread.start();
        });
    }

    private void updateLabelText() {
        nbCertificates.setText(MainController.NUMBER_OF_TRUSTED_CERTIFICATES + jobBuilder.getCertificateSources().getNumberOfCertificates());
    }

    private void removeLoader() {
        refreshBox.getChildren().remove(progressRefreshLOTL);
    }

    private void addLoader() {
        removeLoader();
        progressRefreshLOTL = new ProgressIndicator();
        refreshBox.getChildren().add(progressRefreshLOTL);
    }

}
