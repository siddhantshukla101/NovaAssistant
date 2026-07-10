package com.nova.system;

import com.nova.logging.NovaLogger;

import java.awt.Desktop;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

/**
 * File Controller Module
 * Search and open files on the system
 */
public class FileController {

    /**
     * Open a file by searching common locations
     */
    public String openFile(String filename) {
        // Search common locations
        List<String> searchPaths = Arrays.asList(
            System.getProperty("user.home") + "\\Desktop",
            System.getProperty("user.home") + "\\Documents",
            System.getProperty("user.home") + "\\Downloads",
            System.getProperty("user.home") + "\\Pictures",
            System.getProperty("user.home") + "\\Videos",
            System.getProperty("user.home") + "\\Music"
        );

        for (String searchPath : searchPaths) {
            File found = findFileInDirectory(new File(searchPath), filename);
            if (found != null) {
                try {
                    Desktop.getDesktop().open(found);
                    NovaLogger.log("FILE", "Opened: " + found.getAbsolutePath());
                    return "📂 Opening: " + found.getName() + "\nLocation: " + found.getParent();
                } catch (IOException e) {
                    return "❌ Found file but couldn't open it: " + e.getMessage();
                }
            }
        }

        return "❌ File '" + filename + "' not found in common locations.\n" +
               "Try: Desktop, Documents, Downloads, Pictures, Videos, or Music folders.";
    }

    /**
     * Search for files matching a name pattern
     */
    public String searchFile(String filename) {
        List<String> searchPaths = Arrays.asList(
            System.getProperty("user.home") + "\\Desktop",
            System.getProperty("user.home") + "\\Documents",
            System.getProperty("user.home") + "\\Downloads",
            System.getProperty("user.home") + "\\Pictures"
        );

        List<File> results = new ArrayList<>();

        for (String searchPath : searchPaths) {
            try {
                Files.walkFileTree(Paths.get(searchPath), new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                        if (file.getFileName().toString().toLowerCase()
                                .contains(filename.toLowerCase())) {
                            results.add(file.toFile());
                        }
                        return FileVisitResult.CONTINUE;
                    }
                    @Override
                    public FileVisitResult visitFileFailed(Path file, IOException exc) {
                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (IOException ignored) {}

            if (results.size() >= 10) break;
        }

        if (results.isEmpty()) {
            return "🔍 No files found matching '" + filename + "'.";
        }

        StringBuilder sb = new StringBuilder("🔍 Found " + results.size() + " file(s):\n\n");
        for (int i = 0; i < Math.min(results.size(), 10); i++) {
            File f = results.get(i);
            sb.append("📄 ").append(f.getName()).append("\n");
            sb.append("   📁 ").append(f.getParent()).append("\n\n");
        }

        // Open first result if only one found
        if (results.size() == 1) {
            try {
                Desktop.getDesktop().open(results.get(0));
                sb.append("✅ Opened the file automatically!");
            } catch (IOException e) {
                sb.append("💡 Say 'open file [name]' to open it.");
            }
        }

        return sb.toString();
    }

    private File findFileInDirectory(File directory, String filename) {
        if (!directory.exists() || !directory.isDirectory()) return null;

        File[] files = directory.listFiles();
        if (files == null) return null;

        for (File f : files) {
            if (f.isFile() && f.getName().toLowerCase().contains(filename.toLowerCase())) {
                return f;
            }
        }
        return null;
    }
}
