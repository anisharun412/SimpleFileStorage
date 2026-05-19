package com.example.drivestorage.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Directory {

    private final String id;
    private final String ownerId;
    private final String parentFolderId;
    private final String name;
    private final List<String> childFolderIds = new ArrayList<>();
    private final List<String> fileIds = new ArrayList<>();
    private long usedStorageBytes = 0L;

    public Directory(String id, String ownerId, String parentFolderId, String name) {
        this.id = id;
        this.ownerId = ownerId;
        this.parentFolderId = parentFolderId;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getParentFolderId() {
        return parentFolderId;
    }

    public String getName() {
        return name;
    }

    public List<String> getChildFolderIds() {
        return Collections.unmodifiableList(childFolderIds);
    }

    public List<String> getFileIds() {
        return Collections.unmodifiableList(fileIds);
    }

    public void addChildFolder(String folderId) {
        childFolderIds.add(folderId);
    }

    public void addFile(String fileId) {
        fileIds.add(fileId);
    }

    public long getUsedStorageBytes() {
        return usedStorageBytes;
    }

    public void addStorage(long bytes) {
        usedStorageBytes += bytes;
    }

    public void releaseStorage(long bytes) {
        usedStorageBytes = Math.max(0L, usedStorageBytes - bytes);
    }

}