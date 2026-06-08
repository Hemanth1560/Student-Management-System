# Student Management System (Java Swing)

A fully functional desktop Student Management System built with **Java Swing** featuring a modern flat UI.

## Features

- **Login System** - Secure login with demo credentials
- **Dashboard** - Live statistics cards and recent students table
- **Students** - Full CRUD (Create, Read, Update, Delete) with search
- **Courses** - Full CRUD with enrolled student counts
- **Attendance** - Monthly calendar view with color-coded status
- **Grades** - Add grades with auto letter-grade calculation
- **Reports** - Performance analytics with bar charts

## Demo Credentials

- **Email:** `admin@edutrack.com`
- **Password:** `admin123`

## How to Run

### Option 1: VS Code Terminal

Open terminal in VS Code (`Ctrl + ~`) and run:

```bash
cd java-student-management
bash compile.sh
java -cp bin com.edutrack.App
```

Or manually:

```bash
cd java-student-management
mkdir -p bin
javac -d bin src/com/edutrack/models/*.java src/com/edutrack/data/*.java src/com/edutrack/utils/*.java src/com/edutrack/ui/*.java src/com/edutrack/App.java
java -cp bin com.edutrack.App
```

### Option 2: Command Line (Any Terminal)

```bash
cd java-student-management
bash compile.sh
java -cp bin com.edutrack.App
```

### Option 3: IDE (IntelliJ / Eclipse / NetBeans)

1. Open the `java-student-management` folder as a project
2. Set `src` as the source root
3. Run `com.edutrack.App`

## Project Structure

```
java-student-management/
├── src/
│   └── com/edutrack/
│       ├── App.java                    # Main entry point
│       ├── models/
│       │   ├── Student.java
│       │   ├── Course.java
│       │   └── Grade.java
│       ├── data/
│       │   └── DataStore.java          # In-memory database with demo data
│       ├── utils/
│       │   └── UIUtils.java            # Colors, styling helpers
│       └── ui/
│           ├── LoginPanel.java
│           ├── MainFrame.java          # Sidebar + CardLayout
│           ├── DashboardPanel.java
│           ├── StudentsPanel.java
│           ├── CoursesPanel.java
│           ├── AttendancePanel.java
│           ├── GradesPanel.java
│           └── ReportsPanel.java
├── bin/                                # Compiled .class files
├── compile.sh
└── README.md
```

## Requirements

- Java 8 or higher (JDK)
- No external libraries needed - uses only standard Java Swing

## Notes

- All data is stored in-memory (resets when app closes)
- Demo data is auto-populated on first run
- Modern flat UI with purple/blue gradient theme
- Responsive layout with proper spacing and shadows
