package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.config.IpValidationProperties;
import com.giftandgo.fileprocessor.dto.IpApiResponse;
import com.giftandgo.fileprocessor.exception.IpBlockedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Service responsible for validating client IP addresses against
 * country and ISP blocklists using the ip-api.com external service.
 */
@Service
public class IpValidationService {

    private static final Logger log = LoggerFactory.getLogger(IpValidationService.class);

    private final RestTemplate restTemplate;
    private final IpValidationProperties ipValidationProperties;
    private final String ipApiBaseUrl;

    public IpValidationService(RestTemplate restTemplate,
                                IpValidationProperties ipValidationProperties,
                                @Value("${app.ip-api.base-url}") String ipApiBaseUrl) {
        this.restTemplate = restTemplate;
        this.ipValidationProperties = ipValidationProperties;
        this.ipApiBaseUrl = ipApiBaseUrl;
    }

    /**
     * Validates the given IP address by querying ip-api.com and checking
     * against configured blocklists.
     *
     * @param ipAddress the client IP address to validate
     * @return the IpApiResponse containing geo/ISP information
     * @throws IpBlockedException if the IP is from a blocked country or ISP
     */
    public IpApiResponse validate(String ipAddress) {
        IpApiResponse response = lookupIp(ipAddress);

        checkBlockedCountry(response);
        checkBlockedIsp(response);

        log.debug("IP {} validated successfully - Country: {}, ISP: {}",
                ipAddress, response.countryCode(), response.isp());

        return response;
    }

    private IpApiResponse lookupIp(String ipAddress) {
        String url = ipApiBaseUrl + "/" + ipAddress;
        log.debug("Looking up IP information from: {}", url);

        try {
            IpApiResponse response = restTemplate.getForObject(url, IpApiResponse.class);

            if (response == null || !"success".equals(response.status())) {
                log.warn("IP API lookup failed for IP: {}", ipAddress);
                throw new IpBlockedException("Unable to verify IP address: " + ipAddress);
            }

            return response;
        } catch (RestClientException e) {
            log.error("Error calling IP API for IP: {}", ipAddress, e);
            throw new IpBlockedException("Unable to verify IP address due to service error");
        }
    }

    private void checkBlockedCountry(IpApiResponse response) {
        if (ipValidationProperties.getBlockedCountryCodes().contains(response.countryCode())) {
            throw new IpBlockedException(
                    String.format("Access denied from country: %s (%s)",
                            response.country(), response.countryCode()));
        }
    }

    private void checkBlockedIsp(IpApiResponse response) {
        String isp = response.isp() != null ? response.isp().toLowerCase() : "";
        String org = response.org() != null ? response.org().toLowerCase() : "";

        for (String blockedIsp : ipValidationProperties.getBlockedIsps()) {
            String lowerBlockedIsp = blockedIsp.toLowerCase();
            if (isp.contains(lowerBlockedIsp) || org.contains(lowerBlockedIsp)) {
                throw new IpBlockedException(
                        String.format("Access denied from ISP/Data Centre: %s", response.isp()));
            }
        }
    }
}
