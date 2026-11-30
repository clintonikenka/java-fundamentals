# Java Practice Roadmap

Fourteen projects, easiest first. Each one adds a few new ideas on top of the last. Don't rush: finishing a project and then doing its stretch goal teaches more than starting three new ones.

Legend: 🖥️ CLI script · 🎮 game · 🌐 web app

---

## Level 1: Foundations

### 1. Number Guessing Game 🎮 (starter code included)
- **Goal:** The computer picks a secret number; you guess until you get it, with "higher/lower" hints.
- **Concepts:** `Scanner` input, `Random`, `while` loops, `if/else`, methods, input validation with `try/catch`.
- **Stretch:** Save the best score to a file so it survives between runs.

### 2. Unit Converter 🖥️
- **Goal:** A menu-driven tool that converts temperatures, distances, and weights.
- **Concepts:** `switch` statements, `double` math and rounding, `String.format`, splitting code into small methods.
- **Stretch:** Accept command-line arguments, e.g. `java Converter.java 100 km mi`, and skip the menu.

### 3. To-Do List 🖥️
- **Goal:** Add, list, complete, and delete tasks, saved to a text file.
- **Concepts:** `ArrayList`, reading/writing files with `java.nio.file.Files`, a simple `Task` class.
- **Stretch:** Add due dates with `LocalDate` and sort tasks by date.

### 4. Hangman 🎮
- **Goal:** Guess a hidden word one letter at a time before the drawing is finished.
- **Concepts:** `char` and `String` methods, `StringBuilder`, `Set` to track guesses, loading a word list from a file.
- **Stretch:** Add categories and difficulty (short words vs. long words), plus ASCII-art stages.

## Level 2: Object-Oriented Thinking

### 5. Bank Account Simulator 🖥️
- **Goal:** Create accounts, deposit, withdraw, transfer, and view history.
- **Concepts:** classes and encapsulation, constructors, inheritance (`SavingsAccount extends Account`), custom exceptions like `InsufficientFundsException`.
- **Stretch:** Use `BigDecimal` for money and add monthly interest.

### 6. Text File Analyzer 🖥️
- **Goal:** Point it at a `.txt` file and get word count, top 10 words, longest line, and reading time.
- **Concepts:** `HashMap`, sorting with `Comparator`, the Streams API, `main(String[] args)`.
- **Stretch:** Analyze a whole folder of files and output a CSV report.

### 7. Tic-Tac-Toe with a Computer Opponent 🎮
- **Goal:** Play against the computer in the terminal.
- **Concepts:** 2D arrays, game-loop design, win detection, separating game logic from display.
- **Stretch:** Make the computer unbeatable with the minimax algorithm (your first recursion workout).

### 8. Library Management System 🖥️
- **Goal:** Manage books, members, and loans with search and overdue checks.
- **Concepts:** interfaces, `enum`, `record`, collections working together, **your first build tool (Maven or Gradle)** and **your first unit tests (JUnit 5)**.
- **Stretch:** Store data in SQLite through JDBC instead of memory.

## Level 3: Real-World Tools

### 9. Snake 🎮
- **Goal:** A classic snake game in a desktop window.
- **Concepts:** Swing (`JFrame`, `JPanel`, `paintComponent`), key listeners, `javax.swing.Timer`, collision detection.
- **Stretch:** Add levels that speed up, obstacles, and a high-score table.

### 10. Weather CLI 🖥️
- **Goal:** `java -jar weather.jar Lagos` prints the current weather and a 3-day forecast.
- **Concepts:** `java.net.http.HttpClient`, JSON parsing with Jackson, records, handling network errors. (Open-Meteo is a free API with no key needed.)
- **Stretch:** Cache results in a local file for 10 minutes so repeated runs are instant.

### 11. Chat Server 🖥️
- **Goal:** A server many terminal clients can connect to and chat in real time.
- **Concepts:** sockets, threads, `ExecutorService`, thread-safe collections, a simple text protocol.
- **Stretch:** Add private messages (`/msg name hi`) and chat rooms.

## Level 4: Web Apps with Spring Boot

### 12. Notes REST API 🌐
- **Goal:** A backend with endpoints to create, read, update, and delete notes.
- **Concepts:** Spring Boot, `@RestController`, Spring Data JPA, H2 database, validation, testing endpoints with Postman or `curl`.
- **Stretch:** Add search, pagination, and integration tests with `@SpringBootTest`.

### 13. Expense Tracker Web App 🌐
- **Goal:** A website where you log expenses, filter by month and category, and see totals.
- **Concepts:** Thymeleaf templates, forms, PostgreSQL, Spring Security login, layered design (controller, service, repository).
- **Stretch:** Add charts (Chart.js) and CSV export.

### 14. Capstone: Multiplayer Quiz Game 🌐🎮
- **Goal:** Players join a room in the browser and race to answer questions live.
- **Concepts:** WebSockets (Spring STOMP), game state on the server, a small JavaScript front end, Docker, deploying to a host like Render or Fly.io.
- **Stretch:** Add GitHub Actions CI that runs your tests on every push.

---

## Tips for getting the most out of this
1. **Type the code, don't paste it.** Your fingers learn syntax faster than your eyes.
2. **Use Git from project 1.** Commit after every small win.
3. **Break it on purpose.** Change things and see what errors appear.
4. **Read one other person's solution** after you finish each project, and note one idea to steal.
