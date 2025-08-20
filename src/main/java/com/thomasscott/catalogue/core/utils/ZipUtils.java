package com.thomasscott.catalogue.core.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Slf4j
public final class ZipUtils {

    private ZipUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean shouldSkipEntry(String entryName) {
        return entryName.startsWith("__MACOSX")
                || entryName.contains("/__MACOSX")
                || entryName.startsWith(".")
                || entryName.contains("/.")
                || entryName.endsWith(".DS_Store")
                || entryName.trim().isEmpty();
    }

    public static File extractZipToTempDir(InputStream zipInputStream) throws IOException {
        File tempDir = Files.createTempDirectory("zip-extract-").toFile();
        log.info("Created temporary directory for zip extraction: {}", tempDir.getAbsolutePath());

        try (ZipInputStream zis = new ZipInputStream(zipInputStream)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();
                log.info("Processing zip entry: {}", entryName);

                if (shouldSkipEntry(entryName) || entry.isDirectory()) {
                    log.debug("Skipping entry: {}", entryName);
                    continue;
                }

                File outFile = new File(tempDir, entryName);
                outFile.getParentFile().mkdirs(); // Ensure directories exist
                log.info("Extracting file to: {}", outFile.getAbsolutePath());

                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    zis.transferTo(fos);
                    log.info("Successfully extracted file: {}", entryName);
                }
            }
        }

        return tempDir;
    }


    public static void deleteDirectory(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    if (!file.delete()) {
                        log.warn("Failed to delete file: {}", file.getAbsolutePath());
                    }
                }
            }
        }
        if (!directory.delete()) {
            log.warn("Failed to delete directory: {}", directory.getAbsolutePath());
        }
    }
} 