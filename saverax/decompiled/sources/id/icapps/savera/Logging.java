package id.icapps.savera;

import android.util.Log;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.StatusPrinter;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public abstract class Logging {
    public static final String PROP_LOGFILES_DIR = "GB_LOGFILES_DIR";
    private FileAppender<ILoggingEvent> fileLogger;
    private String logDirectory;

    protected abstract String createLogDirectory() throws IOException;

    public void setupLogging(boolean enable) {
        try {
            if (!isFileLoggerInitialized()) {
                init();
            }
            if (enable) {
                startFileLogger();
            } else {
                stopFileLogger();
            }
            getLogger().info("Gadgetbridge version: {}-{}", BuildConfig.VERSION_NAME, BuildConfig.GIT_HASH_SHORT);
        } catch (Exception ex) {
            Log.e("GBApplication", "External files dir not available, cannot log to file", ex);
            stopFileLogger();
        }
    }

    public String getLogPath() {
        if (this.fileLogger != null) {
            return this.fileLogger.getFile();
        }
        return null;
    }

    public void setImmediateFlush(boolean immediateFlush) {
        if (this.fileLogger != null) {
            this.fileLogger.setImmediateFlush(true);
        }
    }

    public boolean isFileLoggerInitialized() {
        return this.logDirectory != null;
    }

    public void debugLoggingConfiguration() {
        LoggerContext lc = (LoggerContext) LoggerFactory.getILoggerFactory();
        StatusPrinter.print(lc);
    }

    protected void init() throws IOException {
        Log.i("GBApplication", "Initializing logging");
        this.logDirectory = createLogDirectory();
        if (this.logDirectory == null) {
            throw new IllegalArgumentException("log directory must not be null");
        }
    }

    private Logger getLogger() {
        return LoggerFactory.getLogger((Class<?>) Logging.class);
    }

    private void startFileLogger() {
        if (this.fileLogger != null) {
            Log.w("GBApplication", "Logger already started");
            return;
        }
        if (this.logDirectory == null) {
            Log.e("GBApplication", "Can't start file logging without a log directory");
            return;
        }
        FileAppender fileAppender = createFileAppender(this.logDirectory);
        fileAppender.start();
        attachLogger(fileAppender);
        this.fileLogger = fileAppender;
    }

    private void stopFileLogger() {
        if (this.fileLogger == null) {
            return;
        }
        if (this.fileLogger.isStarted()) {
            this.fileLogger.stop();
        }
        detachLogger(this.fileLogger);
        this.fileLogger = null;
    }

    private void attachLogger(Appender<ILoggingEvent> logger) {
        try {
            ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
            if (!root.isAttached(logger)) {
                root.addAppender(logger);
            }
        } catch (Throwable ex) {
            Log.e("GBApplication", "Error attaching logger appender", ex);
        }
    }

    private void detachLogger(Appender<ILoggingEvent> logger) {
        try {
            ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
            if (logger != null && root.isAttached(logger)) {
                root.detachAppender(logger);
            }
        } catch (Throwable ex) {
            Log.e("GBApplication", "Error detaching logger appender", ex);
        }
    }

    public FileAppender<ILoggingEvent> getFileLogger() {
        return this.fileLogger;
    }

    public static String formatBytes(byte[] bytes) {
        if (bytes == null) {
            return "(null)";
        }
        StringBuilder builder = new StringBuilder(bytes.length * 5);
        for (byte b : bytes) {
            builder.append(String.format("0x%02x", Byte.valueOf(b)));
            builder.append(StringUtils.SPACE);
        }
        return builder.toString().trim();
    }

    public static void logBytes(Logger logger, byte[] value) {
        if (value != null) {
            logger.warn("DATA: " + C2505GB.hexdump(value, 0, value.length));
        }
    }

    public static FileAppender createFileAppender(String logDirectory) {
        LoggerContext lc = (LoggerContext) LoggerFactory.getILoggerFactory();
        PatternLayoutEncoder ple = new PatternLayoutEncoder();
        ple.setPattern("%d{HH:mm:ss.SSS} [%thread] %-5level %logger{1} - %msg%n");
        ple.setContext(lc);
        ple.start();
        SizeAndTimeBasedRollingPolicy sizeAndTimeBasedRollingPolicy = new SizeAndTimeBasedRollingPolicy();
        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        sizeAndTimeBasedRollingPolicy.setContext(lc);
        sizeAndTimeBasedRollingPolicy.setFileNamePattern(logDirectory + "/saverawatch-%d{yyyy-MM-dd}.%i.log.zip");
        sizeAndTimeBasedRollingPolicy.setParent(fileAppender);
        sizeAndTimeBasedRollingPolicy.setMaxFileSize(FileSize.valueOf("2MB"));
        sizeAndTimeBasedRollingPolicy.setMaxHistory(10);
        sizeAndTimeBasedRollingPolicy.setTotalSizeCap(FileSize.valueOf("100MB"));
        sizeAndTimeBasedRollingPolicy.start();
        fileAppender.setContext(lc);
        fileAppender.setName("FILE");
        fileAppender.setLazy(true);
        fileAppender.setFile(logDirectory + "/saverawatch.log");
        fileAppender.setEncoder(ple);
        fileAppender.setImmediateFlush(false);
        fileAppender.setRollingPolicy(sizeAndTimeBasedRollingPolicy);
        return fileAppender;
    }
}
