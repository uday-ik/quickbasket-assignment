# Answers: Week 1 assignment

**Name:**
**Tool(s) used:**
**Date submitted:**

> Fill in every slot below. Keep the headings as they are so your reviewer can find things.
> Every claim about the code needs a pointer (file path + class/method, line numbers welcome).

---

## Part 1 · Orient

### 1. What does this application do?

_Your answer:_

### 2. Build, run, test

| | Command (on my machine) |
|---|---|
| Build | |
| Run the tests | |
| Start the app | |

- Number of tests:
- Number of test classes:
- How long the suite takes:

### 3. Entry point

- File that starts the app:
- What its annotations switch on:
- Where scheduling, the clock and error handling are configured:

### 4. Trace `POST /api/orders/{id}/pay`

| Step | Class.method (file) | What happens |
|---|---|---|
| 1 | | |
| 2 | | |
| 3 | | |
| ... | | |

What happens after the response has been decided:

### 5. Data model

Entities and how they relate:

Order statuses and allowed transitions:

| From | Allowed to |
|---|---|
| | |

- Single source of truth for transitions (file):
- What the API returns for an illegal transition:

### 6. Where the business rules live

| # | Rule (in plain words) | File | Method |
|---|---|---|---|
| 1 | | | |
| 2 | | | |
| 3 | | | |
| 4 | | | |
| 5 | | | |

### 7. Conventions

- (a) Money:
- (b) The current time:
- (c) Request and response bodies:
- (d) Errors (exception → HTTP status):

| Exception | HTTP status |
|---|---|
| | |

Why the team might have chosen these:

### 8. Hidden flows

| Flow | Triggered by | What it does | How the tests exercise it |
|---|---|---|---|
| | | | |
| | | | |

### 9. Configuration

| Setting | Current value | What it controls | Read in (file) |
|---|---|---|---|
| | | | |

---

## Part 2 · Map

- [ ] I created `docs/ONBOARDING.md` with the three Mermaid diagrams.
- [ ] It has a "Verified arrows" section with three arrows and file:line quotes.

Anything you want the reviewer to know about your diagrams:

---

## Part 3 · Case files

### CASE-01 · "You advertise free delivery over $35"

**Answer for Dana:**

**Where in the code:**

**Evidence:**

```
(test name, or curl command + trimmed output)
```

**Verdict:** Intended / Bug / Doc or process gap

**Recommended next step:**

### CASE-02 · "Only one of my promo codes worked"

**Answer for Dana:**

**Where in the code:**

**Evidence:**

```
```

**Verdict:**

**Recommended next step:**

### CASE-03 · "The app said 3 avocados in stock"

**Answer for Dana:**

**Where in the code:**

**Evidence:**

```
```

**Verdict:**

**Recommended next step:**

### CASE-04 · "Under review since yesterday"

**Answer for Dana:**

**Where in the code:**

**Evidence:**

```
```

**Verdict:**

**Recommended next step:**

### CASE-05 · "I paid but got no loyalty points"

**Answer for Dana:**

**Where in the code:**

**Evidence:**

```
```

**Verdict:**

**Recommended next step:**

### CASE-06 · "My refund was $4.99 short"

**Answer for Dana:**

**Where in the code:**

**Evidence:**

```
```

**Verdict:**

**Recommended next step:**

**If this is a bug, the fix (do not implement it):**

**The test that would prove the fix:**

---

## Part 4 · Reflect

1. Tool and features used:
2. The prompt that helped most (copied exactly), and why:
   ```
   ```
3. One thing the agent got wrong, and how I caught it:
4. Time spent per part, and what I'd do differently:

| Part | Time |
|---|---|
| Setup | |
| 1 · Orient | |
| 2 · Map | |
| 3 · Case files | |
| 4 · Reflect | |
