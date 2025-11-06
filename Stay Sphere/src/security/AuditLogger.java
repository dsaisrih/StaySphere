package security;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * AuditLogger — lightweight file-based logger for user actions.
 *
 * Automatically creates the /logs directory if it doesn't exist.
 * Logs include timestamp, username, log level, and action details.
 */
public final class AuditLogger {

    private static final String LOG_DIR = "logs";
    private static final String LOG_FILE = LOG_DIR + "/audit.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Prevent instantiation
    private AuditLogger() {}

    /**
     * Logs a user action (INFO level).
     *
     * @param user   The username or identifier performing the action.
     * @param action Description of what happened.
     */
    public static void log(String user, String action) {
        writeLog("INFO", user, action, null);
    }

    /**
     * Logs a warning (e.g., invalid password attempts).
     */
    public static void warn(String user, String message) {
        writeLog("WARN", user, message, null);
    }

    /**
     * Logs an error with optional exception details.
     */
    public static void error(String user, String message, Exception ex) {
        writeLog("ERROR", user, message, ex);
    }

    /**
     * Internal method to handle log writing with proper error handling.
     */
    private static synchronized void writeLog(String level, String user, String message, Exception ex) {
        try {
            // Ensure log directory exists
            Files.createDirectories(Paths.get(LOG_DIR));

            String timestamp = LocalDateTime.now().format(FORMATTER);
            StringBuilder entry = new StringBuilder()
                    .append(timestamp)
                    .append(" | ")
                    .append(level)
                    .append(" | ")
                    .append(user != null ? user : "SYSTEM")
                    .append(" | ")
                    .append(message);

            if (ex != null) {
                entry.append(" | EXCEPTION: ").append(ex.getMessage());
            }

            entry.append(System.lineSeparator());

            // Append safely using try-with-resources
            try (BufferedWriter writer = Files.newBufferedWriter(
                    Paths.get(LOG_FILE),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            )) {
                writer.write(entry.toString());
            }

        } catch (IOException ioEx) {
            System.err.println("[AuditLogger] Failed to write log: " + ioEx.getMessage());
        }
    }
}
