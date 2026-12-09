# Project Plan
<!-- Finished Dec 7. Rules here are the source for docs/03-class-design.md. -->

## Requirements → features
| Requirement (official) | Feature(s) | Priority |
|---|---|---|
| Configure menu items, prices, sizes, paid add-ons, availability | F1 Menu manager | Must |
| Build an order with multiple lines + quantities, edit before submit | F2 Order builder | Must |
| Calculate line prices and total | F3 Price calculator (in stars ✦) | Must |
| Reject invalid combinations, nonpositive quantities, unavailable items | F4 Validation with clear messages | Must |
| Submitted order can't be edited or resubmitted; prices frozen | F5 Submit + lock (prices copied when a line is added) | Must |
| Move orders submitted → preparing → ready by documented rules | F6 Queue + focus (brew) timer | Must |
| Find order by number, filter queue by status | F7 Find + filter | Must |
| View a receipt | F8 Receipt | Must |
| Sales summary: completed count + total, ready orders only, each once | F9 Study stats / sales summary | Must |
| Save and reopen menu, orders, selections, agreed prices, statuses | F10 Save/load (`|` text files + sample data) | Must |

## Rules I decided
**Menu and prices (all in stars ✦, see D1)**
| Drink | Base price |
|---|---|
| Matcha Latte | 5 ✦ |
| Brown Sugar Earl Grey Espresso | 6 ✦ |
| Gingerbread Chai Latte | 5 ✦ |
| Peppermint Hot Cocoa (caffeine-free) | 4 ✦ |

- **Size = focus time and price:** Small 25 min +0 ✦ · Medium 50 min +2 ✦ · Large 90 min +4 ✦.
- **Add-ons:** Oat Milk, Extra Shot, Whipped Cream, Cinnamon Dust, +1 ✦ each. Add-ons don't change the timer.
- **Line price** = (base + size extra + add-ons) × quantity. **Order total** = sum of line prices.
- **Rejected with a message:** quantity ≤ 0 · an unavailable drink · Extra Shot on Peppermint Hot Cocoa ·
  the same add-on twice on one drink · submitting an empty order.
- **Statuses:** building → *Submit* → **submitted** → *Start brewing* → **preparing** (timer runs) → timer hits 0 → **ready**.
  No skipping, no going backwards (one exception below).
- **Submit locks the order:** it can't be edited or submitted again. Prices are copied into each line when it is added (D3), so later menu changes don't affect it.
- **Timer length:** an order with several drinks runs **one** timer as long as its longest size.
- **Study break:** double-click a preparing order to pause its timer; double-click again to resume (D8). Pausing is not a new status.
- **Demo mode** checkbox: 1 minute → 1 second (a Large = 90 seconds).
- **App closed mid-timer:** on reopen, a "preparing" order goes back to **submitted** (press Start brewing again).
- **Menu items are never deleted**, only marked unavailable, so old orders and receipts still make sense.
- **Receipt:** only for a **ready** (complete) order; earlier statuses get a message instead (D5).
- **Sales summary (study stats):** counts only **ready** orders, each once: number of finished sessions and total stars.

## Features by priority
### Must (needed for requirements)
- [x] F1–F5 model rules + tests (Swing screens come later)
- [x] F6 Queue + brew timer (model + tests + Queue tab in a first `CafeWindow`, see D4)
- [x] F7 Find + filter (`Cafe.findOrder`, `Cafe.getOrdersWithStatus` + tests; Show/Find row on the Queue tab)
- [x] F8 Receipt (`Order.checkReceipt`, `Order.getReceiptText` + tests; View receipt button on the Queue tab opens `ReceiptDialog`; ready orders only, see D5)
- [x] F9 Sales summary (`Cafe.getFinishedCount`, `Cafe.getFinishedStars` + tests; Stats tab `StatsPanel`, refreshes when a tab is picked)
- [x] F10 Save/load + sample data
- [x] Order tab (`OrderPanel`): F2–F5 screen, first tab in the window
- [x] Menu tab (`MenuPanel`): F1 screen (Drinks / Sizes / Add-ons switch; names ignore capitals, D10)
### Should (makes it good)
- [x] Demo mode
- [x] Sample data file in `data/` so the instructor can test right away
### Could (stretch, only if Must is done)
- [x] Pause/resume a brewing order by double-clicking it in the Queue (a study break, see D8)
- [ ] Best-seller drink in the summary
- [x] Total focus time shown on the receipt

## Build order (compressed: final is due Wed Dec 9 before class)
| When | Build | Done when |
|---|---|---|
| Mon Dec 7 | Class design (short) → model classes + tests: menu, order lines, prices, validation, submit/lock (F1–F5) | `bash test.sh` passes |
| Mon Dec 7 | Status rules + find/filter + summary in the model (F6 logic, F7, F9) | tests pass |
| Tue Dec 8 (am) | Save/load + sample data (F10) | round-trip test passes |
| Tue Dec 8 (pm) | Swing window: menu, order builder, queue with timer, receipt, summary (F2, F6, F8 UI) | I can do the demo story by clicking |
| Tue Dec 8 (eve) | Manual test checklist, bug fixes, `/final-writeup`, `/demo-prep` | everything checked |
| Wed Dec 9 | Fresh-download test, practice demo, submit | |

UI prototype (`docs/04`) is skipped or kept tiny to save time; ask the instructor.

## Risks
- **Very little time.** → Model first (it's what's graded for rules), plain Swing UI, no stretch goals until Must works.
- **Swing timer is new.** → Use `javax.swing.Timer` ticking once a second; keep the countdown math in the model so it's testable.
- **Save/load is new.** → One record per line with `|`, and a round-trip test.
- **I must explain every class.** → Use `/explain-it` after each feature.

## Manual test checklist
- [ ] Add a Medium Matcha Latte + Oat Milk, qty 2 → line shows 16 ✦ ((5+2+1)×2).
- [ ] Add a second line → order total = sum of both lines.
- [ ] Edit the quantity or remove a line before submitting → total updates.
- [ ] Quantity 0 → error message, line not added.
- [ ] Mark Chai unavailable, try to order it → error message.
- [ ] Extra Shot on Peppermint Hot Cocoa → error message. Same add-on twice → error message.
- [ ] Submit an empty order → error message.
- [ ] Submit an order, then try to edit or submit again → blocked.
- [ ] Change Matcha's price after submitting → old receipt still shows the old price.
- [ ] Start brewing with demo mode on (a Small) → preparing, then ready after 25 s.
- [ ] Find an order by its number; filter the queue to "ready" → only ready orders shown.
- [ ] Open a receipt → drinks, sizes, add-ons, line prices, total.
- [ ] Summary → counts only ready orders, each once.
- [ ] Close and reopen → menu, orders, prices and statuses are all still there; a "preparing" order is back to submitted.
