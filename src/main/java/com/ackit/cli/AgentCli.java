package com.ackit.cli;

import com.ackit.agent.AgentResult;
import com.ackit.agent.AgentRunner;
import com.ackit.agent.AgentEventListener;
import com.ackit.agent.ConversationState;
import com.ackit.config.AppConfig;
import com.ackit.openai.OpenAiClientFactory;
import com.ackit.openai.ResponsesService;
import com.ackit.tool.ToolRegistry;
import com.openai.client.OpenAIClient;
import java.util.Scanner;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(
        name = "ackit",
        mixinStandardHelpOptions = true,
        description = "Ackit is a minimal agent CLI backed by the OpenAI Responses API.")
public final class AgentCli implements Callable<Integer> {
    @Parameters(arity = "0..*", description = "Optional prompt. If omitted, starts an interactive REPL.")
    private String[] promptParts = new String[0];

    @Override
    public Integer call() {
        try {
            AppConfig config = AppConfig.fromEnv();
            ToolRegistry toolRegistry = ToolRegistry.defaultRegistry();
            OpenAIClient client = OpenAiClientFactory.create(config);
            ResponsesService responsesService = new ResponsesService(client, config, toolRegistry);
            AgentEventListener eventListener = new ConsoleAgentEventListener(System.out);
            AgentRunner runner = new AgentRunner(responsesService, toolRegistry, config, eventListener);

            if (promptParts.length > 0) {
                runOnce(runner, String.join(" ", promptParts));
                return 0;
            }

            runRepl(runner);
            return 0;
        } catch (Exception error) {
            System.err.println("Startup failed: " + error.getMessage());
            return 1;
        }
    }

    private void runOnce(AgentRunner runner, String prompt) {
        ConversationState state = new ConversationState();
        AgentResult result = runner.run(prompt, state);
        System.out.println(result.text());
    }

    private void runRepl(AgentRunner runner) {
        ConversationState state = new ConversationState();
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("You> ");
                if (!scanner.hasNextLine()) {
                    System.out.println();
                    return;
                }

                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equalsIgnoreCase("/exit") || line.equalsIgnoreCase("/quit")) {
                    return;
                }

                AgentResult result = runner.run(line, state);
                System.out.println("Agent> " + result.text());
            }
        }
    }
}
