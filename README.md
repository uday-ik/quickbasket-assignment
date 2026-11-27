# QuickBasket Orders: Week 1 assignment

This repo is the **Week 1 assignment** of the FDE (Forward Deployed Engineer) program.
It is a **fictional client codebase**: the backend of *QuickBasket*, a 30-minute grocery delivery
company. Your job is to **understand** it well enough to answer real customer questions, using an
agentic coding tool to do the heavy reading. You will **not** change the application code.

> New to Java? Good, that's the point. Everything you need to run it is below, and the assignment
> shows you how to get your agent to translate Java ideas into the language you already know.

---

## The scenario

You've just joined QuickBasket as their Forward Deployed Engineer. On your first morning,
**Dana Ortiz, the Operations Lead**, forwards you six customer complaints ("case files") and asks for
answers **by Friday**:

> "Some of these are bugs, some are probably us not understanding our own rules. I need to know
> which is which, in words I can send to support. The engineer who wrote most of this is on
> holiday and the rest of the team is on a launch. Please don't change anything in the code. I
> just need answers."

The cases are in [`cases/`](cases/). The product manager's description of how things are *supposed*
to work is in [`docs/BUSINESS-RULES.md`](docs/BUSINESS-RULES.md). Whether the code agrees with it is
for you to find out.

## What the service does (the 30-second version)

A REST API (JSON over HTTP) behind the QuickBasket app. Customers browse **products**, check out a
**basket** into an **order** (with optional **promo codes** and a **delivery slot**), **pay**, and the
order moves through packing and delivery. Along the way the service reserves **stock**, may hold an
order for a **fraud review**, awards **loyalty points**, and handles **cancellations and refunds**.
All money is US dollars, stored as whole **cents** (`3899` means $38.99).

Data lives in an in-memory database (H2) that is **rebuilt with demo data every time the app starts**.

| Endpoint | What it does |
|---|---|
| `GET /api/products` | Product catalog |
| `GET /api/products/{sku}/availability` | Stock position for one product |
| `GET /api/customers/{id}` | One customer |
| `GET /api/customers/{id}/loyalty` | Points balance and ledger |
| `GET /api/slots` or `GET /api/slots?date=YYYY-MM-DD` | Delivery slots you can book right now |
| `POST /api/orders` | Checkout: turn a basket into an order |
| `GET /api/orders/{id}` | One order, e.g. `QB-1001` |
| `GET /api/orders/{id}/price-breakdown` | How the order's total was worked out |
| `POST /api/orders/{id}/pay` | Pay for an order |
| `POST /api/orders/{id}/cancel` | Customer cancels |
| `POST /api/orders/{id}/review/approve` | Ops action (see the code to find out when it's needed) |
| `POST /api/orders/{id}/pack`, `/dispatch`, `/deliver` | Store and rider actions |

---

## Prerequisites (about 15 minutes, do this before you start)

1. **Java 21 (JDK).** Install [Eclipse Temurin 21](https://adoptium.net/temurin/releases/?version=21).
   Check with `java -version`: it should say `21` (newer also works).
   You do **not** need to install Maven: the repo includes a *Maven wrapper* (`mvnw` / `mvnw.cmd`)
   that downloads the right Maven version the first time. (If you know Python: Maven is roughly
   pip + a build tool, `pom.xml` is roughly `pyproject.toml`, and the wrapper is like a script that
   bootstraps the exact tool version for you.)
2. **git** ([git-scm.com](https://git-scm.com/downloads)). Check with `git --version`.
3. **An agentic coding tool** of your choice, free or paid: [Claude Code](https://code.claude.com/docs/en/overview),
   [OpenAI Codex CLI](https://developers.openai.com/codex/cli), [Google Antigravity](https://antigravity.google),
   or a free local model through [Ollama](https://docs.ollama.com/integrations/claude-code). Others (Cursor,
   Copilot agent mode, Gemini CLI, Aider...) work too. See **[TOOLS.md](TOOLS.md)** for setup notes and which
   features of each tool map to the habits used in this assignment.
4. **curl.** Already on macOS, Linux and Windows 10+. On Windows, see the note under *Try the API*.
5. Optional: a Markdown viewer that renders **Mermaid** diagrams (e.g. the VS Code extension
   [*Markdown Preview Mermaid Support*](https://marketplace.visualstudio.com/items?itemName=bierner.markdown-mermaid),
   or just view the file on GitHub).

## Quick start

Get the code from https://github.com/uday-ik/quickbasket-assignment:

```bash
git clone https://github.com/uday-ik/quickbasket-assignment.git
cd quickbasket-assignment
```

**Run the tests.** The first run downloads Maven and the dependencies (about 100 MB), so give it a
few minutes. Later runs take well under a minute.

```bash
./mvnw test            # macOS / Linux / Git Bash
.\mvnw.cmd test        # Windows PowerShell or cmd
```

If macOS/Linux says `permission denied: ./mvnw`, run `chmod +x mvnw` once. If it says
`JAVA_HOME is not set` or picks up an older Java, point `JAVA_HOME` at your JDK 21 install.

You should see, near the end:

```
[INFO] Tests run: 45, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Start the app.** It listens on port 8080. Leave it running in its own terminal; stop it with `Ctrl+C`.

```bash
./mvnw spring-boot:run          # macOS / Linux / Git Bash
.\mvnw.cmd spring-boot:run      # Windows PowerShell or cmd
```

Wait for a line ending in `Started QuickBasketApplication in ... seconds`.

> **Demo data is relative to start-up time.** Every restart rebuilds the database, with timestamps
> such as "paid yesterday" or "checked out just now" counted back from the moment the app started.
> Some of that data changes on its own as minutes pass. If something you're checking no longer looks
> the way you expect, **restart the app** to get a fresh copy.

## Try the API

In a second terminal:

```bash
curl http://localhost:8080/api/products
curl http://localhost:8080/api/orders/QB-1001
curl http://localhost:8080/api/orders/QB-1001/price-breakdown
curl -i http://localhost:8080/api/orders/QB-9999          # -i shows the status line: 404
curl -X POST http://localhost:8080/api/orders/QB-1009/pack
```

A checkout (POST with a JSON body). First pick a bookable slot id from `GET /api/slots`, then:

```bash
curl -i -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "slotId": 3, "lines": [{"sku": "EGG-12", "quantity": 2}]}'
```

If the checkout answers **409** with a message about the slot, that slot has closed (slots stop taking bookings
a while before they start). Pick another `id` from `GET /api/slots`, or restart the app.

**Windows notes**
- In **PowerShell**, `curl` is an alias for a different command. Type **`curl.exe`** instead:
  `curl.exe http://localhost:8080/api/orders/QB-1001`
- PowerShell 5.1 mangles the double quotes inside JSON bodies. Either run the POST examples in
  **Git Bash** (installed with Git for Windows) exactly as written above, or put the JSON in a file
  and send the file:
  ```powershell
  '{"customerId": 1, "slotId": 3, "lines": [{"sku": "EGG-12", "quantity": 2}]}' | Out-File -Encoding ascii body.json
  curl.exe -i -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" --data-binary "@body.json"
  ```
- The `\` line continuations above are for bash. In PowerShell, put the command on one line.
- In Windows PowerShell 5.1, if you redirect the output of `.\mvnw.cmd test` (for example `> out.txt`), a harmless
  warning from the test libraries can show up in red as `NativeCommandError`. Look for `BUILD SUCCESS`: that's
  what counts.

---

## The golden rule

**Do not change the application code.** Nothing under `src/` and not `pom.xml` or
`application.yml`. You are the consultant, not the dev team.

You **may** add files: your answers, the onboarding doc you'll write, scratch notes, and an
instructions file for your agent (`CLAUDE.md`, `AGENTS.md`, `.cursorrules`...) if your tool uses one.
When you're done, this should print nothing:

```bash
git status --short src pom.xml
```

Tip: tell your agent the rule too. Agents like to "helpfully" fix things.

## When you're done

There is nothing to submit: this is self-study after the live session. You're done when you have:

1. **`ANSWERS.md`** filled in (it's the template for every question in the assignment).
2. **`docs/ONBOARDING.md`**, the onboarding doc with three diagrams that you create in Part 2.
3. Nothing changed under `src/`.

The full brief, the answer format and a self-check are in **[ASSIGNMENT.md](ASSIGNMENT.md)**.

## How this connects to the live session

In class you landed in an unfamiliar codebase and practised a loop that works in any language:

**Orient → Translate → Map → verify one arrow → explain.**

- **Orient**: get the agent to tell you what the system is, how to run it and where things live.
- **Translate**: turn unfamiliar language idioms into ones you know (a "Rosetta" table).
- **Map**: draw it (architecture, a sequence, the state machine) so you can reason about it.
- **Verify one arrow**: pick an arrow in the agent's diagram and check it in the real code. Agents
  draw confident arrows that don't exist.
- **Explain**: say it back in plain words for someone who will never read the code.

This assignment is the same loop on a bigger codebase (about 70 Java files), with one twist: the
documentation isn't guaranteed to be right, and the customers have questions.
