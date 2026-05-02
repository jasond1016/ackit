package com.ackit.openai;

import com.ackit.config.AppConfig;
import com.ackit.tool.ToolRegistry;
import com.openai.client.OpenAIClient;
import com.openai.models.ChatModel;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseInputItem;
import java.util.List;

public final class ResponsesService {
    private final OpenAIClient client;
    private final AppConfig config;
    private final ToolRegistry toolRegistry;

    public ResponsesService(OpenAIClient client, AppConfig config, ToolRegistry toolRegistry) {
        this.client = client;
        this.config = config;
        this.toolRegistry = toolRegistry;
    }

    public Response create(List<ResponseInputItem> inputItems) {
        ResponseCreateParams.Builder builder = ResponseCreateParams.builder()
                .model(ChatModel.of(config.model()))
                .maxOutputTokens(config.maxOutputTokens())
                .input(ResponseCreateParams.Input.ofResponse(inputItems));

        toolRegistry.addDefinitions(builder);
        return client.responses().create(builder.build());
    }
}

