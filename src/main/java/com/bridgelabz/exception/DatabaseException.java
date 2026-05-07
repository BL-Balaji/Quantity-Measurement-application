package com.bridgelabz.exception;

/**
 * UC16 – DatabaseException
 *
 * Wraps any JDBC / database-related error and propagates it up the
 * layer stack as an unchecked exception, keeping service and controller
 * code free of {@code SQLException} handling.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
