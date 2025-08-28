package com.pvt.controller;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.lang.NonNull;

import javax.net.ssl.*;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.security.KeyStore;

public class SslClientHttpRequestFactory extends SimpleClientHttpRequestFactory {

    private KeyStore keyStore;
    private String keyPassword;

    public SslClientHttpRequestFactory(KeyStore keyStore, String keyPassword) {
        this.keyStore = keyStore;
        this.keyPassword = keyPassword;
    }

    @Override
    protected void prepareConnection(@NonNull HttpURLConnection connection, @NonNull String httpMethod) throws IOException {
        try {
            SSLContext sslContext = SSLContext.getInstance("TLS");
            KeyManagerFactory keyManagerFactory = KeyManagerFactory
                    .getInstance(KeyManagerFactory.getDefaultAlgorithm());
            keyManagerFactory.init(keyStore, keyPassword.toCharArray());
            sslContext.init(keyManagerFactory.getKeyManagers(), null, null);

            SSLSocketFactory socketFactory = sslContext.getSocketFactory();
            ((HttpsURLConnection) connection).setSSLSocketFactory(socketFactory);

            super.prepareConnection(connection, httpMethod);
        } catch (Exception ex) {
            throw new IOException("Failed to set up SSL context", ex);
        }
    }
    
}
