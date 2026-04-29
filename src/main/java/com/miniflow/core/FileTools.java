package com.miniflow.core;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileTools {
    
    public static List<File> searchFiles(String directory, String keyword, String extension) 
            throws IOException {
        List<File> results = new ArrayList<>();
        Path startPath = Paths.get(directory);
        
        if (!Files.exists(startPath)) {
            return results;
        }
        
        Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String fileName = file.getFileName().toString();
                
                boolean matchesKeyword = keyword == null || keyword.isEmpty() 
                        || fileName.toLowerCase().contains(keyword.toLowerCase());
                
                boolean matchesExtension = extension == null || extension.isEmpty() 
                        || fileName.toLowerCase().endsWith(extension.toLowerCase());
                
                if (matchesKeyword && matchesExtension) {
                    results.add(file.toFile());
                }
                
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });
        
        return results;
    }
    
    public static List<File> listFilesByExtension(String directory, List<String> extensions) 
            throws IOException {
        List<File> results = new ArrayList<>();
        Path startPath = Paths.get(directory);
        
        if (!Files.exists(startPath)) {
            return results;
        }
        
        Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String fileName = file.getFileName().toString().toLowerCase();
                
                for (String ext : extensions) {
                    if (fileName.endsWith(ext.toLowerCase())) {
                        results.add(file.toFile());
                        break;
                    }
                }
                
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });
        
        return results;
    }
    
    public static boolean batchRename(List<File> files, String prefix, String suffix, 
            boolean useSequence, int startIndex) {
        if (files == null || files.isEmpty()) {
            return false;
        }
        
        int index = startIndex;
        boolean allSuccess = true;
        
        for (File file : files) {
            if (!file.exists() || !file.isFile()) {
                continue;
            }
            
            String originalName = file.getName();
            String extension = "";
            String nameWithoutExt = originalName;
            
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex > 0) {
                extension = originalName.substring(dotIndex);
                nameWithoutExt = originalName.substring(0, dotIndex);
            }
            
            String newName = "";
            if (prefix != null) {
                newName += prefix;
            }
            
            if (useSequence) {
                newName += String.format("%03d", index);
            } else {
                newName += nameWithoutExt;
            }
            
            if (suffix != null) {
                newName += suffix;
            }
            
            newName += extension;
            
            File newFile = new File(file.getParent(), newName);
            if (!file.renameTo(newFile)) {
                allSuccess = false;
            }
            
            index++;
        }
        
        return allSuccess;
    }
    
    public static boolean batchRenameWithReplace(List<File> files, String searchText, 
            String replaceText, boolean caseSensitive) {
        if (files == null || files.isEmpty() || searchText == null) {
            return false;
        }
        
        boolean allSuccess = true;
        Pattern pattern = caseSensitive 
                ? Pattern.compile(Pattern.quote(searchText))
                : Pattern.compile(Pattern.quote(searchText), Pattern.CASE_INSENSITIVE);
        
        for (File file : files) {
            if (!file.exists() || !file.isFile()) {
                continue;
            }
            
            String originalName = file.getName();
            Matcher matcher = pattern.matcher(originalName);
            String newName = matcher.replaceAll(replaceText != null ? replaceText : "");
            
            if (!originalName.equals(newName)) {
                File newFile = new File(file.getParent(), newName);
                if (!file.renameTo(newFile)) {
                    allSuccess = false;
                }
            }
        }
        
        return allSuccess;
    }
    
    public static String getFileExtension(File file) {
        if (file == null || !file.exists() || file.isDirectory()) {
            return "";
        }
        
        String name = file.getName();
        int dotIndex = name.lastIndexOf('.');
        return dotIndex > 0 ? name.substring(dotIndex + 1) : "";
    }
    
    public static String getFileNameWithoutExtension(File file) {
        if (file == null) {
            return "";
        }
        
        String name = file.getName();
        int dotIndex = name.lastIndexOf('.');
        return dotIndex > 0 ? name.substring(0, dotIndex) : name;
    }
    
    public static long getFileSize(File file) {
        if (file == null || !file.exists()) {
            return 0;
        }
        return file.length();
    }
    
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
        }
    }
}
