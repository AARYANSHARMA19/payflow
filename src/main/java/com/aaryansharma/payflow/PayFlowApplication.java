package com.aaryansharma.payflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * PayFlow - a distributed payment processing and fraud-detection API.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class PayFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(PayFlowApplication.class, args);
    }
}
