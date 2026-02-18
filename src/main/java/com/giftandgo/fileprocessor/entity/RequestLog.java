package com.giftandgo.fileprocessor.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity to log every file processing request.
 * Captures request metadata for audit and monitoring purposes.
 */
@Getter
@Entity
@Table(name = "request_log")
public class RequestLog {

    @Id
    @Column(name = "request_id", nullable = false, updatable = false)
    private String requestId;

    @Column(name = "request_uri", nullable = false)
    private String requestUri;

    @Column(name = "request_timestamp", nullable = false)
    private Instant requestTimestamp;

    @Setter
    @Column(name = "http_response_code", nullable = false)
    private int httpResponseCode;

    @Column(name = "request_ip_address")
    private String requestIpAddress;

    @Setter
    @Column(name = "request_country_code")
    private String requestCountryCode;

    @Setter
    @Column(name = "request_ip_provider")
    private String requestIpProvider;

    @Setter
    @Column(name = "time_lapsed_ms", nullable = false)
    private long timeLapsedMs;

    public RequestLog() {
    }

    /**
     * Factory method to create a new RequestLog with generated UUID and timestamp.
     */
    public static RequestLog create(String requestUri, String ipAddress) {
        RequestLog log = new RequestLog();
        log.requestId = UUID.randomUUID().toString();
        log.requestUri = requestUri;
        log.requestTimestamp = Instant.now();
        log.requestIpAddress = ipAddress;
        return log;
    }
}
