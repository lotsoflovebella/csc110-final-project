# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: A study café that still meets the Coffee Shop requirements
**Decided:** Fablemere Café is a study (pomodoro-style) timer shaped as a coffee shop. A drink's **size is how long you focus**
(Small = 25 min, Medium = 50 min, Large = 90 min). Prices are pretend café money called **stars (✦)**, and add-ons cost extra stars.
The sales summary becomes study stats: finished sessions and total stars.
**Why:** I want an app that helps me study, but the official Coffee Shop requirements need prices, sizes, add-ons and sales totals.
This way the requirements are met and the sizes actually mean something.
**Other options:** Switch to Dealer's Choice (needed approval, and the deadline had passed); one size with no prices (would lose requirement points).

## D2: Order rules for Fablemere
**Decided:** One timer per order, as long as its longest size. Demo mode makes 1 minute = 1 second.
If the app closes while an order is preparing, it goes back to submitted. Menu items are only marked unavailable, never deleted.
No Extra Shot on Peppermint Hot Cocoa (it's caffeine-free), and no duplicate add-ons.
**Why:** One timer per order keeps the status rules simple. Demo mode lets me show a full session in class.
Restarting a timer after closing is simpler than saving the clock, and keeping old menu items means old receipts never break.
**Other options:** a timer per drink (more complicated); saving the time left when the app closes.

## D3: How the model is built (class design)
**Decided:** (1) Drinks: add, change price, mark available or unavailable. Sizes: only the extra price can change (minutes are fixed). Add-ons: add and change price.
(2) A line's price is copied **when the line is added** to an order; submit only locks it.
(3) Model methods report problems by returning a `String`: `""` means OK, anything else is the error message the UI shows.
(4) Saved order lines refer to drinks by **name**, and drinks can't be renamed. (5) Every price is a whole number of stars, stored as an `int`.
**Why:** This covers every word of "configure menu items, prices, sizes, paid add-ons, availability" while keeping the timer simple.
Copying the price per line means no repricing code. String messages avoid exceptions, which we haven't learned yet, and are easy to test.
Whole-number stars mean there are no `double` rounding problems.
**Other options:** freeze prices at submit; return `boolean` plus `getLastError()`; give every drink a number id; editable size minutes.

## D4: Build the Queue screen early, with try-it orders (Dec 7)
**Decided:** Build the Swing window (`CafeWindow`) and the Queue tab together with the F6 model, instead of waiting for Tuesday afternoon. Until save/load and the sample data (F10) exist, `Main` adds three submitted orders so there's something to brew. The Queue list shows every order except ones still being built.
**Why:** The timer is the riskiest new Swing part, so I want to see it working early. The try-it orders let me test it before the order screen exists.
**Other options:** model only for now and all the UI on Tuesday (the original build order).

## D5: Receipts only for complete orders (Dec 7)
**Decided:** "View receipt" works only once an order is **ready** (its brew timer finished). For submitted or preparing orders, the Queue tab shows a message instead. The receipt is built by the model (`Order.getReceiptText`) so it can be tested; `ReceiptDialog` only displays it. It also shows the focus time.
**Why:** A receipt is for a finished study session. Building the text in the model keeps Swing out of the rules.
**Other options:** allow a receipt as soon as the order is submitted (prices are already locked then).

## D6: A cozy pink café look in one theme class (Dec 8)
**Decided:** All colors and fonts live in `CafeTheme` (strawberry cream, dusty rose, warm vanilla, sage green, honey gold, latte, mocha, warm cream; Georgia font). `Main` calls `CafeTheme.install()` once, so every tab and pop-up gets the same style. The app uses Swing's cross-platform look so the colors show on Mac too. Dusty rose `#E0BBBF` is the highlight for a picked item in every list. Buttons are `RoundedButton`s (rounded dusty-rose shape with a thin gold edge), because Swing has no setting for rounded corners. On the Queue tab, search tools sit above the list and action buttons below it, to look less cluttered. `CafeTheme` also replaces Swing's six blue theme colors (field edges, the line under the tabs, scrollbars) with latte and pink.
**Why:** The app should feel like a cozy café. One class means new tabs (Order, Menu) are styled with no extra work, and it's easy to explain.
**Other options:** shadows and drawn illustrations (skipped: they need custom drawing code and the final is due Dec 9); styling each part by hand in every panel.

## D7: Keep add-ons, but keep them in the background (Dec 8)
**Decided:** Add-ons stay in the app, but the size (= study time) is the main idea. On the Order tab, add-ons will be a single row of optional checkboxes that most orders skip.
**Why:** I felt add-ons overcomplicated the study concept, but the requirements ask for "paid add-ons" and "reject invalid combinations" (no Extra Shot on the caffeine-free cocoa), so removing them would lose points. Keeping them quiet keeps the focus on size.
**Other options:** remove add-ons (loses two requirements, means rewriting passing code a day before the deadline); rename them as study treats.

## D8: Double-click a brewing order to pause or resume it (Dec 8)
**Decided:** Double-clicking a **preparing** order in the Queue pauses its timer (shown as "preparing, …, paused"); double-clicking again resumes it. Pausing is not a new status, just a `paused` field in `Order`, and only a preparing order can pause. A paused order reopens as submitted, like any preparing order. The message line tells the user about the double-click.
**Why:** It fits the study idea (a study break) without breaking the "no going backwards" status rule, and receipts, stats, and save/load don't change.
**Other options:** cancel brewing and send the order back to submitted (breaks the no-going-backwards rule); a Pause button (more clutter on the Queue tab).

## D9: Save on close, and the sample data is the save file (Dec 8)
**Decided:** The app loads `data/menu.txt` and `data/orders.txt` when it opens and saves over them when the window closes. The shipped files are the sample data: 3 ready orders (so Stats has numbers) and 3 submitted orders ready to brew. If `menu.txt` is missing, the app starts with the starter menu and no orders. The temporary try-it orders in `Main` (D4) are gone. Orders still being built are saved too.
**Why:** One pair of files is the simplest thing to explain, and the instructor sees real data the moment they run it. To get the original sample back after testing: `git restore data/`.
**Other options:** a separate `data/sample/` copy (two places to keep in sync); a Save button (easy to forget, and the requirement is that it reopens with the data).

## D10: Drink and add-on names ignore capitals (Dec 8)
**Decided:** `Cafe.findMenuItem` and `findAddOn` compare names with `equalsIgnoreCase`, so "matcha latte" counts as the same drink as "Matcha Latte" and can't be added twice.
**Why:** I found the bug while testing the Menu tab: a lowercase copy of Matcha Latte was accepted, which would make two almost identical drinks on the menu.
**Other options:** keep `.equals` (case-sensitive, so duplicates can sneak in); turn every name into one style of capitals automatically (changes what the user typed).
