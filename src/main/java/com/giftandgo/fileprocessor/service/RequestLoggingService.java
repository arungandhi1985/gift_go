package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.entity.RequestLog;
import com.giftandgo.fileprocessor.repository.RequestLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service responsible for persisting request audit logs.
 */
@Service
public class RequestLoggingService {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingService.class);

    private final RequestLogRepository requestLogRepository;

    public RequestLoggingService(RequestLogRepository requestLogRepository) {
        this.requestLogRepository = requestLogRepository;
    }

    /**
     * Creates a new request log entry.
     *
     * @param requestUri the URI of the incoming request
     * @param ipAddress  the client IP address
     * @return the created RequestLog entity
     */
    public RequestLog createLog(String requestUri, String ipAddress) {
        return RequestLog.create(requestUri, ipAddress);
    }

    /**
     * Persists the completed request log with response details.
     *
     * @param requestLog    the request log to save
     * @param responseCode  the HTTP response code
     * @param countryCode   the country code from IP lookup (may be null)
     * @param ipProvider    the ISP from IP lookup (may be null)
     * @param timeLapsedMs  the time taken to process the request in milliseconds
     */
    public void saveLog(RequestLog requestLog, int responseCode,
                        String countryCode, String ipProvider, long timeLapsedMs) {
        requestLog.setHttpResponseCode(responseCode);
        requestLog.setRequestCountryCode(countryCode);
        requestLog.setRequestIpProvider(ipProvider);
        requestLog.setTimeLapsedMs(timeLapsedMs);

        requestLogRepository.save(requestLog);
        log.debug("Request logged: id={}, status={}, time={}ms",
                requestLog.getRequestId(), responseCode, timeLapsedMs);
    }
}
