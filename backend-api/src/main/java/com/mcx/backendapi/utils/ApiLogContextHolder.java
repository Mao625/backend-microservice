package com.mcx.backendapi.utils;

public class ApiLogContextHolder {
    private static final ThreadLocal<String> decryptedParamHolder = new ThreadLocal<>();

    public static void setDecryptedParam(String param) {
        decryptedParamHolder.set(param);
    }

    public static String getDecryptedParam() {
        return decryptedParamHolder.get();
    }

    public static void clear() {
        decryptedParamHolder.remove();
    }
}
