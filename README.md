# Quiz Application (Java Collections Framework)

## Features
- Subjects: Java, Python, DBMS, Networks, OS, GK, Maths, Aptitude
- No repeated questions per name and subject
- Marks, correct answers and explanations after submitting
- Improvement over previous attempts

## Run (JDK 11 or newer)
    javac -d out src/*.java
    java -cp out Main
Run from this folder, then open http://localhost:8080.

## Collections
Map/LinkedHashMap (question bank), HashSet (asked questions), HashMap (sessions, history),
ArrayList (questions, scores), Collections.shuffle and Collections.max.

## Files
`src/` Java backend and interface, `web/` frontend, `questions.txt` question bank, `progress.tsv` saved progress.

## Notes
Users are identified by name only (no password). Maths and Aptitude questions are generated.
To add questions, follow the format on the first line of `questions.txt`.
