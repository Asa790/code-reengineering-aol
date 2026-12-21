package com.binus.legacystore;

public class Logger {

    public static final int LEVEL_DEBUG = 0;
    public static final int LEVEL_INFO = 1;
    public static final int LEVEL_WARN = 2;
    public static final int LEVEL_ERROR = 3;

    private final String prefix;
    private final BaseNotifier notifier;

    public Logger() {
        this("[LOG]", new BaseNotifier());
    }

    public Logger(String prefix) {
        this(prefix, new BaseNotifier());
    }

    public Logger(String prefix, BaseNotifier notifier) {
        this.prefix = prefix;
        this.notifier = (notifier != null) ? notifier : new BaseNotifier();
    }

    public void log(String message) {
        System.out.println(prefix + " " + message);
    }

    public void logWithLevel(int level, String message) {
        System.out.println(prefix + "[L" + level + "] " + message);
    }

    public void debug(String message) {
        logWithLevel(LEVEL_DEBUG, message);
    }

    public void warn(String message) {
        logWithLevel(LEVEL_WARN, message);
    }

    public void error(String message) {
        logWithLevel(LEVEL_ERROR, message);
    }

    public void notifyRecipient(String recipient, String content) {
        log("Would have notified " + recipient + " with: " + content);
        notifier.notifyRecipient(recipient, content);
    }

    public boolean sendThroughChannel(String channel, String message) {
        log(message);
        return notifier.sendThroughChannel(channel, message);
    }
}
