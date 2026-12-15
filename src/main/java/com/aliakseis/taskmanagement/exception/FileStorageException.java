package com.aliakseis.taskmanagement.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class FileStorageException extends RuntimeException {
    private final HttpStatus status;

    public FileStorageException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public FileStorageException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
