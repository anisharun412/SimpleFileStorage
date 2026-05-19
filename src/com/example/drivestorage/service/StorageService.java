package com.example.drivestorage.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.example.drivestorage.model.Directory;
import com.example.drivestorage.model.File;
import com.example.drivestorage.model.FileVersion;
import com.example.drivestorage.model.PermissionType;
import com.example.drivestorage.model.SharedFile;
import com.example.drivestorage.model.User;

public class StorageService {

    private final AuthService authService;
    private final Map<String, Directory> foldersById = new LinkedHashMap<>();
    private final Map<String, File> filesById = new LinkedHashMap<>();

    public StorageService(AuthService authService) {
        this.authService = authService;
    }

    public Directory createFolder(String ownerId, String parentFolderId, String name) {
        authService.getUser(ownerId);
        if (parentFolderId != null) {
            getFolder(parentFolderId);
        }

        Directory folder = new Directory(UUID.randomUUID().toString(), ownerId, parentFolderId, name);
        foldersById.put(folder.getId(), folder);

        if (parentFolderId != null) {
            getFolder(parentFolderId).addChildFolder(folder.getId());
        }

        return folder;
    }

    public File uploadFile(String ownerId, String folderId, String fileName, long sizeBytes, String note) {
        User user = authService.getUser(ownerId);
        Directory folder = getFolder(folderId);
        ensureLimit(user, sizeBytes);

        File file = new File(UUID.randomUUID().toString(), ownerId, fileName);
        file.addVersion(sizeBytes, note);
        filesById.put(file.getId(), file);
        folder.addFile(file.getId());
        user.addStorage(sizeBytes);
        return file;
    }

    public FileVersion uploadNewVersion(String ownerId, String fileId, long sizeBytes, String note) {
        User user = authService.getUser(ownerId);
        File file = getFile(fileId);
        ensureOwnership(ownerId, file);
        
        FileVersion latestVersion = file.latestVersion();
        long storageDelta = sizeBytes - (latestVersion != null ? latestVersion.getSizeBytes() : 0L);
        if (storageDelta > 0) {
            ensureLimit(user, storageDelta);
        }
        
        FileVersion version = file.addVersion(sizeBytes, note);
        if (storageDelta > 0) {
            user.addStorage(storageDelta);
        } else if (storageDelta < 0) {
            user.releaseStorage(-storageDelta);
        }
        return version;
    }

    public void shareFile(String ownerId, String fileId, String targetUserId, PermissionType permissionType) {
        File file = getFile(fileId);
        ensureOwnership(ownerId, file);
        authService.getUser(targetUserId);
        if (targetUserId.equals(ownerId)) {
            throw new IllegalStateException("Cannot share file with owner");
        }
        file.shareWith(targetUserId, permissionType);
    }

    public String downloadFile(String requesterId, String fileId) {
        File file = getFile(fileId);
        if (!file.canBeAccessedBy(requesterId)) {
            throw new IllegalStateException("Access denied for file: " + file.getName());
        }

        FileVersion latest = file.latestVersion();
        return latest == null ? "File has no content" : file.getName() + " " + latest;
    }

    public String describeUserStorage(String userId) {
        return authService.getUser(userId).storageSummary();
    }

    public String describeFile(String fileId) {
        return getFile(fileId).summary();
    }

    public List<SharedFile> getSharedFilesForUser(String userId) {
        List<SharedFile> sharedFiles = new ArrayList<>();
        for (File file : filesById.values()) {
            if (file.canBeAccessedBy(userId) && !file.getOwnerId().equals(userId)) {
                PermissionType perm = file.getSharedWith().get(userId);
                sharedFiles.add(new SharedFile(file, file.getOwnerId(), perm));
            }
        }
        return sharedFiles;
    }

    private Directory getFolder(String folderId) {
        Directory folder = foldersById.get(folderId);
        if (folder == null) {
            throw new IllegalArgumentException("Unknown folder: " + folderId);
        }
        return folder;
    }

    private File getFile(String fileId) {
        File file = filesById.get(fileId);
        if (file == null) {
            throw new IllegalArgumentException("Unknown file: " + fileId);
        }
        return file;
    }

    private void ensureOwnership(String ownerId, File file) {
        if (!file.getOwnerId().equals(ownerId)) {
            throw new IllegalStateException("Only the owner can manage this file");
        }
    }

    private void ensureLimit(User user, long sizeBytes) {
        if (!user.canStore(sizeBytes)) {
            throw new IllegalStateException("Storage limit exceeded for " + user.getEmail());
        }
    }
}