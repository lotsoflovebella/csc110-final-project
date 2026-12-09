# Final Write-up

## 1. My app
My app is a café where each drink has a different amount of time based on its size, so it can be used to study with the Pomodoro method. There is an Order screen where you pick your drinks and any extras, a Queue screen where you can interact with orders already submitted, a Menu screen where everything to do with the drinks can be managed, and a Stats screen where you can see how many stars you have from orders and how many orders have been completed. It's for me, and people like me who procrastinate: just starting something, even if it's only thirty minutes, can get you to get things done. It has to have aesthetics + functionality.

## 2. How I built it
- **Sharp edges:** Claude suggested skipping rounded corners to save time. I think there is a time and a place for rounded and non-rounded buttons, but I prefer the softer feel of rounded ones. I actually wish we could change all of the edges to reflect that, but alas, we cannot. I kept the rounded buttons.
- **Matcha latte bug:** I caught this because I have had issues with case sensitivity in my past coding experience. Regardless of what is typed, if it's the same drink, it should not be re-added. Now drink and add-on names ignore capitals.
- **Menu layout:** UI is very tricky. It's very psychological, and with so many things crammed against each other, it is very overwhelming for the user. Things need to be simple and intuitive, so now the Menu tab shows Drinks, Sizes, or Add-ons one at a time.

## 3. Connecting it to class
I think the `Cafe` class is the most important because it is the manager and gets the other classes to interact within it. The `ArrayList`s in `Cafe` are private, so the other classes have to go through its methods, and things can't be added without being checked first. This is called encapsulation.

## 4. What I learned
What surprised me most was that even though Claude tried to make me feel like I had a say in what it was doing, I still felt a bit out of control of the whole process.

## 5. What's next
I'd want to add a separate, more intentional window for the drink timer while it brews.
