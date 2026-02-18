package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.dto.EntryRecord;
import com.giftandgo.fileprocessor.dto.OutcomeRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OutcomeGeneratorServiceTest {

    private OutcomeGeneratorService outcomeGeneratorService;

    @BeforeEach
    void setUp() {
        outcomeGeneratorService = new OutcomeGeneratorService();
    }

    @Test
    @DisplayName("Should generate outcome records with correct field mapping")
    void shouldGenerateOutcomeRecords() {
        List<EntryRecord> entries = List.of(
                new EntryRecord("uuid1", "1X1D14", "John Smith", "Likes Apricots", "Rides A Bike", 6.2, 12.1),
                new EntryRecord("uuid2", "2X2D24", "Mike Smith", "Likes Grape", "Drives an SUV", 35.0, 95.5)
        );

        List<OutcomeRecord> outcome = outcomeGeneratorService.generate(entries);

        assertThat(outcome).hasSize(2);

        assertThat(outcome.get(0).name()).isEqualTo("John Smith");
        assertThat(outcome.get(0).transport()).isEqualTo("Rides A Bike");
        assertThat(outcome.get(0).topSpeed()).isEqualTo(12.1);

        assertThat(outcome.get(1).name()).isEqualTo("Mike Smith");
        assertThat(outcome.get(1).transport()).isEqualTo("Drives an SUV");
        assertThat(outcome.get(1).topSpeed()).isEqualTo(95.5);
    }

    @Test
    @DisplayName("Should return empty list for empty input")
    void shouldReturnEmptyForEmptyInput() {
        List<OutcomeRecord> outcome = outcomeGeneratorService.generate(List.of());

        assertThat(outcome).isEmpty();
    }
}
