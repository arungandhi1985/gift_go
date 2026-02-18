package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.dto.EntryRecord;
import com.giftandgo.fileprocessor.exception.FileValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class FileParserServiceTest {

    private FileParserService fileParserService;

    @BeforeEach
    void setUp() {
        fileParserService = new FileParserService();
    }

    @Test
    @DisplayName("Should parse valid single-line file content")
    void shouldParseSingleLine() {
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";

        List<EntryRecord> records = fileParserService.parse(content);

        assertThat(records).hasSize(1);
        EntryRecord record = records.get(0);
        assertThat(record.uuid()).isEqualTo("18148426-89e1-11ee-b9d1-0242ac120002");
        assertThat(record.id()).isEqualTo("1X1D14");
        assertThat(record.name()).isEqualTo("John Smith");
        assertThat(record.likes()).isEqualTo("Likes Apricots");
        assertThat(record.transport()).isEqualTo("Rides A Bike");
        assertThat(record.avgSpeed()).isEqualTo(6.2);
        assertThat(record.topSpeed()).isEqualTo(12.1);
    }

    @Test
    @DisplayName("Should parse valid multi-line file content")
    void shouldParseMultipleLines() {
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1 \\n" +
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5 \\n" +
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3";

        List<EntryRecord> records = fileParserService.parse(content);

        assertThat(records).hasSize(3);
        assertThat(records.get(0).name()).isEqualTo("John Smith");
        assertThat(records.get(1).name()).isEqualTo("Mike Smith");
        assertThat(records.get(2).name()).isEqualTo("Jenny Walters");
    }

    @Test
    @DisplayName("Should throw exception for empty content")
    void shouldThrowForEmptyContent() {
        assertThatThrownBy(() -> fileParserService.parse(""))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("empty");
    }

    @Test
    @DisplayName("Should throw exception for null content")
    void shouldThrowForNullContent() {
        assertThatThrownBy(() -> fileParserService.parse(null))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("empty");
    }

    @Test
    @DisplayName("Should throw exception for invalid field count")
    void shouldThrowForInvalidFieldCount() {
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith";

        assertThatThrownBy(() -> fileParserService.parse(content))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("expected 7 fields");
    }

    @Test
    @DisplayName("Should throw exception for non-numeric speed values")
    void shouldThrowForNonNumericSpeed() {
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|abc|12.1";

        assertThatThrownBy(() -> fileParserService.parse(content))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("Invalid numeric value");
    }
}
