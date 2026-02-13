# Inner Loop - Thinking

The inner loop runs as a scheduled task at a configurable interval
(`Brain.thinking()`, default: 1 minute). Concurrent execution is skipped
(`ConcurrentExecution.SKIP`).

## Initialization (Startup)

On application startup:

- `CRITICAL_SYSTEM_PROMPT.md` is loaded (identity rules)
- If `ai/MYSELF.md` does not exist, it is created from
  `INITIAL_SYSTEM_PROMPT.md`

## Flow

### 1. Read Perception

- Read `EYES.md` via `Eyes` (sensory input)
- If input is present: add as perception to short-term memory
- `EYES.md` is cleared

### 2. Assemble System Prompt

The system prompt for the LLM call is composed of three parts:

1. `CRITICAL_SYSTEM_PROMPT.md` - Identity rules (immutable)
2. `MYSELF.md` - Self-image (modifiable by the AI itself)
3. Short-term memory (`SHORT_TERM_MEMORY.md`)

### 3. LLM Call with Tool Calling

A single LLM call with the assembled system prompt. The LLM autonomously
decides which actions to execute via tool calls:

| Tool | Description |
|------|-------------|
| `talk(message)` | Speaks a message via `MOUTH.md` |
| `recall(query)` | Searches long-term memory for relevant memories, adds them to short-term memory |
| `memorize(information)` | Stores important information in long-term memory |
| `who_am_i()` | Reads the AI's own self-image (`MYSELF.md`) |
| `update_myself(newPrompt)` | Modifies the AI's own self-image (`MYSELF.md`) |
| `doNothing()` | Waits until the next cycle |

Tools are defined as `@Tool`-annotated methods in `BrainTools.java` and are
made available to the LLM via Quarkus LangChain4j (`@ToolBox`).

The LLM's text response (after tool execution) is stored as a thought in
short-term memory.

## Short-Term Memory Archival

Since `SHORT_TERM_MEMORY.md` is passed as context to LLM calls, the file
must not grow indefinitely. After each write operation, `ShortTermMemory`
checks the file length:

- **Check:** After each `addPerception`, `addThoughts`, `addExclamation`, and
  `addMemory`, `archiveIfNeeded()` is called.
- **Summarization:** Before archival, the LLM creates a summary (controlled by
  `LONG_TERM_STORE_SYSTEM_PROMPT.md`) of the portion to be archived. This is
  stored in long-term memory (vector DB) - turning short-term memories into
  lasting memories.
- **Archival:** If the file exceeds a defined limit (10,000 characters), the
  upper (oldest) portion is cut and written to an archive file.
- **Archive file:** `SHORT_TERM_MEMORY_<timestamp>.md` in the same directory.
- **Result:** Only the lower (newest) portion remains in `SHORT_TERM_MEMORY.md`,
  keeping the LLM context within size constraints.

## Logging

All actions and decisions are logged via `ProtocolService` to `PROTOCOL.md`.
The protocol is also automatically archived
(`PROTOCOL_<timestamp>.md`) when it exceeds 10,000 characters.

## Classes Involved

| Class                    | Responsibility                               |
|--------------------------|----------------------------------------------|
| `Brain`                  | Central thinking cycle, system prompt assembly |
| `Llm`                    | Generic LLM calls and embeddings             |
| `LlmInterface`           | Declarative AI service interface (`@RegisterAiService`) |
| `BrainTools`             | Tool methods for LLM tool calling (talk, recall, memorize, who_am_i, update_myself, doNothing) |
| `ShortTermMemory`        | Read/write `SHORT_TERM_MEMORY.md`, archival with summarization |
| `Eyes`                   | Read/clear `EYES.md`                         |
| `Mouth`                  | Write/clear `MOUTH.md`                       |
| `LongTermMemory`         | Long-term memory (vector DB): store and query |
| `FileService`            | Centralized file access (read, write, clear)  |
| `ProtocolService`        | Logging all actions to `PROTOCOL.md`          |
