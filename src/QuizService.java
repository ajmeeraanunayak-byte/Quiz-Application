import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class QuizService implements QuizOperations {
    private static final int SIZE = 5;
    private static class Attempt {
        String user, subject;
        List<Question> questions;
    }
    private final Map<String, List<Question>> bank = new LinkedHashMap<>(); // subject -> questions
    private final Map<String, Set<String>> seen = new HashMap<>();          // user+subject -> asked
    private final Map<String, List<Integer>> history = new HashMap<>();     // user+subject -> percents
    private final Map<String, Attempt> active = new HashMap<>();            // session -> quiz
    private final Path log = Paths.get("progress.tsv");
    private final Random random = new Random();

    public QuizService() throws IOException {
        for (String line : Files.readAllLines(Paths.get("questions.txt"), StandardCharsets.UTF_8)) {
            if (line.startsWith("#") || line.isBlank()) continue;
            String[] p = line.split("\\|");
            if (p.length != 7) throw new IOException("Bad question line: " + line);
            bank.computeIfAbsent(p[0], k -> new ArrayList<>())
                .add(new Question(p[1], p[2], List.of(p[3], p[4], p[5]), p[6]));
        }
        bank.put("Maths", null);    // generated
        bank.put("Aptitude", null); // generated
        if (Files.exists(log))
            for (String line : Files.readAllLines(log, StandardCharsets.UTF_8)) {
                String[] p = line.split("\t");
                if (p[0].equals("Q")) seen.computeIfAbsent(p[1], k -> new HashSet<>()).add(p[2]);
                else history.computeIfAbsent(p[1], k -> new ArrayList<>()).add(Integer.parseInt(p[2]));
            }
    }

    public Set<String> subjects() { return bank.keySet(); }

    private void record(String type, String key, String value) {
        try {
            Files.writeString(log, type + "\t" + key + "\t" + value + "\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Question generate(String subject) {
        int a = 2 + random.nextInt(48), b = 2 + random.nextInt(18);
        String text, why;
        int answer;
        if (subject.equals("Maths")) {
            answer = a * b + a;
            text = "What is " + a + " x " + b + " + " + a + "?";
            why = "Multiply first: " + a + " x " + b + " = " + a * b + ", then add " + a + ".";
        } else {
            int speed = a + 20;
            answer = speed * b;
            text = "A car travels at " + speed + " km/h for " + b + " hours. What distance does it cover in km?";
            why = "Distance = speed x time = " + speed + " x " + b + " = " + answer + ".";
        }
        return new Question(text, "" + answer,
                List.of("" + (answer + b), "" + (answer - b), "" + (answer + 10 * b)), why);
    }

    public synchronized Map<String, Object> start(String name, String subject) {
        if (name == null || !name.trim().matches("[\\p{L} ]{2,30}"))
            throw new IllegalArgumentException("Enter a name of 2 to 30 letters");
        if (!bank.containsKey(subject)) throw new IllegalArgumentException("Choose a subject");
        String user = name.trim().toLowerCase() + "/" + subject;
        Set<String> used = seen.computeIfAbsent(user, k -> new HashSet<>());
        List<Question> picked = new ArrayList<>();
        if (bank.get(subject) == null) {
            Set<String> now = new HashSet<>(used);
            while (picked.size() < SIZE) {
                Question q = generate(subject);
                if (now.add(q.text)) picked.add(q);
            }
        } else {
            for (Question q : bank.get(subject)) if (!used.contains(q.text)) picked.add(q);
            Collections.shuffle(picked);
            if (picked.isEmpty())
                throw new IllegalArgumentException("You finished all " + subject + " questions. Add more in questions.txt");
            picked = new ArrayList<>(picked.subList(0, Math.min(SIZE, picked.size())));
        }
        List<Object> list = new ArrayList<>();
        for (Question q : picked) {
            used.add(q.text);
            record("Q", user, q.text);
            list.add(Map.of("text", q.text, "options", q.options));
        }
        Attempt attempt = new Attempt();
        attempt.user = user;
        attempt.questions = picked;
        String session = UUID.randomUUID().toString();
        active.put(session, attempt);
        return Map.of("session", session, "questions", list);
    }

    public synchronized Map<String, Object> submit(String session, Map<String, String> answers) {
        Attempt attempt = active.get(session);
        if (attempt == null) throw new IllegalArgumentException("Quiz not found. Start again");
        List<Object> review = new ArrayList<>();
        int score = 0, total = attempt.questions.size();
        for (int i = 0; i < total; i++) {
            if (!answers.containsKey("q" + i)) throw new IllegalArgumentException("Answer all questions");
        }
        for (int i = 0; i < total; i++) {
            Question q = attempt.questions.get(i);
            String yours = answers.get("q" + i);
            boolean ok = q.correct.equals(yours);
            if (ok) score++;
            review.add(Map.of("question", q.text, "yours", yours, "correct", q.correct,
                    "explanation", q.explanation, "ok", ok));
        }
        active.remove(session);
        int percent = score * 100 / total;
        List<Integer> past = history.computeIfAbsent(attempt.user, k -> new ArrayList<>());
        String change = "First attempt in this subject.";
        if (!past.isEmpty()) {
            int diff = percent - past.get(past.size() - 1);
            change = diff > 0 ? "Improved by " + diff + "% from your last attempt"
                    : diff < 0 ? "Down " + -diff + "% from your last attempt" : "Same as your last attempt";
        }
        past.add(percent);
        record("S", attempt.user, "" + percent);
        return Map.of("score", score, "total", total, "percent", percent, "change", change,
                "best", Collections.max(past), "history", past, "review", review);
    }
}
