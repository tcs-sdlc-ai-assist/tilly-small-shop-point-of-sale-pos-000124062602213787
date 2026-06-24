package com.tillypos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class TillyPosApplication {
    public static void main(String[] args) {
        SpringApplication.run(TillyPosApplication.class, args);
    }
}
