package com.ackit.tool;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.openai.models.responses.ResponseFunctionToolCall;

public final class CalculatorTool implements AgentTool {
    private static final String TOOL_NAME = "calculate";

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
        return calculate(args);
    }

    CalculationResult calculate(Arguments args) {
        double result = switch (args.operator) {
            case "+" -> args.left + args.right;
            case "-" -> args.left - args.right;
            case "*" -> args.left * args.right;
            case "/" -> {
                if (args.right == 0) {
                    throw new IllegalArgumentException("Division by zero.");
                }
                yield args.left / args.right;
            }
            default -> throw new IllegalArgumentException("Unsupported operator: " + args.operator);
        };
        return new CalculationResult(args.left, args.operator, args.right, result);
    }

    @JsonTypeName(TOOL_NAME)
    @JsonClassDescription("Perform a basic arithmetic operation on two numbers.")
    public static final class Arguments {
        @JsonPropertyDescription("The left number.")
        public double left;

        @JsonPropertyDescription("The operator. One of +, -, *, /.")
        public String operator;

        @JsonPropertyDescription("The right number.")
        public double right;
    }

    public record CalculationResult(double left, String operator, double right, double result) {
    }
}
