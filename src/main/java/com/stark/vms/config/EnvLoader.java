package com.stark.vms.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Utility configuration loader that reads key-value pairs from a local .env file
 * and registers them as System properties before the Spring context initializes.
 * 
 * Standard environment variables (e.g. injected in production containers or CI/CD)
 * take precedence over entries in the .env file.
 */
public final class EnvLoader {

    private static final Logger log = LoggerFactory.getLogger(EnvLoader.class);

    private EnvLoader() {
        // Utility class
    }

    public static void load() {
        File envFile = new File(".env");
        if (!envFile.exists() || !envFile.isFile()) {
            log.info("No .env file found at root. Using system environment variables.");
            return;
        }

        log.info("Loading environment configurations from .env file...");

        try (BufferedReader reader = Files.newBufferedReader(envFile.toPath(), StandardCharsets.UTF_8)) {
            String line;
            int loadedCount = 0;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Skip blank lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                int separatorIndex = line.indexOf('=');
                if (separatorIndex <= 0) {
                    continue;
                }

                String key = line.substring(0, separatorIndex).trim();
                String value = line.substring(separatorIndex + 1).trim();

                // Remove enclosing quotes if present
                if ((value.startsWith("\"") && value.endsWith("\"")) ||
                    (value.startsWith("'") && value.endsWith("'"))) {
                    if (value.length() >= 2) {
                        value = value.substring(1, value.length() - 1);
                    }
                }

                // OS environment and existing system properties take precedence
                if (System.getenv(key) == null && System.getProperty(key) == null) {
                    System.setProperty(key, value);
                    loadedCount++;
                }
            }

            log.info("Successfully loaded {} environment variables from .env", loadedCount);
        } catch (IOException e) {
            log.warn("Failed to read .env file: {}", e.getMessage());
        }
    }
}
