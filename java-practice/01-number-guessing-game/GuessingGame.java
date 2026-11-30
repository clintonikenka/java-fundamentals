import java.util.Random;
import java.util.Scanner;

/**
 * Number Guessing Game
 *
 * The computer picks a secret number and you try to guess it.
 * After each guess you get a hint: "higher" or "lower".
 *
 * Run it with:   java GuessingGame.java
 */
public class GuessingGame {

    // "static final" means these values never change. Naming them in CAPS is a Java convention.
    private static final Scanner INPUT = new Scanner(System.in);
    private static final Random RANDOM = new Random();

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("   Welcome to the Guessing Game!  ");
        System.out.println("=================================");

        boolean keepPlaying = true;
        int bestScore = Integer.MAX_VALUE; // fewest guesses so far (MAX_VALUE means "no score yet")

        while (keepPlaying) {
            int maxNumber = chooseDifficulty();
            int guessesTaken = playRound(maxNumber);

            if (guessesTaken < bestScore) {
                bestScore = guessesTaken;
                System.out.println("New best score: " + bestScore + " guesses!");
            } else {
                System.out.println("Your best score is still " + bestScore + " guesses.");
            }

            keepPlaying = askYesNo("Play again? (y/n): ");
        }

        System.out.println("Thanks for playing. Goodbye!");
    }

    /** Asks the player to pick a difficulty and returns the highest possible secret number. */
    private static int chooseDifficulty() {
        System.out.println();
        System.out.println("Choose a difficulty:");
        System.out.println("  1) Easy   (1 to 10)");
        System.out.println("  2) Medium (1 to 50)");
        System.out.println("  3) Hard   (1 to 100)");

        int choice = readNumber("Your choice: ", 1, 3);

        // A "switch expression" (Java 14+) picks a value based on the choice.
        return switch (choice) {
            case 1 -> 10;
            case 2 -> 50;
            default -> 100;
        };
    }

    /** Plays one round and returns how many guesses it took. */
    private static int playRound(int maxNumber) {
        int secret = RANDOM.nextInt(maxNumber) + 1; // nextInt(10) gives 0..9, so add 1 to get 1..10
        int guesses = 0;

        System.out.println();
        System.out.println("I'm thinking of a number between 1 and " + maxNumber + ".");

        while (true) {
            int guess = readNumber("Your guess: ", 1, maxNumber);
            guesses++;

            if (guess < secret) {
                System.out.println("Too low. Go higher!");
            } else if (guess > secret) {
                System.out.println("Too high. Go lower!");
            } else {
                System.out.println("Correct! The number was " + secret + ".");
                System.out.println("You got it in " + guesses + (guesses == 1 ? " guess." : " guesses."));
                return guesses;
            }
        }
    }

    /**
     * Keeps asking until the player types a whole number between min and max.
     * This is called "input validation": never trust what the user types!
     */
    private static int readNumber(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = INPUT.nextLine().trim();

            try {
                int number = Integer.parseInt(line);
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                // parseInt throws this exception when the text isn't a whole number, like "abc".
                System.out.println("\"" + line + "\" is not a whole number. Try again.");
            }
        }
    }

    /** Asks a yes/no question and returns true for yes. */
    private static boolean askYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = INPUT.nextLine().trim().toLowerCase();

            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }
}
