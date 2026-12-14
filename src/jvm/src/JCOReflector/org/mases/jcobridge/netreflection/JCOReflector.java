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

import org.mases.jcobridge.JCOBridge;

import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.*;
import java.lang.reflect.*;

/**
 * Main class to manage {@link JCOReflector} features
 */
public class JCOReflector {
    static boolean _fallbackOnNativeParse = false;
    static String _scopedOn = "JCOReflector";
    static String _scopedOnVersion = "2.0.1.0";
    static boolean _isLogging = false;
    static String _loggingFilename = "JCOBridge.log";
    static boolean _useFullname = false;
    static boolean _isDebug = false;
    static boolean _isConsoleLog = false;
    static boolean _isMultiInstance = false;
    static boolean _initialized = false;
    static String[] _commandLineArgs = new String[0];
    static Object global_bw_lock = new Object();
    /**
     * Default folder of the runtime, relative to the working directory
     */
    public static final String DEFAULT_RUNTIME_FOLDER = "runtime";

    // -prepare[default|temp](rt|jar|rtjar)[andrun]:
    // without default/temp a folder follows, default is DEFAULT_RUNTIME_FOLDER, temp is a temporary folder
    static final java.util.regex.Pattern PREPARE_OPTION = java.util.regex.Pattern
            .compile("-prepare(default|temp)?(rtjar|rt|jar)(andrun)?");
    static BufferedWriter global_bw = getWriter();

    static BufferedWriter getWriter() {
        try {
            return new BufferedWriter(new FileWriter("JCOReflector.log"));
        } catch (IOException e) {
            // e.g. read-only current folder: the log is disabled, the process must go on
            System.err.println("JCOReflector: unable to create JCOReflector.log, logging is disabled: " + e);
            return null;
        }
    }

    /**
     * Return the FallbackOnNativeParse value
     * 
     * @return the FallbackOnNativeParse value
     */
    public static synchronized boolean getFallbackOnNativeParse() {
        return _fallbackOnNativeParse;
    }

    /**
     * Set the FallbackOnNativeParse value
     * 
     * @param fallbackOnNativeParse set the FallbackOnNativeParse value
     */
    public static synchronized void setFallbackOnNativeParse(boolean fallbackOnNativeParse) {
        _fallbackOnNativeParse = fallbackOnNativeParse;
    }

    /**
     * Return the ScopedOn value
     * 
     * @return the ScopedOn value
     */
    public static synchronized String getScopedOn() {
        return _scopedOn;
    }

    /**
     * Set the ScopedOn value
     * 
     * @param scopedOn the ScopedOn value
     */
    public static synchronized void setScopedOn(String scopedOn) {
        _scopedOn = scopedOn;
    }

    /**
     * Return the ScopedOnVersion value
     * 
     * @return the ScopedOnVersion value
     */
    public static synchronized String getScopedOnVersion() {
        return _scopedOnVersion;
    }

    /**
     * Set the ScopedOnVersion value
     * 
     * @param scopedOnVersion the ScopedOnVersion value
     */
    public static synchronized void setScopedOnVersion(String scopedOnVersion) {
        _scopedOnVersion = scopedOnVersion;
    }

    /**
     * Return if {@link JCOReflector} is initialized
     * 
     * @return true if {@link JCOReflector} is initialized
     */
    public static synchronized boolean getInitialized() {
        return _initialized;
    }

    static synchronized void setInitialized(boolean initialized) {
        _initialized = initialized;
    }

    /**
     * Get Logging state
     * 
     * @return the logging state
     */
    public static synchronized boolean getLogging() {
        return _isLogging;
    }

    /**
     * Set Logging state
     * <p>
     * 
     * @param isLogging the new logging state
     */
    public static synchronized void setLogging(boolean isLogging) {
        writeLog("Set Logging to %s", isLogging ? "true" : "false");
        _isLogging = isLogging;
    }

    /**
     * Get Logging filename
     * 
     * @return the log filename
     */
    public static synchronized String getLogFilename() {
        return _loggingFilename;
    }

    /**
     * Set Logging filename
     * <p>
     * If the logging operations are started on a {@link JCOBridge} instance, it is
     * not possible to change the name during runtime.
     * 
     * @param loggingFilename the new log filename
     */
    public static synchronized void setLogFilename(String loggingFilename) {
        if (getInitialized())
            return;
        writeLog("Set LogFilename to %s", loggingFilename);
        _loggingFilename = loggingFilename;
    }

    /**
     * Get UseFullAssemblyName state
     * 
     * @return the UseFullAssemblyName state
     */
    public static boolean getUseFullAssemblyName() {
        return _useFullname;
    }

    /**
     * Set UseFullAssemblyName state
     * <p>
     * Set only on startup
     * 
     * @param useFullname the new UseFullAssemblyName state
     */
    public static void setUseFullAssemblyName(boolean useFullname) {
        if (getInitialized())
            return;
        writeLog("Set UseFullAssemblyName to %s", useFullname ? "true" : "false");
        _useFullname = useFullname;
    }

    /**
     * Get Debug state
     * 
     * @return the debug state
     */
    public static boolean getDebug() {
        return _isDebug;
    }

    /**
     * Set Debug state
     * 
     * @param isDebug the new debug state
     */
    public static void setDebug(boolean isDebug) {
        writeLog("Set debug to %s", isDebug ? "true" : "false");
        _isDebug = isDebug;
    }

    /**
     * Get console log
     * 
     * @return the console log state
     */
    public static boolean getConsoleLog() {
        return _isConsoleLog;
    }

    /**
     * Set console log
     * 
     * @param isConsoleLog the new console log state
     */
    public static void setConsoleLog(boolean isConsoleLog) {
        writeLog("Set debug to %s", isConsoleLog ? "true" : "false");
        _isConsoleLog = isConsoleLog;
    }

    /**
     * Get InstanceByAssembly state
     * 
     * @return the {@link JCOBridge} state
     */
    public static boolean getInstanceByAssembly() {
        return _isMultiInstance;
    }

    /**
     * Set {@link JCOBridge} instance by assembly state
     * <p>
     * It can be applied only before any operation
     * 
     * @param isMultiInstance the new InstanceByAssembly state
     */
    public static void setInstanceByAssembly(boolean isMultiInstance) {
        if (getInitialized())
            return;
        writeLog("Set InstanceByAssembly to %s", isMultiInstance ? "true" : "false");
        _isMultiInstance = isMultiInstance;
    }

    /**
     * Get command-line arguments
     * <p>
     * 
     * @return the command-line arguments
     */
    public static String[] getCommandLineArgs() {
        return _commandLineArgs;
    }

    /**
     * Set command-line arguments
     * <p>
     * It can be applied only before any operation
     * 
     * @param args the command-line arguments
     */
    public static void setCommandLineArgs(String[] args) {
        if (getInitialized())
            return;
        _commandLineArgs = args;
    }

    /**
     * Register search path within the engine
     * <p>
     * It can be applied only before any operation
     * 
     * @param path the path to register
     */
    public static void registerPath(String path) {
        if (getInitialized())
            return;
        JCOBridgeInstance.registerPath(path);
    }

    /**
     * Write exception to JCOReflector log
     * 
     * @param t {@link Throwable} to log
     */
    public static void writeLog(Throwable t) {
        StringBuilder sb = new StringBuilder();
        sb.append(t.getMessage());
        sb.append(System.getProperty("line.separator"));
        for (StackTraceElement ste : t.getStackTrace()) {
            sb.append(ste.toString());
            sb.append(System.getProperty("line.separator"));
        }
        writeLog(sb.toString());
    }

    /**
     * Write a log to JCOReflector log
     * 
     * @param format format {@link String} to log
     * @param args   format arguments
     */
    public static void writeLog(String format, Object... args) {
        try {
            writeLog(String.format(format, args));
        } catch (Throwable t) {
            writeLog(t);
        }
    }

    /**
     * Write a string to JCOReflector log
     * 
     * @param msg message to log
     */
    public static void writeLog(String msg) {
        if (getConsoleLog())
            System.out.println(msg);

        writeLog(global_bw, msg);
    }

    static void writeLog(BufferedWriter bw, String msg) {
        if (bw == null)
            return;
        try {
            bw.write(msg);
            bw.newLine();
            bw.flush();
        } catch (IOException ioe) {
            // nothing can be done
            ioe.printStackTrace();
        }
    }

    static boolean addToClasspath(File jarFile) {
        try {
            writeLog(String.format("Adding %s to classpath resolution.", jarFile.toString()));
            String version = System.getProperty("java.version");
            if (version == null)
                version = System.getProperty("java.runtime.version");

            writeLog(String.format("Runtime version is %s.", (version != null) ? version : "No version identified"));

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
                return JCOReflectorRuntime.singleLoader("org.mases.jcobridge.JCException", loader);
            }
        } catch (Exception e) {
            writeLog(e.toString());
            return false;
        }
    }

    /**
     * Command-line entry point, to prepare the runtime without writing any code, e.g.
     * {@code java -cp JCOReflector.jar org.mases.jcobridge.netreflection.JCOReflector -preparert <folder>}
     * prints the folder and exits.
     * 
     * @param args command-line arguments, see {@link #init(String[])}
     */
    public static void main(String[] args) {
        init(args);
    }

    /**
     * Ends a "prepare" command-line option: only the folder goes to the standard output (so
     * it can be captured by a script), the exit code is 0 only if the preparation succeeded.
     */
    private static void prepareDone(String folder) {
        if (folder == null) {
            System.err.println("JCOReflector: runtime preparation failed, see JCOReflector.log");
            System.exit(1);
        }
        System.out.println(folder);
        System.exit(0);
    }

    /**
     * Initialize {@link JCOReflector} runtime
     * 
     * @param args command-line arguments
     */
    public static void init(String[] args) {
        setCommandLineArgs(args);
        for (int index = 0; index < args.length; index++) {
            String string = args[index];
            if (string.toLowerCase().equals("-debug")) {
                setDebug(true);
            } else if (string.toLowerCase().equals("-logging")) {
                setLogging(true);
            } else if (string.toLowerCase().equals("-instancebyassembly")) {
                setInstanceByAssembly(true);
            } else if (string.toLowerCase().equals("-logfilename")) {
                setLogFilename(args[++index]);
            } else if (string.toLowerCase().equals("-initrt") || string.toLowerCase().equals("-inittemprt")) {
                System.err.println("JCOReflector: option deprecated; use -prepare... instead");
                System.exit(2);
            } else if (string.toLowerCase().startsWith("-prepare")) {
                java.util.regex.Matcher m = PREPARE_OPTION.matcher(string.toLowerCase());
                if (!m.matches() || (m.group(3) != null && m.group(2).equals("jar"))) {
                    System.err.println("JCOReflector: unknown option " + string);
                    System.exit(2);
                }
                String mode = m.group(1);
                String folder = null; // null: temporary folder
                if (mode == null) {
                    if (index + 1 >= args.length) {
                        System.err.println("JCOReflector: option " + string + " requires a folder");
                        System.exit(2);
                    }
                    folder = args[++index];
                } else if (mode.equals("default")) {
                    folder = DEFAULT_RUNTIME_FOLDER;
                } else if (m.group(2).equals("rtjar")) {
                    System.err.println("JCOReflector: " + string + " would use two different temporary folders, "
                            + "use the default folder or specify one");
                    System.exit(2);
                }
                if (m.group(2).contains("rt")) {
                    JCOReflectorRuntime.prepareRT(folder);
                }
                if (m.group(2).contains("jar")) {
                    JCOReflectorRuntime.prepareJAR(folder);
                }
                if (m.group(3) != null) {
                    initRT();
                } else {
                    prepareDone(JCOReflectorRuntime.getRTFolder());
                }
            } else if (string.toLowerCase().equals("-path")) {
                registerPath(args[++index]);
            } else if (string.toLowerCase().equals("-scopedon")) {
                setScopedOn(args[++index]);
            } else if (string.toLowerCase().equals("-scopedonversion")) {
                setScopedOnVersion(args[++index]);
            }
        }
    }

    /**
     * Invoke this method to initialize JCOBridge runtime to a temporary folder
     * 
     * @return true if the runtime was initialized, otherwise see JCOReflector.log
     *         to check possible error conditions
     */
    public static boolean initTempRT() {
        return initRT(null);
    }

    /**
     * Invoke this method to prepare the JCOBridge runtime in the default folder
     * ({@link #DEFAULT_RUNTIME_FOLDER}, relative to the working directory) and
     * initialize it
     * 
     * @return true if the runtime was initialized, otherwise see JCOReflector.log
     *         to check possible error conditions
     */
    public static boolean initDefaultRT() {
        return initRT(DEFAULT_RUNTIME_FOLDER);
    }

    /**
     * Invoke this method to prepare the JCOBridge runtime in a user defined folder
     * and initialize it
     * 
     * @param pathToUse The user defined path used for JCOBridge runtime, null for a
     *                  temporary folder
     * 
     * @return true if the runtime was initialized, otherwise see JCOReflector.log
     *         to check possible error conditions
     */
    public static boolean initRT(String pathToUse) {
        JCOReflectorRuntime.prepareRT(pathToUse);
        return initRT();
    }

    /**
     * Invoke this method to initialize JCOBridge runtime from the folder previously
     * prepared (see the prepare command-line options).
     * <p>
     * JCOBridge.jar must already be in the classpath: on Java 9 or later a jar cannot be
     * added to the classpath of a running application.
     * 
     * @return true if the runtime was initialized, otherwise see JCOReflector.log
     *         to check possible error conditions
     */
    public static boolean initRT() {
        String s = JCOReflectorRuntime.getRTFolder();
        if (s == null || s.isEmpty()) {
            writeLog("Runtime folder not prepared: nothing to initialize");
            return false;
        }
        writeLog("Setting RT folder to %s", s);
        try {
            org.mases.jcobridge.JCOBridge.setNativePath(s);
        } catch (NoClassDefFoundError e) {
            writeLog("JCOBridge classes not found: add %s%sJCOBridge.jar to the classpath", s, File.separator);
            return false;
        }
        return true;
    }
}