package com.example.productservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Microservice produits, client Eureka.
 * <p>
 * Remarque : l'annotation {@code @EnableEurekaClient} du cours a été supprimée
 * de Spring Cloud (depuis la version 2022.0). Il suffit désormais d'avoir la
 * dépendance {@code spring-cloud-starter-netflix-eureka-client} dans le pom.xml
 * pour que le service s'enregistre dans Eureka. {@code @EnableDiscoveryClient}
 * (son équivalent générique, facultatif) est gardé ici pour la lisibilité.
 */
@EnableDiscoveryClient
@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

}
