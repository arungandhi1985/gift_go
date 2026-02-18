package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.config.IpValidationProperties;
import com.giftandgo.fileprocessor.dto.IpApiResponse;
import com.giftandgo.fileprocessor.exception.IpBlockedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IpValidationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private IpValidationService ipValidationService;

    @BeforeEach
    void setUp() {
        IpValidationProperties ipValidationProperties = new IpValidationProperties();
        ipValidationProperties.setBlockedCountryCodes(List.of("CN", "ES", "US"));
        ipValidationProperties.setBlockedIsps(List.of("Amazon", "Google Cloud", "Microsoft Azure", "AWS", "GCP", "Azure"));

        ipValidationService = new IpValidationService(restTemplate, ipValidationProperties, "http://ip-api.com/json");
    }

    @Test
    @DisplayName("Should allow valid IP from non-blocked country and ISP")
    void shouldAllowValidIp() {
        IpApiResponse response = new IpApiResponse("success", "United Kingdom", "GB", "BT", "BT", "1.2.3.4");
        when(restTemplate.getForObject("http://ip-api.com/json/1.2.3.4", IpApiResponse.class))
                .thenReturn(response);

        IpApiResponse result = ipValidationService.validate("1.2.3.4");

        assertThat(result.countryCode()).isEqualTo("GB");
        assertThat(result.isp()).isEqualTo("BT");
    }

    @Test
    @DisplayName("Should block IP from China")
    void shouldBlockChineseIp() {
        IpApiResponse response = new IpApiResponse("success", "China", "CN", "China Telecom", "China Telecom", "1.2.3.4");
        when(restTemplate.getForObject(anyString(), eq(IpApiResponse.class)))
                .thenReturn(response);

        assertThatThrownBy(() -> ipValidationService.validate("1.2.3.4"))
                .isInstanceOf(IpBlockedException.class)
                .hasMessageContaining("China");
    }

    @Test
    @DisplayName("Should block IP from Spain")
    void shouldBlockSpanishIp() {
        IpApiResponse response = new IpApiResponse("success", "Spain", "ES", "Telefonica", "Telefonica", "5.6.7.8");
        when(restTemplate.getForObject(anyString(), eq(IpApiResponse.class)))
                .thenReturn(response);

        assertThatThrownBy(() -> ipValidationService.validate("5.6.7.8"))
                .isInstanceOf(IpBlockedException.class)
                .hasMessageContaining("Spain");
    }

    @Test
    @DisplayName("Should block IP from USA")
    void shouldBlockUsIp() {
        IpApiResponse response = new IpApiResponse("success", "United States", "US", "Comcast", "Comcast", "9.10.11.12");
        when(restTemplate.getForObject(anyString(), eq(IpApiResponse.class)))
                .thenReturn(response);

        assertThatThrownBy(() -> ipValidationService.validate("9.10.11.12"))
                .isInstanceOf(IpBlockedException.class)
                .hasMessageContaining("United States");
    }

    @Test
    @DisplayName("Should block IP from AWS")
    void shouldBlockAwsIp() {
        IpApiResponse response = new IpApiResponse("success", "United Kingdom", "GB", "Amazon Technologies Inc.", "AWS", "1.2.3.4");
        when(restTemplate.getForObject(anyString(), eq(IpApiResponse.class)))
                .thenReturn(response);

        assertThatThrownBy(() -> ipValidationService.validate("1.2.3.4"))
                .isInstanceOf(IpBlockedException.class)
                .hasMessageContaining("ISP/Data Centre");
    }

    @Test
    @DisplayName("Should block IP from GCP")
    void shouldBlockGcpIp() {
        IpApiResponse response = new IpApiResponse("success", "United Kingdom", "GB", "Google Cloud", "Google LLC", "1.2.3.4");
        when(restTemplate.getForObject(anyString(), eq(IpApiResponse.class)))
                .thenReturn(response);

        assertThatThrownBy(() -> ipValidationService.validate("1.2.3.4"))
                .isInstanceOf(IpBlockedException.class)
                .hasMessageContaining("ISP/Data Centre");
    }

    @Test
    @DisplayName("Should block IP from Azure")
    void shouldBlockAzureIp() {
        IpApiResponse response = new IpApiResponse("success", "United Kingdom", "GB", "Microsoft Azure", "Microsoft", "1.2.3.4");
        when(restTemplate.getForObject(anyString(), eq(IpApiResponse.class)))
                .thenReturn(response);

        assertThatThrownBy(() -> ipValidationService.validate("1.2.3.4"))
                .isInstanceOf(IpBlockedException.class)
                .hasMessageContaining("ISP/Data Centre");
    }

    @Test
    @DisplayName("Should throw when IP API returns failure status")
    void shouldThrowForFailedApiResponse() {
        IpApiResponse response = new IpApiResponse("fail", null, null, null, null, "1.2.3.4");
        when(restTemplate.getForObject(anyString(), eq(IpApiResponse.class)))
                .thenReturn(response);

        assertThatThrownBy(() -> ipValidationService.validate("1.2.3.4"))
                .isInstanceOf(IpBlockedException.class)
                .hasMessageContaining("Unable to verify");
    }

    @Test
    @DisplayName("Should throw when IP API is unreachable")
    void shouldThrowForApiError() {
        when(restTemplate.getForObject(anyString(), eq(IpApiResponse.class)))
                .thenThrow(new RestClientException("Connection refused"));

        assertThatThrownBy(() -> ipValidationService.validate("1.2.3.4"))
                .isInstanceOf(IpBlockedException.class)
                .hasMessageContaining("service error");
    }
}
