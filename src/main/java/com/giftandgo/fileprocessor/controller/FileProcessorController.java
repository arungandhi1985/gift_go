package com.giftandgo.fileprocessor.controller;

import com.giftandgo.fileprocessor.config.FeatureFlagProperties;
import com.giftandgo.fileprocessor.dto.EntryRecord;
import com.giftandgo.fileprocessor.dto.IpApiResponse;
import com.giftandgo.fileprocessor.dto.OutcomeRecord;
import com.giftandgo.fileprocessor.entity.RequestLog;
import com.giftandgo.fileprocessor.exception.FileValidationException;
import com.giftandgo.fileprocessor.exception.IpBlockedException;
import com.giftandgo.fileprocessor.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * REST controller for file processing operations.
 * Orchestrates the workflow: IP validation -> File parsing -> File validation -> Outcome generation.
 */
@RestController
@RequestMapping("/api/v1")
public class FileProcessorController {

    private static final Logger log = LoggerFactory.getLogger(FileProcessorController.class);

    private final FileParserService fileParserService;
    private final FileValidationService fileValidationService;
    private final OutcomeGeneratorService outcomeGeneratorService;
    private final IpValidationService ipValidationService;
    private final RequestLoggingService requestLoggingService;
    private final FeatureFlagProperties featureFlags;

    public FileProcessorController(FileParserService fileParserService,
                                    FileValidationService fileValidationService,
                                    OutcomeGeneratorService outcomeGeneratorService,
                                    IpValidationService ipValidationService,
                                    RequestLoggingService requestLoggingService,
                                    FeatureFlagProperties featureFlags) {
        this.fileParserService = fileParserService;
        this.fileValidationService = fileValidationService;
        this.outcomeGeneratorService = outcomeGeneratorService;
        this.ipValidationService = ipValidationService;
        this.requestLoggingService = requestLoggingService;
        this.featureFlags = featureFlags;
    }

    /**
     * Processes an uploaded text file and returns a JSON outcome file.
     * Workflow:
     * 1. Validate client IP address (if feature flag enabled)
     * 2. Parse the uploaded file
     * 3. Validate parsed records (if feature flag enabled)
     * 4. Generate and return the outcome JSON
     *
     * @param file    the uploaded EntryFile.txt
     * @param request the HTTP servlet request (for extracting client IP)
     * @return JSON response containing the OutcomeFile content
     */
    @PostMapping("/process")
    public ResponseEntity<List<OutcomeRecord>> processFile(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) throws IOException {

        long startTime = System.currentTimeMillis();
        String clientIp = extractClientIp(request);
        String requestUri = request.getRequestURI();

        log.info("Received file processing request from IP: {}", clientIp);

        RequestLog requestLog = requestLoggingService.createLog(requestUri, clientIp);
        String countryCode = null;
        String ipProvider = null;

        try {
            // Step 1: IP Validation (Senior Developer requirement)
            if (featureFlags.isIpValidationEnabled()) {
                IpApiResponse ipInfo = ipValidationService.validate(clientIp);
                countryCode = ipInfo.countryCode();
                ipProvider = ipInfo.isp();
            }

            // Step 2: Parse the file
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            List<EntryRecord> entries = fileParserService.parse(content);

            // Step 3: Validate (with feature flag to skip)
            if (featureFlags.isValidationEnabled()) {
                fileValidationService.validate(entries);
            } else {
                log.info("File validation skipped - feature flag disabled");
            }

            // Step 4: Generate outcome
            List<OutcomeRecord> outcome = outcomeGeneratorService.generate(entries);

            long timeLapsed = System.currentTimeMillis() - startTime;
            requestLoggingService.saveLog(requestLog, 200, countryCode, ipProvider, timeLapsed);

            log.info("File processed successfully: {} records in {}ms", outcome.size(), timeLapsed);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=OutcomeFile.json")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(outcome);

        } catch (IpBlockedException e) {
            long timeLapsed = System.currentTimeMillis() - startTime;
            requestLoggingService.saveLog(requestLog, 403, countryCode, ipProvider, timeLapsed);
            throw e;

        } catch (FileValidationException e) {
            long timeLapsed = System.currentTimeMillis() - startTime;
            requestLoggingService.saveLog(requestLog, 400, countryCode, ipProvider, timeLapsed);
            throw e;

        } catch (Exception e) {
            long timeLapsed = System.currentTimeMillis() - startTime;
            requestLoggingService.saveLog(requestLog, 500, countryCode, ipProvider, timeLapsed);
            throw e;
        }
    }

    /**
     * Extracts the real client IP, accounting for reverse proxies.
     * Checks X-Forwarded-For header first, then falls back to remote address.
     */
    private String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
