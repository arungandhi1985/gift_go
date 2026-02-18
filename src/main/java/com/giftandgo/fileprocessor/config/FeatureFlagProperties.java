package com.giftandgo.fileprocessor.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for application feature flags.
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "app.feature")
public class FeatureFlagProperties {
    private boolean validationEnabled = true;
    private boolean ipValidationEnabled = true;
}
