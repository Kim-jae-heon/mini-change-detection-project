package com.innopam.common.helper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.regex.Matcher;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FileHelper {

    // ====================================================================================================

    public static String Normalize(String pathNm) {
        if (pathNm == null) {
            return null;
        }
        return pathNm.replaceAll("[/\\\\]+", Matcher.quoteReplacement(File.separator));
    }

    public static boolean IsFile(String pathNm) {
        if (pathNm == null || pathNm.isEmpty()) {
            return false;
        }
        File file = new File(pathNm);
        return file.isFile();
    }

    public static boolean IsDirectory(String pathNm) {
        if (pathNm == null || pathNm.isEmpty()) {
            return false;
        }
        File file = new File(pathNm);
        return file.isDirectory();
    }

    public static String GetDirname(String pathNm) {
        if (pathNm == null || pathNm.isEmpty()) {
            return null;
        }
        String normalizedPathNm = Normalize(pathNm);
        int dirnameIdx = normalizedPathNm.lastIndexOf(File.separator);
        if (0 <= dirnameIdx) {
            return normalizedPathNm.substring(0, dirnameIdx);
        }
        return normalizedPathNm;
    }

    public static String GetFilename(String pathNm) {
        if (pathNm == null || pathNm.isEmpty()) {
            return null;
        }
        String normalizedPathNm = Normalize(pathNm);
        int filenameIdx = normalizedPathNm.lastIndexOf(File.separator);
        if (0 <= filenameIdx && filenameIdx + 1 < normalizedPathNm.length()) {
            return normalizedPathNm.substring(filenameIdx + 1);
        }
        return normalizedPathNm;
    }

    public static String GetName(String pathNm) {
        if (pathNm == null || pathNm.isEmpty()) {
            return null;
        }
        String filename = GetFilename(pathNm);
        int extIdx = filename.lastIndexOf(".");
        if (0 <= extIdx) {
            return filename.substring(0, extIdx);
        }
        return filename;
    }

    public static String GetExt(String pathNm) {
        if (pathNm == null || pathNm.isEmpty()) {
            return null;
        }
        String filename = GetFilename(pathNm);
        int extIdx = filename.lastIndexOf(".");
        if (0 <= extIdx && extIdx + 1 < filename.length()) {
            return filename.substring(extIdx + 1);
        }
        return null;
    }

    // ====================================================================================================

    public static void Remove(String pathNm) {
        Remove(pathNm, false);
    }

    public static void Remove(String pathNm, boolean removeIfEmpty) {
        try {
            File file = new File(pathNm);
            if (file.isFile()) {
                file.delete();
                return;
            }
            if (file.isDirectory()) {
                RemoveDirectory(pathNm, removeIfEmpty);
                return;
            }
        } catch (Exception e) {
            log.error("error remove(): {}", e.getMessage());
        }
    }

    public static void RemoveDirectory(String pathNm, boolean removeIfEmpty) {
        try {
            File dir = new File(pathNm);
            if (!dir.isDirectory()) {
                return;
            }
            File[] files = dir.listFiles();
            if (files != null) {
                if (removeIfEmpty && 0 < files.length) {
                    return;
                }
                for (File file : files) {
                    if (file.isDirectory()) {
                        RemoveDirectory(file.getAbsolutePath(), removeIfEmpty);
                    }
                    file.delete();
                }
            }
            dir.delete();
        } catch (Exception e) {
            log.error("error removeDirectory(): {}", e.getMessage());
        }
    }

    // ====================================================================================================

    public static void Copy(String srcPathname, String destPathname) throws IOException {
        if (srcPathname == null || srcPathname.isEmpty() || destPathname == null || destPathname.isEmpty()) {
            throw new IOException("Invalid source or destination pathname");
        }
        File srcFile = new File(srcPathname);
        if (!srcFile.exists() || !srcFile.isFile()) {
            throw new IOException("Source file does not exist or is not a file: " + srcPathname);
        }
        File destFile = new File(destPathname);
        File destDir = destFile.getParentFile();
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        Files.copy(srcFile.toPath(), destFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

}
