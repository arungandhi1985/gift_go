package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.dto.EntryRecord;
import com.giftandgo.fileprocessor.exception.FileValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service responsible for validating parsed entry records.
 */
@Service
public class FileValidationService {

    private static final Logger log = LoggerFactory.getLogger(FileValidationService.class);

    /**
     * Validates a list of entry records, collecting all validation errors.
     *
     * @param records the parsed records to validate
     * @throws FileValidationException if any validation errors are found
     */
    public void validate(List<EntryRecord> records) {
        List<String> errors = new ArrayList<>();

        if (records.isEmpty()) {
            throw new FileValidationException("File contains no valid records");
        }

        for (int i = 0; i < records.size(); i++) {
            EntryRecord record = records.get(i);
            int lineNumber = i + 1;

            validateUuid(record.uuid(), lineNumber, errors);
            validateNotBlank(record.id(), "ID", lineNumber, errors);
            validateNotBlank(record.name(), "Name", lineNumber, errors);
            validateNotBlank(record.transport(), "Transport", lineNumber, errors);
            validatePositive(record.avgSpeed(), "Avg Speed", lineNumber, errors);
            validatePositive(record.topSpeed(), "Top Speed", lineNumber, errors);
            validateSpeedConsistency(record.avgSpeed(), record.topSpeed(), lineNumber, errors);
        }

        if (!errors.isEmpty()) {
            String errorMessage = String.join("; ", errors);
            log.warn("File validation failed with {} error(s): {}", errors.size(), errorMessage);
            throw new FileValidationException("Validation failed: " + errorMessage);
        }

        log.debug("File validation passed for {} record(s)", records.size());
    }

    private void validateUuid(String uuid, int lineNumber, List<String> errors) {
        try {
            UUID.fromString(uuid);
        } catch (IllegalArgumentException e) {
            errors.add(String.format("Line %d: Invalid UUID '%s'", lineNumber, uuid));
        }
    }

    private void validateNotBlank(String value, String fieldName, int lineNumber, List<String> errors) {
        if (value == null || value.isBlank()) {
            errors.add(String.format("Line %d: %s must not be blank", lineNumber, fieldName));
        }
    }

    private void validatePositive(double value, String fieldName, int lineNumber, List<String> errors) {
        if (value < 0) {
            errors.add(String.format("Line %d: %s must be positive, got %.1f", lineNumber, fieldName, value));
        }
    }

    private void validateSpeedConsistency(double avgSpeed, double topSpeed, int lineNumber, List<String> errors) {
        if (avgSpeed > topSpeed) {
            errors.add(String.format("Line %d: Avg Speed (%.1f) cannot exceed Top Speed (%.1f)",
                    lineNumber, avgSpeed, topSpeed));
        }
    }
}
