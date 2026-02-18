package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.dto.EntryRecord;
import com.giftandgo.fileprocessor.exception.FileValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service responsible for parsing the input file content into structured records.
 */
@Service
public class FileParserService {

    private static final Logger log = LoggerFactory.getLogger(FileParserService.class);
    private static final int EXPECTED_FIELD_COUNT = 7;
    private static final String FIELD_DELIMITER = "\\|";
    private static final String LINE_DELIMITER = "\\\\n";

    /**
     * Parses raw file content into a list of EntryRecord objects.
     *
     * @param content the raw text content of the uploaded file
     * @return list of parsed entry records
     * @throws FileValidationException if content is empty or unparseable
     */
    public List<EntryRecord> parse(String content) {
        if (content == null || content.isBlank()) {
            throw new FileValidationException("File content is empty");
        }

        String[] lines = content.split(LINE_DELIMITER);

        return Arrays.stream(lines)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .map(this::parseLine)
                .toList();
    }

    private EntryRecord parseLine(String line) {
        String[] fields = line.split(FIELD_DELIMITER);

        if (fields.length != EXPECTED_FIELD_COUNT) {
            throw new FileValidationException(
                    String.format("Invalid line format: expected %d fields but found %d. Line: '%s'",
                            EXPECTED_FIELD_COUNT, fields.length, truncate(line, 80)));
        }

        try {
            String uuid = fields[0].trim();
            String id = fields[1].trim();
            String name = fields[2].trim();
            String likes = fields[3].trim();
            String transport = fields[4].trim();
            double avgSpeed = Double.parseDouble(fields[5].trim());
            double topSpeed = Double.parseDouble(fields[6].trim());

            return new EntryRecord(uuid, id, name, likes, transport, avgSpeed, topSpeed);
        } catch (NumberFormatException e) {
            throw new FileValidationException(
                    "Invalid numeric value in line: " + truncate(line, 80));
        }
    }

    private String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength) + "...";
    }
}
