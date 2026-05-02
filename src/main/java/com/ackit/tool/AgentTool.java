package com.ackit.tool;

import com.openai.models.responses.ResponseFunctionToolCall;

public interface AgentTool {
    String name();

    Class<?> schemaType();

    Object execute(ResponseFunctionToolCall functionCall);
}

