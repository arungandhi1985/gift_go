package com.giftandgo.fileprocessor.service;

import com.giftandgo.fileprocessor.dto.EntryRecord;
import com.giftandgo.fileprocessor.dto.OutcomeRecord;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service responsible for transforming parsed entry records into outcome records.
 */
@Service
public class OutcomeGeneratorService {

    /**
     * Transforms a list of entry records into outcome records,
     * extracting only Name, Transport, and Top Speed.
     *
     * @param entries the parsed and validated entry records
     * @return list of outcome records for the JSON response
     */
    public List<OutcomeRecord> generate(List<EntryRecord> entries) {
        return entries.stream()
                .map(entry -> new OutcomeRecord(
                        entry.name(),
                        entry.transport(),
                        entry.topSpeed()
                ))
                .toList();
    }
}
