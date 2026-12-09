# Demo Script
About 3 minutes. The story: **Maya has a chemistry final tomorrow.** She "orders" a study session at Fablemere Café,
studies while it brews, and gets her receipt and stats at the end.

**Reset before demo (same data every time):** in the terminal, run `git restore data/` and then `bash run.sh`.
The app opens with orders #1–#3 ready (Stats: **3 sessions, 33 ✦**) and #4–#6 submitted. Maya's new order will be **#7**.

| # | Click / do | Say (one sentence) | Requirement shown |
|---|---|---|---|
| 1 | Open on the **Order** tab | "This is Maya. She has a chemistry final tomorrow, and in Fablemere a drink's size is how long she studies." | the app's idea |
| 2 | Drink **Matcha Latte**, Size **Small**, tick **Oat Milk**, Qty **2**, press **Add line** | "A Small is 25 minutes of focus, and two matcha lattes with oat milk cost 12 stars." | order lines, size + add-on pricing |
| 3 | Drink **Peppermint Hot Cocoa**, Size **Small**, tick **Extra Shot**, press **Add line** | "She tries to add an extra shot to the cocoa, but the app stops her because the cocoa is caffeine-free." | **error case:** invalid combination |
| 4 | Untick **Extra Shot**, tick **Whipped Cream**, Qty **1**, press **Add line** | "With whipped cream instead, the line is accepted and the total goes up to 17 stars." | **total changing** |
| 5 | Press **Submit order** | "Once she submits, the order is locked and its prices can't change." | submit + lock |
| 6 | **Queue** tab: tick **Demo mode (1 min = 1 sec)**, pick **Order #7**, press **Start brewing** | "In demo mode a minute is one second, so her 25-minute session takes 25 seconds." | status: submitted → preparing, timer |
| 7 | Press **View receipt** while it brews | "She can't get a receipt yet, because the session isn't finished." | second error case (receipt rule) |
| 8 | **Double-click** Order #7, then double-click again | "A double-click is a study break: the timer pauses, and a second double-click resumes it." | pause / resume |
| 9 | (While it counts down) **Show:** filter or **Find #** 7 | "The queue can be filtered by status or searched by order number." | find + filter |
| 10 | When it says **ready**, press **View receipt** | "Now the session is done, and the receipt lists each drink, its add-ons, the line prices and the total." | receipt |
| 11 | **Stats** tab | "Her stats went from 3 sessions and 33 stars to 4 sessions and 50 stars." | **summary changing** |
| 12 | **Menu** tab: pick **Gingerbread Chai Latte**, press **Available on/off** | "The café owner can change prices and availability, so chai is off the menu until tomorrow." | configure menu |
| 13 | Close the window, then run `bash run.sh` again | "When I reopen it, everything is saved: Maya's order, her stats, and the chai being unavailable." | save / load |

**If time is short:** skip steps 8, 9 and 12. Don't skip steps 3, 4 and 11. They are the error case and the totals that change.

## Backup plan
- Keep `docs/images/screenshot.png` and a few more screenshots (Order tab with the error, receipt, Stats) in the slides.
- If the app won't open, show the screenshots and say what would happen at each step.
- If the timer is slow or you forgot to tick Demo mode, brew **#4** instead (it's also a Small).
- After practicing, run `git restore data/` so the real demo starts from the same data.
