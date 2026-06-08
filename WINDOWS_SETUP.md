# Windows Setup Guide - Student Management System

## Quick Start (3 Steps)

### Step 1: Extract the ZIP
Right-click `java-student-management.zip` → **Extract All...** → Choose a folder like `C:\Projects\` or your Desktop.

You should see this folder structure:
```
java-student-management/
├── src/
│   └── com/
│       └── edutrack/
│           ├── App.java
│           ├── data/
│           │   └── DataStore.java
│           ├── models/
│           │   ├── Course.java
│           │   ├── Grade.java
│           │   └── Student.java
│           ├── ui/
│           │   ├── AttendancePanel.java
│           │   ├── CoursesPanel.java
│           │   ├── DashboardPanel.java
│           │   ├── GradesPanel.java
│           │   ├── LoginPanel.java
│           │   ├── MainFrame.java
│           │   ├── ReportsPanel.java
│           │   └── StudentsPanel.java
│           └── utils/
│               └── UIUtils.java
├── compile.bat          <-- DOUBLE-CLICK THIS
├── compile.ps1
├── compile.sh
└── README.md
```

> **IMPORTANT:** If you see `java-student-management` inside another `java-student-management` folder, go UP one level.

### Step 2: Compile
**Option A - Double-click:** Just double-click `compile.bat`

**Option B - PowerShell:**
```powershell
cd C:\Path\To\java-student-management
.\compile.ps1
```

**Option C - Manual commands:**
```powershell
cd C:\Path\To\java-student-management
mkdir bin
javac -d bin src\com\edutrack\models\*.java src\com\edutrack\data\*.java src\com\edutrack\utils\*.java src\com\edutrack\ui\*.java src\com\edutrack\App.java
```

### Step 3: Run
```powershell
java -cp bin com.edutrack.App
```

---

## VS Code Setup (Recommended)

1. **Install Java Extension Pack**
   - Open VS Code → Extensions (Ctrl+Shift+X)
   - Search **"Extension Pack for Java"** → Install

2. **Open Project**
   - File → Open Folder → Select `java-student-management`

3. **Run**
   - Open `src/com/edutrack/App.java`
   - Click the **Run** button (▶) in the top right
   - Or press **F5**

---

## Troubleshooting

### "javac is not recognized"
Install JDK from https://adoptium.net/ or https://www.oracle.com/java/technologies/downloads/

### "package com.edutrack.ui does not exist"
Your folder structure is wrong. Make sure `App.java` is at:
```
src/com/edutrack/App.java
```
And `LoginPanel.java` is at:
```
src/com/edutrack/ui/LoginPanel.java
```

### "cannot find symbol: class LoginPanel"
You need to compile ALL files together, not just App.java. Use `compile.bat` or the manual command that includes all `*.java` files.

### Icons show as boxes (□□□)
This is normal on Windows without FontAwesome. The UI still works perfectly.

---

## Demo Login
- **Email:** `admin@edutrack.com`
- **Password:** `admin123`
