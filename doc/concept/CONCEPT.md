# AI Core Concept

## Core Components

The following are the core components of the concept that aim to realize
intelligence.

## Brain

The brain (`Brain`) is the central control unit of the AI. It operates at a
configurable interval (default: 1 minute). Each cycle performs a single LLM
call in which the LLM autonomously decides which actions to execute via tool
calling.

Available abilities (as LLM tools):

- **Talk (`talk`)** - Output to the mouth.
- **Recall (`recall`)** - Query long-term memory for relevant memories, which
  are added to short-term memory.
- **Memorize (`memorize`)** - Store important information in long-term memory
  for later retrieval.
- **Self-awareness (`who_am_i`)** - Read the AI's own self-image.
- **Self-modification (`update_myself`)** - Change the AI's own self-image.
- **Wait (`doNothing`)** - No action, wait for the next cycle.

The LLM's thoughts (text response) are automatically stored in short-term
memory.

## Self-Image

The AI possesses a self-definition in `MYSELF.md`, which is included as system
context in every LLM call. This file defines the personality and
self-understanding of the AI. The AI can modify its self-image autonomously via
the `update_myself` tool.

On first startup, `MYSELF.md` is created from `doc/INITIAL_SYSTEM_PROMPT.md`.
Additionally, an immutable `CRITICAL_SYSTEM_PROMPT.md` is loaded, which
contains fundamental identity rules (first-person perspective, no chatbot
behavior).

## Memory as File System

All perception, thinking, and output of the AI are mapped to files in the
`ai/` directory:

- `EYES.md` - Sensory input (what the AI "sees")
- `SHORT_TERM_MEMORY.md` - Short-term memory / active thinking space
- `MOUTH.md` - Speech output (what the AI "says")
- `MYSELF.md` - Self-image / personality of the AI
- `PROTOCOL.md` - Log of all actions and decisions
- `long_term_memory.json` - Persisted vector store (embeddings)

This model provides a simple, transparent interface between the AI and the
outside world: external systems or humans write to `EYES.md`, the AI responds
via `MOUTH.md`.

### Short-Term Memory

Short-term memory (`SHORT_TERM_MEMORY.md`) holds all current perceptions,
thoughts, statements, and recalled memories. Each entry is tagged with a
timestamp and source. Older entries are archived to prevent the active context
from growing too large. During archival, a summary is created and stored in
long-term memory - this is how short-term memories become lasting memories.

### Long-Term Memory

Information is stored as vectors (embeddings) in an embedded vector store and
persisted to a file. Relevant memories can be retrieved for the current context
via semantic similarity search.

### Protocol

All actions, decisions, and errors are logged in `PROTOCOL.md`. The protocol
is also automatically archived when it grows too large.

## Organs

Sensory organs provide the AI's interface to the outside world:

- Eyes (`Eyes`) to receive information from the environment (input)
- A mouth (`Mouth`) to relay information to the environment (output)

## Thinking

The AI's thinking is realized through a Large Language Model (LLM). The AI
receives its context via `MYSELF.md` (self-image) and short-term memory. The
LLM is accessed through a generic interface (`LlmInterface`) equipped with
tool calling (`@ToolBox`). Each thinking cycle, the LLM autonomously decides
which abilities to use and executes them as tool calls. Identity rules in
`CRITICAL_SYSTEM_PROMPT.md` ensure the LLM thinks in first person and does not
respond as a chatbot.

## Ideas in Draft

- Extension of sensory organs (additional input channels)
- Emotions / moods as an influencing factor
