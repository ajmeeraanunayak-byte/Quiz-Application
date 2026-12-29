# Quiz Application (Java Collections Framework)

# Quiz Application

## About the Project
Quiz Application is a simple interactive quiz system developed using Java. It allows users to select different subjects and answer multiple-choice questions.

## Subjects Available
The application includes 14 subjects:

1. Java
2. Python
3. DBMS
4. Computer Networks
5. Operating Systems
6. General Knowledge
7. Mathematics
8. Physics
9. Chemistry
10. English
11. History
12. Geography
13. Biology
14. Current Affairs

## Features
- 14 different subjects.
- Multiple-choice questions.
- Four options for each question.
- Correct answers and explanations.
- Easy-to-use interface.
- Questions stored in a text file.

## Technologies Used
- Java
- HTML
- CSS
- Java Collections Framework

## Project Structure
- `src/` – Java source files.
- `web/` – Web interface.
- `questions.txt` – Quiz questions and answers.
- `README.md` – Project documentation.

## How to Run

1. Install Java JDK.
2. Open the project folder in VS Code.
3. Open the terminal.
4. Compile the Java files:

```powershell
javac -d out (Get-ChildItem .\src -Filter *.java | ForEach-Object FullName)
```

5. Run the application:

```powershell
java -cp out Main
```

6. Open your browser and visit:

`http://localhost:8080`

## Conclusion
The Quiz Application provides an interactive platform for practicing multiple-choice questions across different subjects. It helps users improve their knowledge through quizzes.