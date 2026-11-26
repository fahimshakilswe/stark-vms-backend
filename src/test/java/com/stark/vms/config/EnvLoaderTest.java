package com.stark.vms.config;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class EnvLoaderTest {

    @Test
    void testEnvLoaderHandlesMissingFileGracefully() {
        assertDoesNotThrow(EnvLoader::load);
    }

    @Test
    void testEnvLoaderLoadsProperties() throws IOException {
        File tempEnv = new File(".env");
        boolean createdTemp = false;
        if (!tempEnv.exists()) {
            try (FileWriter writer = new FileWriter(tempEnv)) {
                writer.write("# Test comment\n");
                writer.write("TEST_ENV_KEY=test_value_123\n");
                writer.write("TEST_QUOTED_KEY=\"quoted_value\"\n");
            }
            createdTemp = true;
        }

        try {
            EnvLoader.load();
            if (createdTemp) {
                assertEquals("test_value_123", System.getProperty("TEST_ENV_KEY"));
                assertEquals("quoted_value", System.getProperty("TEST_QUOTED_KEY"));
            }
        } finally {
            if (createdTemp && tempEnv.exists()) {
                tempEnv.delete();
                System.clearProperty("TEST_ENV_KEY");
                System.clearProperty("TEST_QUOTED_KEY");
            }
        }
    }
}
