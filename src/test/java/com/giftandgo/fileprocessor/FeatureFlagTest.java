package com.giftandgo.fileprocessor;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test demonstrating the feature flag to skip validation.
 * 
 * When app.feature.validation-enabled=false, the file should be processed
 * even if records contain invalid data (e.g., invalid UUIDs).
 */
@SpringBootTest(properties = {
        "app.feature.validation-enabled=false",
        "app.feature.ip-validation-enabled=false"
})
@AutoConfigureMockMvc
class FeatureFlagTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should skip validation when feature flag is disabled")
    void shouldSkipValidationWhenDisabled() throws Exception {
        // This file has an invalid UUID, but validation is disabled
        String content = "not-a-valid-uuid|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";

        MockMultipartFile file = new MockMultipartFile(
                "file", "EntryFile.txt", MediaType.TEXT_PLAIN_VALUE, content.getBytes());

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("John Smith"));
    }

    @Test
    @DisplayName("Should skip IP validation when feature flag is disabled")
    void shouldSkipIpValidationWhenDisabled() throws Exception {
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";

        MockMultipartFile file = new MockMultipartFile(
                "file", "EntryFile.txt", MediaType.TEXT_PLAIN_VALUE, content.getBytes());

        // No WireMock setup needed - IP validation should be completely skipped
        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John Smith"));
    }
}
