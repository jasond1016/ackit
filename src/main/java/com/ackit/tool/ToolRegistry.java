package com.ackit.tool;

import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseFunctionToolCall;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ToolRegistry {
    private final Map<String, AgentTool> tools;

    public ToolRegistry(Collection<AgentTool> tools) {
        this.tools = new LinkedHashMap<>();
        for (AgentTool tool : tools) {
            this.tools.put(tool.name(), tool);
        }
    }

    public static ToolRegistry defaultRegistry() {
        return new ToolRegistry(java.util.List.of(
                new CurrentTimeTool(),
                new CalculatorTool()));
    }

    public void addDefinitions(ResponseCreateParams.Builder builder) {
        for (AgentTool tool : tools.values()) {
            addToolDefinition(builder, tool.schemaType());
        }
    }

    public Object execute(ResponseFunctionToolCall functionCall) {
        AgentTool tool = find(functionCall.name())
                .orElseThrow(() -> new IllegalArgumentException("Unknown tool: " + functionCall.name()));
        return tool.execute(functionCall);
    }

    public Optional<AgentTool> find(String name) {
        return Optional.ofNullable(tools.get(name));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addToolDefinition(ResponseCreateParams.Builder builder, Class<?> schemaType) {
        builder.addTool((Class) schemaType);
    }
}

