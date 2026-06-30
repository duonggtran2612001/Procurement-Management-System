package org.mycompany.something_service;

import org.mycompany.something_service.controller.AuthenController;
import org.mycompany.something_service.controller.UserController;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@ConfigurationPropertiesScan
@SpringBootApplication
@EnableScheduling
public class SomethingServiceApplication implements CommandLineRunner {


    public static void main(String[] args) {
        SpringApplication.run(SomethingServiceApplication.class, args);
	}

    @Override
    public void run(String... args) throws Exception {
        
    }
}
