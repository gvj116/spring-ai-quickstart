# spring-ai-quickstart

Minimal but production-ready Spring Boot starter template for integrating LLMs with [Spring AI](https://spring.io/projects/spring-ai).  
Clone, add API key, run, and you have a working AI assistant in ~5 minutes.

## Why Spring AI + OpenAI is powerful

- **Unified developer experience**: same `ChatClient` API across OpenAI, Claude, and local Ollama.
- **Spring-native patterns**: dependency injection, config properties, actuator, validation.
- **Faster shipping**: memory, streaming, and structured output without custom API plumbing.
- **Provider flexibility**: start with OpenAI, switch to Anthropic or Ollama with config.

## Features included

- `POST /api/chat` -> simple one-turn chat completion
- `POST /api/chat/stream` -> streaming token response (SSE)
- `POST /api/chat/conversation` -> multi-turn chat with in-memory session memory
- `POST /api/chat/structured` -> strongly typed JSON output via `BeanOutputConverter`
- `DELETE /api/session/{id}` -> clear conversation history for a session
- Vanilla JS test UI at `/index.html`

## Tech stack

- Java 17
- Spring Boot 3.3.5
- Spring AI 1.0.0
- Maven
- OpenAI / Anthropic (Claude) / Ollama (qwen3:8b)
- No database

## 5-minute quickstart

### 1) Clone and enter project

```bash
git clone <your-repo-url>
cd spring-ai-quickstart
```

### 2) Set your provider and key

For OpenAI:

```bash
export OPENAI_API_KEY="sk-..."
```

For Claude:

```bash
export ANTHROPIC_API_KEY="sk-ant-..."
```

For Ollama (local):

```bash
ollama pull qwen3:8b
ollama serve
```

### 3) Configure `application.properties`

Default values are already present. Switch provider with:

```properties
ai.provider=openai
ai.system-prompt=You are a helpful assistant
ai.model=gpt-4o-mini
ai.max-tokens=1000
```

### 4) Run

```bash
./mvnw spring-boot:run
```

or if Maven is installed:

```bash
mvn spring-boot:run
```

### 5) Test

- API: <http://localhost:8080>
- UI: <http://localhost:8080/index.html>

## Endpoint examples

### Simple chat

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Explain microservices in 2 sentences"}'
```

### Streaming (SSE)

```bash
curl -N -X POST http://localhost:8080/api/chat/stream \
  -H "Content-Type: application/json" \
  -d '{"message":"Give me 5 quick Java tips"}'
```

### Conversation memory (multi-turn)

```bash
curl -X POST http://localhost:8080/api/chat/conversation \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"team-1","message":"My name is Vijay"}'

curl -X POST http://localhost:8080/api/chat/conversation \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"team-1","message":"What is my name?"}'
```

### Structured output

```bash
curl -X POST http://localhost:8080/api/chat/structured \
  -H "Content-Type: application/json" \
  -d '{"message":"Analyze: Our sales dropped 20% this quarter"}'
```

Example response:

```json
{
  "sentiment": "negative",
  "keyPoints": ["20% drop", "quarterly performance decline"],
  "suggestedAction": "Investigate product/channel-level causes and run a recovery plan",
  "confidence": 0.92
}
```

### Clear session memory

```bash
curl -X DELETE http://localhost:8080/api/session/team-1
```

## Screenshots

Simple chat:

![Simple Chat](docs/simple-chat.png)

Conversation chat:

![Conversation Chat](docs/conversation-chat.png)

## Customize system prompt

Change assistant behavior in `src/main/resources/application.properties`:

```properties
ai.system-prompt=You are a senior SaaS product assistant. Be concise and practical.
```

Use-case examples:

- Support bot
- Sales copilot
- Internal engineering helper
- Domain-specific analyst

## Switch to Claude models

1. Set provider:

```properties
ai.provider=anthropic
```

2. Set key:

```bash
export ANTHROPIC_API_KEY="sk-ant-..."
```

3. Pick model in `application.properties`:

```properties
spring.ai.anthropic.chat.options.model=claude-3-5-sonnet-latest
```

## Switch to local Ollama (qwen3:8b)

1. Start Ollama:

```bash
ollama pull qwen3:8b
ollama serve
```

2. Set provider:

```properties
ai.provider=ollama
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=qwen3:8b
```

No cloud key needed for local inference.

## Extend for your own use case

- Add domain context in `ai.system-prompt`
- Create additional endpoints for specific workflows
- Add RAG with Spring AI vector store modules
- Replace in-memory memory with Redis or database persistence
- Add auth/rate limiting for production APIs

## Comparison: this starter vs raw API calls

| Topic | This starter | Raw provider SDK/HTTP |
|---|---|---|
| Setup speed | Very fast | Slower |
| Provider switching | Config-only | Rewrite integration |
| Structured output | Built-in converter | Manual JSON parsing |
| Conversation memory | Built-in patterns | Custom state management |
| Streaming support | Integrated in controllers | Manual SSE handling |
| Spring ecosystem fit | Native | Extra glue code |

## Project structure

```text
src/main/java/com/vijay/springai/
├── SpringAiQuickstartApplication.java
├── config/
│   ├── AiConfig.java
│   └── ChatModelConfig.java
├── controller/
│   ├── ChatController.java
│   └── StreamController.java
├── service/
│   ├── ChatService.java
│   └── ConversationService.java
├── model/
│   ├── ChatRequest.java
│   ├── ChatResponse.java
│   └── AnalysisResult.java
└── memory/
    └── SessionMemoryStore.java
```

## Suggested GitHub topics

Add these topics to your repository:

- spring-ai
- claude-api
- java
- spring-boot
- quickstart
- llm
- anthropic
- ai-integration
- chatbot
- template

If using GitHub CLI:

```bash
gh repo edit --add-topic spring-ai --add-topic claude-api --add-topic java --add-topic spring-boot --add-topic quickstart --add-topic llm --add-topic anthropic --add-topic ai-integration --add-topic chatbot --add-topic template
```

## License

MIT
