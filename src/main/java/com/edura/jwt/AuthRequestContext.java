package com.edura.jwt;

public class AuthRequestContext {

    private static final ThreadLocal<String> callFromHolder = new ThreadLocal<>();

    public static void setCallFrom(String callFrom) {
        callFromHolder.set(callFrom);
    }

    public static String getCallFrom() {
        return callFromHolder.get();
    }

    public static void clear() {
        callFromHolder.remove();
    }
}
