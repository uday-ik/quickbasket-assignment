package com.quickbasket.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class QuickBasketApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuickBasketApplication.class, args);
    }
}
