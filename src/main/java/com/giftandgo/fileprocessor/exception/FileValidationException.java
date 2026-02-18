package com.giftandgo.fileprocessor.exception;

/**
 * Exception thrown when the uploaded file fails validation rules.
 */
public class FileValidationException extends RuntimeException {
    public FileValidationException(String message) {
        super(message);
    }
}
