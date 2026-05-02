package com.ackit.config;

public record AppConfig(String model, String baseUrl, int maxTurns, int maxOutputTokens) {
    private static final String DEFAULT_MODEL = "gpt-5.4-mini";
    private static final int DEFAULT_MAX_TURNS = 8;
    private static final int DEFAULT_MAX_OUTPUT_TOKENS = 1_024;

    public static AppConfig fromEnv() {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY is required.");
        }

        String model = readString("OPENAI_MODEL", DEFAULT_MODEL);
        String baseUrl = readOptionalString("OPENAI_BASE_URL");
        int maxTurns = readInt("OPENAI_MAX_TURNS", DEFAULT_MAX_TURNS);
        int maxOutputTokens = readInt("OPENAI_MAX_OUTPUT_TOKENS", DEFAULT_MAX_OUTPUT_TOKENS);
        return new AppConfig(model, baseUrl, maxTurns, maxOutputTokens);
    }

    private static String readString(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private static String readOptionalString(String key) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? null : value;
    }

    private static int readInt(String key, int defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }
}
