package com.giftandgo.fileprocessor.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Configuration properties for IP validation rules.
 * Externalises blocked countries and ISPs so they can be updated
 * without code changes.
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "app.ip-validation")
public class IpValidationProperties {
    private List<String> blockedCountryCodes;
    private List<String> blockedIsps;
}
