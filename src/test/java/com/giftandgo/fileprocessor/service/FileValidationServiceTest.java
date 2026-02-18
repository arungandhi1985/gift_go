package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.dto.EntryRecord;
import com.giftandgo.fileprocessor.exception.FileValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class FileValidationServiceTest {

    private FileValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new FileValidationService();
    }

    @Test
    @DisplayName("Should pass validation for valid records")
    void shouldPassForValidRecords() {
        List<EntryRecord> records = List.of(
                new EntryRecord("18148426-89e1-11ee-b9d1-0242ac120002", "1X1D14",
                        "John Smith", "Likes Apricots", "Rides A Bike", 6.2, 12.1)
        );

        assertThatCode(() -> validationService.validate(records))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should fail validation for empty record list")
    void shouldFailForEmptyList() {
        assertThatThrownBy(() -> validationService.validate(Collections.emptyList()))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("no valid records");
    }

    @Test
    @DisplayName("Should fail validation for invalid UUID")
    void shouldFailForInvalidUuid() {
        List<EntryRecord> records = List.of(
                new EntryRecord("not-a-uuid", "1X1D14",
                        "John Smith", "Likes Apricots", "Rides A Bike", 6.2, 12.1)
        );

        assertThatThrownBy(() -> validationService.validate(records))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("Invalid UUID");
    }

    @Test
    @DisplayName("Should fail validation when avg speed exceeds top speed")
    void shouldFailWhenAvgExceedsTopSpeed() {
        List<EntryRecord> records = List.of(
                new EntryRecord("18148426-89e1-11ee-b9d1-0242ac120002", "1X1D14",
                        "John Smith", "Likes Apricots", "Rides A Bike", 50.0, 12.1)
        );

        assertThatThrownBy(() -> validationService.validate(records))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("cannot exceed Top Speed");
    }

    @Test
    @DisplayName("Should fail validation for blank name")
    void shouldFailForBlankName() {
        List<EntryRecord> records = List.of(
                new EntryRecord("18148426-89e1-11ee-b9d1-0242ac120002", "1X1D14",
                        "  ", "Likes Apricots", "Rides A Bike", 6.2, 12.1)
        );

        assertThatThrownBy(() -> validationService.validate(records))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("Name must not be blank");
    }

    @Test
    @DisplayName("Should fail validation for negative speed")
    void shouldFailForNegativeSpeed() {
        List<EntryRecord> records = List.of(
                new EntryRecord("18148426-89e1-11ee-b9d1-0242ac120002", "1X1D14",
                        "John Smith", "Likes Apricots", "Rides A Bike", -1.0, 12.1)
        );

        assertThatThrownBy(() -> validationService.validate(records))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("must be positive");
    }

    @Test
    @DisplayName("Should collect multiple validation errors")
    void shouldCollectMultipleErrors() {
        List<EntryRecord> records = List.of(
                new EntryRecord("bad-uuid", "",
                        "  ", "Likes Apricots", "Rides A Bike", -1.0, 12.1)
        );

        assertThatThrownBy(() -> validationService.validate(records))
                .isInstanceOf(FileValidationException.class)
                .hasMessageContaining("Invalid UUID")
                .hasMessageContaining("ID must not be blank")
                .hasMessageContaining("Name must not be blank");
    }
}
