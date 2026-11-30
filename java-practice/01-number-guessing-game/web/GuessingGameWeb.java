import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Number Guessing Game, web version.
 *
 * Uses only Java's built-in HTTP server (no frameworks).
 * Run it with:   java GuessingGameWeb.java
 * Then open:     http://localhost:8080
 */
public class GuessingGameWeb {

    private static final int PORT = 8080;
    private static final Random RANDOM = new Random();

    /**
     * Each browser gets its own Player, found by a cookie called "player".
     * ConcurrentHashMap is a HashMap that is safe when several requests arrive at the same time.
     */
    private static final Map<String, Player> PLAYERS = new ConcurrentHashMap<>();

    // ---------------------------------------------------------------
    // The game logic. Notice it knows nothing about HTML or the web.
    // ---------------------------------------------------------------

    /** One round of the game. */
    static class Game {
        final int maxNumber;
        final int secret;
        final List<Integer> guesses = new ArrayList<>();
        boolean won = false;
        String message;

        Game(int maxNumber) {
            this.maxNumber = maxNumber;
            this.secret = RANDOM.nextInt(maxNumber) + 1; // 1..maxNumber
            this.message = "I'm thinking of a number between 1 and " + maxNumber + ".";
        }

        /** Checks a guess and updates the message. */
        void guess(int number) {
            if (won) {
                return;
            }
            guesses.add(number);
            if (number < secret) {
                message = number + " is too low. Go higher!";
            } else if (number > secret) {
                message = number + " is too high. Go lower!";
            } else {
                won = true;
                message = "Correct! The number was " + secret + ". You got it in "
                        + guesses.size() + (guesses.size() == 1 ? " guess." : " guesses.");
            }
        }
    }

    /** Everything we remember about one browser: the current game and the best score. */
    static class Player {
        Game game;                 // null means "no game started yet"
        int bestScore = 0;         // 0 means "no score yet"
    }

    // ---------------------------------------------------------------
    // The web part: start the server and answer requests.
    // ---------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Each "context" is a URL path, paired with the method that handles it.
        server.createContext("/", GuessingGameWeb::handleHome);
        server.createContext("/new", GuessingGameWeb::handleNewGame);
        server.createContext("/guess", GuessingGameWeb::handleGuess);

        server.start();
        System.out.println("Guessing Game running at http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop.");
    }

    /** GET / : shows the page for this player's current state. */
    private static void handleHome(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestURI().getPath().equals("/")) {
            sendHtml(exchange, 404, page("<p>Page not found. <a href=\"/\">Go home</a></p>"));
            return;
        }
        Player player = getOrCreatePlayer(exchange);
        sendHtml(exchange, 200, page(renderGame(player)));
    }

    /** POST /new : starts a new game with the chosen difficulty. */
    private static void handleNewGame(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            redirectHome(exchange);
            return;
        }
        Player player = getOrCreatePlayer(exchange);
        Map<String, String> form = readForm(exchange);

        int maxNumber = switch (form.getOrDefault("difficulty", "")) {
            case "easy" -> 10;
            case "medium" -> 50;
            default -> 100;
        };
        player.game = new Game(maxNumber);
        redirectHome(exchange);
    }

    /** POST /guess : checks the number the player typed. */
    private static void handleGuess(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            redirectHome(exchange);
            return;
        }
        Player player = getOrCreatePlayer(exchange);
        Game game = player.game;
        if (game == null || game.won) {
            redirectHome(exchange);
            return;
        }

        String text = readForm(exchange).getOrDefault("guess", "").trim();
        try {
            int number = Integer.parseInt(text);
            if (number < 1 || number > game.maxNumber) {
                game.message = "Please enter a number from 1 to " + game.maxNumber + ".";
            } else {
                game.guess(number);
                if (game.won && (player.bestScore == 0 || game.guesses.size() < player.bestScore)) {
                    player.bestScore = game.guesses.size();
                    game.message += " New best score!";
                }
            }
        } catch (NumberFormatException e) {
            game.message = "That's not a whole number. Try again.";
        }

        // "Post/Redirect/Get": after a POST, send the browser back to "/" so refreshing
        // the page doesn't submit the same guess again.
        redirectHome(exchange);
    }

    // ---------------------------------------------------------------
    // Building the HTML.
    // ---------------------------------------------------------------

    private static String renderGame(Player player) {
        StringBuilder html = new StringBuilder();
        Game game = player.game;

        if (player.bestScore > 0) {
            html.append("<p class=\"best\">Best score: ").append(player.bestScore).append(" guesses</p>");
        }

        if (game != null) {
            html.append("<p class=\"message\">").append(escape(game.message)).append("</p>");

            if (!game.won) {
                html.append("""
                        <form method="post" action="/guess">
                          <input name="guess" type="number" min="1" max="%d" autofocus required>
                          <button>Guess</button>
                        </form>
                        """.formatted(game.maxNumber));
            }

            if (!game.guesses.isEmpty()) {
                html.append("<p>Your guesses: ").append(game.guesses).append("</p>");
            }
        }

        if (game == null || game.won) {
            html.append("""
                    <form method="post" action="/new">
                      <p>%s</p>
                      <button name="difficulty" value="easy">Easy (1 to 10)</button>
                      <button name="difficulty" value="medium">Medium (1 to 50)</button>
                      <button name="difficulty" value="hard">Hard (1 to 100)</button>
                    </form>
                    """.formatted(game == null ? "Choose a difficulty to start:" : "Play again?"));
        }
        return html.toString();
    }

    /** Wraps the body in a full HTML page with a little CSS. */
    private static String page(String body) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Guessing Game</title>
                  <style>
                    body { font-family: system-ui, sans-serif; max-width: 480px; margin: 3rem auto; padding: 0 1rem; }
                    h1 { font-size: 1.6rem; }
                    .message { font-size: 1.2rem; font-weight: 600; }
                    .best { color: #555; }
                    input { font-size: 1.1rem; width: 6rem; padding: .3rem; }
                    button { font-size: 1rem; padding: .4rem .8rem; margin: .2rem; cursor: pointer; }
                  </style>
                </head>
                <body>
                  <h1>🎯 Number Guessing Game</h1>
                  %s
                </body>
                </html>
                """.formatted(body);
    }

    // ---------------------------------------------------------------
    // Small helpers for HTTP: cookies, forms, responses.
    // ---------------------------------------------------------------

    /** Finds this browser's Player using the "player" cookie, or creates a new one. */
    private static Player getOrCreatePlayer(HttpExchange exchange) {
        String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookieHeader != null) {
            for (String part : cookieHeader.split(";")) {
                String[] pair = part.trim().split("=", 2);
                if (pair.length == 2 && pair[0].equals("player") && PLAYERS.containsKey(pair[1])) {
                    return PLAYERS.get(pair[1]);
                }
            }
        }
        String id = UUID.randomUUID().toString();
        Player player = new Player();
        PLAYERS.put(id, player);
        exchange.getResponseHeaders().add("Set-Cookie", "player=" + id + "; Path=/; HttpOnly; SameSite=Lax");
        return player;
    }

    /** Reads a submitted form body like "guess=42" into a map. */
    private static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> form = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                form.put(URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8),
                         URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8));
            }
        }
        return form;
    }

    private static void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static void redirectHome(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Location", "/");
        exchange.sendResponseHeaders(303, -1); // 303 = "See Other", -1 = no body
        exchange.close();
    }

    /** Makes text safe to put inside HTML (so "<" can't become a tag). */
    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
