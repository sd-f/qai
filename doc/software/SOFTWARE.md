# AI Software

## Important Technical Constraints

- Code must be human-readable and easily understandable.
- Code must be maintainable and bugs must be easy to fix.
- Extending the code must be straightforward.
- Simple, well-known patterns and clean code principles are used.
- Complex solutions are thoroughly documented in code comments.

## Technical Implementation

- This is a Java application built on the Quarkus framework.
- LLM integration: `LlmInterface` (Quarkus LangChain4j `@RegisterAiService`)
  with a `callLLM(systemMessage, userMessage)` method and tool calling
  (`@ToolBox` -> `BrainTools`). `Llm` serves as a facade for chat and
  embeddings. The LLM can directly execute actions via tool calls (talk,
  recall, memorize, read/update self-image). Configuration via environment
  variables, compatible with OpenAI API.
- Centralized file access: `FileService` encapsulates all file operations
  (read, write, clear).
- Long-term memory: LangChain4j `InMemoryEmbeddingStore` - runs in-process,
  persisted as a JSON file (`ai/long_term_memory.json`). Texts are converted
  to vectors via an embedding model and queried by cosine similarity. No
  external service required.

## Realizing the Concept

The core components described in the concept are implemented with the following
approaches:

- A scheduled task (`Brain.thinking()`) runs at a configurable interval
  (default: 1 minute). Concurrent execution is skipped.
- The brain uses LLM tool calling: the LLM decides each cycle which abilities
  (`@Tool` methods in `BrainTools`) to use.
- System prompts are externalized to files (`doc/`):
  `CRITICAL_SYSTEM_PROMPT.md`, `INITIAL_SYSTEM_PROMPT.md`,
  `LONG_TERM_STORE_SYSTEM_PROMPT.md`.

Actions include:

- Reading the input file (`EYES.md`) and adding to short-term memory
- Thinking: LLM call with self-image and short-term memory as context
- Talking: output to `MOUTH.md`
- Recalling: querying long-term memory (vector DB)
- Logging all actions to `PROTOCOL.md`
- Archiving short-term memory (`SHORT_TERM_MEMORY.md`): after each write, the
  length is checked. If it exceeds a limit, the oldest part is summarized
  (LLM), stored in long-term memory, and archived to a timestamped file. This
  keeps the LLM context manageable.
