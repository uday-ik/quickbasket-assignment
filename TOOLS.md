# Tools you can use

This assignment practises a **method** (orient, translate, map, check every claim against the code), not one
product. Use whichever agentic coding tool you have. All of them can read this repo, run its tests and call
its API. Pick one option below.

| Option | Cost | Best for |
|---|---|---|
| [1 · Claude Code](#option-1--claude-code) | Claude Pro / Max plan, or an Anthropic API key | Doing it exactly the way we did in class |
| [2 · OpenAI Codex CLI](#option-2--openai-codex-cli) | ChatGPT plan, or an OpenAI API key | If you already pay for ChatGPT |
| [3 · Google Antigravity](#option-3--google-antigravity) | Free individual tier (weekly usage limits) | A free IDE with an agent built in |
| [4 · Free, on your laptop](#option-4--free-and-local-ollama) | Free (your own hardware) | No subscription at all |

Whatever you pick, the [three rules](ASSIGNMENT.md) still apply: don't change the application code, point at
the line for every claim, and code beats docs.

---

## Option 1 · Claude Code

What you used in class.

1. Install it: see [code.claude.com/docs](https://code.claude.com/docs) (VS Code extension or terminal).
2. Open **this repo's folder itself** and start a session there (`claude` in a terminal, or the Claude Code panel in VS Code).
3. Start in **Plan Mode** (press `Shift+Tab` twice): Claude can read and explain but can't edit.
4. Useful habits from class:
   - "Use subagents in parallel, one per package under `src/main/java/com/quickbasket/orders`" for the map.
   - Ask for Mermaid diagrams and preview them with `Ctrl+Shift+V` in VS Code
     (install the *Markdown Preview Mermaid Support* extension).
   - The first time Claude wants to run `mvnw`, approve it ("Yes, and don't ask again" for `mvnw` commands).
   - Writing a `CLAUDE.md` for yourself is allowed; it's documentation, not application code.

## Option 2 · OpenAI Codex CLI

OpenAI's terminal agent.

1. Install: `npm install -g @openai/codex` (needs Node.js 18+). Details: [developers.openai.com/codex](https://developers.openai.com/codex).
2. In this repo's folder, run `codex` and sign in with your ChatGPT account (or set `OPENAI_API_KEY`).
3. Tell it up front: *"Don't edit any files under src/. I only want to understand this codebase."* Codex asks before
   running commands or changing files; say yes to `mvnw` and `curl`, no to edits under `src/`.
4. Codex has no subagents in the Claude Code sense, so map the code **one package at a time**, then ask it to
   combine its notes into `docs/ONBOARDING.md`. Codex reads `AGENTS.md` the way Claude Code reads `CLAUDE.md`.

## Option 3 · Google Antigravity

Google's agent-first IDE (a VS Code-style editor with an agent panel). The individual tier is free, with
weekly usage limits.

1. Download it from [antigravity.google](https://antigravity.google) and sign in with a Google account.
2. **Open Folder** → this repo. Open the agent panel and choose a **planning** style of conversation, so it
   proposes before it acts.
3. Same instruction as above: no edits under `src/`. When it offers to run commands, allow `mvnw` and `curl`.
4. It renders Markdown, but install a Mermaid preview extension if your diagrams show as plain text.

## Option 4 · Free and local (Ollama)

Run an open model on your own machine and drive it with Claude Code or Codex. It costs nothing, but it is
slower and noticeably weaker on a codebase this size, so work one package or one case at a time and check its
claims even harder.

**You need:** about 16 GB of RAM for a 20B model (more for bigger ones), and [Ollama](https://ollama.com/download)
installed.

1. Pull a model that can use tools, for example:
   ```bash
   ollama pull gpt-oss:20b        # ~16 GB RAM
   ollama pull qwen3-coder        # bigger and better at code, needs more RAM
   ```
2. Give it a long context window. Coding agents need at least ~64k tokens: set **Context length** in the Ollama
   app's settings, or start the server with `OLLAMA_CONTEXT_LENGTH=65536 ollama serve`.
3. Start your agent on it. The quick way is Ollama's launcher, which picks a model and configures the tool:
   ```bash
   ollama launch claude           # Claude Code on a local model
   ollama launch codex            # or Codex
   ```
   The manual way, if you prefer:
   ```bash
   # Claude Code (macOS/Linux)
   export ANTHROPIC_AUTH_TOKEN=ollama
   export ANTHROPIC_API_KEY=""
   export ANTHROPIC_BASE_URL=http://localhost:11434
   claude --model gpt-oss:20b
   ```
   ```powershell
   # Claude Code (Windows PowerShell)
   $env:ANTHROPIC_AUTH_TOKEN = "ollama"; $env:ANTHROPIC_API_KEY = ""; $env:ANTHROPIC_BASE_URL = "http://localhost:11434"
   claude --model gpt-oss:20b
   ```
   ```bash
   # Codex
   codex --oss                    # uses gpt-oss:20b by default
   codex --oss -m qwen3-coder
   ```
4. Exact commands change between releases. If one of these fails, check
   [docs.ollama.com/integrations/claude-code](https://docs.ollama.com/integrations/claude-code) and
   [docs.ollama.com/integrations/codex](https://docs.ollama.com/integrations/codex).

## Also fine

Gemini CLI (free tier with a Google account), Cursor, GitHub Copilot's agent mode, or any other agent that
can read files and run commands. Say which one you used in Part 4 of `ANSWERS.md`.

## The same habits, whatever the tool

| What we did in class (Claude Code) | Do this in any tool |
|---|---|
| Plan Mode: read-only until you approve | Say "don't edit anything" before your first question, and refuse edits under `src/` |
| "The six things every codebase has" | Ask for entry point, request path, data model, business rules, tests, conventions, each with file names |
| A Rosetta table (Java → a language you know) | Ask for one if Java is new to you; save it as `docs/ROSETTA.md` |
| Subagents, one per package | No subagents? Ask about one package at a time, then combine the notes |
| "Show me the exact line that makes this arrow true" | Same prompt. No line, no claim |
| `CLAUDE.md` | `AGENTS.md` (Codex and many others), or just a notes file |
