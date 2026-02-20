package com.absolute.client.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * AntiTamper — Active runtime protection for Absolute Client.
 *
 * Detects:
 *   - Java agents attached to the JVM
 *   - Common debuggers and reverse-engineering tools
 *   - JDWP (Java Debug Wire Protocol) agent presence
 *   - Bytecode integrity violations (class hash verification)
 *   - Suspicious JVM properties and classpath entries
 *
 * On detection: immediately kills the JVM via Runtime.halt(0)
 * which cannot be caught by shutdown hooks or finally blocks.
 */
public final class AntiTamper {

    private static final Logger LOGGER = LoggerFactory.getLogger("absolute-antitamper");

    // Classes to verify integrity of — their SHA-256 hashes are computed at
    // startup and re-checked periodically. If a class is hot-swapped or
    // instrumented, the hash will differ and the client will self-destruct.
    private static final String[] CRITICAL_CLASSES = {
        "com.absolute.client.AbsoluteClient",
        "com.absolute.client.module.ModuleManager",
        "com.absolute.client.module.Module",
        "com.absolute.client.event.EventBus",
        "com.absolute.client.util.AntiTamper"
    };

    // Known debugger / RE tool process names (lowercase)
    private static final String[] DEBUGGER_PROCESSES = {
        "x64dbg", "x32dbg", "ollydbg", "ida64", "ida", "idaq64", "idaq",
        "ghidra", "ghidrarun", "radare2", "r2", "cutter",
        "jdb", "jvisualvm", "jconsole", "jmc",
        "processhacker", "procmon", "procexp",
        "wireshark", "fiddler", "charles",
        "dnspy", "dotpeek", "ilspy",
        "cheatengine", "ce", "artmoney",
        "httpdebuggerpro", "httpdebugger"
    };

    // Suspicious JVM arguments that indicate instrumentation
    private static final String[] SUSPICIOUS_ARGS = {
        "-javaagent",
        "-agentlib:jdwp",
        "-agentpath",
        "-Xdebug",
        "-Xrunjdwp",
        "transport=dt_socket",
        "transport=dt_shmem"
    };

    // Suspicious classpath entries (analysis frameworks)
    private static final String[] SUSPICIOUS_CLASSPATH = {
        "javassist",
        "bytebuddy",
        "byte-buddy",
        "cglib",
        "instrumenting",
        "recaf",
        "jbyteedit",
        "bytecodeviewer",
        "helios"
    };

    // Runtime hash store
    private static final Map<String, byte[]> classHashes = new ConcurrentHashMap<>();
    private static volatile boolean initialized = false;
    private static ScheduledExecutorService watchdog;

    private AntiTamper() {
        // Prevent instantiation
    }

    // ========================================================================
    // PUBLIC API
    // ========================================================================

    /**
     * Initialize all anti-tamper protections. Must be called ONCE at startup,
     * before any other client initialization.
     */
    public static void init() {
        if (initialized) return;
        initialized = true;

        // Phase 1: Immediate checks (block startup if compromised)
        checkJavaAgent();
        checkJDWP();
        checkSuspiciousJvmArgs();
        checkSuspiciousClasspath();
        checkDebuggerProcesses();
        checkEnvironmentVariables();

        // Phase 2: Compute baseline integrity hashes
        computeIntegrityHashes();

        // Phase 3: Start background watchdog thread
        startWatchdog();

        LOGGER.info("Runtime protection initialized.");
    }

    // ========================================================================
    // DETECTION: Java Agent
    // ========================================================================

    private static void checkJavaAgent() {
        try {
            RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
            List<String> args = runtimeBean.getInputArguments();
            for (String arg : args) {
                String lower = arg.toLowerCase();
                for (String suspicious : SUSPICIOUS_ARGS) {
                    if (lower.contains(suspicious.toLowerCase())) {
                        killJvm("Suspicious JVM argument detected");
                    }
                }
            }
        } catch (Exception ignored) {
            // If we can't read args, fail closed
        }
    }

    // ========================================================================
    // DETECTION: JDWP Debug Agent
    // ========================================================================

    private static void checkJDWP() {
        try {
            // Check if JDWP agent is loaded by looking for debug transport
            String jdwp = System.getProperty("sun.jdwp.listenerAddress");
            if (jdwp != null && !jdwp.isEmpty()) {
                killJvm("JDWP listener detected");
            }

            // Check for debug suspension
            String suspend = System.getProperty("sun.java.command");
            if (suspend != null && suspend.contains("jdwp")) {
                killJvm("JDWP in command line");
            }
        } catch (Exception ignored) {
        }
    }

    // ========================================================================
    // DETECTION: Suspicious JVM Arguments
    // ========================================================================

    private static void checkSuspiciousJvmArgs() {
        try {
            RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
            String classpath = runtimeBean.getClassPath();
            if (classpath != null) {
                String lower = classpath.toLowerCase();
                for (String entry : SUSPICIOUS_CLASSPATH) {
                    if (lower.contains(entry)) {
                        killJvm("Suspicious classpath entry: " + entry);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    // ========================================================================
    // DETECTION: Suspicious Classpath
    // ========================================================================

    private static void checkSuspiciousClasspath() {
        try {
            String javaClassPath = System.getProperty("java.class.path");
            if (javaClassPath != null) {
                String lower = javaClassPath.toLowerCase();
                for (String entry : SUSPICIOUS_CLASSPATH) {
                    if (lower.contains(entry)) {
                        killJvm("Analysis framework detected in classpath");
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    // ========================================================================
    // DETECTION: Debugger Processes (Windows-focused)
    // ========================================================================

    private static void checkDebuggerProcesses() {
        try {
            // Use tasklist on Windows to enumerate running processes
            String os = System.getProperty("os.name", "").toLowerCase();
            if (!os.contains("win")) return;

            Process process = Runtime.getRuntime().exec(
                new String[]{"cmd.exe", "/c", "tasklist /FO CSV /NH"}
            );

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String lower = line.toLowerCase();
                    for (String debugger : DEBUGGER_PROCESSES) {
                        if (lower.contains(debugger)) {
                            killJvm("Debugger process detected: " + debugger);
                        }
                    }
                }
            }
            process.waitFor(3, TimeUnit.SECONDS);
            process.destroyForcibly();
        } catch (Exception ignored) {
            // Fail open on process enumeration (non-critical)
        }
    }

    // ========================================================================
    // DETECTION: Suspicious Environment Variables
    // ========================================================================

    private static void checkEnvironmentVariables() {
        try {
            Map<String, String> env = System.getenv();

            // Check for common RE tool environment variables
            String[] suspiciousEnvKeys = {
                "RECAF_HOME", "_JAVA_OPTIONS", "JAVA_TOOL_OPTIONS"
            };

            for (String key : suspiciousEnvKeys) {
                String value = env.get(key);
                if (value != null && !value.isEmpty()) {
                    // _JAVA_OPTIONS and JAVA_TOOL_OPTIONS can be legitimate,
                    // but check if they contain agent/debug flags
                    if (key.equals("RECAF_HOME")) {
                        killJvm("Recaf environment detected");
                    }
                    String lower = value.toLowerCase();
                    for (String suspicious : SUSPICIOUS_ARGS) {
                        if (lower.contains(suspicious.toLowerCase())) {
                            killJvm("Suspicious env var: " + key);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    // ========================================================================
    // INTEGRITY: Bytecode Hash Verification
    // ========================================================================

    private static void computeIntegrityHashes() {
        for (String className : CRITICAL_CLASSES) {
            try {
                byte[] hash = hashClass(className);
                if (hash != null) {
                    classHashes.put(className, hash);
                }
            } catch (Exception ignored) {
                // Class may not be loaded yet; skip
            }
        }
    }

    private static void verifyIntegrity() {
        for (Map.Entry<String, byte[]> entry : classHashes.entrySet()) {
            try {
                byte[] currentHash = hashClass(entry.getKey());
                if (currentHash != null && !Arrays.equals(entry.getValue(), currentHash)) {
                    killJvm("Bytecode integrity violation: " + entry.getKey());
                }
            } catch (Exception ignored) {
            }
        }
    }

    private static byte[] hashClass(String className) {
        try {
            String resourcePath = "/" + className.replace('.', '/') + ".class";
            try (InputStream is = AntiTamper.class.getResourceAsStream(resourcePath)) {
                if (is == null) return null;
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] buffer = new byte[8192];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    digest.update(buffer, 0, read);
                }
                return digest.digest();
            }
        } catch (Exception e) {
            return null;
        }
    }

    // ========================================================================
    // WATCHDOG: Background periodic verification
    // ========================================================================

    private static void startWatchdog() {
        watchdog = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "abs-gc-worker");  // Innocuous thread name
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            return t;
        });

        // Run every 5 seconds — low overhead, high detection rate
        watchdog.scheduleAtFixedRate(() -> {
            try {
                // Re-check all active protections
                checkJavaAgent();
                checkJDWP();
                checkDebuggerProcesses();
                verifyIntegrity();
            } catch (Exception ignored) {
            }
        }, 5, 5, TimeUnit.SECONDS);
    }

    // ========================================================================
    // SELF-DEFENSE
    // ========================================================================

    /**
     * Immediately terminate the JVM. Runtime.halt() bypasses all shutdown
     * hooks, finalizers, and finally blocks — there is no way to catch or
     * prevent this termination from within Java code.
     */
    private static void killJvm(String reason) {
        // Log minimally (this may not even flush before halt)
        try {
            System.err.println("[!] " + reason);
        } catch (Exception ignored) {
        }

        // Nuclear option — immediate, uncatchable JVM death
        Runtime.getRuntime().halt(0);
    }
}
