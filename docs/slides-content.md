# Slides Content
Build the deck in Google Slides, PowerPoint or Canva, then export it to `docs/slides.pdf` and upload it to Canvas.
Use short bullets and a big code font. Say things in your own words; don't read the slides.

---

## 1. Fablemere Café
- A study timer shaped like a cozy café, built in Java Swing
- **For:** students who want to focus in short, set sessions
- **The problem:** studying is easier with a set amount of time and a small reward at the end
- Your name
- **Image:** the café window (`docs/images/screenshot.png`)

## 2. Features
- **A drink's size is how long you study:** Small = 25 min, Medium = 50 min, Large = 90 min
- Build an order: drinks, sizes, paid add-ons and quantity, with the total updating live
- Rejects bad orders, like an Extra Shot on caffeine-free cocoa or a quantity of 0
- Queue: brew timer, demo mode, find by number, filter by status, double-click to pause
- A receipt when the session is done, and study stats (sessions finished, stars earned)
- Menu tab to change prices and availability; everything is saved when the app closes
- **Image:** `docs/images/screenshot.png`
- **→ Switch to the live demo** (`docs/demo-script.md`)

## 3. How I built it (1/2)
**Sharp edges → rounded buttons**
- **Claude suggested:** skip rounded corners to save time
- **I changed:** I prefer the softer feel of rounded buttons, so I kept them
- **So now:** every button is a `RoundedButton`, and the Queue tab looks less cluttered

**The Matcha latte bug**
- **Claude built:** a name check that cared about capitals
- **I caught:** "Matcha latte" could be added when "Matcha Latte" was already on the menu. If it's the same drink, it shouldn't be added again.
- **So now:** names ignore capitals, and a test checks it

```java
for (MenuItem item : menu) {
    if (item.getName().equalsIgnoreCase(name)) {
        return item;
    }
}
return null;
```
*(Cafe.java, `findMenuItem`; highlight the `equalsIgnoreCase` line)*

## 4. How I built it (2/2)
**Pause instead of cancel**
- **Claude asked:** does "stop the timer" mean pause or cancel?
- **I chose:** pause. It would be easy to cancel as a student, but a pause lets me take a 5-minute break and come back.
- **So now:** double-clicking a brewing order pauses its timer, and double-clicking again resumes it. I tested it: the timer stopped and started again.

```java
public void tick() {
    if (!status.equals(PREPARING) || paused) {
        return;
    }
    secondsLeft--;
```
*(Order.java, `tick`: a paused order doesn't count down)*

## 5. Connecting it to class: `ArrayList`s inside `ArrayList`s
- When Maya adds a drink to her order, it goes into that order's own list, with however many drinks she bought.
- Storing each order on its own is useful for finding it later. If every single order were together, how would you find anything? It keeps the information separate.
- The total adds up each separate line's `getLinePrice()` from that order's own list, so only Maya's drinks count.

```java
public int getTotal() {
    int total = 0;
    for (OrderLine line : lines) {
        total = total + line.getLinePrice();
    }
    return total;
}
```
*(Order.java, `getTotal`)*
- **Image idea:** `Cafe.orders` → `Order.lines` → `OrderLine.addOnNames` as three nested boxes

## 6. What I learned
- **Programming:** I have always written my own code and understood how it works, but with Claude writing it, there was so much to understand.
- **Working with AI:** I learned to stop asking Claude *how* to do something and to tell it *what* to do instead.
- *(Optional, to say out loud: "If I had another week, I'd add a break treat for finishing a number of study minutes.")*

## 7. Questions?
- Fablemere Café ☕
- A simple slide to stay on during Q&A

---

## Appendix A1: My classes
Repo: https://github.com/lotsoflovebella/csc110-final-project

**Model (the rules live here, no Swing)**
- [`Cafe`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/Cafe.java): the manager. Owns every list (menu, sizes, add-ons, orders) and checks every rule.
- [`Order`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/Order.java): one order (a study session), with its lines, its status and its brew timer.
- [`OrderLine`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/OrderLine.java): one drink choice in an order. Its price and minutes are frozen when it's added.
- [`MenuItem`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/MenuItem.java): one drink on the menu (name, price, available, caffeine-free).
- [`Size`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/Size.java): one size. It sets the focus minutes and the extra price.
- [`AddOn`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/AddOn.java): one paid add-on, like Oat Milk.

**Save / load**
- [`CafeFileStore`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/CafeFileStore.java): saves the café to `|` text files in `data/` and loads it back.

**Window (Swing)**
- [`Main`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/Main.java): loads the café from `data/` and opens the window.
- [`CafeWindow`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/CafeWindow.java): the window with the tabs. It saves when it closes.
- [`OrderPanel`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/OrderPanel.java): Order tab, where you build and submit an order.
- [`QueuePanel`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/QueuePanel.java): Queue tab, with the brew timer, find, filter, pause and receipts.
- [`StatsPanel`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/StatsPanel.java): Stats tab, with finished sessions and total stars.
- [`MenuPanel`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/MenuPanel.java): Menu tab, where you edit drinks, sizes and add-ons.
- [`ReceiptDialog`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/ReceiptDialog.java): the receipt pop-up.
- [`CafeTheme`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/CafeTheme.java): the café colors and fonts, in one place.
- [`RoundedButton`](https://github.com/lotsoflovebella/csc110-final-project/blob/main/src/RoundedButton.java): a button with rounded corners.

## Appendix A2: My data
| Class | Key fields (type) | Saved or calculated? |
|---|---|---|
| `MenuItem` | name (`String`), basePrice (`int`), available (`boolean`), caffeineFree (`boolean`) | saved |
| `Size` | name (`String`), minutes (`int`), extraPrice (`int`) | saved |
| `AddOn` | name (`String`), price (`int`) | saved |
| `Order` | number (`int`), status (`String` constant), lines (`ArrayList<OrderLine>`) | saved |
| `OrderLine` | drinkName, sizeName (`String`), addOnNames (`ArrayList<String>`), quantity, unitPrice, minutes (`int`) | saved; the unit price is frozen when the line is added |
| calculated | line price (`getLinePrice`), order total (`getTotal`), focus time (`getFocusMinutes`), stats | never saved, always worked out |
| not saved | secondsLeft, paused | a brewing order reopens as **submitted** |

- Prices are whole stars (`int`), so there are no `double` rounding problems.
- Fields are separated by `|`. Names can't contain `|` or `,`.

Real lines from `data/orders.txt`:
```
ORDER|1|ready
LINE|1|Matcha Latte|Medium|Oat Milk|2|8|50
ORDER|4|submitted
LINE|4|Gingerbread Chai Latte|Small|Cinnamon Dust,Whipped Cream|1|7|25
LINE|4|Peppermint Hot Cocoa|Small|none|1|4|25
```
