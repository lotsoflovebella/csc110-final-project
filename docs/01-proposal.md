# Project Proposal

**Name:** Bella A
**Project:** Coffee Shop Order System
**App name:** Fablemere Café
**Repo link:** https://github.com/lotsoflovebella/csc110-final-project

## My idea in two sentences
Fablemere Café is a cozy café app where a customer orders drinks from the menu, gets a receipt, and watches
their order being made. The drink's size sets a focus timer, and when the timer is up the café serves the
drink, while the owner can see what has been sold.

## My twist / theme
A cozy, storybook café called **Fablemere**, inspired by the "focus ritual" café vibe (soft colors, little ✦
touches, magical-sounding drink names). The size you pick is how long you study, so ordering a drink
feels like starting a little ritual. All names and art are my own.

## Requirements checklist
- [ ] Configure menu items, prices, sizes, paid add-ons, and availability (size sets the focus time)
- [ ] Build an order with multiple drink lines and quantities, and edit it before submitting
- [ ] Calculate each line price and the order total from the chosen options
- [ ] Reject invalid combinations, nonpositive quantities, and unavailable items with clear messages
- [ ] A submitted order cannot be edited or submitted again
- [ ] Later menu-price changes cannot change a submitted order's agreed prices
- [ ] Move orders through submitted → preparing → ready using documented rules (my focus timer drives this)
- [ ] Find an order by number and filter the queue by status
- [ ] Show a receipt for an order
- [ ] Sales summary: completed-order count and sales total, using ready orders and counting each order once
- [ ] Save and reopen the menu, orders, drink selections, agreed prices, and statuses

## The 60-second demo I imagine
1. I order a drink from the Fablemere menu (with a size and an add-on). The size sets my focus timer (S 25, M 50, L 90 min).
2. I submit the order, and the app shows my receipt and says "Making your order…".
3. When the timer is up, the café serves my drink and the order shows as ready.
4. I change that drink's price on the menu and show that my receipt still has the old price.
5. I open the sales summary, then close and reopen the app to show everything is still there.

## One stretch goal (if time allows)
A **best-seller** stat in the sales summary (the most-ordered drink) and the **total time** of all the
drinks on an order shown on the receipt.

## My biggest worry
Honestly, everything. This is my first big project, and Swing, saving files, and the timer are all new to me.
My plan is to build one small feature at a time and make sure I can explain each class before moving on.
