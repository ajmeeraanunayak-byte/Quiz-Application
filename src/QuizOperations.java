import java.util.*;

/** Interface: what the quiz can do. */
public interface QuizOperations {
    Set<String> subjects();
    Map<String, Object> start(String name, String subject);
    Map<String, Object> submit(String session, Map<String, String> answers);
}
