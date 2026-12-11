[README (2).md](https://github.com/user-attachments/files/36203518/README.2.md)
# Hackathon Management System

A Java desktop application for managing teams participating in a Malaysia national-level hackathon. The system reads team information from a CSV file and provides tools to view, search, sort, filter, edit, score, and remove teams through a graphical user interface.

The project was developed as part of the **6COM2013 – Software Architecture** coursework.

## Features

- **Team management:** View a table of registered university and college teams.
- **Search by team ID:** Find a team and display its full or short details.
- **Sorting:** Sort teams by ID, team name, overall score, category, institution, or team type.
- **Filtering:** Filter teams by type, category, and minimum overall score. Filters can be combined.
- **Score management:** Enter and update four judging criteria for a team, with a live overall-score preview.
- **Different scoring rules:** University and college teams use different overall-score calculations.
- **Edit team details:** Update a team's name, category, institution, state, and faculty or programme information.
- **Remove teams:** Remove a team from the list after confirmation.
- **Input validation:** Check team IDs and score ranges and handle invalid CSV data.
- **Report generation:** Generate a text report when the application is closed.

## Technologies and concepts

- Java
- Java Swing for the graphical user interface
- CSV file handling
- Object-Oriented Programming (OOP)
- Inheritance and polymorphism
- Model-View-Controller (MVC)
- Observer design pattern
- Exception handling and input validation
- Git version control

## Application structure

The source code is organised into three main packages:

```text
src/
└── hackathon/
    ├── controller/
    │   └── TeamController.java
    ├── io/
    │   ├── InvalidTeamDataException.java
    │   ├── ReportWriter.java
    │   └── TeamCsvReader.java
    ├── model/
    │   ├── CollegeTeam.java
    │   ├── ModelListener.java
    │   ├── Name.java
    │   ├── Participant.java
    │   ├── Team.java
    │   ├── TeamLeader.java
    │   ├── TeamList.java
    │   ├── TeamModel.java
    │   └── UniversityTeam.java
    ├── view/
    │   ├── DetailsPanel.java
    │   ├── MainWindow.java
    │   ├── ScorePanel.java
    │   └── TeamTablePanel.java
    ├── ErrorCheckDemo.java
    ├── TeamManager.java
    └── TeamTester.java

data/
├── HackathonTeams.csv
└── HackathonTeams_with_errors.csv
```

- **Model:** Stores team information and contains the team-management and scoring logic.
- **View:** Contains the Swing window and its three tabs: Teams, Scores, and Details and edit.
- **Controller:** Connects the model and views, handles user actions, and updates the interface.
- **Input/output classes:** Read team records from CSV and write the generated text report.

## Scoring rules

Each team has four scores, each ranging from **0 to 5**:

1. Creativity
2. Technical implementation
3. Teamwork
4. Presentation

The overall score depends on the team type:

| Team type | Calculation |
|---|---|
| University team | Weighted average: creativity 25%, technical implementation 35%, teamwork 20%, presentation 20% |
| College team | Average of the best three scores out of the four criteria |

The different calculations are implemented in the `UniversityTeam` and `CollegeTeam` subclasses.

## Getting started

### Requirements

- Java Development Kit (JDK) installed.
- A terminal or command prompt.
- The project folder downloaded or cloned to your computer.

Check that Java is installed:

```bash
java -version
javac -version
```

### 1. Clone the repository

```bash
git clone https://github.com/YOUR-USERNAME/Hackathon-Management-System.git
```

Replace `YOUR-USERNAME` with your GitHub username.

### 2. Open the project folder

Open a terminal in the folder containing the `src` and `data` directories.

**Important:** Run the application from the project root folder because the default CSV file path is `data/HackathonTeams.csv`.

### 3. Compile the Java files

**Windows PowerShell:**

```powershell
New-Item -ItemType Directory -Force out
javac -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
```

**macOS / Linux:**

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

### 4. Run the application

```bash
java -cp out hackathon.TeamManager
```

The program loads the default CSV data, produces its initial report, allows team ID lookups in the terminal, and then opens the graphical interface.

You can also provide a different CSV file path as a command-line argument:

```bash
java -cp out hackathon.TeamManager data/HackathonTeams_with_errors.csv
```

This second command is useful for demonstrating how the CSV reader handles invalid data.

## Testing and demonstrations

The project includes two standalone test/demo classes:

- `hackathon.TeamTester` – checks team creation, getters and setters, score validation, and the different scoring calculations.
- `hackathon.ErrorCheckDemo` – demonstrates CSV input validation using the CSV file containing deliberate errors.

After compiling the project, run either class from the project root:

```bash
java -cp out hackathon.TeamTester
java -cp out hackathon.ErrorCheckDemo
```

The project report records 19 scripted checks of the manager and GUI, all of which passed during the reported testing.

## Important notes and limitations

- Changes made through the graphical interface are held in memory. They are **not written back to the original CSV file**.
- The text report is generated when the application is closed.
- The CSV reader does not support commas inside an individual field.
- The application uses a relative data-file path, so it should be launched from the project root folder.
- The application is a desktop Java Swing program; it is not a web or mobile application.

## Project documentation

The submitted project report is available in the repository as `SCSJ2400312.Boudebza_Project.pdf`, if you choose to include it.

## Author

**Meriem Boudebza**
BSc Computer Science (AI), SEGi University / University of Hertfordshire
Bachelor of Computer Science  
SEGi University & Colleges

---

*This project was developed for academic coursework in Software Architecture.*
