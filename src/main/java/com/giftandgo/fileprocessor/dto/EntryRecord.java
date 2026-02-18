package com.giftandgo.fileprocessor.dto;

/**
 * Represents a single parsed entry from the input file.
 * Content Structure: UUID, ID, Name, Likes, Transport, Avg Speed, Top Speed
 */
public record EntryRecord(
        String uuid,
        String id,
        String name,
        String likes,
        String transport,
        double avgSpeed,
        double topSpeed
) {
}
