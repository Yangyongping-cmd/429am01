package com.miniflow.core;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileTools {
    
    private static final Logger LOGGER = Logger.getLogger(FileTools.class.getName());
    
    public static class RenameEntry {
        private File sourceFile;
        private File targetFile;
        private String originalName;
        private String newName;
        private boolean success;
        private String errorMessage;
        
        public RenameEntry(File sourceFile, String originalName, String newName) {
            this.sourceFile = sourceFile;
            this.originalName = originalName;
            this.newName = newName;
            this.success = false;
        }
        
        public File getSourceFile() {
            return sourceFile;
        }
        
        public File getTargetFile() {
            return targetFile;
        }
        
        public void setTargetFile(File targetFile) {
            this.targetFile = targetFile;
        }
        
        public String getOriginalName() {
            return originalName;
        }
        
        public String getNewName() {
            return newName;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public void setSuccess(boolean success) {
            this.success = success;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
        
        public boolean canRollback() {
            return success && targetFile != null && targetFile.exists();
        }
    }
    
    public static class RenameResult {
        private List<RenameEntry> entries;
        private int totalCount;
        private int successCount;
        private int failedCount;
        
        public RenameResult(int totalCount) {
            this.entries = new ArrayList<>();
            this.totalCount = totalCount;
            this.successCount = 0;
            this.failedCount = 0;
        }
        
        public void addEntry(RenameEntry entry) {
            entries.add(entry);
            if (entry.isSuccess()) {
                successCount++;
            } else {
                failedCount++;
            }
        }
        
        public boolean isAllSuccess() {
            return failedCount == 0;
        }
        
        public boolean hasFailures() {
            return failedCount > 0;
        }
        
        public boolean rollback() {
            boolean allRolledBack = true;
            
            List<RenameEntry> reversedEntries = new ArrayList<>(entries);
            Collections.reverse(reversedEntries);
            
            for (RenameEntry entry : reversedEntries) {
                if (entry.canRollback()) {
                    try {
                        File originalFile = new File(entry.getTargetFile().getParent(), entry.getOriginalName());
                        boolean rolledBack = entry.getTargetFile().renameTo(originalFile);
                        
                        if (rolledBack) {
                            LOGGER.info("回滚重命名成功: " + entry.getNewName() + " -> " + entry.getOriginalName());
                        } else {
                            allRolledBack = false;
                            LOGGER.warning("回滚重命名失败: " + entry.getNewName());
                        }
                    } catch (Exception e) {
                        allRolledBack = false;
                        LOGGER.log(Level.SEVERE, "回滚重命名时发生异常", e);
                    }
                }
            }
            
            return allRolledBack;
        }
        
        public List<RenameEntry> getEntries() {
            return Collections.unmodifiableList(entries);
        }
        
        public int getTotalCount() {
            return totalCount;
        }
        
        public int getSuccessCount() {
            return successCount;
        }
        
        public int getFailedCount() {
            return failedCount;
        }
        
        public List<RenameEntry> getFailedEntries() {
            List<RenameEntry> failed = new ArrayList<>();
            for (RenameEntry entry : entries) {
                if (!entry.isSuccess()) {
                    failed.add(entry);
                }
            }
            return failed;
        }
    }
    
    public static List<File> searchFiles(String directory, String keyword, String extension) 
            throws IOException {
        if (directory == null || directory.isEmpty()) {
            LOGGER.warning("搜索目录为空");
            return new ArrayList<>();
        }
        
        List<File> results = new ArrayList<>();
        Path startPath = Paths.get(directory);
        
        if (!Files.exists(startPath)) {
            LOGGER.warning("目录不存在: " + directory);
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
                LOGGER.warning("无法访问文件: " + file + ", 原因: " + exc.getMessage());
                return FileVisitResult.CONTINUE;
            }
        });
        
        return results;
    }
    
    public static List<File> listFilesByExtension(String directory, List<String> extensions) 
            throws IOException {
        if (directory == null || directory.isEmpty()) {
            LOGGER.warning("搜索目录为空");
            return new ArrayList<>();
        }
        
        if (extensions == null || extensions.isEmpty()) {
            LOGGER.warning("扩展名列表为空");
            return new ArrayList<>();
        }
        
        List<File> results = new ArrayList<>();
        Path startPath = Paths.get(directory);
        
        if (!Files.exists(startPath)) {
            LOGGER.warning("目录不存在: " + directory);
            return results;
        }
        
        Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String fileName = file.getFileName().toString().toLowerCase();
                
                for (String ext : extensions) {
                    if (ext != null && fileName.endsWith(ext.toLowerCase())) {
                        results.add(file.toFile());
                        break;
                    }
                }
                
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                LOGGER.warning("无法访问文件: " + file + ", 原因: " + exc.getMessage());
                return FileVisitResult.CONTINUE;
            }
        });
        
        return results;
    }
    
    public static RenameResult batchRenameWithRollback(List<File> files, String prefix, String suffix, 
            boolean useSequence, int startIndex, boolean rollbackOnFailure) {
        if (files == null || files.isEmpty()) {
            LOGGER.warning("文件列表为空");
            return new RenameResult(0);
        }
        
        int validFileCount = 0;
        for (File file : files) {
            if (file != null && file.exists() && file.isFile()) {
                validFileCount++;
            }
        }
        
        RenameResult result = new RenameResult(validFileCount);
        int index = startIndex;
        
        for (File file : files) {
            if (file == null || !file.exists() || !file.isFile()) {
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
            
            RenameEntry entry = new RenameEntry(file, originalName, newName);
            File newFile = new File(file.getParent(), newName);
            entry.setTargetFile(newFile);
            
            if (newFile.exists()) {
                entry.setErrorMessage("目标文件已存在: " + newName);
                result.addEntry(entry);
                LOGGER.warning("重命名失败，目标文件已存在: " + originalName + " -> " + newName);
                index++;
                continue;
            }
            
            try {
                boolean success = file.renameTo(newFile);
                entry.setSuccess(success);
                
                if (!success) {
                    entry.setErrorMessage("重命名操作失败");
                }
                
                result.addEntry(entry);
                
                if (success) {
                    LOGGER.info("重命名成功: " + originalName + " -> " + newName);
                } else {
                    LOGGER.warning("重命名失败: " + originalName);
                }
            } catch (SecurityException e) {
                entry.setErrorMessage("权限不足: " + e.getMessage());
                entry.setSuccess(false);
                result.addEntry(entry);
                LOGGER.log(Level.SEVERE, "重命名时权限不足", e);
            } catch (Exception e) {
                entry.setErrorMessage("发生异常: " + e.getMessage());
                entry.setSuccess(false);
                result.addEntry(entry);
                LOGGER.log(Level.SEVERE, "重命名时发生异常", e);
            }
            
            index++;
        }
        
        if (rollbackOnFailure && result.hasFailures()) {
            LOGGER.info("检测到重命名失败，开始回滚...");
            boolean rollbackSuccess = result.rollback();
            
            if (rollbackSuccess) {
                LOGGER.info("所有成功的重命名已回滚");
            } else {
                LOGGER.warning("部分重命名回滚失败");
            }
        }
        
        return result;
    }
    
    public static boolean batchRename(List<File> files, String prefix, String suffix, 
            boolean useSequence, int startIndex) {
        RenameResult result = batchRenameWithRollback(files, prefix, suffix, useSequence, startIndex, false);
        return result.isAllSuccess();
    }
    
    public static RenameResult batchRenameWithReplaceWithRollback(List<File> files, String searchText, 
            String replaceText, boolean caseSensitive, boolean rollbackOnFailure) {
        if (files == null || files.isEmpty()) {
            LOGGER.warning("文件列表为空");
            return new RenameResult(0);
        }
        
        if (searchText == null) {
            LOGGER.warning("搜索文本为空");
            return new RenameResult(0);
        }
        
        int validFileCount = 0;
        for (File file : files) {
            if (file != null && file.exists() && file.isFile()) {
                validFileCount++;
            }
        }
        
        RenameResult result = new RenameResult(validFileCount);
        Pattern pattern = caseSensitive 
                ? Pattern.compile(Pattern.quote(searchText))
                : Pattern.compile(Pattern.quote(searchText), Pattern.CASE_INSENSITIVE);
        
        for (File file : files) {
            if (file == null || !file.exists() || !file.isFile()) {
                continue;
            }
            
            String originalName = file.getName();
            Matcher matcher = pattern.matcher(originalName);
            String newName = matcher.replaceAll(replaceText != null ? replaceText : "");
            
            if (originalName.equals(newName)) {
                LOGGER.info("文件名无变化，跳过: " + originalName);
                continue;
            }
            
            RenameEntry entry = new RenameEntry(file, originalName, newName);
            File newFile = new File(file.getParent(), newName);
            entry.setTargetFile(newFile);
            
            if (newFile.exists()) {
                entry.setErrorMessage("目标文件已存在: " + newName);
                result.addEntry(entry);
                LOGGER.warning("重命名失败，目标文件已存在: " + originalName + " -> " + newName);
                continue;
            }
            
            try {
                boolean success = file.renameTo(newFile);
                entry.setSuccess(success);
                
                if (!success) {
                    entry.setErrorMessage("重命名操作失败");
                }
                
                result.addEntry(entry);
                
                if (success) {
                    LOGGER.info("重命名成功: " + originalName + " -> " + newName);
                } else {
                    LOGGER.warning("重命名失败: " + originalName);
                }
            } catch (SecurityException e) {
                entry.setErrorMessage("权限不足: " + e.getMessage());
                entry.setSuccess(false);
                result.addEntry(entry);
                LOGGER.log(Level.SEVERE, "重命名时权限不足", e);
            } catch (Exception e) {
                entry.setErrorMessage("发生异常: " + e.getMessage());
                entry.setSuccess(false);
                result.addEntry(entry);
                LOGGER.log(Level.SEVERE, "重命名时发生异常", e);
            }
        }
        
        if (rollbackOnFailure && result.hasFailures()) {
            LOGGER.info("检测到重命名失败，开始回滚...");
            boolean rollbackSuccess = result.rollback();
            
            if (rollbackSuccess) {
                LOGGER.info("所有成功的重命名已回滚");
            } else {
                LOGGER.warning("部分重命名回滚失败");
            }
        }
        
        return result;
    }
    
    public static boolean batchRenameWithReplace(List<File> files, String searchText, 
            String replaceText, boolean caseSensitive) {
        RenameResult result = batchRenameWithReplaceWithRollback(files, searchText, replaceText, caseSensitive, false);
        return result.isAllSuccess();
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
