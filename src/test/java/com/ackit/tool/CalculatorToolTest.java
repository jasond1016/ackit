package com.ackit.tool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CalculatorToolTest {
    @Test
    void calculatesMultiplication() {
        CalculatorTool.Arguments args = new CalculatorTool.Arguments();
        args.left = 23;
        args.operator = "*";
        args.right = 17;

        CalculatorTool tool = new CalculatorTool();
        CalculatorTool.CalculationResult result = tool.calculate(args);

        assertEquals(391.0, result.result());
    }

    @Test
    void rejectsDivisionByZero() {
        CalculatorTool.Arguments args = new CalculatorTool.Arguments();
        args.left = 23;
        args.operator = "/";
        args.right = 0;

        CalculatorTool tool = new CalculatorTool();
        assertThrows(IllegalArgumentException.class, () -> tool.calculate(args));
    }
}
