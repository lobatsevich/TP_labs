package org.example.exception;

public final class NumberRecordException extends Exception {
    private final long lineNumber;

    public NumberRecordException(long lineNumber, String message) {
        super(lineNumber == 0 ? message : "Строка " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public long getLineNumber() {
        return lineNumber;
    }
}
