package com.giftandgo.fileprocessor.exception;

import lombok.Getter;

/**
 * Exception thrown when a request is blocked due to IP validation rules.
 * Carries the reason for blocking to be included in the HTTP 403 response.
 */
@Getter
public class IpBlockedException extends RuntimeException {

    private final String reason;

    public IpBlockedException(String reason) {
        super(reason);
        this.reason = reason;
    }
}
