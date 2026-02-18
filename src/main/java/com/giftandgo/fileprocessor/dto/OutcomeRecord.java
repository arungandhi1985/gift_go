package com.giftandgo.fileprocessor.dto;

/**
 * Represents a single entry in the outcome JSON file.
 * Content Structure: Name, Transport, Top Speed
 */
public record OutcomeRecord(
        String name,
        String transport,
        double topSpeed
) {
}
