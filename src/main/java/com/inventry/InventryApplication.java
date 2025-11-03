package com.inventry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;


@SpringBootApplication
public class InventryApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventryApplication.class, args);
    }

}

