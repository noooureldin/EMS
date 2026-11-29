# EMS Lab 7 — Team Guide

> **Internal team guide (`docs/TEAM-GUIDE.md`). This is NOT the submission README.**
> It explains how this repo works, how to set up and test locally, how to push, and exactly what each person builds (class by class, method by method).
> The class diagram in `docs/` is the contract. If this file and the diagram disagree, tell the lead and fix both.

---

## Table of contents

1. [The repo at a glance](#1-the-repo-at-a-glance)
2. [Quick start (5 minutes)](#2-quick-start-5-minutes)
3. [Local setup in any IDE](#3-local-setup-in-any-ide)
4. [Daily workflow: pull, work, test, commit, push](#4-daily-workflow)
5. [How to test your work before pushing](#5-how-to-test-your-work-before-pushing)
6. [Architecture and ground rules](#6-architecture-and-ground-rules)
7. [Contract decisions (read before coding)](#7-contract-decisions-read-before-coding)
8. [Team split and build order](#8-team-split-and-build-order)
9. [Shared reference: validation rules, messages, file format](#9-shared-reference)
10. [Person 1 — model, validation, file storage](#10-person-1--model-validation-file-storage)
11. [Person 2 — EmployeeManager and the employee form](#11-person-2--employeemanager-and-the-employee-form)
12. [Person 3 — main window, view and search/update](#12-person-3--main-window-view-and-searchupdate)
13. [Person 4 — theme, login, departments, Main](#13-person-4--theme-login-departments-main)
14. [Integration checklist](#14-integration-checklist)
15. [Lab requirements to code map](#15-lab-requirements-to-code-map)
16. [For quick preparation: questions we must be able to answer](#16-for-quick-preparation-questions-we-must-be-able-to-answer)
17. [Git troubleshooting](#17-git-troubleshooting)

---

## 1. The repo at a glance

```
ems-lab7/
├── src/ems/
│   ├── model/      Employee, FullTimeEmployee, PartTimeEmployee, Department, EmployeeType
│   ├── service/    EmployeeManager, DepartmentManager, AuthService, Validator, ValidationException
│   ├── storage/    FileHandler, DataStorageException
│   └── gui/        Main, Theme, Refreshable, LoginFrame, MainFrame, DashboardPanel,
│                   AddEmployeePanel, EmployeeFormPanel, SearchUpdatePanel,
│                   ViewEmployeesPanel, DepartmentPanel
├── data/           Runtime CSV files (created by the app on first run). Git-ignored.
├── docs/           TEAM-GUIDE.md (this file), class diagram, screenshots
├── scripts/        run.sh (compile + run on Mac/Linux/Git Bash), setup.sh
├── .github/        CI: compiles every push and shows a green check or red X
├── .gitignore      Keeps build output, IDE files and data CSVs out of Git
├── CONTRIBUTING.md Short Git cheat sheet
└── README.md       Short landing page that links to docs/TEAM-GUIDE.md
```

| Thing | What it is for |
|---|---|
| **Issues (21)** | One per class group. Each has an owner label (`owner:p1`..`p4`) and a milestone. Use them as your checklist. |
| **Project board** | `EMS Lab 7`. Move your card Todo → In progress → In review → Done. |
| **Milestones** | M0 Contract freeze, M1 Parallel build, M2 Integration, M3 Submission. |
| **CI (green check)** | GitHub compiles the whole project on every push. A red X means somebody broke the build. Fix it first. |
| **Labels** | `model`, `service`, `storage`, `gui`, `docs`, `blocked`, `owner:p1`..`p4`. Add `blocked` when you wait on someone else's class. |

**This repository is public. Do not commit credentials, private data, or code you are not authorized to share.**

---

## 2. Quick start (5 minutes)

```bash
# 1. once: get the code
git clone https://github.com/noooureldin/EMS.git
cd EMS

# 2. open the folder in your IDE (section 3), mark `src` as the source folder

# 3. every working session
git pull --rebase          # get the latest
# ... write code in YOUR classes only ...
git add .
git commit -m "feat: short description"
git push
```

Two rules that prevent 95% of problems:

1. **`git pull --rebase` before every `git push`.**
2. **Edit only your own classes.** Need a change in someone else's class? Message them.

---

## 3. Local setup in any IDE

Requirements: **JDK 11 or newer** and Git.
"Newer" means any version: 11, 17, 21, 25 or the latest. **You never have to match a teammate's version, and you never have to downgrade.**
Check: `java -version`. If the first number is 11 or higher you are fine. If it says `1.8` (Java 8), install any newer JDK once.

**How we keep everybody compatible (automatic, nothing to memorize):**
the build always compiles with `--release 11`. Both the CI and `scripts/run.sh` do this. It means your code is checked **as if it ran on Java 11, whatever JDK you installed**.
If you use syntax that is too new, the compile stops with a clear message (for example *records are not supported in -source 11*). Rewrite that line the simple way and push again.

Shortcut list of things that need a newer Java, so you avoid them from the start:
- `record`, text blocks (`"""`), `switch` with `->`, `if (x instanceof Foo f)`, and `.toList()` on a stream.
- Use instead: a normal class, normal strings, classic `switch`/`if`, a cast after `instanceof`, and `.collect(Collectors.toList())`.
- `var`, `List.of(...)`, streams, lambdas, `String.isBlank()` are all fine.

Optional 10-second IDE setting (the IDE then underlines too-new code immediately, before you push):
- IntelliJ: Project Structure → Project → **Language level: 11**.
- Eclipse: Project Properties → Java Compiler → **Compiler compliance level: 11**.
- NetBeans: Project Properties → Sources → **Source/Binary Format: 11**.

### Must be true in every IDE

- The **source root is the `src` folder** (so `src/ems/model/Employee.java` is package `ems.model`).
- The **main class is `ems.gui.Main`**.
- The **working directory is the project root** (the folder that contains `src` and `data`). The app reads and writes `data/employees.csv` using a relative path. If the working directory is wrong, your data goes to the wrong place.

### IntelliJ IDEA
1. File → Open → pick the cloned `ems-lab7` folder.
2. File → Project Structure → Project → **SDK: any JDK 11+** (newer is fine). Optionally set **Language level: 11**.
3. Project Structure → Modules → right-click `src` → **Mark as: Sources**.
4. Run → Edit Configurations → **+** → Application → Main class `ems.gui.Main` → **Working directory = `$ProjectFileDir$`** → OK.
5. Run with Shift+F10.
6. Git: Git menu → **Pull**, Commit (Ctrl+K), Push (Ctrl+Shift+K).

### Eclipse
1. File → New → Java Project → untick *Use default location* → browse to the cloned folder → Finish.
2. Right-click project → Build Path → Configure Build Path → Source tab → make sure **`src`** is a source folder.
3. Run → Run Configurations → Java Application → Main class `ems.gui.Main`. In the *Arguments* tab, working directory = *Default* (the project folder).
4. Git: right-click project → Team → Pull / Commit / Push.

### NetBeans
1. File → New Project → Java with Ant → **Java Project with Existing Sources** → Source Package Folder = `src`.
2. Set Main Class to `ems.gui.Main` (Project Properties → Run).
3. Git: Team menu → Pull / Commit / Push.

### VS Code
1. Install **Extension Pack for Java**.
2. File → Open Folder → the cloned folder. It detects `src` automatically.
3. Open `Main.java` → click **Run** above `main`. Working directory defaults to the folder you opened (correct).
4. Git: Source Control panel (Ctrl+Shift+G).

### No IDE (command line)

PowerShell (Windows):
```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --release 11 -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out ems.gui.Main
```
Mac / Linux / Git Bash: `./scripts/run.sh`

### Setup problems

| Symptom | Fix |
|---|---|
| `package ems.model does not exist` | `src` is not marked as the source root. |
| App starts but data does not persist | Working directory is not the project root. |
| `release version 11 not supported` or `invalid source release` | Your JDK is older than 11. Install any newer JDK (no need for a specific one). |
| CI is red (or `run.sh` fails) but it compiles in my IDE | You used syntax newer than Java 11 (see the shortcut list in section 3). The log names the line, rewrite it the simple way. |
| Red squiggles on other people's classes | You did not pull yet, or they only pushed stubs. Run `git pull --rebase`. |

---

## 4. Daily workflow

The team works **directly on `main`** (no branches, no pull requests). It stays safe because everyone owns different files and pulls before pushing.

### Standard loop

```bash
git pull --rebase                       # 1. start from the latest code
# 2. code, run, test (section 5)
git status                              # 3. check you only changed YOUR files
git add .
git commit -m "feat: EmployeeManager add/update/delete"
git pull --rebase                       # 4. again, someone may have pushed meanwhile
git push                                # 5. share it
```

### Commit directly to the repo: the four ways

| Way | Steps |
|---|---|
| **Terminal** | The loop above. |
| **IntelliJ** | Git → Pull. Ctrl+K → tick your files → write a message → **Commit and Push**. |
| **GitHub Desktop** | Fetch/Pull origin → write summary → **Commit to main** → **Push origin**. |
| **GitHub website (tiny fixes only)** | Open the file → pencil icon → edit → *Commit changes… directly to the main branch*. Then `git pull` locally before you continue. |

### Commit message style

`type: what you did` in the present tense, short.

| Prefix | Use for | Example |
|---|---|---|
| `feat:` | new behaviour | `feat: Validator.parseInt and parseNonNegativeDouble` |
| `fix:` | bug fix | `fix: update form kept old salary fields` |
| `refactor:` | cleanup, no behaviour change | `refactor: extract toRow in ViewEmployeesPanel` |
| `docs:` | diagram, README | `docs: update diagram with Refreshable` |
| `chore:` | config, build | `chore: ignore scratch files` |

### Commit habits that make life easy

- **Commit small and often** (every working method, not once a week). Small commits cause tiny conflicts.
- **Never commit code that does not compile.** The CI will turn red for everybody.
- **Push at least at the end of every working session** so others can use your latest signatures.
- **Never** `git push --force` (it is blocked anyway). **Never** commit `out/`, `.idea/`, `*.class`, or `data/*.csv` (already git-ignored).
- Stuck on a conflict? Stop, copy the message, send it to the group. Do not improvise.

---

## 5. How to test your work before pushing

### Gate 1: it compiles (everybody, every time)
Run the project from your IDE, or the command-line compile in section 3. **Zero errors** before any push.

### Gate 2: your class works on its own
Backend classes (model, validator, file handler, managers) are tested with a **scratch file**: a throwaway class with a `main` that calls your methods and prints results.

Name it `Scratch<YourName>.java` and put it anywhere under `src/`. **Files named `Scratch*.java` are git-ignored**, so they never reach the repo.
(Lead: add the line `**/Scratch*.java` to `.gitignore` once.)

Pattern:
```
create object → call method → print result → compare with what you expect by hand
```
Always test **three cases**: a normal case, a boundary (0, empty, exactly the limit), and a bad input (negative, text instead of number, null).

Each class section below has a **Self-test** list with the exact cases to try.

### Gate 3: your screen works by hand (GUI owners)
Run the app and click through your screen. A short script for every panel:

1. Open it. Does it show the right initial state?
2. Do the **happy path** once.
3. Submit **empty** fields, **letters in number fields**, and **negative numbers**. You must get a clear message and **nothing saved**.
4. Close the app, reopen it. Is the data still there?

### Gate 4: do not break others
Before pushing, run the full app once and make sure it still starts and the login works.

### Working before the other classes exist
Everything is built in parallel, so something you need may not be finished.

- **Stubs first.** In the first working session every owner pushes **compilable stubs** of all their classes: the correct signatures, with bodies like `throw new UnsupportedOperationException("TODO")` or `return null;`. After that, nobody is blocked on compile errors.
- **Managers work in memory first.** `EmployeeManager` and `DepartmentManager` should work with a no-op `FileHandler` until Person 1's file code lands. GUI people can then test real screens early.
- **GUI people can hard-code fake data in a scratch file** to see how a table looks while waiting.

---

## 6. Architecture and ground rules

```
        GUI layer                 Service layer               Storage layer
  ┌──────────────────┐       ┌───────────────────┐       ┌─────────────────┐
  │ Frames and Panels│ ────► │ EmployeeManager   │ ────► │ FileHandler     │
  │ (Swing)          │       │ DepartmentManager │       │ (CSV read/write)│
  └──────────────────┘       │ AuthService       │       └─────────────────┘
          │                  │ Validator         │
          ▼                  └─────────┬─────────┘
       Theme                           ▼
                                 Model (Employee, Department, ...)
```

**Dependency direction is one-way: GUI → service → storage. Never the opposite.**

| Rule | Why |
|---|---|
| The GUI never touches files and never contains business rules. It collects input, calls a manager, shows the result. | Lab section 6.4 (GUI and backend separation). |
| Only `FileHandler` reads and writes files. | One place to fix file bugs. |
| Only managers change the employee and department lists. The GUI never edits a list it got back. | Encapsulation. Managers return **copies**. |
| Every text/number the user types goes through `Validator`. | One set of rules and messages. |
| The manager re-validates even if the GUI already did. | Invalid data must never reach the file (lab section 8, rule 11). |
| Use `Theme` for every colour, font and styled component. | One consistent look. |
| No `System.out.println` for user messages. Use `JOptionPane`. | Lab section 8, rule 10. |

Packages: `ems.model`, `ems.service`, `ems.storage`, `ems.gui`. **Java 11 is the minimum** (run it on any JDK 11 or newer, see section 3). One public class per file, file name = class name.

---

## 7. Contract decisions (read before coding)

These resolve the open questions (issue #1). They are the defaults; the lead may change them, and then the diagram changes with them (issue #19).

| # | Decision | Detail |
|---|---|---|
| 1 | **Exceptions are unchecked** | `ValidationException` and `DataStorageException` both `extend RuntimeException`. No `throws` clauses anywhere. **Every GUI handler must wrap manager calls in `try/catch` for both.** |
| 2 | **`searchById` returns `null`** when nothing matches | Callers check for `null`. |
| 3 | **No commas or line breaks in text fields** | `Validator.requireNonBlank` rejects `,` `\n` `\r`. This protects the CSV (a name like `Smith, John` would corrupt the file). |
| 4 | **Load order** | `departmentManager.loadData()` first, then `employeeManager.loadData()` (employees need departments to rebuild). |
| 5 | **Rollback on save failure** | A manager changes its list, then saves. If the save throws, it **undoes the change** in memory and rethrows. |
| 6 | **IDs are positive integers**, typed by the user | `-1` is used internally to mean "no ID to ignore". |
| 7 | **Managers return copies** of their lists | `getAllEmployees()` returns `new ArrayList<>(employees)`. |
| 8 | **`Refreshable` interface** | `gui/Refreshable.java` with `void refresh();`. Implemented by `AddEmployeePanel`, `SearchUpdatePanel`, `ViewEmployeesPanel`, `DepartmentPanel`. `MainFrame.showPanel()` calls it every time a panel is shown, so combos and tables are never stale. (This replaces the separate `refreshDepartments()` and `refreshTable()` public methods in the diagram.) |
| 9 | **Field-name constants** | `Validator` exposes `public static final String` constants for every field name (section 9). Always use them, never type the strings by hand. |
| 10 | **Department delete goes through `EmployeeManager`** | The GUI calls `employeeManager.removeDepartment(id)`, never `departmentManager.deleteDepartment(id)` directly, because only the employee manager knows if employees still use it. |
| 11 | **CSV uses the enum name** | `FULL_TIME` / `PART_TIME` in files. The nice label (`Full-Time`) is only for the screen. |
| 12 | **Doubles in CSV use `Double.toString`** | Never `String.format("%.2f")` for files: on an Arabic/European locale it can print `15000,50` and break the CSV. |

---

## 8. Team split and build order

| Person | Name / GitHub | Classes | Issues |
|---|---|---|---|
| **P1** | `aosama06` | Model (5 classes), `Validator`, `ValidationException`, `FileHandler`, `DataStorageException` | #1, #2, #4, #5, #6, #16, #18, #19 |
| **P2** | `eyad-kandeel` | `EmployeeManager`, `EmployeeFormPanel`, `AddEmployeePanel` | #7, #20 |
| **P3** | `noooureldin` | `MainFrame`, `DashboardPanel`, `ViewEmployeesPanel`, `SearchUpdatePanel`, `Refreshable` | #8, #9, #21 |
| **P4** | `OmarElBanna215` | `Theme`, `AuthService`, `LoginFrame`, `DepartmentManager`, `DepartmentPanel`, `Main` | #3, #10, #11, #12, #13, #15, #17 |

(Fill in names/usernames. The Person tags inside the old diagram follow an earlier split; issue #19 updates them.)

### Order of work

```
Phase 0  (first session)   P1: model stubs + decisions      P4: Theme
                           P1: Validator, FileHandler stubs  P2: EmployeeManager stub
                           P4: DepartmentManager stub        P3: Refreshable + MainFrame skeleton
                           Everyone: push compilable stubs

Phase 1  (parallel)        P1: model → Validator → FileHandler
                           P2: EmployeeManager (in memory) → form → add panel
                           P3: MainFrame → Dashboard → View → Search/Update
                           P4: AuthService/Login → DepartmentManager → DepartmentPanel

Phase 2  (together)        P4 wires Main, everybody runs the checklist (section 14)

Phase 3  (submission)      screenshots, diagram PDF, submission README, ZIP
```

**Who needs whom**

| If you are | You need | So |
|---|---|---|
| everyone | P1's model stubs | P1 pushes them first |
| P2, P4 (managers) | `Validator`, `FileHandler` signatures | P1 pushes stubs early |
| P3, P4, P2 (GUI) | Manager signatures, `Theme` | P2/P4 push stubs early |
| P3 | `EmployeeFormPanel` (for Search/Update) | P2 finishes the form early, it is shared |
| P4 | all managers | Main is the last piece |

---

## 9. Shared reference

### 9.1 Field-name constants (in `Validator`)

Used as both the **display name in messages** and the **key that tells the form which field to highlight**.

| Constant | Value |
|---|---|
| `FIELD_ID` | `"Employee ID"` |
| `FIELD_NAME` | `"Full name"` |
| `FIELD_AGE` | `"Age"` |
| `FIELD_POSITION` | `"Position"` |
| `FIELD_DEPARTMENT` | `"Department"` |
| `FIELD_TYPE` | `"Employee type"` |
| `FIELD_BASIC` | `"Basic salary"` |
| `FIELD_BONUS` | `"Bonus"` |
| `FIELD_RATE` | `"Hourly rate"` |
| `FIELD_HOURS` | `"Hours worked"` |
| `FIELD_DEPT_ID` | `"Department ID"` |
| `FIELD_DEPT_NAME` | `"Department name"` |

### 9.2 Validation rules

| Field | Rule |
|---|---|
| Employee ID | On Add, may be left blank to generate the next unused positive ID; otherwise whole number, > 0, unique among employees |
| Full name | not blank, no `,` or line break |
| Age | whole number, > 0 |
| Position | not blank, no `,` or line break |
| Department | must be selected and must exist |
| Employee type | `Full-Time` or `Part-Time` |
| Basic salary, Bonus | number, >= 0 |
| Hourly rate, Hours worked | number, >= 0 |
| Department ID | whole number, > 0, unique |
| Department name | not blank, no `,` or line break, unique ignoring upper/lower case |
| Login | both fields non-empty, `admin` / `admin123` |

### 9.3 Message catalog (use exactly these, so the app speaks with one voice)

| Situation | Message |
|---|---|
| empty | `<field> is required` |
| not an integer | `<field> must be a whole number` |
| not a number | `<field> must be a number` |
| <= 0 | `<field> must be greater than 0` |
| < 0 | `<field> must be 0 or more` |
| comma / line break | `<field> must not contain commas or line breaks` |
| duplicate employee ID | `Employee ID <id> is already used` |
| employee not found | `Employee not found` |
| unknown department | `Selected department does not exist` |
| duplicate department ID | `Department ID <id> is already used` |
| duplicate department name | `Department name "<name>" already exists` |
| department in use | `Cannot delete "<name>": <n> employee(s) still belong to it` |
| add success | `Employee added successfully!` (exact text required by the lab) |
| update success | `Employee updated successfully!` |
| delete success | `Employee deleted successfully!` |
| nothing selected | `Please select an employee first` |
| search blank | `Please enter a search value` |
| no search match | `No matching employees found` |
| login failed | `Incorrect username or password` |
| login empty | `Please enter both username and password` |
| save failed | `Could not save data: <details>` |

### 9.4 File format (CSV, UTF-8, no header, one record per line)

`data/departments.csv`
```
1,IT
2,Human Resources
```

`data/employees.csv`
```
FULL_TIME,101,Ahmed Ali,30,1,Developer,15000.0,2000.0
PART_TIME,102,Sara Hassan,24,3,Accountant,100.0,80.0
```
| Column | Full-time line | Part-time line |
|---|---|---|
| 1 | `FULL_TIME` | `PART_TIME` |
| 2 to 6 | id, name, age, departmentId, position | same |
| 7 | basicSalary | hourlyRate |
| 8 | bonus | hoursWorked |

The first run has no files. That is fine: load returns empty lists.

---

## 10. Person 1 — model, validation, file storage

**Your issues:** #1, #2, #4, #5, #6 (then #16, #18, #19 near the end).
**You are the foundation. Push the model stubs in your first session, everyone is waiting.**
Suggested order: stubs → `EmployeeType` → `Department` → `Employee` family → `Validator` → `FileHandler`.

### 10.1 `EmployeeType` (enum, `ems.model`)

Constants: `FULL_TIME("Full-Time")`, `PART_TIME("Part-Time")`. Holds a private `label`.

| Method | Returns | Behaviour |
|---|---|---|
| `getLabel()` | `String` | The display label (`"Full-Time"`). |
| `static fromLabel(String label)` | `EmployeeType` | Case-insensitive match against the label **or** the enum name. Unknown or null → `IllegalArgumentException`. |

Self-test: `fromLabel("full-time")` → `FULL_TIME`; `fromLabel("PART_TIME")` → `PART_TIME`; `fromLabel("Intern")` → exception.

### 10.2 `Department`

Fields: `private int id`, `private String name`.

| Method | Returns | Behaviour |
|---|---|---|
| `Department(int id, String name)` | | Stores both. |
| `getId()` | `int` | |
| `getName()` | `String` | |
| `setName(String name)` | `void` | There is **no `setId`**: a department ID never changes. |
| `toCsvLine()` | `String` | `id + "," + name` |
| `toString()` | `String` | **Returns just the name.** The JComboBox shows `toString()`, so this is what users see. |

### 10.3 `Employee` (abstract)

Fields (all `private`): `int id`, `String fullName`, `int age`, `String position`, `Department department`, `EmployeeType type`.

| Method | Returns | Behaviour |
|---|---|---|
| `protected Employee(int id, String fullName, int age, Department department, String position, EmployeeType type)` | | Protected: only subclasses call it. |
| `abstract calculateSalary()` | `double` | **Abstract. Each subclass implements its own formula.** |
| `abstract toCsvLine()` | `String` | Abstract. Each subclass writes its own line (section 9.4). |
| getters and setters for id, fullName, age, position, department | | Plain. **No `setType`**: the type is fixed by the subclass. |
| `getType()` | `EmployeeType` | |
| `toString()` | `String` | e.g. `101 - Ahmed Ali`. |

Setters do **not** validate. Validation lives only in `Validator` (single place for the rules).

### 10.4 `FullTimeEmployee extends Employee`

Fields: `private double basicSalary`, `private double bonus`.
Constructor: `FullTimeEmployee(int id, String fullName, int age, Department department, String position, double basicSalary, double bonus)` → calls `super(..., EmployeeType.FULL_TIME)`.

| Method | Returns | Behaviour |
|---|---|---|
| `calculateSalary()` | `double` | `basicSalary + bonus` |
| `toCsvLine()` | `String` | `FULL_TIME,id,name,age,deptId,position,basicSalary,bonus` using `type.name()` and `Double.toString` |
| getters/setters for basicSalary, bonus | | |

### 10.5 `PartTimeEmployee extends Employee`

Fields: `private double hourlyRate`, `private double hoursWorked`.
Constructor: `PartTimeEmployee(int id, String fullName, int age, Department department, String position, double hourlyRate, double hoursWorked)` → `super(..., EmployeeType.PART_TIME)`.

| Method | Returns | Behaviour |
|---|---|---|
| `calculateSalary()` | `double` | `hourlyRate * hoursWorked` |
| `toCsvLine()` | `String` | `PART_TIME,id,name,age,deptId,position,hourlyRate,hoursWorked` |
| getters/setters | | |

**Model self-test**
- `FullTimeEmployee(…, 15000, 2000).calculateSalary()` → `17000.0` (lab example).
- `PartTimeEmployee(…, 100, 80).calculateSalary()` → `8000.0` (lab example).
- Put both in an `Employee[]` and loop calling `calculateSalary()` (this is polymorphism: no `if` on the type).
- Print `toCsvLine()` for both and compare with section 9.4.

### 10.6 `ValidationException` (`ems.service`)

`extends RuntimeException`. Field `private String fieldName`.
`ValidationException(String fieldName, String message)` → `super(message)`; `getFieldName()` returns the field. The form uses `getFieldName()` to know **which field to highlight**.

### 10.7 `Validator` (`ems.service`)

All methods are `public static`. Also contains the field-name constants (section 9.1). Messages come from section 9.3.

| Method | Returns | Behaviour |
|---|---|---|
| `parseInt(String text, String fieldName)` | `int` | Trim. Blank → `"<field> is required"`. Not an integer → `"<field> must be a whole number"`. Otherwise return the value. |
| `parseNonNegativeDouble(String text, String fieldName)` | `double` | Trim. Blank → required. Not a number (or `NaN`/`Infinity`) → `"<field> must be a number"`. Negative → `"<field> must be 0 or more"`. Return the value. |
| `requireNonBlank(String value, String fieldName)` | `void` | `null`/blank → required. Contains `,` `\n` `\r` → `"must not contain commas or line breaks"`. |
| `requirePositive(int value, String fieldName)` | `void` | `value <= 0` → `"must be greater than 0"`. |
| `requireNonNegative(double value, String fieldName)` | `void` | `value < 0` or `NaN` → `"must be 0 or more"`. |
| `validateEmployee(Employee e)` | `void` | `null` → exception. Then: positive id, non-blank name, positive age, non-blank position, department not null. Then the type-specific numbers: if it is a `FullTimeEmployee` check basic salary and bonus are non-negative; if `PartTimeEmployee` check rate and hours. |

Tips
- `Integer.parseInt(text.trim())` inside `try/catch (NumberFormatException)`.
- `Double.parseDouble` accepts `"NaN"` and `"Infinity"`, so check `Double.isNaN` / `isInfinite`.
- **Known trade-off to know for the discussion:** `validateEmployee` uses `instanceof` to reach the subclass fields. It is simple and acceptable; the cleaner alternative is a `validate()` method on each subclass.

Self-test: `parseInt("12")`=12; `parseInt(" 12 ")`=12; `parseInt("")`, `parseInt("abc")`, `parseInt("1.5")` all throw; `parseNonNegativeDouble("0")`=0.0 (boundary, **valid**); `"-1"` throws; `requireNonBlank("Smith, John", …)` throws.

### 10.8 `DataStorageException` (`ems.storage`)

`extends RuntimeException`. Constructor `(String message, Throwable cause)` → `super(message, cause)`.

### 10.9 `FileHandler` (`ems.storage`)

Fields: `private String employeesFile`, `private String departmentsFile` (paths).
Constructor `FileHandler(String employeesFile, String departmentsFile)`: only stores the paths, does **not** touch the disk. `Main` passes `"data/employees.csv"` and `"data/departments.csv"`.

| Method | Returns | Behaviour |
|---|---|---|
| `saveDepartments(List<Department> departments)` | `void` | Map to `toCsvLine()` and call `writeAtomically`. |
| `loadDepartments()` | `List<Department>` | **File missing → return an empty list** (first launch). Skip blank lines. Parse each line with `parseDepartment`. |
| `saveEmployees(List<Employee> employees)` | `void` | Same idea with employee lines. |
| `loadEmployees(List<Department> departments)` | `List<Employee>` | Missing file → empty list. Parse each line with `parseEmployee`. |
| `private parseDepartment(String line)` | `Department` | `line.split(",", 2)` → id, name. Bad line → `DataStorageException`. |
| `private parseEmployee(String line, List<Department> departments)` | `Employee` | `line.split(",", -1)`; must have **8 fields**. Field 0 picks the subclass (`FULL_TIME` / `PART_TIME`). Find the department by id in the list; **not found → `DataStorageException`**. Any number parse error → `DataStorageException`. |
| `private writeAtomically(String path, List<String> lines)` | `void` | Create parent folders. Write all lines to `path + ".tmp"` (UTF-8). Then `Files.move(tmp, path, REPLACE_EXISTING)` (try `ATOMIC_MOVE` first). This way a crash mid-write never leaves a half-written real file. |
| `private ensureFileExists(String path)` | `void` | Create the parent folders and an empty file if missing. |

**Error messages must be useful:** include the file name and the line number, e.g. `employees.csv, line 3: expected 8 fields but found 6`. Every `IOException` is wrapped into a `DataStorageException(message, e)`.

**Important behaviour:** if a file exists but is corrupted, **throw**, do not silently return an empty list. Otherwise the next save would overwrite the corrupted file and lose data. `Main` shows the message and closes the app so nothing is overwritten.

Self-test
1. Save 2 departments, 1 full-time and 1 part-time employee. Open the CSV files in Notepad and compare with section 9.4.
2. Load them back, check each is the **right subclass** and `calculateSalary()` is the same as before.
3. Delete the `data` folder → loading returns empty lists, no crash.
4. Hand-edit a line to remove a column → you get a `DataStorageException` naming the line.
5. Save with an unknown department id → clear error.

Done when: restart the app and every employee comes back with the right type and salary (issue #6).

### 10.10 Your lead duties

- **#1 Decisions:** section 7 is the draft. Confirm it with the team in the first session.
- **#19 / #16 Diagram:** update the diagram (Refreshable, new edges, multiplicity `*`→`1` from Employee to Department, constants in Validator), remove the "Person N" tags, export to PDF at A3 or split across pages.
- **#18 ZIP:** `id1_id2_id3_id4_G<number>.zip` (see the lab PDF, section 10).
- **Reviewer:** pull daily, run the app, tell people early if the build is red.

---

## 11. Person 2 — EmployeeManager and the employee form

**Your issues:** #7, #20.
Order: `EmployeeManager` stub → full `EmployeeManager` (in memory) → `EmployeeFormPanel` → `AddEmployeePanel`. Push the form early, **Person 3 reuses it** in Search/Update.

### 11.1 `EmployeeManager` (`ems.service`)

Fields: `private List<Employee> employees` (starts empty), `private DepartmentManager departmentManager`, `private FileHandler fileHandler`.

| Method | Returns | Behaviour |
|---|---|---|
| `EmployeeManager(DepartmentManager dm, FileHandler fh)` | | Store both, create the list. |
| `loadData()` | `void` | `employees = fileHandler.loadEmployees(departmentManager.getAllDepartments())`. Departments must already be loaded (decision 4). |
| `addEmployee(Employee employee)` | `void` | If the Add form supplied ID `0` for a blank field, assign the next unused positive ID. Then: 1) `Validator.validateEmployee`. 2) `checkUniqueId(id, -1)`. 3) `checkDepartmentExists`. 4) add to list. 5) save. 6) if the save threw, **remove it again and rethrow**. |
| `updateEmployee(int originalId, Employee updated)` | `void` | Find by `originalId` (missing → `"Employee not found"`). Validate `updated`. `checkUniqueId(updated.getId(), originalId)`. Check department. Replace at the same index. Save. On failure put the old object back and rethrow. |
| `deleteEmployee(int id)` | `void` | Find (missing → not found). Remove. Save. On failure re-insert at the same index and rethrow. |
| `getAllEmployees()` | `List<Employee>` | A **copy**. |
| `searchById(int id)` | `Employee` | The employee or **`null`**. |
| `searchByName(String name)` | `List<Employee>` | Case-insensitive **contains** on the full name. |
| `filterByDepartment(String name)` | `List<Employee>` | Case-insensitive **equals** on the department name. |
| `getDepartments()` | `List<Department>` | `departmentManager.getAllDepartments()` (the GUI fills combos with it). |
| `removeDepartment(int departmentId)` | `void` | Count employees in that department. If any → `ValidationException(FIELD_DEPARTMENT, "Cannot delete \"IT\": 3 employee(s) still belong to it")`. Otherwise `departmentManager.deleteDepartment(departmentId)`. |
| `isIdTaken(int id)` | `boolean` | |
| `private checkUniqueId(int id, int ignoreId)` | `void` | Throws if **another** employee has this id. The employee whose id equals `ignoreId` is skipped (so updating without changing the id works). |
| `private checkDepartmentExists(Department d)` | `void` | `null` or not found in `departmentManager.findById(d.getId())` → `"Selected department does not exist"`. |
| `private saveEmployees()` | `void` | `fileHandler.saveEmployees(employees)`. |

Tips
- Use `for` loops with an index so you can replace/restore by position.
- The rollback pattern (decision 5):
  ```
  employees.add(employee);
  try { saveEmployees(); }
  catch (DataStorageException e) { employees.remove(employee); throw e; }
  ```
- Never return `employees` itself.

Self-test
- Add two employees with the same id → second is rejected, list size stays 1.
- Add employees with ID `0` (blank in the Add form) → each receives a distinct positive ID; an entered duplicate is still rejected.
- Update employee 5 changing its id to 7 when 7 exists → rejected. Update it keeping id 5 → works.
- Add with a department object that is not in the manager → rejected.
- `searchByName("ahm")` finds `Ahmed` and `AHMAD` (case-insensitive).
- `removeDepartment` on a department with an employee → rejected; with none → removed.
- Each failing call leaves the list **exactly as it was**.

### 11.2 `EmployeeFormPanel extends JPanel` (`ems.gui`)

The shared form used by **Add** and by **Search/Update**. It collects and validates input. It never calls the manager. Add mode permits a blank ID and builds the employee with ID `0` as a signal for `EmployeeManager.addEmployee` to generate one; Search/Update mode continues to require a positive ID.

Fields: `idField`, `nameField`, `ageField`, `positionField`, `departmentCombo` (`JComboBox<Department>`), `typeCombo` (`JComboBox<String>` filled from `EmployeeType` labels), `basicSalaryField`, `bonusField`, `hourlyRateField`, `hoursWorkedField`, and `Map<String, JLabel> errorLabels` (key = field-name constant, value = a small red label under the field).

| Method | Returns | Behaviour |
|---|---|---|
| `EmployeeFormPanel()` | | Calls `initComponents()` with blank IDs disallowed. |
| `EmployeeFormPanel(boolean autoGenerateIdWhenBlank)` | | Calls `initComponents()` with the requested ID behavior. Add passes `true`; Search/Update uses the no-argument constructor, which keeps IDs required. |
| `private initComponents()` | `void` | Build the layout (GridBagLayout is easiest). Style everything with `Theme`. Add the type combo listener that calls `onTypeChanged()`. Add a `FocusListener` (focus lost) on each field that calls `validateField(...)`. |
| `private onTypeChanged()` | `void` | Full-Time selected → show basic salary and bonus, hide rate and hours. Part-Time → the opposite. Hide **both the label and the field**, then `revalidate()` and `repaint()`. Also call once at the end of `initComponents()`. |
| `private validateField(String fieldName)` | `boolean` | Validates **that one field** with `Validator` (switch on the constants). Valid → `Theme.markValid(field)`, clear its error label, return `true`. Invalid → `Theme.markInvalid(field)`, `showFieldError(...)`, return `false`. |
| `private showFieldError(String fieldName, String message)` | `void` | Put the message in that field's error label. |
| `private clearErrors()` | `void` | Empty every error label and `markValid` every field. |
| `highlightInvalid(ValidationException e)` | `void` | Use `e.getFieldName()` to mark that field and show `e.getMessage()` in its label. **Used when the manager rejects the data** (for example a duplicate id). |
| `setDepartments(List<Department> departments)` | `void` | Refill `departmentCombo`. **Keep the current selection** if that department still exists. |
| `buildEmployee()` | `Employee` | Parse and validate **only the visible fields** with `Validator`. In Add mode, a blank ID is represented as `0` for the manager to generate; otherwise require a positive ID. Throw `ValidationException` on the first problem. Return a `FullTimeEmployee` or a `PartTimeEmployee` depending on the type combo. No department selected → `ValidationException(FIELD_DEPARTMENT, "Department is required")`. |
| `loadEmployee(Employee e)` | `void` | Fill all fields. Set the type combo from `e.getType()`, then cast to the right subclass to fill the salary fields, and call `onTypeChanged()`. Select the employee's department in the combo. |
| `clearForm()` | `void` | Reset all fields and errors, type combo to the first item, department to the first item. |

Tips
- Show/hide with `setVisible(false)` on both components of the pair.
- Convert `idField.getText()` etc. only through `Validator`, never `Integer.parseInt` directly.
- `departmentCombo.getSelectedItem()` returns `Object`, cast it to `Department`.
- Keep the error labels in their reserved space, so the layout does not jump when an error appears.

Self-test: switch type back and forth (the right fields appear each time); leave fields empty; type letters in age; type `-5` in bonus; type `0` as bonus (valid); confirm blank ID is accepted only in Add mode; `loadEmployee` with a part-time employee shows hourly rate and hours; `clearForm` leaves no red borders.

### 11.3 `AddEmployeePanel extends JPanel implements Refreshable` (`ems.gui`)

Fields: `employeeManager`, `form` (an `EmployeeFormPanel`), `addButton`, `clearButton`.

| Method | Returns | Behaviour |
|---|---|---|
| `AddEmployeePanel(EmployeeManager m)` | | Store manager, `initComponents()`, then `refresh()`. |
| `private initComponents()` | `void` | Form in the centre, Add and Clear buttons below, styled with `Theme`. Wire `ActionListener`s. |
| `refresh()` | `void` | `form.setDepartments(employeeManager.getDepartments())`. |
| `private handleAdd()` | `void` | `try { Employee e = form.buildEmployee(); employeeManager.addEmployee(e); show "Employee added successfully!"; form.clearForm(); } catch (ValidationException ex) { form.highlightInvalid(ex); error dialog with ex.getMessage(); } catch (DataStorageException ex) { error dialog "Could not save data: ..." }`. Leaving the ID blank generates the next unused positive ID. |
| `private handleClear()` | `void` | `form.clearForm()`. |

Done when: invalid input shows a clear message and **nothing is saved** (issue #20).

---

## 12. Person 3 — main window, view and search/update

**Your issues:** #8, #9, #21.
Order: `Refreshable` (one line, push at once) → `MainFrame` skeleton → `DashboardPanel` → `ViewEmployeesPanel` → `SearchUpdatePanel` (needs Person 2's form).

### 12.1 `Refreshable` (interface, `ems.gui`)

```java
public interface Refreshable { void refresh(); }
```
Push this **first**. Person 2 and Person 4 implement it.

### 12.2 `MainFrame extends JFrame` (`ems.gui`)

Fields: `cardLayout`, `contentPanel`, the five panels, `Runnable onLogout`.
Panel-name constants: `public static final String DASHBOARD="dashboard", ADD="add", VIEW="view", SEARCH="search", DEPARTMENTS="departments"`.

| Method | Returns | Behaviour |
|---|---|---|
| `MainFrame(EmployeeManager em, DepartmentManager dm, Runnable onLogout)` | | Title `"Employee Management System"`, size about 1100×700, centred, `EXIT_ON_CLOSE`. Create the panels: `new DashboardPanel()`, `new AddEmployeePanel(em)`, `new ViewEmployeesPanel(em)`, `new SearchUpdatePanel(em)`, `new DepartmentPanel(dm, em)`. Add each to `contentPanel` with its constant. Call `buildNavigationBar()`. Show the dashboard. |
| `private buildNavigationBar()` | `void` | A vertical (or top) bar of buttons: Dashboard, Add Employee, View Employees, Search / Update, Departments, **Logout**. Each button calls `showPanel(...)`. Style with `Theme`. |
| `showPanel(String name)` | `void` | `cardLayout.show(contentPanel, name)`. Then **find that panel; if it implements `Refreshable`, call `refresh()`**. |
| `private handleLogout()` | `void` | Confirm with `JOptionPane` (Yes/No). Yes → `dispose()` and `onLogout.run()`. |

Tip: keep a `Map<String, JPanel>` so `showPanel` can look up the panel by name and test `panel instanceof Refreshable`.

### 12.3 `DashboardPanel extends JPanel`

`DashboardPanel()` → `initComponents()`: a big `welcomeLabel` ("Welcome to the Employee Management System") and a short line telling the user to use the navigation buttons. Styled with `Theme`.

### 12.4 `ViewEmployeesPanel extends JPanel implements Refreshable`

Fields: `employeeManager`, `employeeTable`, `tableModel`, `departmentFilterCombo`.

**Table columns (same in Search/Update): `ID, Full name, Age, Department, Position, Type, Salary`.**
Row builder (write it as a private static `toRow(Employee)` in both panels):
`{ e.getId(), e.getFullName(), e.getAge(), e.getDepartment().getName(), e.getPosition(), e.getType().getLabel(), String.format(Locale.US, "%,.2f", e.calculateSalary()) }`

| Method | Returns | Behaviour |
|---|---|---|
| `ViewEmployeesPanel(EmployeeManager m)` | | Store, `initComponents()`, `refresh()`. |
| `private initComponents()` | `void` | Top: filter combo + **Delete** button. Centre: the table in a `JScrollPane`. `DefaultTableModel` with **`isCellEditable` returning false**. Single-row selection. `Theme.styleTable`. |
| `refresh()` | `void` | Rebuild the combo items (`"All Departments"` first, then each department name) **keeping the current selection if it still exists**, then `refreshTable()`. |
| `refreshTable()` | `void` | Choose the list: `"All Departments"` → `getAllEmployees()`, else `filterByDepartment(name)`. Clear the model and add one row per employee. |
| `private handleFilter()` | `void` | Called by the combo listener → `refreshTable()`. (While `refresh()` refills the combo, ignore listener events to avoid loops.) |
| `private handleDelete()` | `void` | No row selected → `"Please select an employee first"`. Else `JOptionPane.showConfirmDialog` Yes/No. **No → do nothing** (the employee stays). Yes → `deleteEmployee(id)`, `refreshTable()`, `"Employee deleted successfully!"`. Catch `ValidationException` and `DataStorageException`. |

Tip: read the id with `(int) tableModel.getValueAt(table.getSelectedRow(), 0)`. If you add sorting later, convert with `convertRowIndexToModel`.

Self-test: add two employees of **different types**, each shows the **right salary**; filter by a department shows only its employees; Delete → **Cancel** keeps the row; Delete → Yes removes it and survives a restart.

### 12.5 `SearchUpdatePanel extends JPanel implements Refreshable`

Fields: `employeeManager`, `form` (`EmployeeFormPanel`), `searchByCombo` (`"ID"`, `"Name"`, `"Department"`), `searchField`, `resultsTable`, `tableModel`, `int selectedEmployeeId` (starts at `-1`).

| Method | Returns | Behaviour |
|---|---|---|
| `SearchUpdatePanel(EmployeeManager m)` | | Store, `initComponents()`, `refresh()`. |
| `private initComponents()` | `void` | Top: search combo, search field, **Search** button. Middle: results table (same columns as View). Bottom: the form and an **Update** button. Selection listener on the table. |
| `private handleSearch()` | `void` | Blank text → `"Please enter a search value"`. `ID` → `Validator.parseInt(text, FIELD_ID)` then `searchById` (wrap a non-null result in a list). `Name` → `searchByName`. `Department` → `filterByDepartment`. Pass the list to `showResults`. Catch `ValidationException` (for example letters in the ID box). |
| `private showResults(List<Employee> employees)` | `void` | Clear and fill the table. **Empty → dialog `"No matching employees found"`.** Reset `selectedEmployeeId = -1` and `form.clearForm()`. |
| `private handleRowSelected()` | `void` | In the `ListSelectionListener` ignore `getValueIsAdjusting()` and `row < 0`. Read the id from column 0, `searchById(id)`, set `selectedEmployeeId = id`, `form.loadEmployee(employee)`. |
| `private handleUpdate()` | `void` | `selectedEmployeeId == -1` → `"Please select an employee first"`. Else: `try { Employee u = form.buildEmployee(); employeeManager.updateEmployee(selectedEmployeeId, u); show "Employee updated successfully!"; re-run the last search; clear the form; selectedEmployeeId = -1 } catch (ValidationException ex) { form.highlightInvalid(ex); error dialog } catch (DataStorageException ex) { error dialog }`. |
| `refresh()` | `void` | `form.setDepartments(employeeManager.getDepartments())`. |

Tips: keep the last search text/type in two fields so you can refresh the table after an update. Editing the ID is allowed (`updateEmployee(originalId, updated)` handles it).

Self-test: search by an ID that exists / not / letters / blank; search by department in **UPPER** and lower case; select a row and update the salary → table and file change; change the ID to an existing one → rejected; press Update with nothing selected → message.

---

## 13. Person 4 — theme, login, departments, Main

**Your issues:** #3, #10, #11, #12, #13 (then #15, #17).
Order: **`Theme` first** (every GUI class needs it, push a first version in session one) → `AuthService` + `LoginFrame` → `DepartmentManager` → `DepartmentPanel` → `Main`.

### 13.1 `Theme` (`ems.gui`)

Public static constants: `Color PRIMARY`, `Color BACKGROUND`, `Color ERROR`, `Font BASE_FONT` (add more colours if you need them, such as `TEXT`, `SURFACE`).

| Method | Returns | Behaviour |
|---|---|---|
| `static applyLookAndFeel()` | `void` | Try Nimbus (or the system look and feel) in a `try/catch`. Set default fonts through `UIManager`. Call it **once** at start-up. |
| `static styleButton(JButton b)` | `void` | Primary colour, white text, base font, hand cursor, padding. |
| `static styleTable(JTable t)` | `void` | Row height, font, header colours, grid, selection colour. |
| `static styleField(JTextField f)` | `void` | Font, padding, normal border. **Remember the original border** so `markValid` can restore it. |
| `static markInvalid(JTextField f)` | `void` | Red border (`ERROR`). |
| `static markValid(JTextField f)` | `void` | Restore the normal border. |

Tip: `markInvalid` and `markValid` are also called on a `JPasswordField` (it extends `JTextField`) and must be **safe to call many times**.

### 13.2 `AuthService` (`ems.service`)

Private constants `USERNAME = "admin"`, `PASSWORD = "admin123"`.

| Method | Returns | Behaviour |
|---|---|---|
| `authenticate(String username, String password)` | `boolean` | `true` only if both match exactly. Null-safe. Do not trim the password. |

Self-test: `admin/admin123` → true; wrong password, wrong user, `null`, empty → false.

### 13.3 `LoginFrame extends JFrame` (`ems.gui`)

Fields: `usernameField`, `passwordField` (`JPasswordField`), `loginButton`, `exitButton`, `authService`, `Runnable onLoginSuccess`.

| Method | Returns | Behaviour |
|---|---|---|
| `LoginFrame(AuthService a, Runnable onLoginSuccess)` | | Small centred non-resizable window titled `"EMS Login"`. Calls `initComponents()`. |
| `private initComponents()` | `void` | Labels, fields, **Login** and **Exit** buttons. `getRootPane().setDefaultButton(loginButton)` so **Enter** logs in. Style with `Theme`. |
| `private validateInput()` | `boolean` | Username or password empty → dialog `"Please enter both username and password"`, focus the empty field, return `false`. |
| `private handleLogin()` | `void` | If `validateInput()` fails, stop. Read the password with `new String(passwordField.getPassword())`. `authenticate` true → `dispose()` and `onLoginSuccess.run()`. False → error dialog `"Incorrect username or password"`, clear the password field. |
| `private handleExit()` | `void` | `System.exit(0)`. |

### 13.4 `DepartmentManager` (`ems.service`)

Fields: `private List<Department> departments`, `private FileHandler fileHandler`.

| Method | Returns | Behaviour |
|---|---|---|
| `DepartmentManager(FileHandler fh)` | | Store it, create the list. |
| `loadData()` | `void` | `departments = fileHandler.loadDepartments()`. **If the list is empty → `seedDefaultDepartments()`.** |
| `addDepartment(Department d)` | `void` | `Validator.requirePositive(id, FIELD_DEPT_ID)`, `requireNonBlank(name, FIELD_DEPT_NAME)`. ID taken → `"Department ID <id> is already used"`. Name taken (ignore case) → `"Department name \"<name>\" already exists"`. Add, save. Save fails → remove again and rethrow. |
| `renameDepartment(int id, String newName)` | `void` | Find the department (missing → `"Department not found"`). `requireNonBlank`. The name must not belong to a **different** department (case-insensitive). `setName`, save. Save fails → restore the old name and rethrow. |
| `deleteDepartment(int id)` | `void` | Find, remove, save (rollback on failure). **It does not check for employees. `EmployeeManager.removeDepartment` does, and the GUI must call that one.** |
| `getAllDepartments()` | `List<Department>` | A **copy**. |
| `findById(int id)` | `Department` | or `null`. |
| `findByName(String name)` | `Department` | Case-insensitive, or `null`. |
| `isIdTaken(int id)` | `boolean` | |
| `isNameTaken(String name)` | `boolean` | Case-insensitive. |
| `private seedDefaultDepartments()` | `void` | `1 IT`, `2 Human Resources`, `3 Finance`, `4 Marketing`, `5 Sales`, then save. |
| `private saveDepartments()` | `void` | `fileHandler.saveDepartments(departments)`. |

Tip: rename mutates the **same `Department` object** that employees point to, so every employee instantly shows the new name. The employee file stores only the department id, so it stays valid.

Self-test: first launch seeds 5 departments; add `"it"` → rejected (duplicate ignoring case); rename `Sales` to `marketing` → rejected; rename `Sales` to `Sales` itself → allowed; restart keeps changes.

### 13.5 `DepartmentPanel extends JPanel implements Refreshable`

Fields: `departmentManager`, `employeeManager`, `idField`, `nameField`, `departmentTable`, `tableModel` (columns `ID`, `Name`).

| Method | Returns | Behaviour |
|---|---|---|
| `DepartmentPanel(DepartmentManager dm, EmployeeManager em)` | | Store both, `initComponents()`, `refresh()`. |
| `private initComponents()` | `void` | Top: ID field, Name field, **Add**, **Rename**, **Delete**. Below: the table (non-editable). Clicking a row fills both fields. |
| `refresh()` / `refreshTable()` | `void` | Reload the rows from `departmentManager.getAllDepartments()`. |
| `private handleAdd()` | `void` | `id = Validator.parseInt(idField…, FIELD_DEPT_ID)`; `departmentManager.addDepartment(new Department(id, name))`; refresh; clear fields; `"Department added successfully!"`. |
| `private handleRename()` | `void` | Needs a selected row (else `"Please select a department first"`). `departmentManager.renameDepartment(id, nameField text)`; refresh. |
| `private handleDelete()` | `void` | Needs a selected row. Confirm dialog. **`employeeManager.removeDepartment(id)`** (not the department manager). Refresh. |

All three handlers catch `ValidationException` and `DataStorageException` and show the message.

### 13.6 `Main` (`ems.gui`)

`public static void main(String[] args)`:

```
1. Theme.applyLookAndFeel();
2. Inside SwingUtilities.invokeLater:
   - FileHandler fh = new FileHandler("data/employees.csv", "data/departments.csv");
   - DepartmentManager dm = new DepartmentManager(fh);
   - EmployeeManager   em = new EmployeeManager(dm, fh);
   - AuthService       auth = new AuthService();
   - try { dm.loadData(); em.loadData(); }          // departments FIRST
     catch (DataStorageException e) { show "Could not load saved data:\n<message>\nThe app will close so your files are not overwritten."; System.exit(1); }
   - showLogin()
```
- `showLogin()` → `new LoginFrame(auth, () -> showMain()).setVisible(true)`.
- `showMain()` → `new MainFrame(em, dm, () -> showLogin()).setVisible(true)`.

The **same managers** are reused after logout, so no data is reloaded or lost.

Self-test: the full workflow in section 14.

### 13.7 Your extra duties
- **#15 Screenshots:** login, dashboard, add, view, search/update, departments. Save in `docs/screenshots/`.
- **#17 Submission README:** later, a separate clean file for the doctor (group IDs, description, run instructions, credentials, file format and location).

---

## 14. Integration checklist

All four run this together once everything is merged (issue #14). **Every failure becomes a bug issue with the owner label.**

Start from a **clean state** (delete the `data` folder).

| # | Step | Expected |
|---|---|---|
| 1 | Start the app | Login window appears, no console errors. |
| 2 | Login empty / wrong / `admin` + `admin123` | Messages for the first two, dashboard for the last. |
| 3 | Open Departments | The 5 default departments are listed. |
| 4 | Add `Legal` (id 6); add `legal` (id 7); add id 6 again | First works, the other two are rejected with clear messages. |
| 5 | Add a **full-time** employee (15000 + 2000) | `Employee added successfully!` |
| 6 | Add a **part-time** employee (100 × 80) | Added. |
| 7 | View employees | Salaries show **17,000.00** and **8,000.00**. |
| 8 | Add with an existing ID, letters in age, negative bonus, empty name, a name with a comma | Each rejected with a clear message, nothing added, red highlight on the right field. |
| 9 | Search by ID, by name, by department (try UPPER case), by a missing ID | Correct results; `No matching employees found` for the missing one. |
| 10 | Select an employee, change data, update; also try changing the ID to an existing one | Update works; duplicate rejected. |
| 11 | Press Update / Delete with nothing selected | Friendly message, no crash. |
| 12 | Delete → Cancel, then Delete → Yes | Cancel keeps it, Yes removes it. |
| 13 | Try to delete a department that has employees | Refused with the count. |
| 14 | Rename a department | Employees show the new name everywhere. |
| 15 | Add a department, then open Add Employee | The new department is in the combo (refresh works). |
| 16 | **Close the app and reopen it** | Every department and employee is back with the right type and salary. |
| 17 | Logout, login again | Works, data is still there. |
| 18 | Open `data/*.csv` in Notepad | Matches section 9.4. |
| 19 | Delete `data/employees.csv` only, start the app | Starts with an empty employee list, no crash. |
| 20 | Break a CSV line by hand, start the app | A clear message and the app closes, **file not overwritten**. |

---

## 15. Lab requirements to code map

| Lab requirement | Where |
|---|---|
| Login (username, password, Login, Exit, error message) | `LoginFrame`, `AuthService` |
| Dashboard with welcome message and logout | `MainFrame`, `DashboardPanel` |
| Add employee, form changes with type, success message | `EmployeeFormPanel`, `AddEmployeePanel` |
| View all in a `JTable` with the correct salary per type | `ViewEmployeesPanel` |
| Update (select → form → validate → save → refresh) | `SearchUpdatePanel`, `EmployeeManager.updateEmployee` |
| Delete with confirmation | `ViewEmployeesPanel.handleDelete` |
| Search by ID and by department (case-insensitive) | `SearchUpdatePanel`, `EmployeeManager` |
| Filter by department | `ViewEmployeesPanel` |
| Departments: add, rename, delete, no duplicates, `JComboBox` | `DepartmentManager`, `DepartmentPanel`, `EmployeeFormPanel` |
| File save/load, types rebuilt, errors handled | `FileHandler` |
| Validation rules 1 to 11 | `Validator`, `EmployeeManager`, forms |
| Separate GUI, logic, files | packages `gui`, `service`, `storage` |
| UML diagram matches the code | `docs/` (issues #16, #19) |

---

## 16. For quick preparation: questions we must be able to answer

**The four OOP principles in this project**

| Principle | Where |
|---|---|
| **Encapsulation** | Private fields with getters/setters in the model; managers return copies of their lists. |
| **Inheritance** | `FullTimeEmployee` and `PartTimeEmployee` extend `Employee`; frames and panels extend `JFrame`/`JPanel`. |
| **Polymorphism** | `calculateSalary()` and `toCsvLine()` are called through an `Employee` reference; no `if (type == …)` for salary. `Refreshable.refresh()` is called on different panels. |
| **Abstraction** | `Employee` is abstract with abstract methods; `Refreshable` is an interface. |

**Questions you should be able to answer**

- How do you add a new employee type, for example `Intern`? *(New subclass, new enum value, new fields in the form, one new case in `FileHandler.parseEmployee`.)*
- Why does `EmployeeManager` validate again if the form already did? *(The manager is the real guard; the form is for user experience.)*
- Why is `writeAtomically` written like that? *(A crash while writing cannot corrupt the real file.)*
- Why do managers return copies? *(So the GUI cannot change the list behind the manager's back.)*
- Why do commas matter in the CSV? *(They would split a field in the wrong place, so `Validator` rejects them.)*
- Why does `Department.toString()` return the name? *(The combo box displays `toString()`.)*
- Why are the exceptions unchecked? *(Fewer `throws` clauses; the GUI catches them in one known place.)*
- What happens if the data file is corrupted? *(We throw, show the message and close, so the next save cannot overwrite the data.)*
- Where is the known design trade-off? *(`Validator.validateEmployee` uses `instanceof`; `parseEmployee` uses a switch on the type.)*

---

## 17. Git troubleshooting

| Problem | What to do |
|---|---|
| `push` rejected: *fetch first* / *non-fast-forward* | Someone pushed before you. `git pull --rebase`, then `git push`. |
| `You have unstaged changes` on pull | `git add .` and `git commit -m "wip"` first, then `git pull --rebase`. |
| **Conflict** (files with `<<<<<<<` markers) | Stop. Do not delete things at random. Open the conflicted file in your IDE's merge tool, keep both changes where it makes sense, then `git add <file>`, `git rebase --continue`. If unsure, **send a screenshot to the group**. |
| `rebase in progress` and you are lost | `git rebase --abort` returns you to the state before the pull. Then ask for help. |
| Committed the wrong file | Before pushing: `git reset --soft HEAD~1`, unstage the file, commit again. |
| Pushed a broken build | Fix quickly and push again. The CI badge turns green when it compiles. |
| `.idea/` or `out/` shows up in `git status` | It should be ignored. Make sure `.gitignore` is up to date (`git pull`). |
| Forgot to pull and edited the same file as someone else | That is exactly why you only edit your own classes. Ask the owner. |
| Asked for a password on push | Use the browser sign-in that Git opens, or GitHub Desktop. |

**Golden rules:** pull before push, small commits, never force, your own files only, ask when stuck.
