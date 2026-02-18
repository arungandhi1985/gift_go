package com.giftandgo.fileprocessor.repository;

import com.giftandgo.fileprocessor.entity.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for RequestLog entities.
 */
@Repository
public interface RequestLogRepository extends JpaRepository<RequestLog, String> {
}
