# Qai - Quarkus AI

### TL;DR

Run with:
```bash
./mvnw quarkus:dev
```

Follow quarkus log and `ai/MOUTH.md` for the AI's thoughts and responses. Interact by writing to `ai/EYES.md`.

## Introduction

An autonomous AI agent that simulates cognition through a scheduled thinking loop. Built with Java 25, Quarkus, and LangChain4j.

The agent thinks in cycles: it perceives input, reasons using an LLM with tool calling, and acts in the world - all through a simple file-based interface. It maintains short-term and long-term memory, can speak, recall memories, and even modify its own personality.

## How It Works

Every cycle (default: 1 minute), the `Brain` reads sensory input from `ai/EYES.md`, assembles a system prompt from its identity rules and self-image, and makes a single LLM call. The LLM autonomously decides what to do using tools:

| Tool | What it does |
|------|-------------|
| `talk` | Say something to the outside world (`ai/MOUTH.md`) |
| `recall` | Search long-term memory for relevant memories |
| `memorize` | Store important information in long-term memory |
| `who_am_i` | Read own self-image |
| `update_myself` | Modify own personality / self-image |
| `doNothing` | Wait for the next cycle |

Interact with the AI by writing to `ai/EYES.md`. Read its responses from `ai/MOUTH.md`.

## Architecture

```
EYES.md  -->  [Brain]  -->  MOUTH.md
               |   ^
               v   |
          SHORT_TERM_MEMORY.md
               |
               v
          long_term_memory.json
```

See [doc/](doc/) for detailed documentation.

## Quick Start

### Prerequisites

- Java 25 (see `.sdkmanrc`)
- An OpenAI-compatible LLM API

### Configuration

Create a `.env` file:

```properties
THINK_EVERY=1m

QUARKUS_LANGCHAIN4J_CHAT_MODEL_PROVIDER=openai

# LLM Configuration
QUARKUS_LANGCHAIN4J_OPENAI_BASE_URL=https://changeme
QUARKUS_LANGCHAIN4J_OPENAI_API_KEY=changeme
QUARKUS_LANGCHAIN4J_OPENAI_CHAT_MODEL_MODEL_NAME=changeme
# QUARKUS_LANGCHAIN4J_OPENAI_CHAT_MODEL_LOG_REQUESTS=true
# QUARKUS_LANGCHAIN4J_OPENAI_CHAT_MODEL_LOG_RESPONSES=true

# Embedding Model
QUARKUS_LANGCHAIN4J_OPENAI_EMBEDDING_MODEL_MODEL_NAME=changeme
```

I used locally hosted (open-webui, ollama) gpt-oss:20b and 
nomic-embed-text:latest (embedding) that gave impressive results.

See [Quarkus LangChain4j docs](https://docs.quarkiverse.io/quarkus-langchain4j/dev/index.html) for all configuration options.

### Run

```bash
./mvnw quarkus:dev
```

## Documentation

- [Concept](doc/concept/CONCEPT.md) - Core AI concept (brain, organs, memory)
- [Inner Loop](doc/software/INNER_LOOP.md) - Detailed thinking cycle algorithm
- [Software](doc/software/SOFTWARE.md) - Technical implementation
- [Development](doc/development/DEVELOPMENT.md) - Development approach


## Currently working on:

- Anthropic Api Integration setup and doc

## Improvement Ideas

- Nice UI (Maybe web based)
- A few more tools (Generic Web Search, Generic Shell execution ;)