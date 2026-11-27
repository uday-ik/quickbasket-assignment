# Week 1 assignment: understand a client codebase with an agent

**Suggested time:** about 3–4 hours, in one or two sittings.
**You'll hand in:** `ANSWERS.md` (filled in) and `docs/ONBOARDING.md` (new). See [README.md](README.md#what-to-submit).
**Tools:** any agentic coding tool. See [TOOLS.md](TOOLS.md).

You are QuickBasket's new Forward Deployed Engineer. Dana Ortiz (Operations Lead) needs answers to
six customer cases by Friday, and nobody is free to explain the code. You will:

1. **Orient** yourself in the codebase (Part 1),
2. **Map** it in a short onboarding doc with three diagrams (Part 2),
3. **Answer the six case files** in words Dana can use (Part 3),
4. **Reflect** on how you worked with the agent (Part 4).

**The golden rule: do not change the application code.** You may add documents, notes and an agent
instructions file. Your answers are about the code *as it is*.

Write every answer in [`ANSWERS.md`](ANSWERS.md). It has a slot for each question below, in the same order.

---

## Before you start (10 minutes)

1. Run the tests and start the app as described in the [README](README.md#quick-start). Make sure
   you see `Tests run: 45` and `BUILD SUCCESS`, and that `curl http://localhost:8080/api/orders/QB-1001`
   returns JSON.
2. Make your own git history so you can see (and undo) anything the agent changes:
   ```bash
   git checkout -b my-answers
   ```
3. Open the repo root in your tool and **start in a read-only or plan mode** if it has one.

---

## Part 1 · Orient (25 points)

Answer each question in a few sentences or a short list. **Every claim about the code needs a
pointer**: a file path, and a class or method name (line numbers are welcome). "The agent said so"
is not evidence; the file is.

1. **What does this application do?** Two or three sentences a non-engineer would understand. Who
   calls it, and what are the main things it manages?
2. **Build, run, test.** The exact commands to build, run the tests and start the app on your
   machine. How many tests are there and how many test classes? How long does the suite take?
3. **Entry point.** Which file starts the application? What does that class switch on (look at its
   annotations), and where else is "global" behaviour configured (scheduling, the clock, error handling)?
4. **Trace a request.** Follow `POST /api/orders/{id}/pay` from the HTTP request to the database,
   **class by class and method by method**, in order. Include what happens to stock, to the order
   status, and anything that happens *after* the response has been decided.
5. **Data model.** List the main entities (tables) and how they relate. Then list every order status
   and the **allowed transitions** between them. Which file is the single source of truth for those
   transitions, and what does the API return for an illegal one?
6. **Where do the business rules live?** Name **five** business rules (e.g. "delivery is free
   above X"), each with the file and method that implements it.
7. **Conventions.** How does this codebase handle: (a) money, (b) the current time, (c) request and
   response bodies, (d) errors (which exception becomes which HTTP status code)? Why might the team
   have chosen each one?
8. **Hidden flows.** Name the things that run *outside* a normal request/response: what triggers
   each one, what it does, and how the tests exercise it without waiting in real time.
9. **Configuration.** Which behaviours can ops change **without a code change**? List each setting,
   its current value and what it controls. Where are they read in the code?

## Part 2 · Map (20 points)

Create **`docs/ONBOARDING.md`**, a short doc that the next person to join could read in ten minutes.
It must contain three **Mermaid** diagrams (in ```` ```mermaid ```` code blocks):

1. **Architecture flowchart**: the packages (or main classes) and which depends on which, plus the
   database, the background job and the event listener. Keep it readable: 10–20 boxes, not 60.
2. **Sequence diagram** for *either* checkout (`POST /api/orders`) *or* payment (`POST /api/orders/{id}/pay`).
   Use **only this codebase's own classes** as participants (plus "Client" and "DB" if you like).
   No Spring internals, no classes that don't exist.
3. **State diagram** of the order statuses with every allowed transition, labelled with what causes
   it (which endpoint or which background process).

Then add a section **"Verified arrows"**: pick **three arrows** from your diagrams and, for each,
give the **file:line** where that call or transition actually happens in the code, with the line
quoted. At least one must come from the sequence diagram.

Add anything else that helped you (a glossary, a Rosetta table, "gotchas"), but keep the whole file under
**150 lines**. Tell your agent that limit up front: left alone, agents write three times as much.

## Part 3 · Case files (45 points, 7.5 per case)

Read the six cases in [`cases/`](cases/). For **each** case, write your answer in this format:

> **Answer for Dana**: 2–3 plain sentences, no jargon. Something Dana could paste into a reply to support.
>
> **Where in the code**: the file(s) and method(s) that decide this behaviour.
>
> **Evidence**: proof, not opinion. Either the name of a test that demonstrates the behaviour, or a
> curl reproduction against the running app **with the output you got** (trimmed to the relevant part).
>
> **Verdict**: one of **Intended** · **Bug** · **Doc or process gap**. (If you think two apply, pick
> the main one and say why in a sentence.)
>
> - **Intended**: the code does what it was built to do. The docs may be vague about it, but they don't say
>   anything false.
> - **Bug**: the code does something nobody wants (it contradicts a rule the business clearly states).
> - **Doc or process gap**: the code works as built, but a document states something **false**, or a process
>   around the code is missing.
>
> **Recommended next step**: what should happen now, and who should do it (support, ops, product,
> the dev team).

Notes:
- **The code is the source of truth for what the system does.** `docs/BUSINESS-RULES.md` is the
  source of truth for what the product manager *thinks* it does. When they disagree, say so, and say
  which one you think is right.
- For a **Bug**, also describe the fix in a sentence or two (which line would change and to what)
  and the **test** that would prove it (name it, and say what it would set up and assert). **Do not
  implement the fix.**
- Cases may be connected. If one explains another, say so.
- The app's demo data contains every order and customer named in the cases.

## Part 4 · Reflect (10 points)

Short answers:

1. Which tool did you use, and which features (plan mode, subagents, instruction files, MCP...)?
2. The **one prompt** that helped you most, copied exactly, and why it worked.
3. **One thing the agent got wrong**, and how you caught it.
4. How long did each part take? What would you do differently next time?

---

## Tips (the habits from the live session)

- **Start read-only.** Use your tool's plan / ask / read-only mode for Part 1. Nothing you need
  here requires the agent to edit code, and an agent that "fixes" the bug for you breaks the golden rule.
- **Ask for the six things every codebase has**: the entry point, the path of a request, the data
  model, where the business rules live, the tests, and the conventions. That's most of Part 1.
- **Build a Rosetta table if Java is new to you.** Ask: *"Make a table mapping the Java/Spring
  ideas in this repo to their equivalents in Python/FastAPI (or JS/Express, Go...)"*:
  annotations, dependency injection, `record`, `Optional`, JPA entities, `@Transactional`...
- **Go wide with parallel helpers.** If your tool supports subagents or parallel tasks, give each
  one a package (`pricing`, `inventory`, `payment`...) and ask for a one-paragraph summary with file
  pointers.
- **Make the agent point at the exact line for every claim.** "Show me the line" catches most
  hallucinations. Then open the file and look yourself.
- **Don't trust docs over code.** Docs drift. Comments drift. Tests and code are what runs.
- **Read the tests.** Test names in this repo are written as sentences about the rules. They are
  often the fastest way to see what the team *intended*.
- **Reproduce before you conclude.** Every case can be reproduced with curl against the running
  app. A curl output in your answer is worth more than a paragraph of reasoning.
- **Tell the agent how long you want answers to be.** "Two sentences, for a non-engineer" gets you
  a usable *Answer for Dana*; "explain" gets you an essay.
- **Watch the clock.** Some demo data is time-sensitive. Restart the app if something has changed.

---

## Grading summary

| Part | Points | What earns full credit |
|---|---|---|
| 1 · Orient | 25 | All nine questions answered correctly, each claim backed by a file/method pointer |
| 2 · Map | 20 | Three correct, readable Mermaid diagrams using only real classes; three verified arrows with accurate file:line quotes |
| 3 · Case files | 45 (7.5 each) | Correct verdict, correct code location, real evidence (test or curl output), a plain-language answer Dana can use, a sensible next step; for the bug, a precise fix and a test that would prove it |
| 4 · Reflect | 10 | Honest, specific answers, including a concrete agent mistake and how you caught it |
| **Total** | **100** | |

You lose points for changing application code, for claims with no pointer, and for classes or
arrows that don't exist in the code.
