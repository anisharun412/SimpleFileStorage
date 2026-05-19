package com.example.drivestorage.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class File {

    private final String id;
    private final String ownerId;
    private final String name;
    private final List<FileVersion> versions = new ArrayList<>();
    private final Map<String, PermissionType> sharedWith = new LinkedHashMap<>();

    public File(String id, String ownerId, String name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public Map<String, PermissionType> getSharedWith() {
        return Collections.unmodifiableMap(sharedWith);
    }

    public FileVersion addVersion(long sizeBytes, String note) {
        FileVersion version = new FileVersion(versions.size() + 1, sizeBytes, note);
        versions.add(version);
        return version;
    }

    public FileVersion latestVersion() {
        if (versions.isEmpty()) {
            return null;
        }
        return versions.get(versions.size() - 1);
    }

    public void shareWith(String userId, PermissionType permissionType) {
        sharedWith.put(userId, permissionType);
    }

    public boolean canBeAccessedBy(String userId) {
        return ownerId.equals(userId) || sharedWith.containsKey(userId);
    }

    public boolean canBeWrittenBy(String userId) {
        if (ownerId.equals(userId)) {
            return true;
        }
        PermissionType perm = sharedWith.get(userId);
        return perm != null && perm != PermissionType.VIEW_ONLY;
    }

    public String summary() {
        FileVersion latest = latestVersion();
        String versionText = latest == null ? "no versions" : latest.toString();
        return name + " | " + versionText + " | shared with " + sharedWith.keySet();
    }
}