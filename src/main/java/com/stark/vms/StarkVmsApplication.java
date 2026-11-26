package com.stark.vms;

import com.stark.vms.config.EnvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StarkVmsApplication {

    public static void main(String[] args) {
        // Load .env variables before Spring Boot context bootstraps
        EnvLoader.load();
        SpringApplication.run(StarkVmsApplication.class, args);
    }
}
