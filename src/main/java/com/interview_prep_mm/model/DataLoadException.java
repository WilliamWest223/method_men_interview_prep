package com.interview_prep_mm.model;

/**
 * Thrown when a JSON data file exists but cannot be read or parsed. Callers must
 * not treat this as "no data": saving afterwards would overwrite the good file
 * with an empty or partial list.
 */
public class DataLoadException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataLoadException(String message) {
        super(message);
    }
}
