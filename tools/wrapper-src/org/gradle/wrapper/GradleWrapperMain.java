package org.gradle.wrapper;

import java.io.*;
import java.net.URL;
import java.net.HttpURLConnection;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Small bootstrap wrapper: downloads the project's pinned Gradle distribution once, then runs it. */
public final class GradleWrapperMain {
    public static void main(String[] args) throws Exception {
        Path projectDir = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        Path propertiesFile = projectDir.resolve("gradle/wrapper/gradle-wrapper.properties");
        if (!Files.exists(propertiesFile)) {
            throw new FileNotFoundException("Tidak menemukan gradle/wrapper/gradle-wrapper.properties di " + projectDir);
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(propertiesFile)) { props.load(in); }
        String distributionUrl = props.getProperty("distributionUrl", "").replace("\\:", ":");
        if (distributionUrl.isBlank()) throw new IllegalStateException("distributionUrl belum diatur.");
        String fileName = distributionUrl.substring(distributionUrl.lastIndexOf('/') + 1);
        String version = fileName.replace("gradle-", "").replace("-bin.zip", "").replace("-all.zip", "");
        String home = System.getenv("GRADLE_USER_HOME");
        Path gradleUserHome = (home == null || home.isBlank())
            ? Paths.get(System.getProperty("user.home"), ".gradle") : Paths.get(home);
        Path installBase = gradleUserHome.resolve("kopiaiyee-bootstrap");
        Path gradleHome = installBase.resolve("gradle-" + version);
        String executableName = isWindows() ? "gradle.bat" : "gradle";
        Path executable = gradleHome.resolve("bin").resolve(executableName);
        if (!Files.exists(executable)) {
            Files.createDirectories(installBase);
            Path zipFile = installBase.resolve(fileName);
            System.out.println("Mengunduh Gradle " + version + " untuk pertama kali...");
            download(distributionUrl, zipFile);
            unzip(zipFile, installBase);
            Files.deleteIfExists(zipFile);
            if (!Files.exists(executable)) throw new IOException("Distribusi Gradle berhasil diekstrak tetapi executable tidak ditemukan: " + executable);
        }
        List<String> command = new ArrayList<>();
        if (isWindows()) { command.add("cmd.exe"); command.add("/c"); }
        command.add(executable.toString());
        command.addAll(Arrays.asList(args));
        ProcessBuilder pb = new ProcessBuilder(command).directory(projectDir.toFile()).inheritIO();
        Process process = pb.start();
        System.exit(process.waitFor());
    }

    private static boolean isWindows() { return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win"); }

    private static void download(String address, Path target) throws IOException {
        URL url = new URL(address);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(60000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "KopiAIYee-Gradle-Bootstrap/1.0");
        int code = connection.getResponseCode();
        if (code < 200 || code >= 300) throw new IOException("Unduhan Gradle gagal, HTTP " + code + " dari " + address);
        try (InputStream in = connection.getInputStream(); OutputStream out = Files.newOutputStream(target)) {
            byte[] buffer = new byte[64 * 1024]; int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
        } finally { connection.disconnect(); }
    }

    private static void unzip(Path zipFile, Path destination) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(Files.newInputStream(zipFile)))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path output = destination.resolve(entry.getName()).normalize();
                if (!output.startsWith(destination.normalize())) throw new IOException("Path arsip tidak valid: " + entry.getName());
                if (entry.isDirectory()) Files.createDirectories(output);
                else {
                    Files.createDirectories(output.getParent());
                    try (OutputStream out = Files.newOutputStream(output)) {
                        byte[] buffer = new byte[32 * 1024]; int read;
                        while ((read = zis.read(buffer)) != -1) out.write(buffer, 0, read);
                    }
                    if (!isWindows()) output.toFile().setExecutable((output.toString().contains("/bin/")), false);
                }
                zis.closeEntry();
            }
        }
    }
}
