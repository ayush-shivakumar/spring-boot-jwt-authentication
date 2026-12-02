package com.ayush.jwt_auth_project.exceptionHandler;

public class RedisException extends RuntimeException {

    // Constructor for direct messages
    public RedisException(String message) {
        super(message);
    }

    // Constructor that automatically unpacks Redis/Lettuce root causes & Lua script errors
    public RedisException(Throwable cause) {
        super(extractMeaningfulMessage(cause), null);
    }

    private static String extractMeaningfulMessage(Throwable cause) {
        if (cause == null) {
            return "An unexpected Redis error occurred.";
        }

        Throwable current = cause;
        String message = current.getMessage();

        // Traverse down to find the deepest root cause message
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
            if (current.getMessage() != null) {
                message = current.getMessage();
            }
        }

        // Clean up standard Redis "ERR " prefixes if returned by Lua scripts
        if (message != null && message.startsWith("ERR ")) {
            message = message.substring(4);
        }

        return message != null ? message : cause.getMessage();
    }
}
