package com.example.drivestorage;

import java.util.List;
import java.util.Scanner;

import com.example.drivestorage.model.Directory;
import com.example.drivestorage.model.File;
import com.example.drivestorage.model.PermissionType;
import com.example.drivestorage.model.SharedFile;
import com.example.drivestorage.model.User;
import com.example.drivestorage.service.AuthService;
import com.example.drivestorage.service.StorageService;

public class App {

    private static AuthService authService;
    private static StorageService storageService;
    private static User currentUser;
    private static Directory currentFolder;

    public static void main(String[] args) {
        authService = new AuthService();
        storageService = new StorageService(authService);
        
        // Pre-register some users
        User alice = authService.register("alice@example.com", 10_000_000L);
        User bob = authService.register("bob@example.com", 5_000_000L);
        
        currentUser = alice;
        currentFolder = storageService.createFolder(alice.getId(), null, "root");
        
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=== Distributed File Storage CLI ===");
        System.out.println("Logged in as: " + currentUser.getEmail() + "\n");

        while (running) {
            printMenu();
            System.out.print("Choose option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> uploadFileMenu(scanner);
                    case "2" -> shareFileMenu(scanner);
                    case "3" -> downloadFileMenu(scanner);
                    case "4" -> createFolderMenu(scanner);
                    case "5" -> viewStorage();
                    case "6" -> listFiles();
                    case "7" -> viewSharedFiles();
                    case "8" -> switchUser(scanner);
                    case "9" -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Try again");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("--- Menu ---");
        System.out.println("1. Upload File");
        System.out.println("2. Share File");
        System.out.println("3. Download File");
        System.out.println("4. Create Folder");
        System.out.println("5. View Storage");
        System.out.println("6. List Files in Current Folder");
        System.out.println("7. View Shared Files");
        System.out.println("8. Switch User");
        System.out.println("9. Exit");
    }

    private static void uploadFileMenu(Scanner scanner) {
        System.out.print("Enter file name: ");
        String fileName = scanner.nextLine().trim();
        
        System.out.print("Enter file size (bytes): ");
        long size = Long.parseLong(scanner.nextLine().trim());
        
        System.out.print("Enter upload note: ");
        String note = scanner.nextLine().trim();
        
        File file = storageService.uploadFile(
                currentUser.getId(),
                currentFolder.getId(),
                fileName,
                size,
                note
        );
        
        System.out.println("File uploaded: " + file.getName());
    }

    private static void shareFileMenu(Scanner scanner) {
        System.out.print("Enter file ID to share: ");
        String fileId = scanner.nextLine().trim();
        
        System.out.print("Enter user email to share with: ");
        String email = scanner.nextLine().trim();
        
        User targetUser = authService.getUserByEmail(email);
        
        System.out.println("Permission types: VIEW_ONLY, ANY_ONE_WITH_URL");
        System.out.print("Enter permission type: ");
        String permStr = scanner.nextLine().trim();
        
        PermissionType perm = PermissionType.valueOf(permStr);
        storageService.shareFile(currentUser.getId(), fileId, targetUser.getId(), perm);
        
        System.out.println("File shared successfully!\n");
    }

    private static void downloadFileMenu(Scanner scanner) {
        System.out.print("Enter file ID to download: ");
        String fileId = scanner.nextLine().trim();
        
        String result = storageService.downloadFile(currentUser.getId(), fileId);
        System.out.println("Download: " + result + "\n");
    }

    private static void createFolderMenu(Scanner scanner) {
        System.out.print("Enter folder name: ");
        String folderName = scanner.nextLine().trim();
        
        Directory newFolder = storageService.createFolder(
                currentUser.getId(),
                currentFolder.getId(),
                folderName
        );
        
        System.out.println("Folder created: " + newFolder.getName());
        System.out.println("Set as current folder? (y/n): ");
        String confirm = scanner.nextLine().trim();
        
        if (confirm.equalsIgnoreCase("y")) {
            currentFolder = newFolder;
        }
        System.out.println();
    }

    private static void viewStorage() {
        System.out.println(storageService.describeUserStorage(currentUser.getId()));
    }

    private static void listFiles() {
        System.out.println("Files in current folder (" + currentFolder.getName() + "):");
        for (String fileId : currentFolder.getFileIds()) {
            System.out.println("  " + storageService.describeFile(fileId));
        }
        System.out.println();
    }

    private static void viewSharedFiles() {
        System.out.println("Files shared with you:");
        List<SharedFile> sharedFiles = storageService.getSharedFilesForUser(currentUser.getId());
        if (sharedFiles.isEmpty()) {
            System.out.println("  No shared files");
        } else {
            for (SharedFile sharedFile : sharedFiles) {
                System.out.println("  " + sharedFile.getFileId() + " | Permission: " + sharedFile.getPermissionType());
            }
        }
        System.out.println();
    }

    private static void switchUser(Scanner scanner) {
        System.out.print("Enter user email: ");
        String email = scanner.nextLine().trim();
        
        try {
            currentUser = authService.getUserByEmail(email);
            currentFolder = storageService.createFolder(currentUser.getId(), null, "root");
            System.out.println("Switched to: " + currentUser.getEmail() + "\n");
        } catch (Exception e) {
            System.out.println("User not found. Register first with: register <email> <limit>\n");
        }
    }
}