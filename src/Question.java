import java.util.*;

public class Question {
    final String text, correct, explanation;
    final List<String> options;

    Question(String text, String correct, List<String> wrong, String explanation) {
        this.text = text;
        this.correct = correct;
        this.explanation = explanation;
        this.options = new ArrayList<>(wrong);
        options.add(correct);
        Collections.shuffle(options);
    }
}
