package com.ackit.tool;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.openai.models.responses.ResponseFunctionToolCall;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public final class CurrentTimeTool implements AgentTool {
    private static final String TOOL_NAME = "get_current_time";

    @Override
    public String name() {
        return TOOL_NAME;
    }

    @Override
    public Class<?> schemaType() {
        return Arguments.class;
    }

    @Override
    public Object execute(ResponseFunctionToolCall functionCall) {
        Arguments args = functionCall.arguments(Arguments.class);
        return currentTime(args);
    }

    TimeResult currentTime(Arguments args) {
        String timezone = (args.timezone == null || args.timezone.isBlank())
                ? ZoneId.systemDefault().getId()
                : args.timezone;
        ZoneId zoneId = ZoneId.of(timezone);
        ZonedDateTime now = ZonedDateTime.now(zoneId);
        return new TimeResult(timezone, now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
    }

    @JsonTypeName(TOOL_NAME)
    @JsonClassDescription("Get the current local time for a given IANA timezone.")
    public static final class Arguments {
        @JsonPropertyDescription("IANA timezone, for example Asia/Shanghai or Europe/Berlin. Optional.")
        public String timezone;
    }

    public record TimeResult(String timezone, String isoDateTime) {
    }
}
