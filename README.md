# Ackit

Ackit is a minimal Java agent CLI using the OpenAI `Responses API` and the official `openai-java` SDK.

## Requirements

- Java 21
- Maven 3.9+
- `OPENAI_API_KEY`

## Start

Export your API key:

```bash
export OPENAI_API_KEY="your_api_key_here"
```

Optionally override the model:

```bash
export OPENAI_MODEL="gpt-5.4-mini"
```

Optionally override the OpenAI API base URL:

```bash
export OPENAI_BASE_URL="https://your-gateway.example.com/v1"
```

Run a single prompt:

```bash
mvn compile
mvn exec:java -Dexec.args="What time is it"
```

Run interactive mode:

```bash
mvn exec:java
```

Exit the REPL with `/exit` or `/quit`.

## What Happens On Startup

1. `Main` starts the CLI.
2. `AppConfig` reads `OPENAI_API_KEY` and optional overrides such as `OPENAI_MODEL` and `OPENAI_BASE_URL`.
3. `OpenAiClientFactory` builds the SDK client and applies the configured base URL override when present.
4. `ToolRegistry` registers local tools exposed to the model.
5. `AgentRunner` runs the loop:
   - send user input to the Responses API
   - execute requested local function tools
   - send tool results back to the model
   - print the final text answer

## Project Layout

- `Main`: JVM entrypoint
- `cli`: command-line parsing and REPL
- `agent`: agent loop and in-memory conversation state
- `openai`: SDK client and response service
- `tool`: local function tools registered with the model
- `config`: environment-backed configuration
