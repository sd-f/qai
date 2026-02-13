# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

This is a Java 25 / Quarkus 3.31 project using Maven (wrapper included).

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

`Brain.java` is an `@ApplicationScoped` CDI bean with a `@Scheduled(every = "{thinking.every}")` thinking loop (default: 1m). See `doc/software/INNER_LOOP.md` for the detailed flow:

1. Read `EYES.md` (sensory input), add to short-term memory, clear it
2. Load `MYSELF.md` (self-definition) + short-term memory as context
3. Single LLM call with tool calling - the LLM autonomously uses `@Tool` methods from `BrainTools` (talk, recall, memorize, who_am_i, update_myself, doNothing)
4. LLM text response stored as thoughts in short-term memory

### Services

| Service | Responsibility |
|---|---|
| `LlmService` | Generic LLM calls via `callLLM(systemMessage, userMessage)` and embeddings |
| `BrainTools` | `@Tool` methods for LLM tool calling: `talk`, `recall`, `memorize`, `who_am_i`, `update_myself`, `doNothing` |
| `ShortTermMemory` | Read/write `ai/SHORT_TERM_MEMORY.md`, auto-archives oldest half when >10k chars with LLM summary -> long-term memory |
| `Eyes` | Read/clear `ai/EYES.md` |
| `Mouth` | Write/clear `ai/MOUTH.md` |
| `LongTermMemory` | LangChain4j `InMemoryEmbeddingStore`, persists to `ai/long_term_memory.json`, semantic search via cosine similarity |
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

### System Prompts (`doc/`)

- `CRITICAL_SYSTEM_PROMPT.md` - Identity rules (loaded at startup, immutable)
- `INITIAL_SYSTEM_PROMPT.md` - Default content for `MYSELF.md` on first start
- `LONG_TERM_STORE_SYSTEM_PROMPT.md` - Prompt for memory compression during archival

### Key Dependencies

- `quarkus-langchain4j-openai` - LangChain4j integration (LLM chat, tool calling, embedding store)
- `quarkus-scheduler` - scheduled thinking loop
- `quarkus-rest` - REST endpoints (not yet used)

## Code Style Guidelines (from `doc/software/SOFTWARE.md`)

- Code must be human-readable and easily understandable
- Use simple, well-known patterns and clean code principles
- Document complex solutions thoroughly in code comments
- Tasks should run concurrently where possible, using file-level locking when they conflict
- All public service methods guard against null/blank input with early returns

## Key Documentation

- `doc/software/INNER_LOOP.md` - Detailed inner loop algorithm
- `doc/concept/CONCEPT.md` - Core AI concept (brain, sensory organs, memory)
- `doc/software/SOFTWARE.md` - Technical implementation approach
- `doc/development/DEVELOPMENT.md` - Phased development strategy
