package com.giftandgo.fileprocessor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents the response from ip-api.com/json/{ip}.
 * Only the fields relevant for validation are captured.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record IpApiResponse(
        String status,
        String country,
        String countryCode,
        String isp,
        String org,
        String query
) {
}
