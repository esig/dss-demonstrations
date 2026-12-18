package eu.europa.esig.dss.web.service;

import eu.europa.esig.dss.spi.DSSSecurityProvider;
import eu.europa.esig.dss.spi.x509.tsp.KeyEntityTSPSource;
import eu.europa.esig.dss.spi.x509.tsp.TSPSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Service
public class AdditionalTSPService {

    private static final String TSA_POLICY = "1.2.3.4";

    private final Map<String, TSPSource> tspSources;

    public AdditionalTSPService(@Value("${tsp.additional.keystore.location}") Resource keyStoreLocation,
            @Value("${tsp.additional.keystore.type}") String keyStoreType,
            @Value("${tsp.additional.keystore.password}") String keyStorePassword) throws GeneralSecurityException, IOException {
        KeyStore keyStore = KeyStore.getInstance(keyStoreType, DSSSecurityProvider.getSecurityProvider());
        try (InputStream input = keyStoreLocation.getInputStream()) {
            keyStore.load(input, keyStorePassword.toCharArray());
        }

        Map<String, TSPSource> sources = new LinkedHashMap<>();
        Enumeration<String> aliases = keyStore.aliases();
        while (aliases.hasMoreElements()) {
            String alias = aliases.nextElement();
            if (keyStore.isKeyEntry(alias)) {
                KeyEntityTSPSource tspSource = new KeyEntityTSPSource(keyStore, alias, keyStorePassword.toCharArray());
                tspSource.setTsaPolicy(TSA_POLICY);
                sources.put(alias, tspSource);
            }
        }
        tspSources = Collections.unmodifiableMap(sources);
    }

    public Set<String> getTspNames() {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        names.addAll(tspSources.keySet());
        return Collections.unmodifiableSet(names);
    }

    public TSPSource getTspSource(String name) {
        TSPSource tspSource = tspSources.get(name);
        if (tspSource == null) {
            throw new IllegalArgumentException("Unknown TSP name: " + name);
        }
        return tspSource;
    }
}
