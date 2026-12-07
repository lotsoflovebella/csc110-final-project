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
