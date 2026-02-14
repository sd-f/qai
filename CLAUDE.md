# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

This is a Java 25 / Quarkus 3.31.2 project using Maven (wrapper included).

```bash
./mvnw quarkus:dev          # Dev mode with hot reload (http://127.0.0.1:8080)
./mvnw package              # Build JAR
./mvnw test                 # Run tests
./mvnw package -Dnative     # Native build (requires GraalVM)
```

Run the built JAR: `java -jar ./target/quarkus-app/quarkus-run.jar`

SDK versions are pinned in `.sdkmanrc` (Java 25.0.2-tem, Maven 3.9.11).

## Architecture

This is an AI agent that simulates cognition through scheduled background tasks. Documentation is in German, under `doc/`.

### Core Loop (`Brain.thinking()`)

`Brain.java` is an `@ApplicationScoped` CDI bean with a `@Scheduled(every = "{thinking.every}", concurrentExecution = SKIP)` thinking loop. See `doc/software/INNER_LOOP.md` for the detailed flow:

1. Read `EYES.md` (sensory input), add to short-term memory, clear it
2. Load `MYSELF.md` (self-definition) + short-term memory as context
3. Assemble system prompt from three parts: critical system prompt + self-image + short-term memory
4. Single LLM call with tool calling - the LLM autonomously uses `@Tool` methods from `BrainTools` (talk, recall, memorize, who_am_i, update_myself, doNothing)
5. LLM text response stored as thoughts in short-term memory

On startup (`@Observes StartupEvent`), `Brain.start()` loads `CRITICAL_SYSTEM_PROMPT.md` and creates `MYSELF.md` from `INITIAL_SYSTEM_PROMPT.md` if it doesn't exist.

### Source Structure

```
src/main/java/ai/project/
├── Brain.java              # Central thinking cycle (@Scheduled)
├── BrainTools.java         # @Tool methods for LLM tool calling
├── Eyes.java               # Sensory input organ (reads/clears EYES.md)
├── Mouth.java              # Output organ (writes MOUTH.md)
├── ShortTermMemory.java    # Active memory with auto-archival
├── LongTermMemory.java     # Vector embedding store with persistence
├── Llm.java                # Facade: delegates chat to LlmInterface, exposes embed()
├── LlmInterface.java       # @RegisterAiService declarative AI service with @ToolBox
└── services/
    ├── FileService.java    # Centralized file I/O (read, write, clear)
    └── ProtocolService.java # Action/decision logging with auto-archival
```

### Services

| Service | Responsibility |
|---|---|
| `LlmInterface` | `@RegisterAiService` declarative AI service: `callLLM(systemMessage, userMessage)` with `@ToolBox(BrainTools.class)` for tool calling |
| `Llm` | Facade for LLM operations: delegates `callLLM()` to `LlmInterface`, provides `embed()` via injected `EmbeddingModel` |
| `BrainTools` | `@Tool` methods for LLM tool calling: `talk`, `recall`, `memorize`, `who_am_i`, `update_myself`, `doNothing` |
| `ShortTermMemory` | Read/write `ai/SHORT_TERM_MEMORY.md`, auto-archives oldest half when >10k chars with LLM summary -> long-term memory |
| `Eyes` | Read/clear `ai/EYES.md` |
| `Mouth` | Write/clear `ai/MOUTH.md` |
| `LongTermMemory` | `InMemoryEmbeddingStore<TextSegment>`, persists to `ai/long_term_memory.json`, semantic search (max 3 results) via cosine similarity |
| `FileService` | Centralized file I/O (read, write, clear) used by all components |
| `ProtocolService` | Logs all actions/decisions to `ai/PROTOCOL.md`, auto-archives when >10k chars |

### File-Based Memory (`ai/` directory, gitignored)

- `EYES.md` - input/sensory data from external world
- `SHORT_TERM_MEMORY.md` - short-term memory / active thinking space
- `MOUTH.md` - output/speech to external world
- `MYSELF.md` - self-definition / personality of the AI
- `PROTOCOL.md` - action and decision log
- `long_term_memory.json` - persisted vector store (embeddings)
- `SHORT_TERM_MEMORY_<timestamp>.md` - archived memory segments
- `PROTOCOL_<timestamp>.md` - archived protocol segments

### Auto-Archival

Both `ShortTermMemory` and `ProtocolService` auto-archive when content exceeds 10,000 chars:
- Content is split at the midpoint
- Older half is archived to a timestamped file (`_yyyyMMdd_HHmmss.md`)
- Newer half is kept in the active file
- `ShortTermMemory` additionally summarizes the older half via LLM and stores the summary in long-term memory

### System Prompts (`doc/`)

- `CRITICAL_SYSTEM_PROMPT.md` - Identity rules (loaded at startup, immutable): enforces first-person thinking, not a chatbot
- `INITIAL_SYSTEM_PROMPT.md` - Default content for `MYSELF.md` on first start
- `LONG_TERM_STORE_SYSTEM_PROMPT.md` - Prompt for memory compression during archival

### Configuration

**Application property** (in `application.properties`):
- `think.every=1m` - Thinking loop interval (referenced as `{thinking.every}` in the `@Scheduled` annotation)

**Environment variables** (via `.env` or system):
- `QUARKUS_LANGCHAIN4J_OPENAI_BASE_URL` - LLM API base URL
- `QUARKUS_LANGCHAIN4J_OPENAI_API_KEY` - LLM API key
- `QUARKUS_LANGCHAIN4J_OPENAI_CHAT_MODEL_MODEL_NAME` - Chat model name
- `QUARKUS_LANGCHAIN4J_OPENAI_EMBEDDING_MODEL_MODEL_NAME` - Embedding model name

### Key Dependencies

| Dependency | Version | Purpose |
|---|---|---|
| `quarkus-rest` | (BOM: 3.31.2) | REST endpoints |
| `quarkus-scheduler` | (BOM: 3.31.2) | Scheduled thinking loop |
| `quarkus-langchain4j-openai` | 1.7.0.CR1 | OpenAI-compatible LLM integration (chat + embeddings) |
| `quarkus-langchain4j-anthropic` | 1.5.0 | Anthropic LLM support |
| `quarkus-langchain4j-core` | 1.7.0.CR1 | Core LangChain4j framework (tool calling, AI services) |
| `langchain4j-embeddings` | 1.11.0-beta19 | Embedding model API |
| `quarkus-junit` | (BOM: 3.31.2) | Testing (test scope) |
| `rest-assured` | (BOM-managed) | HTTP testing (test scope) |

## Code Style Guidelines (from `doc/software/SOFTWARE.md`)

- Code must be human-readable and easily understandable
- Use simple, well-known patterns and clean code principles
- Document complex solutions thoroughly in code comments
- Tasks should run concurrently where possible, using file-level locking when they conflict
- All public service methods guard against null/blank input with early returns
- All CDI beans use `@ApplicationScoped`
- Timestamps formatted as `yyyy-MM-dd HH:mm:ss` (entries) or `yyyyMMdd_HHmmss` (archive filenames)

## Key Documentation

- `doc/software/INNER_LOOP.md` - Detailed inner loop algorithm
- `doc/concept/CONCEPT.md` - Core AI concept (brain, sensory organs, memory)
- `doc/software/SOFTWARE.md` - Technical implementation approach
- `doc/development/DEVELOPMENT.md` - Phased development strategy
- `doc/CRITICAL_SYSTEM_PROMPT.md` - Immutable identity rules
