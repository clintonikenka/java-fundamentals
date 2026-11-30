# Project 1: Number Guessing Game 🎮

The computer picks a secret number. You guess it. After each guess you get a hint: too high or too low. Fewer guesses is better!

## What you'll practice
- Reading what the user types with `Scanner`
- Making random numbers with `Random`
- Loops (`while`) and decisions (`if / else if / else`, `switch`)
- Splitting code into small methods that each do one job
- Handling bad input with `try / catch`

## How to run it

You need **Java 17 or newer**. Check by opening a terminal and typing:

```
java -version
```

If that fails, install a JDK from https://adoptium.net (pick the latest LTS version).

Then, from inside this folder:

```
java GuessingGame.java
```

That's it. Java 11+ can run a single `.java` file directly, without compiling first.

> Prefer the classic two-step way? `javac GuessingGame.java` creates `GuessingGame.class`, then `java GuessingGame` runs it.

## Example game

```
Choose a difficulty:
  1) Easy   (1 to 10)
  2) Medium (1 to 50)
  3) Hard   (1 to 100)
Your choice: 1

I'm thinking of a number between 1 and 10.
Your guess: 5
Too low. Go higher!
Your guess: 8
Too high. Go lower!
Your guess: 7
Correct! The number was 7.
You got it in 3 guesses.
New best score: 3 guesses!
Play again? (y/n): n
Thanks for playing. Goodbye!
```

## How the code is organized

| Method | Job |
|---|---|
| `main` | The game loop: pick difficulty, play, track best score, ask to replay |
| `chooseDifficulty` | Shows the menu and returns the top number (10, 50, or 100) |
| `playRound` | Picks the secret number and loops until you guess it |
| `readNumber` | Keeps asking until you type a valid number in range |
| `askYesNo` | Keeps asking until you type y or n |

Read the comments in `GuessingGame.java`; they explain the trickier lines.

## Your challenges (do them in order)
1. **Easy:** Add a guess limit (e.g. 5 guesses on Easy). If you run out, show the secret number and end the round.
2. **Easy:** Tell the player "very close!" when they're within 2 of the answer.
3. **Medium:** Add a 4th "Custom" difficulty where the player types their own maximum.
4. **Medium:** Track every guess in an `ArrayList<Integer>` and print them all at the end.
5. **Stretch:** Save the best score to a file (`best-score.txt`) using `java.nio.file.Files` so it is remembered after you close the game.
6. **Flip it:** Make the *computer* guess *your* number. (Hint: always guess the middle of the remaining range. That's called binary search!)

When you're done, move on to **Project 2: Unit Converter** in `../ROADMAP.md`.
