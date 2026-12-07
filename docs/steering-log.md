# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-12-07: Class design
- **Goal:** Design the classes for Fablemere Café and write `docs/03-class-design.md`.
- **What I asked for:** Ran `/class-design`. Claude drafted 7 model classes and asked 4 design questions.
- **How I steered / corrected Claude:** I chose all four of Claude's recommended options: what can be configured, freezing prices when a line is added, returning error messages as `String`s, and linking drinks by name. Claude also added 4 small rules on its own (re-checking availability at submit, minimum prices, no `|` or `,` in names, `restoreStatus`), and I accepted them. I asked Claude to walk me through the "what does `Cafe` do?" question instead of just answering it.
- **What I learned:** `Cafe` is the manager. It holds all the lists and checks every rule. The UI only calls `Cafe` methods so no rule can be skipped, each rule lives in one place, and the rules can be tested without the window. My first answer only said the UI "doesn't build orders itself"; Claude helped me add the *why*.
- **Next:** `/build-feature` for the model classes and tests (F1–F5).

## 2026-12-07: Model classes + tests (F1–F5)
- **Goal:** Build the model for the menu, order lines, prices, validation, and submit/lock, with tests.
- **What I asked for:** I asked what to work on next. Claude pointed to F1–F5 from my build order and also noted that my deliverable tags and UI prototype are missing. I ran `/build-feature`, read Claude's mini-plan (6 model classes, 7 tests, model only, no UI yet), and said "go".
- **How I steered / corrected Claude:** I approved the plan as written. Claude wrote the tests first and showed me they failed, then wrote the classes. I ran `bash test.sh` myself to check the result: 8 passed.
- **What I learned:** An `ArrayList` is passed by reference, so two variables can point to the same list. My first answer to the Check yourself question was that the copy keeps the order "even if the window reloads", which was close but not quite right. Then I said the copy is "a reference that points to the original", and Claude corrected me: `chosen` is a separate new list, so the screen clearing its own list can't change a submitted order's add-ons. It's the same "frozen" idea as the unit price.
- **Next:** F6, status rules and the brew timer (`/build-feature`).
