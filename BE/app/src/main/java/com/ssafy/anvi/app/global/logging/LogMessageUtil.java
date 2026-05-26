package com.ssafy.anvi.app.global.logging;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LogMessageUtil {

    public static String start(String className, String methodName) {
        return String.format("[START] %s.%s()", className, methodName);
    }

    public static String end(String className, String methodName, long duration) {
        return String.format("[END] %s.%s() - %dms", className, methodName, duration);
    }

    public static String warn(String className, String methodName, long duration, String message) {
        return String.format("[WARN] %s.%s() - %dms - %s", className, methodName, duration, message);
    }

    public static String error(String className, String methodName, long duration, String message) {
        return String.format("[ERROR] %s.%s() - %dms - %s", className, methodName, duration, message);
    }
}