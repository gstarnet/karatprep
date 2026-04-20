package com.gstarnet.karatprep;

import com.gstarnet.karatprep.spring.config.PaymentProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(PaymentProperties.class)
public class KaratInterviewPrepApplication {

    public static void main(String[] args) {
        SpringApplication.run(KaratInterviewPrepApplication.class, args);
    }
}
