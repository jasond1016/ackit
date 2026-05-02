package com.ackit.agent;

import com.openai.models.responses.ResponseFunctionToolCall;
import com.openai.models.responses.ResponseInputItem;
import java.util.ArrayList;
import java.util.List;

public final class ConversationState {
    private final List<ResponseInputItem> items = new ArrayList<>();

    public void addUserMessage(String text) {
        items.add(ResponseInputItem.ofMessage(ResponseInputItem.Message.builder()
                .role(ResponseInputItem.Message.Role.USER)
                .addInputTextContent(text)
                .build()));
    }

    public void addFunctionCall(ResponseFunctionToolCall functionCall) {
        items.add(ResponseInputItem.ofFunctionCall(functionCall));
    }

    public void addFunctionOutput(String callId, Object output) {
        items.add(ResponseInputItem.ofFunctionCallOutput(ResponseInputItem.FunctionCallOutput.builder()
                .callId(callId)
                .outputAsJson(output)
                .build()));
    }

    public List<ResponseInputItem> snapshot() {
        return List.copyOf(items);
    }
}

