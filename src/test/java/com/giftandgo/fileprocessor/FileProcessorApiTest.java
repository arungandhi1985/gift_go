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
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * REST API integration test for the file processing endpoint.
 * 
 * Uses WireMock to mock the ip-api.com external service,
 * ensuring tests are deterministic and don't depend on external APIs.
 * 
 * Uses @SpringBootTest for full application context with H2 in-memory database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FileProcessorApiTest {

    private static WireMockServer wireMockServer;

    @Autowired
    private MockMvc mockMvc;

    private static final String VALID_FILE_CONTENT =
            "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1 \\n" +
            "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5 \\n" +
            "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3";

    private static final String UK_IP_RESPONSE = """
            {
                "status": "success",
                "country": "United Kingdom",
                "countryCode": "GB",
                "region": "ENG",
                "regionName": "England",
                "city": "London",
                "isp": "BT",
                "org": "BT",
                "query": "127.0.0.1"
            }
            """;

    private static final String CHINA_IP_RESPONSE = """
            {
                "status": "success",
                "country": "China",
                "countryCode": "CN",
                "region": "BJ",
                "regionName": "Beijing",
                "city": "Beijing",
                "isp": "China Telecom",
                "org": "China Telecom",
                "query": "1.2.3.4"
            }
            """;

    private static final String US_IP_RESPONSE = """
            {
                "status": "success",
                "country": "United States",
                "countryCode": "US",
                "region": "CA",
                "regionName": "California",
                "city": "San Jose",
                "isp": "Comcast",
                "org": "Comcast",
                "query": "5.6.7.8"
            }
            """;

    private static final String AWS_IP_RESPONSE = """
            {
                "status": "success",
                "country": "United Kingdom",
                "countryCode": "GB",
                "region": "ENG",
                "regionName": "England",
                "city": "London",
                "isp": "Amazon Technologies Inc.",
                "org": "AWS",
                "query": "3.4.5.6"
            }
            """;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockServer.port());
    }

    @AfterAll
    static void stopWireMock() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @BeforeEach
    void resetWireMock() {
        wireMockServer.resetAll();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.ip-api.base-url", () -> "http://localhost:" + wireMockServer.port() + "/json");
    }

    // ===== Happy Path Tests =====

    @Test
    @DisplayName("Should process valid file and return JSON outcome")
    void shouldProcessValidFile() throws Exception {
        stubIpApi("127.0.0.1", UK_IP_RESPONSE);

        MockMultipartFile file = createFile(VALID_FILE_CONTENT);

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].name").value("John Smith"))
                .andExpect(jsonPath("$[0].transport").value("Rides A Bike"))
                .andExpect(jsonPath("$[0].topSpeed").value(12.1))
                .andExpect(jsonPath("$[1].name").value("Mike Smith"))
                .andExpect(jsonPath("$[1].transport").value("Drives an SUV"))
                .andExpect(jsonPath("$[1].topSpeed").value(95.5))
                .andExpect(jsonPath("$[2].name").value("Jenny Walters"))
                .andExpect(jsonPath("$[2].transport").value("Rides A Scooter"))
                .andExpect(jsonPath("$[2].topSpeed").value(15.3));

        verifyIpApiCalled("127.0.0.1");
    }

    @Test
    @DisplayName("Should include Content-Disposition header for file download")
    void shouldIncludeContentDispositionHeader() throws Exception {
        stubIpApi("127.0.0.1", UK_IP_RESPONSE);

        MockMultipartFile file = createFile(VALID_FILE_CONTENT);

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=OutcomeFile.json"));
    }

    // ===== IP Validation Tests (Senior Developer Requirement) =====

    @Test
    @DisplayName("Should block requests from China with 403")
    void shouldBlockChineseIp() throws Exception {
        stubIpApi("127.0.0.1", CHINA_IP_RESPONSE);

        MockMultipartFile file = createFile(VALID_FILE_CONTENT);

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(containsString("China")));
    }

    @Test
    @DisplayName("Should block requests from USA with 403")
    void shouldBlockUsIp() throws Exception {
        stubIpApi("127.0.0.1", US_IP_RESPONSE);

        MockMultipartFile file = createFile(VALID_FILE_CONTENT);

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(containsString("United States")));
    }

    @Test
    @DisplayName("Should block requests from AWS data centre with 403")
    void shouldBlockAwsIp() throws Exception {
        stubIpApi("127.0.0.1", AWS_IP_RESPONSE);

        MockMultipartFile file = createFile(VALID_FILE_CONTENT);

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(containsString("ISP/Data Centre")));
    }

    @Test
    @DisplayName("Should handle X-Forwarded-For header for IP extraction")
    void shouldUseForwardedIp() throws Exception {
        stubIpApi("203.0.113.50", CHINA_IP_RESPONSE);

        MockMultipartFile file = createFile(VALID_FILE_CONTENT);

        mockMvc.perform(multipart("/api/v1/process")
                        .file(file)
                        .header("X-Forwarded-For", "203.0.113.50"))
                .andExpect(status().isForbidden());

        verifyIpApiCalled("203.0.113.50");
    }

    // ===== File Validation Tests =====

    @Test
    @DisplayName("Should return 400 for empty file")
    void shouldRejectEmptyFile() throws Exception {
        stubIpApi("127.0.0.1", UK_IP_RESPONSE);

        MockMultipartFile file = createFile("");

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("empty")));
    }

    @Test
    @DisplayName("Should return 400 for malformed file content")
    void shouldRejectMalformedFile() throws Exception {
        stubIpApi("127.0.0.1", UK_IP_RESPONSE);

        MockMultipartFile file = createFile("this|is|not|valid");

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 for file with invalid UUID")
    void shouldRejectInvalidUuid() throws Exception {
        stubIpApi("127.0.0.1", UK_IP_RESPONSE);

        String invalidContent = "not-a-uuid|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";
        MockMultipartFile file = createFile(invalidContent);

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("UUID")));
    }

    // ===== WireMock Failure Tests =====

    @Test
    @DisplayName("Should handle IP API timeout gracefully")
    void shouldHandleIpApiTimeout() throws Exception {
        wireMockServer.stubFor(get(urlPathMatching("/json/.*"))
                .willReturn(aResponse()
                        .withFixedDelay(10000)
                        .withStatus(200)));

        MockMultipartFile file = createFile(VALID_FILE_CONTENT);

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(containsString("service error")));
    }

    @Test
    @DisplayName("Should handle IP API 500 error gracefully")
    void shouldHandleIpApiServerError() throws Exception {
        wireMockServer.stubFor(get(urlPathMatching("/json/.*"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error")));

        MockMultipartFile file = createFile(VALID_FILE_CONTENT);

        mockMvc.perform(multipart("/api/v1/process").file(file))
                .andExpect(status().isForbidden());
    }

    // ===== Helper Methods =====

    private MockMultipartFile createFile(String content) {
        return new MockMultipartFile(
                "file",
                "EntryFile.txt",
                MediaType.TEXT_PLAIN_VALUE,
                content.getBytes()
        );
    }

    private void stubIpApi(String ip, String responseBody) {
        wireMockServer.stubFor(get(urlEqualTo("/json/" + ip))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));
    }

    private void verifyIpApiCalled(String ip) {
        wireMockServer.verify(getRequestedFor(urlEqualTo("/json/" + ip)));
    }
}
