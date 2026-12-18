/*
 *  MIT License
 *
 *  Copyright (c) 2020-2026 MASES s.r.l.
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 */

package org.mases.jcobridge.netreflection;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.net.*;
import java.lang.reflect.*;

/**
 * Extracts the JCOBridge files embedded in the JCOReflector jar.
 * <p>
 * This class must not reference any JCOBridge class: it is used before JCOBridge.jar can be
 * loaded, because the JVM cannot load a jar nested in another jar.
 * <p>
 * The extraction is idempotent: a marker file keeps the hash of the embedded resource and the
 * files extracted from it. If the folder is already up to date nothing is written, otherwise
 * only the files extracted by a previous run are replaced. Other files of the folder are never
 * touched. Concurrent processes are serialized with a lock file.
 */
class JCOReflectorRuntime {
    static String _runtimeFolder = null;

    public static boolean addToClasspath(File jarFile) {
        try {
            JCOReflector.writeLog(String.format("Adding %s to classpath resolution.", jarFile.toString()));
            String version = System.getProperty("java.version");
            if (version == null)
                version = System.getProperty("java.runtime.version");

            JCOReflector.writeLog(String.format("Runtime version is %s.", (version != null) ? version : "No version identified"));

            URL url = jarFile.toURI().toURL();
            if (Integer.parseInt(version.substring(0, version.indexOf('.', 0))) < 9) {
                URLClassLoader classLoader = (URLClassLoader) ClassLoader.getSystemClassLoader();
                Method method = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
                method.setAccessible(true);
                method.invoke(classLoader, url);
                return true;
            } else {
                URL[] urls = new URL[1];
                urls[0] = url;
                ClassLoader loader = new URLClassLoader(urls);
                return singleLoader("org.mases.jcobridge.JCException", loader);
            }
        } catch (Exception e) {
            JCOReflector.writeLog(e.toString());
            return false;
        }
    }

    /**
     * Extracts JCOBridge.jar (the JCOBridge classes) to the folder.
     * 
     * @param pathToUse the destination folder, null for a new temporary folder
     * @return true if the jar is available in the folder
     */
    public static boolean prepareJAR(String pathToUse) {
        JCOReflector.writeLog("Initialize JCOBridge.jar to %s", pathToUse != null ? pathToUse : "Temporary folder");
        _runtimeFolder = extractAndReturnPath("JCOBridge.jar", false, pathToUse);
        return _runtimeFolder != null;
    }

    /**
     * Extracts the JCOBridge runtime (native libraries and so on) to the folder.
     * 
     * @param pathToUse the destination folder, null for a new temporary folder
     * @return true if the runtime is available in the folder
     */
    public static boolean prepareRT(String pathToUse) {
        JCOReflector.writeLog("Initialize RT to %s", pathToUse != null ? pathToUse : "Temporary folder");
        _runtimeFolder = extractAndReturnPath("JCOBridge.zip", true, pathToUse);
        return _runtimeFolder != null;
    }

    public static String getRTFolder() {
        return _runtimeFolder;
    }

    static String extractAndReturnPath(String containerFileName, boolean isArchive, String pathToUse) {
        try {
            Path target = (pathToUse == null) ? Files.createTempDirectory(JCOReflector.class.getName())
                    : Paths.get(pathToUse).toAbsolutePath().normalize();
            Files.createDirectories(target);
            String targetFolder = target.toString();
            JCOReflector.writeLog("Destination folder is %s", targetFolder);

            String hash = hashOfResource(containerFileName);
            if (hash == null) {
                JCOReflector.writeLog("Missing embedded JCOBridge resource " + containerFileName + ". "
                        + "If available will be used the JCOBridge.jar in the classpath. "
                        + "If not available the application will fail with some exceptions.");
                return null;
            }

            try (FileChannel channel = FileChannel.open(target.resolve(".jcoreflector.lock"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                    FileLock lock = channel.lock()) {
                File marker = new File(targetFolder, "." + containerFileName + ".marker");
                List<String> previous = readMarker(marker);
                if (previous != null && hash.equals(previous.get(0)) && allExist(targetFolder, previous)) {
                    JCOReflector.writeLog("Runtime in %s is up to date", targetFolder);
                    return targetFolder;
                }
                if (previous != null) {
                    // only what a previous run extracted: never other files of the folder
                    JCOReflector.writeLog("Runtime in %s is not up to date: replacing it", targetFolder);
                    removeFiles(targetFolder, previous);
                }
                List<String> extracted = new ArrayList<String>();
                try (InputStream in = JCOReflector.class.getResourceAsStream(containerFileName)) {
                    if (in == null)
                        return null;
                    if (isArchive) {
                        unzip(in, targetFolder, extracted);
                    } else {
                        Files.copy(in, new File(targetFolder, containerFileName).toPath(),
                                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        extracted.add(containerFileName);
                    }
                }
                writeMarker(marker, hash, extracted);
            }
            return targetFolder;
        } catch (IOException e) {
            JCOReflector.writeLog(e.toString());
            return null;
        }
    }

    static String hashOfResource(String containerFileName) throws IOException {
        try (InputStream in = JCOReflector.class.getResourceAsStream(containerFileName)) {
            if (in == null)
                return null;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            StringBuilder sb = new StringBuilder();
            for (byte b : digest.digest()) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }

    // marker: first line is the hash, the following ones are the extracted files (relative paths)
    static List<String> readMarker(File marker) {
        try {
            if (!marker.isFile())
                return null;
            List<String> lines = Files.readAllLines(marker.toPath(), StandardCharsets.UTF_8);
            return lines.isEmpty() ? null : lines;
        } catch (IOException e) {
            JCOReflector.writeLog(e.toString());
            return null;
        }
    }

    static void writeMarker(File marker, String hash, List<String> extracted) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add(hash);
        lines.addAll(extracted);
        Files.write(marker.toPath(), lines, StandardCharsets.UTF_8);
    }

    static boolean allExist(String folder, List<String> marker) {
        for (int i = 1; i < marker.size(); i++) {
            if (!new File(folder, marker.get(i)).isFile())
                return false;
        }
        return true;
    }

    static void removeFiles(String folder, List<String> marker) throws IOException {
        String root = new File(folder).getCanonicalPath() + File.separator;
        for (int i = 1; i < marker.size(); i++) {
            File f = new File(folder, marker.get(i));
            if (f.getCanonicalPath().startsWith(root) && f.isFile() && !f.delete()) {
                JCOReflector.writeLog("Unable to delete %s", f.toString());
            }
        }
    }

    static void unzip(InputStream archive, String destDirectory, List<String> extracted) throws IOException {
        File destDir = new File(destDirectory);
        String root = destDir.getCanonicalPath() + File.separator;
        try (ZipInputStream zipIn = new ZipInputStream(archive)) {
            ZipEntry entry = zipIn.getNextEntry();
            while (entry != null) {
                File file = new File(destDir, entry.getName());
                if (!file.getCanonicalPath().startsWith(root)) {
                    throw new IOException("Unsafe entry in archive: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    file.mkdirs();
                } else {
                    file.getParentFile().mkdirs();
                    try (OutputStream out = new BufferedOutputStream(new FileOutputStream(file))) {
                        byte[] buffer = new byte[8192];
                        int read;
                        while ((read = zipIn.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }
                    }
                    // like chmod 755, without starting a process for each file
                    file.setReadable(true, false);
                    file.setExecutable(true, false);
                    extracted.add(entry.getName());
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
        }
    }

    static boolean singleLoader(String className, ClassLoader loader) throws ClassNotFoundException {
        Class<?> clazz = Class.forName(className, true, loader);
        if (clazz == null) {
            JCOReflector.writeLog(String.format("Unable to find %s in %s", className, loader.toString()));
        } else {
            String loadPath = clazz.getClassLoader().getResource(className.replace(".", "/") + ".class").getFile();
            JCOReflector.writeLog(String.format("%s loaded from %s", className, loadPath));
        }
        return true;
    }
}