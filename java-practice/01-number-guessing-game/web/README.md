# Number Guessing Game: Web Version 🌐

The same game as `../GuessingGame.java`, played in your browser. It uses only Java's built-in HTTP server (`com.sun.net.httpserver`), so there's no framework or build tool.

## How to run it

From inside this folder (needs Java 17+):

```
java GuessingGameWeb.java
```

Then open http://localhost:8080 in your browser. Press `Ctrl+C` in the terminal to stop the server.

## How it works

1. **The server.** `main` creates an `HttpServer` on port 8080 and links three URL paths to methods:
   | Path | Method | What it does |
   |---|---|---|
   | `GET /` | `handleHome` | Builds the HTML page for your current game |
   | `POST /new` | `handleNewGame` | Starts a game with the difficulty button you clicked |
   | `POST /guess` | `handleGuess` | Checks the number you typed |
2. **The game logic** lives in the `Game` class. It has no HTML in it, the same rules as the console version: a secret number, a list of guesses, and a `guess(int)` method that sets "too high", "too low" or "correct".
3. **Remembering you.** HTTP forgets everything between requests. So the first time you visit, the server gives your browser a cookie with a random id (a `UUID`), and keeps your `Player` (current game and best score) in a `Map` under that id.
4. **Forms.** The HTML page has normal `<form method="post">` elements. When you submit, the browser sends text like `guess=42`, and `readForm` turns that into a `Map`.
5. **Post/Redirect/Get.** After every POST the server answers with a redirect (`303`) back to `/`. That way, refreshing the page doesn't submit your guess twice.
6. **Input validation** works like the console version: `Integer.parseInt` in a `try/catch`, plus a range check.

Note: games are kept in memory, so restarting the server forgets them.
