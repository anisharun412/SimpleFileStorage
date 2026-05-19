package com.example.drivestorage.model;

public class User {

    private final String id;
    private final String email;
    private final long storageLimitBytes;
    final private Directory userDirectory;

    public User(String id, String email, long storageLimitBytes) {
        this.id = id;
        this.email = email;
        this.storageLimitBytes = storageLimitBytes;
        this.userDirectory = new Directory(id, email, null, "User Directory");
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public long getStorageLimitBytes() {
        return storageLimitBytes;
    }

    public long getUsedStorageBytes() {
        return userDirectory.getUsedStorageBytes();
    }

    public boolean canStore(long additionalBytes) {
        return userDirectory.getUsedStorageBytes() + additionalBytes <= storageLimitBytes;
    }

    public void addStorage(long bytes) {
        userDirectory.addStorage(bytes);
    }

    public void releaseStorage(long bytes) {
        userDirectory.releaseStorage(bytes);
    }

    public String storageSummary() {
        return email + " uses " + userDirectory.getUsedStorageBytes() + " / " + storageLimitBytes + " bytes";
    }
}