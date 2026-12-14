package com.mplad.fraud.exception;

/**
 * Custom exception thrown when a CSV financial sheet row has missing,
 * negative, or invalid data (for example, bad numbers or invalid date format).
 */
public class MalformedRecordException extends RuntimeException {

    private final int rowNumber;

    public MalformedRecordException(int rowNumber, String message) {
        super("Row " + rowNumber + ": " + message);
        this.rowNumber = rowNumber;
    }

    public int getRowNumber() {
        return rowNumber;
    }
}
