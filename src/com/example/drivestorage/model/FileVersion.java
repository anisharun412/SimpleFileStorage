package com.example.drivestorage.model;

import java.time.Instant;

public class FileVersion {

    private final int versionNumber;
    private final long sizeBytes;
    private final String note;
    private final Instant uploadedDateTime;

    public FileVersion(int versionNumber, long sizeBytes, String note) {
        this.versionNumber = versionNumber;
        this.sizeBytes = sizeBytes;
        this.note = note;
        this.uploadedDateTime = Instant.now();
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return uploadedDateTime;
    }

    @Override
    public String toString() {
        return "v" + versionNumber + " (" + sizeBytes + " bytes) - " + note;
    }
}