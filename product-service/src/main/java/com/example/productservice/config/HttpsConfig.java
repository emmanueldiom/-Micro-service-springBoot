package com.example.productservice.config;

import org.apache.catalina.connector.Connector;
import org.apache.tomcat.util.descriptor.web.SecurityCollection;
import org.apache.tomcat.util.descriptor.web.SecurityConstraint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Sécurisation des communications avec SSL/TLS : forcer l'utilisation de HTTPS.
 * <p>
 * Actif uniquement avec le profil Spring {@code ssl}
 * (voir application-ssl.properties). Le service écoute alors en HTTPS sur 8443,
 * et un connecteur HTTP supplémentaire (port 8081) redirige vers HTTPS.
 */
@Configuration
@Profile("ssl")
public class HttpsConfig {

    @Value("${app.ssl.http-port}")
    private int httpPort;

    @Value("${server.port}")
    private int httpsPort;

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> servletContainer() {
        return server -> {
            // (Spring Boot 4 : "addAdditionalTomcatConnectors" du cours est devenu "addAdditionalConnectors")
            server.addAdditionalConnectors(redirectConnector());
            // Sans cette contrainte "CONFIDENTIAL", Tomcat servirait les requêtes
            // HTTP sans les rediriger : c'est elle qui déclenche la redirection.
            server.addContextCustomizers(context -> {
                SecurityConstraint constraint = new SecurityConstraint();
                constraint.setUserConstraint("CONFIDENTIAL");
                SecurityCollection collection = new SecurityCollection();
                collection.addPattern("/*");
                constraint.addCollection(collection);
                context.addConstraint(constraint);
            });
        };
    }

    private Connector redirectConnector() {
        Connector connector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
        connector.setScheme("http");
        connector.setPort(httpPort);
        connector.setSecure(false);
        connector.setRedirectPort(httpsPort);
        return connector;
    }
}
