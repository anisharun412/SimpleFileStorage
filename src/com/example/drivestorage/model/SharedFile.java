package com.example.drivestorage.model;

public class SharedFile {
    private final File file;
    private final String sharedByUserId;
    private final PermissionType permissionType;

    public SharedFile(File file, String sharedByUserId, PermissionType permissionType) {
        this.file = file;
        this.sharedByUserId = sharedByUserId;
        this.permissionType = permissionType;
    }

    public String getFileId() {
        return file.getId();
    }

    public String getSharedByUserId() {
        return sharedByUserId;
    }
    
    public PermissionType getPermissionType() {
        return permissionType;
    }

    public String generateURL() {
        return "C:/shared/" + file.getName();
    }
}
