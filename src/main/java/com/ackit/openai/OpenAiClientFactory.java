package com.ackit.openai;

import com.ackit.config.AppConfig;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;

public final class OpenAiClientFactory {
    private OpenAiClientFactory() {
    }

    public static OpenAIClient create(AppConfig config) {
        OpenAIOkHttpClient.Builder builder = OpenAIOkHttpClient.builder()
                .fromEnv();

        if (config.baseUrl() != null) {
            builder.baseUrl(config.baseUrl());
        }

        return builder.build();
    }
}
