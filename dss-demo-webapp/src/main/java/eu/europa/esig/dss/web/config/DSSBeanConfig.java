package eu.europa.esig.dss.web.config;

import eu.europa.esig.dss.alert.Alert;
import eu.europa.esig.dss.alert.ExceptionOnStatusAlert;
import eu.europa.esig.dss.asic.cades.signature.ASiCWithCAdESService;
import eu.europa.esig.dss.asic.xades.signature.ASiCWithXAdESService;
import eu.europa.esig.dss.attestation.mdoc.creation.MdocService;
import eu.europa.esig.dss.attestation.revocation.source.OnlineAttestationRevocationSource;
import eu.europa.esig.dss.attestation.sd.jwt.creation.SDJWTService;
import eu.europa.esig.dss.cades.signature.CAdESService;
import eu.europa.esig.dss.cbades.signature.CBAdESService;
import eu.europa.esig.dss.jades.signature.JAdESService;
import eu.europa.esig.dss.lote.job.LoTEValidationJob;
import eu.europa.esig.dss.lote.source.LoLoTESource;
import eu.europa.esig.dss.lote.sync.LoTEExpirationAndSignatureCheckStrategy;
import eu.europa.esig.dss.lote.source.LoTESource;
import eu.europa.esig.dss.model.DSSException;
import eu.europa.esig.dss.model.tsl.LOTLInfo;
import eu.europa.esig.dss.model.tsl.TLInfo;
import eu.europa.esig.dss.model.tsl.TrustServiceStatusAndInformationExtensions;
import eu.europa.esig.dss.pades.signature.ExternalCMSService;
import eu.europa.esig.dss.pades.signature.PAdESService;
import eu.europa.esig.dss.pades.signature.PAdESWithExternalCMSService;
import eu.europa.esig.dss.service.SecureRandomNonceSource;
import eu.europa.esig.dss.service.crl.FileCacheCRLSource;
import eu.europa.esig.dss.service.crl.JdbcCacheCRLSource;
import eu.europa.esig.dss.service.crl.OnlineCRLSource;
import eu.europa.esig.dss.service.http.commons.CommonsDataLoader;
import eu.europa.esig.dss.service.http.commons.CommonsHttpClientResponseHandler;
import eu.europa.esig.dss.service.http.commons.FileCacheDataLoader;
import eu.europa.esig.dss.service.http.commons.OCSPDataLoader;
import eu.europa.esig.dss.service.http.proxy.ProxyConfig;
import eu.europa.esig.dss.service.ocsp.FileCacheOCSPSource;
import eu.europa.esig.dss.service.ocsp.JdbcCacheOCSPSource;
import eu.europa.esig.dss.service.ocsp.OnlineOCSPSource;
import eu.europa.esig.dss.service.x509.aia.JdbcCacheAIASource;
import eu.europa.esig.dss.spi.attestation.revocation.AttestationRevocationSource;
import eu.europa.esig.dss.spi.client.http.DSSFileLoader;
import eu.europa.esig.dss.spi.client.http.IgnoreDataLoader;
import eu.europa.esig.dss.spi.client.http.Protocol;
import eu.europa.esig.dss.spi.lote.TrustedEntitiesCertificateSource;
import eu.europa.esig.dss.spi.policy.SignaturePolicyProvider;
import eu.europa.esig.dss.spi.tsl.TrustedListsCertificateSource;
import eu.europa.esig.dss.spi.validation.CertificateVerifier;
import eu.europa.esig.dss.spi.validation.CommonCertificateVerifier;
import eu.europa.esig.dss.spi.x509.CertificateSource;
import eu.europa.esig.dss.spi.x509.CommonTrustedCertificateSource;
import eu.europa.esig.dss.spi.x509.KeyStoreCertificateSource;
import eu.europa.esig.dss.spi.x509.aia.AIASource;
import eu.europa.esig.dss.spi.x509.aia.DefaultAIASource;
import eu.europa.esig.dss.spi.x509.revocation.crl.CRLSource;
import eu.europa.esig.dss.spi.x509.revocation.ocsp.OCSPSource;
import eu.europa.esig.dss.spi.x509.tsp.TSPSource;
import eu.europa.esig.dss.token.KeyStoreSignatureTokenConnection;
import eu.europa.esig.dss.tsl.alerts.LOTLAlert;
import eu.europa.esig.dss.tsl.alerts.TLAlert;
import eu.europa.esig.dss.tsl.alerts.detections.LOTLLocationChangeDetection;
import eu.europa.esig.dss.tsl.alerts.detections.OJUrlChangeDetection;
import eu.europa.esig.dss.tsl.alerts.detections.TLExpirationDetection;
import eu.europa.esig.dss.tsl.alerts.detections.TLSignatureErrorDetection;
import eu.europa.esig.dss.tsl.alerts.detections.TSLSequenceNumberErrorDetection;
import eu.europa.esig.dss.tsl.alerts.handlers.log.LogLOTLLocationChangeAlertHandler;
import eu.europa.esig.dss.tsl.alerts.handlers.log.LogOJUrlChangeAlertHandler;
import eu.europa.esig.dss.tsl.alerts.handlers.log.LogTLExpirationAlertHandler;
import eu.europa.esig.dss.tsl.alerts.handlers.log.LogTLSignatureErrorAlertHandler;
import eu.europa.esig.dss.tsl.alerts.handlers.log.LogTSLSequenceNumberErrorAlertHandler;
import eu.europa.esig.dss.tsl.function.GrantedOrRecognizedAtNationalLevelTrustAnchorPeriodPredicate;
import eu.europa.esig.dss.tsl.function.OfficialJournalSchemeInformationURI;
import eu.europa.esig.dss.tsl.function.TrustAnchorPeriodPredicate;
import eu.europa.esig.dss.tsl.function.TypeOtherTSLPointer;
import eu.europa.esig.dss.tsl.function.XMLOtherTSLPointer;
import eu.europa.esig.dss.tsl.job.TLValidationJob;
import eu.europa.esig.dss.tsl.sha2.Sha2FileCacheDataLoader;
import eu.europa.esig.dss.tsl.source.LOTLSource;
import eu.europa.esig.dss.tsl.sync.ExpirationAndSignatureCheckStrategy;
import eu.europa.esig.dss.utils.Utils;
import eu.europa.esig.dss.ws.attestation.creation.common.RemoteAttestationPresentationService;
import eu.europa.esig.dss.ws.attestation.creation.common.RemoteAttestationPresentationServiceImpl;
import eu.europa.esig.dss.ws.attestation.creation.common.RemoteAttestationSDCreationService;
import eu.europa.esig.dss.ws.attestation.creation.common.RemoteAttestationSDCreationServiceImpl;
import eu.europa.esig.dss.ws.attestation.validation.common.RemoteAttestationValidationService;
import eu.europa.esig.dss.ws.cert.validation.common.RemoteCertificateValidationService;
import eu.europa.esig.dss.ws.server.signing.common.RemoteSignatureTokenConnection;
import eu.europa.esig.dss.ws.server.signing.common.RemoteSignatureTokenConnectionImpl;
import eu.europa.esig.dss.ws.signature.common.RemoteDocumentSignatureServiceImpl;
import eu.europa.esig.dss.ws.signature.common.RemoteExternalCMSService;
import eu.europa.esig.dss.ws.signature.common.RemoteExternalCMSServiceImpl;
import eu.europa.esig.dss.ws.signature.common.RemoteListOfTrustedEntitiesSignatureServiceImpl;
import eu.europa.esig.dss.ws.signature.common.RemoteMultipleDocumentsSignatureServiceImpl;
import eu.europa.esig.dss.ws.signature.common.RemotePAdESWithExternalCMSService;
import eu.europa.esig.dss.ws.signature.common.RemotePAdESWithExternalCMSServiceImpl;
import eu.europa.esig.dss.ws.signature.common.RemoteTrustedListSignatureServiceImpl;
import eu.europa.esig.dss.ws.timestamp.remote.RemoteTimestampService;
import eu.europa.esig.dss.ws.validation.common.RemoteDocumentValidationService;
import eu.europa.esig.dss.xades.signature.XAdESService;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.ImportResource;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore.PasswordProtection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
@ComponentScan(basePackages = { "eu.europa.esig.dss.web.job", "eu.europa.esig.dss.web.service" })
@Import({ PropertiesConfig.class, JdbcConfig.class, ProxyConfiguration.class, WebSecurityConfiguration.class,
		SchedulingConfig.class })
@ImportResource({ "${tsp-source}" })
public class DSSBeanConfig {

	private static final Logger LOG = LoggerFactory.getLogger(DSSBeanConfig.class);

	@Value("${default.validation.policy}")
	private String defaultValidationPolicy;

	@Value("${default.cryptographic.suite.xml:}")
	private String defaultCryptographicSuiteXml;

	@Value("${default.cryptographic.suite.json:}")
	private String defaultCryptographicSuiteJson;

	@Value("${default.certificate.validation.policy}")
	private String defaultCertificateValidationPolicy;

	@Value("${default.qwac.validation.policy}")
	private String defaultQWACValidationPolicy;

	@Value("${default.attestation.validation.policy}")
	private String defaultAttestationValidationPolicy;

	@Value("${current.lotl.url}")
	private String lotlUrl;

	@Value("${lotl.country.code}")
	private String lotlCountryCode;

	@Value("${current.oj.url}")
	private String currentOjUrl;

	@Value("${oj.content.keystore.type}")
	private String ksType;

	@Value("${oj.content.keystore.filename}")
	private String ksFilename;

	@Value("${oj.content.keystore.password}")
	private String ksPassword;

	@Value("${tl.loader.trust.all}")
	private boolean tlTrustAllStrategy;

	@Value("${tl.loader.lotl.use.sunset.date}")
	private boolean useSunsetDate;

	@Value("${tl.loader.lotl.tl.versions}")
	private List<Integer> lotlTLVersions;

	@Value("${tl.loader.cache.folder:}")
	private String tlCacheFolder;

	@Value("${tl.loader.ades.enabled}")
	private boolean adesLotlEnabled;

	@Value("${tl.loader.ades.lotlUrl}")
	private String adesLotlUrl;

	@Value("${tl.loader.ades.keystore.type}")
	private String adesKeyStoreType;

	@Value("${tl.loader.ades.keystore.filename}")
	private String adesKeyStoreFilename;

	@Value("${tl.loader.ades.keystore.password}")
	private String adesKeyStorePassword;

	@Value("${tl.loader.ades.tsl.type}")
	private String adesTSLType;

	@Value("${tl.loader.ades.tsl.status.list}")
	private List<String> adesTSLStatusList;

	@Value("${tl.loader.ades.tl.versions}")
	private List<Integer> adesTLVersions;

	@Value("${tl.loader.alert.tl.signature.enable}")
	private boolean tlAlertSignatureEnabled;

	@Value("${tl.loader.alert.tl.expiration.enable}")
	private boolean tlAlertExpirationEnabled;

	@Value("${tl.loader.alert.tl.sequence.number.enable}")
	private boolean tlAlertSequenceNumberEnabled;

	@Value("${tl.loader.alert.lotl.url.enable}")
	private boolean lotlAlertLocationEnabled;

	@Value("${tl.loader.alert.lotl.oj.url.enable}")
	private boolean lotlAlertOJUrlEnabled;

	@Value("${tl.loader.sync.lotl.invalid}")
	private boolean syncLotlInvalid;

	@Value("${tl.loader.sync.lotl.expired}")
	private boolean syncLotlExpired;

	@Value("${tl.loader.sync.tl.invalid}")
	private boolean syncTlInvalid;

	@Value("${tl.loader.sync.tl.expired}")
	private boolean syncTlExpired;

	@Value("${cron.lote.loader.enable}")
	private boolean loteEnabled;

	@Value("${lote.loader.loloteUrl}")
	private String loloteUrl;

	@Value("${lote.loader.loteUrls}")
	private List<String> loteUrls;

	@Value("${lote.loader.keystore.type}")
	private String loteKeyStoreType;

	@Value("${lote.loader.keystore.filename}")
	private String loteKeyStoreFilename;

	@Value("${lote.loader.keystore.password}")
	private String loteKeyStorePassword;

	@Value("${lote.loader.lote.list.types}")
	private List<String> loteListTypes;

	@Value("${lote.loader.sync.lolote.invalid}")
	private boolean syncLoloteInvalid;

	@Value("${lote.loader.sync.lolote.expired}")
	private boolean syncLoloteExpired;

	@Value("${lote.loader.sync.lote.invalid}")
	private boolean syncLoteInvalid;

	@Value("${lote.loader.sync.lote.expired}")
	private boolean syncLoteExpired;

	@Value("${dss.server.signing.keystore.type}")
	private String serverSigningKeystoreType;

	@Value("${dss.server.signing.keystore.filename}")
	private String serverSigningKeystoreFilename;

	@Value("${dss.server.signing.keystore.password}")
	private String serverSigningKeystorePassword;

	@Autowired
	private TSPSource tspSource;

	@Autowired(required = false)
	private JdbcCacheAIASource jdbcCacheAIASource;

	@Autowired(required = false)
	private JdbcCacheCRLSource jdbcCacheCRLSource;

	@Autowired(required = false)
	private JdbcCacheOCSPSource jdbcCacheOCSPSource;

	@Value("${cache.expiration:0}")
	private long cacheExpiration;

	@Value("${cache.crl.default.next.update:0}")
	private long crlDefaultNextUpdate;

	@Value("${cache.crl.max.next.update:0}")
	private long crlMaxNextUpdate;

	@Value("${cache.ocsp.default.next.update:0}")
	private long ocspDefaultNextUpdate;

	@Value("${cache.ocsp.max.next.update:0}")
	private long ocspMaxNextUpdate;

	@Value("${cache.data.loader.folder:}")
	private String cacheDataLoaderFolder;

	@Value("${cache.crl.folder:}")
	private String crlCacheFolder;

	@Value("${cache.ocsp.folder:}")
	private String ocspCacheFolder;

	@Value("${dataloader.connection.timeout}")
	private int connectionTimeout;

	@Value("${dataloader.connection.request.timeout}")
	private int connectionRequestTimeout;

	@Value("${dataloader.max.input.size}")
	private long maxInputSize;

	@Value("${dataloader.redirect.enabled}")
	private boolean redirectEnabled;

	@Value("${dataloader.request.timeout}")
	private int requestTimeout;

	@Value("${dataloader.use.system.properties}")
	private boolean useSystemProperties;

	@Value("${dataloader.ocsp.nonce.enabled}")
	private boolean ocspNonceEnabled;

	@Value("${dataloader.ocsp.nonce.size:32}")
	private int ocspNonceSize;

	@Value("${trusted.source.keystore.type:}")
	private String trustSourceKsType;

	@Value("${trusted.source.keystore.filename:}")
	private String trustSourceKsFilename;

	@Value("${trusted.source.keystore.password:}")
	private String trustSourceKsPassword;


	// can be null
	@Autowired(required = false)
	private ProxyConfig proxyConfig;

	@Bean
	public CommonsDataLoader dataLoader() {
		return configureCommonsDataLoader(new CommonsDataLoader());
	}

	@Bean
    public CommonsDataLoader trustAllDataLoader() {
		CommonsDataLoader trustAllDataLoader = new CommonsDataLoader();
		trustAllDataLoader.setTrustStrategy(TrustAllStrategy.INSTANCE);
		return trustAllDataLoader;
    }

	@Bean
	public CommonsDataLoader trustAllNoRedirectsDataLoader() {
		CommonsDataLoader trustAllDataLoader = configureCommonsDataLoader(new CommonsDataLoader());
		trustAllDataLoader.setTrustStrategy(TrustAllStrategy.INSTANCE);
		trustAllDataLoader.setRedirectsEnabled(false);
		return trustAllDataLoader;
	}

	@Bean
	public OCSPDataLoader ocspDataLoader() {
		return configureCommonsDataLoader(new OCSPDataLoader());
	}

	@Bean
	public FileCacheDataLoader fileCacheDataLoader() {
		FileCacheDataLoader fileCacheDataLoader = initFileCacheDataLoader();
		fileCacheDataLoader.setCacheExpirationTime(cacheExpiration * 1000); // to millis
		return fileCacheDataLoader;
	}

	private FileCacheDataLoader initFileCacheDataLoader() {
		FileCacheDataLoader fileCacheDataLoader = new FileCacheDataLoader();
		fileCacheDataLoader.setDataLoader(dataLoader());
		// Per default uses "java.io.tmpdir" property
		fileCacheDataLoader.setFileCacheDirectory(cacheDataLoaderDirectory());
		return fileCacheDataLoader;
	}

	@Bean
	public File cacheDataLoaderDirectory() {
		File cacheFolder;
		if (Utils.isStringNotEmpty(cacheDataLoaderFolder)) {
			cacheFolder = new File(cacheDataLoaderFolder);
		} else {
			// create temp folder
			cacheFolder = new File(System.getProperty("java.io.tmpdir"));
		}
		if (cacheFolder.mkdirs()) {
			LOG.debug("Cache folder created : {}", cacheFolder.getAbsolutePath());
		}
		LOG.info("Cache folder : {}", cacheFolder.getAbsolutePath());
		return cacheFolder;
	}

	@Bean
	public DefaultAIASource onlineAIASource() {
		return new DefaultAIASource(dataLoader());
	}

	@Bean
	public AIASource cachedAIASource() {
		if (jdbcCacheAIASource != null) {
			jdbcCacheAIASource.setProxySource(onlineAIASource());
			return jdbcCacheAIASource;
		}
		FileCacheDataLoader fileCacheDataLoader = fileCacheDataLoader();
		return new DefaultAIASource(fileCacheDataLoader);
	}

	@Bean
	public OnlineCRLSource onlineCRLSource() {
		OnlineCRLSource onlineCRLSource = new OnlineCRLSource();
		onlineCRLSource.setDataLoader(crlDataLoader());
		return onlineCRLSource;
	}

	@Bean
	public CommonsDataLoader crlDataLoader() {
		CommonsDataLoader dataLoader = dataLoader();
		dataLoader.setAcceptedProtocols(Arrays.asList(Protocol.HTTP, Protocol.HTTPS, Protocol.LDAP));
		return dataLoader;
	}

	@Bean
	public CRLSource cachedCRLSource() {
		if (jdbcCacheCRLSource != null) {
			jdbcCacheCRLSource.setProxySource(onlineCRLSource());
			jdbcCacheCRLSource.setDefaultNextUpdateDelay(crlDefaultNextUpdate);
			jdbcCacheCRLSource.setMaxNextUpdateDelay(crlMaxNextUpdate);
			return jdbcCacheCRLSource;
		}
		FileCacheCRLSource fileCacheCRLSource = new FileCacheCRLSource(onlineCRLSource());
		fileCacheCRLSource.setFileCacheDirectory(crlCacheDirectory());
		fileCacheCRLSource.setDefaultNextUpdateDelay(crlDefaultNextUpdate);
		fileCacheCRLSource.setMaxNextUpdateDelay(crlMaxNextUpdate);
		return fileCacheCRLSource;
	}

	public File crlCacheDirectory() {
		File crlCache;
		if (Utils.isStringNotEmpty(crlCacheFolder)) {
			crlCache = new File(crlCacheFolder);
		} else {
			// create temp folder
			crlCache = new File(System.getProperty("java.io.tmpdir"), "dss-revocation");
		}
		if (crlCache.mkdirs()) {
			LOG.debug("CRL Cache folder created : {}", crlCache.getAbsolutePath());
		}
		LOG.info("CRL Cache folder : {}", crlCache.getAbsolutePath());
		return crlCache;
	}

	@Bean
	public OnlineOCSPSource onlineOCSPSource() {
		OnlineOCSPSource onlineOCSPSource = new OnlineOCSPSource();
		onlineOCSPSource.setDataLoader(ocspDataLoader());
		if (ocspNonceEnabled) {
			onlineOCSPSource.setNonceSource(new SecureRandomNonceSource(ocspNonceSize));
		}
		return onlineOCSPSource;
	}

	@Bean
	public OCSPSource cachedOCSPSource() {
		if (jdbcCacheOCSPSource != null) {
			jdbcCacheOCSPSource.setProxySource(onlineOCSPSource());
			jdbcCacheOCSPSource.setDefaultNextUpdateDelay(ocspDefaultNextUpdate);
			jdbcCacheOCSPSource.setMaxNextUpdateDelay(ocspMaxNextUpdate);
			return jdbcCacheOCSPSource;
		}
		FileCacheOCSPSource fileCacheOCSPSource = new FileCacheOCSPSource(onlineOCSPSource());
		fileCacheOCSPSource.setFileCacheDirectory(ocspCacheDirectory());
		fileCacheOCSPSource.setDefaultNextUpdateDelay(ocspDefaultNextUpdate);
		fileCacheOCSPSource.setMaxNextUpdateDelay(ocspMaxNextUpdate);
		return fileCacheOCSPSource;
	}

	public File ocspCacheDirectory() {
		File ocspCache;
		if (Utils.isStringNotEmpty(ocspCacheFolder)) {
			ocspCache = new File(ocspCacheFolder);
		} else {
			// create temp folder
			ocspCache = new File(System.getProperty("java.io.tmpdir"), "dss-revocation");
		}
		if (ocspCache.mkdirs()) {
			LOG.debug("OCSP Cache folder created : {}", ocspCache.getAbsolutePath());
		}
		LOG.info("OCSP Cache folder : {}", ocspCache.getAbsolutePath());
		return ocspCache;
	}

	@Bean
	public SignaturePolicyProvider signaturePolicyProvider() {
		SignaturePolicyProvider signaturePolicyProvider = new SignaturePolicyProvider();
		signaturePolicyProvider.setDataLoader(fileCacheDataLoader());
		return signaturePolicyProvider;
	}

	@Bean(name = "european-trusted-list-certificate-source")
	public TrustedListsCertificateSource trustedListSource() {
		return new TrustedListsCertificateSource();
	}

	@Bean
	public CommonTrustedCertificateSource trustedCertificateSource() {
		CommonTrustedCertificateSource trustedCertificateSource = new CommonTrustedCertificateSource();
		if (Utils.isStringNotEmpty(trustSourceKsFilename)) {
			try {
				KeyStoreCertificateSource keyStore = new KeyStoreCertificateSource(
						new ClassPathResource(trustSourceKsFilename).getFile(), trustSourceKsType, trustSourceKsPassword.toCharArray());
				trustedCertificateSource.importAsTrusted(keyStore);
			} catch (IOException e) {
				throw new DSSException("Unable to load the file " + adesKeyStoreFilename, e);
			}
		}
		return trustedCertificateSource;
	}

	@Bean
	public CertificateVerifier certificateVerifier() {
		CommonCertificateVerifier certificateVerifier = new CommonCertificateVerifier();
		certificateVerifier.setCrlSource(cachedCRLSource());
		certificateVerifier.setOcspSource(cachedOCSPSource());
		certificateVerifier.setAIASource(cachedAIASource());
		certificateVerifier.setTrustedCertSources(trustedCertificateSources());

		// Default configs
		certificateVerifier.setAlertOnMissingRevocationData(new ExceptionOnStatusAlert());
		certificateVerifier.setCheckRevocationForUntrustedChains(false);

		return certificateVerifier;
	}

	@Bean
	public CertificateSource[] trustedCertificateSources() {
		List<CertificateSource> certificateSources = new ArrayList<>();
		certificateSources.add(trustedListSource());
		if (loteEnabled) {
			certificateSources.add(trustedEntitiesListSource());
		}
		certificateSources.add(trustedCertificateSource());
		return certificateSources.toArray(new CertificateSource[]{});
	}

	@Bean
	public ClassPathResource defaultPolicy() {
		return new ClassPathResource(defaultValidationPolicy);
	}

	@Bean
	public ClassPathResource defaultCertificateValidationPolicy() {
		return new ClassPathResource(defaultCertificateValidationPolicy);
	}

	@Bean
	public ClassPathResource defaultQwacPolicy() {
		return new ClassPathResource(defaultQWACValidationPolicy);
	}

	@Bean
	public ClassPathResource defaultAttestationPolicy() {
		return new ClassPathResource(defaultAttestationValidationPolicy);
	}

	@Bean
	public CAdESService cadesService() {
		CAdESService service = new CAdESService(certificateVerifier());
		service.setTspSource(tspSource);
		return service;
	}

	@Bean
	public XAdESService xadesService() {
		XAdESService service = new XAdESService(certificateVerifier());
		service.setTspSource(tspSource);
		return service;
	}

	@Bean
	public PAdESService padesService() {
		PAdESService service = new PAdESService(certificateVerifier());
		service.setTspSource(tspSource);
		return service;
	}

	@Bean
	public JAdESService jadesService() {
		JAdESService service = new JAdESService(certificateVerifier());
		service.setTspSource(tspSource);
		return service;
	}

	@Bean
	public CBAdESService cbadesService() {
		CBAdESService service = new CBAdESService(certificateVerifier());
		service.setTspSource(tspSource);
		return service;
	}

	@Bean
	public ASiCWithCAdESService asicWithCadesService() {
		ASiCWithCAdESService service = new ASiCWithCAdESService(certificateVerifier());
		service.setTspSource(tspSource);
		return service;
	}

	@Bean
	public ASiCWithXAdESService asicWithXadesService() {
		ASiCWithXAdESService service = new ASiCWithXAdESService(certificateVerifier());
		service.setTspSource(tspSource);
		return service;
	}

	@Bean
	public SDJWTService sdjwtService() {
		return new SDJWTService(certificateVerifier());
	}

	@Bean
	public MdocService mdocService() {
		return new MdocService(certificateVerifier());
	}

	@Bean
	public RemoteDocumentSignatureServiceImpl remoteSignatureService() {
		RemoteDocumentSignatureServiceImpl service = new RemoteDocumentSignatureServiceImpl();
		service.setAsicWithCAdESService(asicWithCadesService());
		service.setAsicWithXAdESService(asicWithXadesService());
		service.setCadesService(cadesService());
		service.setXadesService(xadesService());
		service.setPadesService(padesService());
		service.setJadesService(jadesService());
		service.setCbadesService(cbadesService());
		return service;
	}

	@Bean
	public RemoteMultipleDocumentsSignatureServiceImpl remoteMultipleDocumentsSignatureService() {
		RemoteMultipleDocumentsSignatureServiceImpl service = new RemoteMultipleDocumentsSignatureServiceImpl();
		service.setAsicWithCAdESService(asicWithCadesService());
		service.setAsicWithXAdESService(asicWithXadesService());
		service.setXadesService(xadesService());
		service.setJadesService(jadesService());
		service.setCbadesService(cbadesService());
		return service;
	}

	@Bean
	public RemoteTrustedListSignatureServiceImpl remoteTrustedListSignatureService() {
		RemoteTrustedListSignatureServiceImpl service = new RemoteTrustedListSignatureServiceImpl();
		service.setXadesService(xadesService());
		return service;
	}

	@Bean
	public RemoteListOfTrustedEntitiesSignatureServiceImpl remoteListOfTrustedEntitiesSignatureService() {
		RemoteListOfTrustedEntitiesSignatureServiceImpl service = new RemoteListOfTrustedEntitiesSignatureServiceImpl();
		service.setXadesService(xadesService());
		service.setJadesService(jadesService());
		service.setCbadesService(cbadesService());
		return service;
	}

	@Bean
	public RemotePAdESWithExternalCMSService remotePadesWithExternalCmsService() {
		RemotePAdESWithExternalCMSServiceImpl service = new RemotePAdESWithExternalCMSServiceImpl();
		service.setService(padesWithExternalCmsService());
		return service;
	}

	@Bean
	public PAdESWithExternalCMSService padesWithExternalCmsService() {
		PAdESWithExternalCMSService padesWithExternalCMSService = new PAdESWithExternalCMSService();
		padesWithExternalCMSService.setCertificateVerifier(certificateVerifier());
		padesWithExternalCMSService.setTspSource(tspSource);
		return padesWithExternalCMSService;
	}

	@Bean
	public RemoteExternalCMSService remoteExternalCmsService() {
		RemoteExternalCMSServiceImpl service = new RemoteExternalCMSServiceImpl();
		service.setService(externalCmsService());
		return service;
	}

	@Bean
	public ExternalCMSService externalCmsService() {
		ExternalCMSService externalCMSService = new ExternalCMSService(certificateVerifier());
		externalCMSService.setTspSource(tspSource);
		return externalCMSService;
	}

	@Bean
	public RemoteDocumentValidationService remoteValidationService() {
		RemoteDocumentValidationService service = new RemoteDocumentValidationService();
		service.setVerifier(certificateVerifier());
		if (defaultPolicy() != null) {
			try (InputStream is = defaultPolicy().getInputStream()) {
				service.setDefaultValidationPolicy(is);
			} catch (IOException e) {
				LOG.error(String.format("Unable to parse policy: %s", e.getMessage()), e);
			}
		}
		service.setSignaturePolicyProvider(signaturePolicyProvider());
		return service;
	}

	@Bean
	public RemoteCertificateValidationService remoteCertificateValidationService() {
		RemoteCertificateValidationService service = new RemoteCertificateValidationService();
		service.setVerifier(certificateVerifier());
		if (defaultCertificateValidationPolicy() != null) {
			try (InputStream is = defaultCertificateValidationPolicy().getInputStream()) {
				service.setDefaultValidationPolicy(is);
			} catch (IOException e) {
				LOG.error(String.format("Unable to parse policy: %s", e.getMessage()), e);
			}
		}
		return service;
	}

	@Bean
	public KeyStoreSignatureTokenConnection remoteToken() throws IOException {
		return new KeyStoreSignatureTokenConnection(new ClassPathResource(serverSigningKeystoreFilename).getFile(), serverSigningKeystoreType,
				new PasswordProtection(serverSigningKeystorePassword.toCharArray()));
	}

	@Bean
	public RemoteSignatureTokenConnection serverToken() throws IOException {
		RemoteSignatureTokenConnectionImpl remoteSignatureTokenConnectionImpl = new RemoteSignatureTokenConnectionImpl();
		remoteSignatureTokenConnectionImpl.setToken(remoteToken());
		return remoteSignatureTokenConnectionImpl;
	}

	@Bean
	public RemoteTimestampService timestampService() throws IOException {
		RemoteTimestampService timestampService = new RemoteTimestampService();
		timestampService.setTSPSource(tspSource);
		return timestampService;
	}

	@Bean
	public RemoteAttestationSDCreationService attestationCreationService() {
		RemoteAttestationSDCreationServiceImpl attestationCreationService = new RemoteAttestationSDCreationServiceImpl();
		attestationCreationService.setSdjwtService(sdjwtService());
		attestationCreationService.setMdocService(mdocService());
		return attestationCreationService;
	}

	@Bean
	public RemoteAttestationPresentationService attestationPresentationService() {
		RemoteAttestationPresentationServiceImpl attestationPresentationService = new RemoteAttestationPresentationServiceImpl();
		attestationPresentationService.setSdjwtService(sdjwtService());
		attestationPresentationService.setMdocService(mdocService());
		return attestationPresentationService;
	}

	@Bean
	public RemoteAttestationValidationService attestationValidationService() {
		RemoteAttestationValidationService attestationValidationService = new RemoteAttestationValidationService();
		attestationValidationService.setVerifier(certificateVerifier());
		attestationValidationService.setAttestationRevocationSource(attestationRevocationSource());
		attestationValidationService.setSignaturePolicyProvider(signaturePolicyProvider());
		return attestationValidationService;
	}

	@Bean
	public AttestationRevocationSource attestationRevocationSource() {
		return new OnlineAttestationRevocationSource(fileCacheDataLoader());
	}

	@Bean
	public KeyStoreCertificateSource ojContentKeyStore() {
		try {
			return new KeyStoreCertificateSource(new ClassPathResource(ksFilename).getFile(), ksType, ksPassword.toCharArray());
		} catch (IOException e) {
			throw new DSSException("Unable to load the file " + ksFilename, e);
		}
	}

	@Bean
	public KeyStoreCertificateSource adesLotlKeyStore() {
		try {
			return new KeyStoreCertificateSource(new ClassPathResource(adesKeyStoreFilename).getFile(), adesKeyStoreType, adesKeyStorePassword.toCharArray());
		} catch (IOException e) {
			throw new DSSException("Unable to load the file " + adesKeyStoreFilename, e);
		}
	}

	@Bean
	public TLValidationJob job() {
		TLValidationJob job = new TLValidationJob();
		job.setTrustedListCertificateSource(trustedListSource());
		LOTLSource europeanLOTL = europeanLOTL();
		if (adesLotlEnabled) {
			job.setListOfTrustedListSources(europeanLOTL, adesLOTL());
		} else {
			job.setListOfTrustedListSources(europeanLOTL);
		}
		job.setOfflineDataLoader(offlineLoader());
		job.setOnlineDataLoader(onlineSha2Loader());
		job.setTLAlerts(tlAlerts());
		job.setLOTLAlerts(lotlAlerts(europeanLOTL));
		job.setSynchronizationStrategy(tlSynchronizationStrategy());
		return job;
	}

	private List<Alert<TLInfo>> tlAlerts() {
		List<Alert<TLInfo>> tlAlerts = new ArrayList<>();
		if (tlAlertSignatureEnabled) {
			tlAlerts.add(tlSigningAlert());
		}
		if (tlAlertExpirationEnabled) {
			tlAlerts.add(tlExpirationAlert());
		}
		if (tlAlertSequenceNumberEnabled) {
			tlAlerts.add(tslSequenceNumberAlert());
		}
		return tlAlerts;
	}

	private TLAlert tlSigningAlert() {
		TLSignatureErrorDetection signingDetection = new TLSignatureErrorDetection();
		LogTLSignatureErrorAlertHandler handler = new LogTLSignatureErrorAlertHandler();
		return new TLAlert(signingDetection, handler);
	}

	private TLAlert tlExpirationAlert() {
		TLExpirationDetection expirationDetection = new TLExpirationDetection();
		LogTLExpirationAlertHandler handler = new LogTLExpirationAlertHandler();
		return new TLAlert(expirationDetection, handler);
	}

	private TLAlert tslSequenceNumberAlert() {
		TSLSequenceNumberErrorDetection tslSequenceNumberDetection = new TSLSequenceNumberErrorDetection();
		LogTSLSequenceNumberErrorAlertHandler handler = new LogTSLSequenceNumberErrorAlertHandler();
		return new TLAlert(tslSequenceNumberDetection, handler);
	}

	private List<Alert<LOTLInfo>> lotlAlerts(LOTLSource lotl) {
		List<Alert<LOTLInfo>> lotlAlerts = new ArrayList<>();
		if (lotlAlertLocationEnabled) {
			lotlAlerts.add(lotlLocationAlert(lotl));
		}
		if (lotlAlertOJUrlEnabled) {
			lotlAlerts.add(ojUrlAlert(lotl));
		}
		return lotlAlerts;
	}

	private LOTLAlert ojUrlAlert(LOTLSource source) {
		OJUrlChangeDetection ojUrlDetection = new OJUrlChangeDetection(source);
		LogOJUrlChangeAlertHandler handler = new LogOJUrlChangeAlertHandler();
		return new LOTLAlert(ojUrlDetection, handler);
	}

	private LOTLAlert lotlLocationAlert(LOTLSource source) {
		LOTLLocationChangeDetection lotlLocationDetection = new LOTLLocationChangeDetection(source);
		LogLOTLLocationChangeAlertHandler handler = new LogLOTLLocationChangeAlertHandler();
		return new LOTLAlert(lotlLocationDetection, handler);
	}

	private ExpirationAndSignatureCheckStrategy tlSynchronizationStrategy() {
		ExpirationAndSignatureCheckStrategy strategy = new ExpirationAndSignatureCheckStrategy();
		strategy.setAcceptInvalidListOfTrustedLists(syncLotlInvalid);
		strategy.setAcceptExpiredListOfTrustedLists(syncLotlExpired);
		strategy.setAcceptInvalidTrustedList(syncTlInvalid);
		strategy.setAcceptExpiredTrustedList(syncTlExpired);
		return strategy;
	}

	@Bean
	public DSSFileLoader onlineSha2Loader() {
		FileCacheDataLoader onlineFileLoader = new FileCacheDataLoader();
		onlineFileLoader.setCacheExpirationTime(-1);
		onlineFileLoader.setDataLoader(tlDataLoader());
		onlineFileLoader.setFileCacheDirectory(tlCacheDirectory());
		return Sha2FileCacheDataLoader.initSha2DailyUpdateDataLoader(onlineFileLoader);
	}

	@Bean
	public DSSFileLoader onlineLoader() {
		FileCacheDataLoader onlineFileLoader = new FileCacheDataLoader();
		onlineFileLoader.setCacheExpirationTime(-1);
		onlineFileLoader.setDataLoader(tlDataLoader());
		onlineFileLoader.setFileCacheDirectory(tlCacheDirectory());
		return onlineFileLoader;
	}

	@Bean
	public CommonsDataLoader tlDataLoader() {
		if (tlTrustAllStrategy) {
			LOG.info("TrustAllStrategy is enabled on TL loading.");
			return trustAllDataLoader();
		} else {
			return dataLoader();
		}
	}

	@Bean(name = "european-lotl-source")
	public LOTLSource europeanLOTL() {
		LOTLSource lotlSource = new LOTLSource();
		lotlSource.setUrl(lotlUrl);
		lotlSource.setCertificateSource(ojContentKeyStore());
		lotlSource.setPivotSupport(true);
		if (Utils.isStringNotEmpty(currentOjUrl)) {
			lotlSource.setSigningCertificatesAnnouncementPredicate(new OfficialJournalSchemeInformationURI(currentOjUrl));
		}
		if (useSunsetDate) {
			lotlSource.setTrustAnchorValidityPredicate(new GrantedOrRecognizedAtNationalLevelTrustAnchorPeriodPredicate());
		}
		if (Utils.isCollectionNotEmpty(lotlTLVersions)) {
			lotlSource.setTLVersions(lotlTLVersions);
		}
		return lotlSource;
	}

	@Bean(name = "ades-source")
	public LOTLSource adesLOTL() {
		LOTLSource adesLOTL = new LOTLSource();
		adesLOTL.setUrl(adesLotlUrl);
		adesLOTL.setCertificateSource(adesLotlKeyStore());
		adesLOTL.setMraSupport(true);
		adesLOTL.setPivotSupport(false);

		adesLOTL.setLotlPredicate(new XMLOtherTSLPointer().and(new TypeOtherTSLPointer(adesTSLType)));
		adesLOTL.setTlPredicate(new XMLOtherTSLPointer().and(new TypeOtherTSLPointer(adesTSLType)).negate()); // allow all TSL Types

		if (Utils.isCollectionNotEmpty(adesTSLStatusList)) {
			adesLOTL.setTrustAnchorValidityPredicate(adesLOTLTrustAnchorValidityPredicate());
		}
		if (Utils.isCollectionNotEmpty(adesTLVersions)) {
			adesLOTL.setTLVersions(adesTLVersions);
		}

		return adesLOTL;
	}

	@Bean
	public TrustAnchorPeriodPredicate adesLOTLTrustAnchorValidityPredicate() {
		return new TrustAnchorPeriodPredicate() {
			@Override
			public boolean test(TrustServiceStatusAndInformationExtensions trustServiceStatusAndInformationExtensions) {
				return adesTSLStatusList.stream().anyMatch(v -> v.equals(trustServiceStatusAndInformationExtensions.getStatus()));
			}
		};
	}

	@Bean
	public LoTEValidationJob loloteJob() {
		LoTEValidationJob job = new LoTEValidationJob();
		job.setTrustedEntitiesCertificateSource(trustedEntitiesListSource());
		if (loteEnabled) {
			if (Utils.isStringNotEmpty(loloteUrl)) {
				job.setLoLoTESources(loloteSource());
			}
			if (Utils.isCollectionNotEmpty(loteUrls)) {
				job.setLoTESources(loteSources());
			}
		}
		job.setOfflineDataLoader(offlineLoader());
		job.setOnlineDataLoader(onlineLoader());
		job.setSynchronizationStrategy(loteSynchronizationStrategy());
		return job;
	}

	@Bean(name = "trusted-entities-certificate-source")
	public TrustedEntitiesCertificateSource trustedEntitiesListSource() {
		return new TrustedEntitiesCertificateSource();
	}

	public LoLoTESource loloteSource() {
		LoLoTESource listSource = new LoLoTESource();
		listSource.setUrl(loloteUrl);
		listSource.setCertificateSource(loteTrustedKeyStore());
		listSource.setLotePredicate(otherListPointer ->
				loteListTypes != null && loteListTypes.contains(otherListPointer.getType()));
		return listSource;
	}

	public KeyStoreCertificateSource loteTrustedKeyStore() {
		if (loteEnabled) {
			try {
				return new KeyStoreCertificateSource(new ClassPathResource(loteKeyStoreFilename).getFile(),
						loteKeyStoreType, loteKeyStorePassword.toCharArray());
			} catch (IOException e) {
				throw new DSSException("Unable to load the file " + loteKeyStoreFilename, e);
			}
		}
		return null;
	}

	private LoTEExpirationAndSignatureCheckStrategy loteSynchronizationStrategy() {
        LoTEExpirationAndSignatureCheckStrategy strategy = new LoTEExpirationAndSignatureCheckStrategy();
        strategy.setAcceptInvalidListOfLists(syncLoloteInvalid);
        strategy.setAcceptExpiredListOfLists(syncLoloteExpired);
        strategy.setAcceptInvalidList(syncLoteInvalid);
        strategy.setAcceptExpiredList(syncLoteExpired);
        return strategy;
    }

	public LoTESource[] loteSources() {
		LoTESource[] loteSources = new LoTESource[loteUrls.size()];
		for (int i = 0; i < loteUrls.size(); i++) {
			loteSources[i] = new LoTESource();
			loteSources[i].setUrl(loteUrls.get(i));
			loteSources[i].setCertificateSource(loteTrustedKeyStore());
		}
		return loteSources;
	}

	@Bean
	public DSSFileLoader offlineLoader() {
		FileCacheDataLoader offlineFileLoader = new FileCacheDataLoader();
		offlineFileLoader.setCacheExpirationTime(-1);
		offlineFileLoader.setDataLoader(new IgnoreDataLoader());
		offlineFileLoader.setFileCacheDirectory(tlCacheDirectory());
		return offlineFileLoader;
	}

	@Bean
	public ClassPathResource cryptographicSuiteXml() {
		if (Utils.isStringNotEmpty(defaultCryptographicSuiteXml)) {
			return new ClassPathResource(defaultCryptographicSuiteXml);
		}
		return null;
	}

	@Bean
	public ClassPathResource cryptographicSuiteJson() {
		if (Utils.isStringNotEmpty(defaultCryptographicSuiteJson)) {
			return new ClassPathResource(defaultCryptographicSuiteJson);
		}
		return null;
	}

	@Bean
	public File tlCacheDirectory() {
		File tslCache;
		if (Utils.isStringNotEmpty(tlCacheFolder)) {
			tslCache = new File(tlCacheFolder);
		} else {
			// create temp folder
			tslCache = new File(System.getProperty("java.io.tmpdir"), "dss-tsl-loader");
		}
		if (tslCache.mkdirs()) {
			LOG.debug("TL Cache folder created : {}", tslCache.getAbsolutePath());
		}
		LOG.info("TL Cache folder : {}", tslCache.getAbsolutePath());
		return tslCache;
	}

	private <C extends CommonsDataLoader> C configureCommonsDataLoader(C dataLoader) {
		dataLoader.setTimeoutConnection(connectionTimeout);
		dataLoader.setTimeoutConnectionRequest(connectionRequestTimeout);
		dataLoader.setTimeoutRequest(requestTimeout);
		dataLoader.setRedirectsEnabled(redirectEnabled);
		dataLoader.setUseSystemProperties(useSystemProperties);
		dataLoader.setProxyConfig(proxyConfig);
		CommonsHttpClientResponseHandler responseHandler = new CommonsHttpClientResponseHandler();
		responseHandler.setMaxInputSize(maxInputSize);
		dataLoader.setHttpClientResponseHandler(responseHandler);
		return dataLoader;
	}

}