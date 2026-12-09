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

## 2026-12-07: Queue + brew timer (F6)
- **Goal:** Build the status rules (submitted → preparing → ready) and the brew timer, with tests.
- **What I asked for:** I ran `/build-feature F6`. Claude's mini-plan was model and tests only, since my build order had the Swing UI on Tuesday. I answered **"go + UI"** so the Queue screen got built now too (decision D4).
- **How I steered / corrected Claude:** I moved the UI earlier than my own plan said. When I ran the app, the timer showed "24:01" instead of seconds, and I reported it. Claude explained that Demo mode is read only when Start brewing is pressed. I re-ran it with the box ticked first and confirmed order #1 counted down to ready. Before answering the Check yourself question, I asked to look at the code first. I also asked Claude to make the brewing message say "minutes" or "seconds (demo mode)" so it's clear during my demo, even though I now understand how it works.
- **What I learned:** `getFocusMinutes()` uses the "find the maximum" loop, so an order with a Small and a Large drink gets the Large's 90 minutes. My answer about `tick()` was close: I said the timer "only starts" when the status changes. Claude corrected me: the Swing Timer calls `tick()` on every order once a second, but `tick()` returns early unless the status is PREPARING.
- **Next:** F7: find an order by number and filter the queue by status.

## 2026-12-07: Find + filter (F7)
- **Goal:** Find an order by its number and filter the queue by status.
- **What I asked for:** I asked Claude to do F7. Claude's mini-plan: `Cafe.findOrder` and `Cafe.getOrdersWithStatus`, 2 tests, and a Show/Find row on the Queue tab. It also suggested a default message for orders that are still being built. I said "go".
- **How I steered / corrected Claude:** I approved the plan as written. Claude wrote the tests first and showed me they failed, then wrote the code: 13 tests passed. I ran the app to try the filter and Find. Then I asked Claude to change the list highlight to my own pink color, `#e0bbbf`. Claude made it pink with black text so it stays readable. I checked it in the app and said it was all good. During the checkpoint I asked to put ☕ in front of each order in the queue. Claude left out an invisible "variation selector" character that Swing might draw as a box, and I confirmed the cup shows up in the app.
- **What I learned:** `findOrder` is a linear search that returns `null` when nothing matches, and the filter builds a new `ArrayList` with only the matching orders. For Check yourself, I said Strings use `.equals` and `int`s use `==`. Claude added the why: `==` on objects checks whether they are the *same object*, and `.equals` checks whether they have the *same text*.
- **Next:** F8: Receipt.

## 2026-12-07: Receipt (F8)
- **Goal:** Show a receipt for an order.
- **What I asked for:** I ran `/build-feature F8`. Claude's mini-plan: `Order.getReceiptText()`, a new `ReceiptDialog` pop-up, a View receipt button on the Queue tab, and 1–2 tests. Claude asked whether an order that's still being built should show a receipt, and recommended "no, only after Submit."
- **How I steered / corrected Claude:** I made the rule stricter than Claude's suggestion: no receipt until the order is **complete**. Claude took that to mean **ready** and recorded it as D5. Claude wrote 2 tests first and showed they failed, then wrote the code: 15 tests passed. I ran the app myself. View receipt on a submitted order showed the "not ready yet" message. After brewing in demo mode, the receipt opened, and it was cute!
- **What I learned:** For Check yourself, I said `getReceiptText()` reuses `line.toString()` to "avoid repetition." Claude added the why: the drink-row format lives in one place, so changing it updates every receipt, and each class describes its own data.
- **Next:** F9: sales summary (study stats).

## 2026-12-08: Sales summary (F9), café theme, and study-break pause
- **Goal:** Build the sales summary (F9), then make the app look like a cozy pink café.
- **What I asked for:** I asked what was left in my project, then ran `/build-feature F9` and said "go". Claude's plan was 2 tests, `Cafe.getFinishedCount`/`getFinishedStars`, and a Stats tab. Then I pasted a design brief (cozy bakery feel, rounded corners, soft shadows, illustrations) and my own palette of 8 colors. Claude suggested one `CafeTheme` class with my colors and the Georgia font, and skipping the rounded corners, shadows and illustrations because of the deadline. I said yes.
- **How I steered / corrected Claude:** I said add-ons overcomplicate my idea, because the drink size being study time is the main concept. Claude pointed out the requirements ask for paid add-ons and invalid combinations, so I chose to keep them but in the background (D7). After seeing the theme, I said the buttons on top looked cluttered and that I hate sharp edges. Claude moved the search tools above the list and the action buttons below it, and added `RoundedButton`. This went back on Claude's earlier advice to skip rounded corners. I asked to get rid of the blue lines on the typing boxes and under the tabs, and Claude swapped Swing's blue theme colors for café colors. I asked for double-clicking an order to stop its timer. Claude asked whether "stop" meant pause or cancel, and whether to build it now or after F10. I chose pause/resume, built now (D8).
- **What I learned:** For Check yourself, I said a paused order isn't counted in the stats "because it is still preparing even though it is paused." Claude added that it also can't *become* ready while paused, because `tick()` returns early, so keeping pause as a field instead of a new status meant nothing else had to change.
- **Next:** F10: save/load + sample data, then the Order tab.

## 2026-12-08: Save/load + sample data (F10)
- **Goal:** Save the café when the app closes and load it back when it opens, with sample data so the instructor can test right away.
- **What I asked for:** I ran `/build-feature F10`. Claude's mini-plan: a new `CafeFileStore`, `Cafe.addLoadedOrder`, loading in `Main`, saving when `CafeWindow` closes, sample files in `data/`, and 2 round-trip tests. It also decided to save orders still being built. I said "go".
- **How I steered / corrected Claude:** I approved the plan as written. Claude wrote the tests first and showed they failed, then wrote the code: 21 tests passed. I ran the app myself and did the close-and-reopen test. I closed it while #4 was brewing, reopened, and confirmed #4 came back as submitted, with no timer and not paused. When I ran `git restore data/` as Claude had told me, it did nothing. Claude realized its mistake: the data files had never been committed. It rebuilt the sample files instead. Before answering Check yourself, I asked which files to look at and had Claude open `Order.java` and `CafeFileStore.java`.
- **What I learned:** My first answer said `restoreStatus` runs when the app closes and that `secondsLeft = 0` and `paused = false` were conditions. Claude corrected me: it runs on **load**, and those two lines are assignments that reset *every* order. For the main question, I said there'd be a "discrepancy." Claude walked through it: if the status were restored first, `addLine` would see a locked order and refuse, so the order would load with no drinks and 0 ✦. That's why `readOrders` adds the lines first and remembers the statuses in a second list.
- **Next:** the Order tab (building orders in the UI), then the manual test checklist.

## 2026-12-08: Order tab (F2 screen)
- **Goal:** Build the Order tab so orders can be made from the window, and find out how much work is left.
- **What I asked for:** I ran `/build-feature Order tab` and asked whether getting up at 6:00 would give me enough time to finish before leaving at 9:30. Claude checked the repo and found the **Menu tab** was also missing, which is a requirement. It also found my write-up docs were still empty templates. It estimated 3.5–5 hours of work left and suggested doing both code tabs tonight so the morning is only the checklist, write-up and demo prep. Claude's mini-plan was a new `OrderPanel`, the Order tab first in `CafeWindow`, and no new tests because the rules were already tested. I said "go".
- **How I steered / corrected Claude:** I ran the app and confirmed everything worked: totals, error messages, and submitting to the Queue. Claude read the saved file and noticed my test orders had gone into the sample data, including an empty "building" order #9. I chose to undo them. When Claude tried, auto mode blocked the `git restore` command. Claude explained why and gave me the command to run myself with `!`, and I ran it.
- **What I learned:** For Check yourself, I said `currentOrder = null` after submitting is there because the order moves to the Queue and nothing is being built anymore. Claude added that without it, the next Add line would try to add to the **locked** submitted order, so every Add line would fail and I could never start a second order.
- **Next:** Menu tab (F1 screen), then the manual test checklist, `/final-writeup` and `/demo-prep`.

## 2026-12-08: Menu tab (F1 screen)
- **Goal:** Build the Menu tab, the last *Must* feature.
- **What I asked for:** I asked what was next. Claude said the Menu tab was the last missing *Must*, and listed the checklist, write-up, demo prep and `final` tag as the steps after it. I ran `/build-feature Menu tab`. Claude's mini-plan was a new `MenuPanel` with three columns (Drinks, Sizes, Add-ons), the tab placed last, and 2 tests for menu rules that already existed but had never been tested. I said "go".
- **How I steered / corrected Claude:** While testing, **I caught a bug**: I could add "Matcha latte" even though "Matcha Latte" was already on the menu, because the name check was case-sensitive. Claude wrote a test that failed on it, then changed `findMenuItem` and `findAddOn` to use `equalsIgnoreCase` (D10). I also said the layout fit but **didn't look pretty**, with everything crammed together. Claude gave me two options, and I picked showing one kind at a time with a Drinks / Sizes / Add-ons switch. I re-tested, and it looked better and rejected the duplicate. I also asked for a separate window or more focus on the drink while it brews. Claude said it was polish, not a requirement, and suggested doing the write-up and demo prep first and coming back to it as a stretch goal.
- **What I learned:** For Check yourself, I recognized that the Order tab uses `findMenuItem` too. Claude added that because the search lives in one place in `Cafe`, the one-line fix works on every screen and in the tests. If it had been patched only in `MenuPanel`, the tests couldn't check it.
- **Next:** `/final-writeup`, then `/demo-prep`, then the fresh-download test. The brewing focus window is a stretch goal if there's time.

## 2026-12-08: Concept map + write-up (sections 1–2)
- **Goal:** Fill in the concept map and start the one-page write-up.
- **What I asked for:** I ran `/final-writeup`. Claude filled `docs/concept-map.md` with 20 concepts, each pointing to a line in my code, and left my top 3 ⭐ for me. I asked whether to do the write-up now or in the morning. Claude said everything is due before class on Dec 9, so I chose to start tonight.
- **How I steered / corrected Claude:** I wrote sections 1 and 2 in my own words, and Claude only fixed grammar. I had Claude change "Status screen" to "Stats" so it matches the app. For section 2 I picked three moments: sharp edges, the Matcha latte bug, and the menu layout. Claude asked to add a sentence each about what it suggested and what happened. I said yes but pushed back that the write-up is supposed to be about me, so the added sentences stay short facts and the reasons stay mine. I stopped before section 3 to sleep.
- **What I learned:** Coding is hard, and I still don't really understand it.
- **Next:** Morning: `/final-writeup` sections 3–5, top 3 ⭐, README, final checks, then `/demo-prep` and the `final` tag before class.

## 2026-12-09: Write-up sections 3–5, top 3 ⭐, README, final checks
- **Goal:** Finish the write-up, concept map and README, and confirm the app works from a fresh download before class.
- **What I asked for:** I ran `/final-writeup`. I asked how many files and classes the project has (64 files, 20 classes). I asked Claude to explain how `Cafe` keeps track of the orders and menu because I only knew pieces of it. I asked whether this counts as vibe coding. I had Claude launch the app, and I took the screenshot.
- **How I steered / corrected Claude:** I wrote sections 3–5 myself, and Claude fixed grammar. I had Claude add the word "encapsulation" to section 3. When the write-up was close to 400 words, I told Claude to trim anything redundant, and it cut three phrases from sections 1–2. I picked my top 3 ⭐ (encapsulation, finding a maximum, constants for statuses) and gave the reasons. Claude reworded part of my #19 reason for clarity and told me so.
- **What I learned:** I worked out that making `Cafe`'s lists `public` would let other classes add things without checks, which is encapsulation. I asked whether a typo like `"redy"` would be caught. Claude showed me it compiles and runs with no error and just quietly gives wrong results, while a typo in `Order.REDY` won't compile. I also learned that `Order.READY` is a constant in the `Order` class, not the orders list. For section 4, what surprised me most was feeling a bit out of control of the process even though Claude asked for my say.
- **Next:** `/demo-prep`, then present.

## 2026-12-09: Demo prep, slides
- **Goal:** Get ready for today's demo: a demo script, slide content, a themed slide deck and a PDF.
- **What I asked for:** I ran `/demo-prep`. Claude wrote `docs/demo-script.md` (Maya's chemistry-final story with an error case and the Stats changing) and `docs/slides-content.md`. I asked Claude to make the slides match my café theme. I first chose to build them myself in Google Slides, then asked Claude to build them because I was short on time.
- **How I steered / corrected Claude:** For my third steering moment, I swapped "menu layout" for **pause instead of cancel**. I wrote the Connecting-to-class slide (ArrayLists inside ArrayLists) and the What-I-learned slide myself, and Claude only fixed grammar. When copying from the Markdown file pasted the backticks, I told Claude, and it made a plain-text copy. When Google Slides said the deck's **file format was invalid** and Keynote said it **couldn't be imported**, I reported it. Claude tested pieces of the deck until it found that the speaker notes broke the file, removed them, and checked every slide in Keynote. I confirmed that pause works and that a brewing order comes back as submitted after reopening.
- **What I learned:** Each `Order` has its own `lines` list, so `getTotal()` only loops through that order's drinks. Separate lists also make orders easier to find. My idea for later: a break treat for finishing a number of study minutes.
- **Next:** Upload `slides.pdf` to Canvas, Q&A practice, present.
