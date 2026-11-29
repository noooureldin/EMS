# EMS diagrams

Every diagram is a draw.io file (`.drawio`). Open it with **draw.io Desktop**, the **Draw.io Integration** extension for VS Code, or `app.diagrams.net` (File > Open from > Device).

**Easiest way to browse:** open `00-all-diagrams.drawio`. All 20 diagrams are pages (tabs at the bottom) of that one file.

## UML diagrams

| File | What it shows | Open it when you want to... |
|---|---|---|
| `class-diagram.drawio` | Every class, its fields and methods, and how classes relate. **This is the contract.** | know the exact name, parameters and return type of a method |
| `usecase-diagram.drawio` | What the Admin / HR employee can do | understand the features and the scope |
| `sequence-1-startup.drawio` | Application start: create objects, load files, seed departments, file errors | write `Main`, `loadData()`, `FileHandler.load...` |
| `sequence-2-login.drawio` | Login check and opening the main window | write `LoginFrame`, `AuthService` |
| `sequence-3-add-employee.drawio` | Add employee: form validation, manager checks, save, rollback | write `EmployeeFormPanel`, `AddEmployeePanel`, `EmployeeManager.addEmployee` |
| `sequence-4-search-update.drawio` | Search, select a row, edit, update | write `SearchUpdatePanel`, `EmployeeManager.updateEmployee` |
| `sequence-5-delete-employee.drawio` | Delete with confirmation and cancel | write `ViewEmployeesPanel.handleDelete` |
| `sequence-6-departments.drawio` | Add, rename and delete departments | write `DepartmentPanel`, `DepartmentManager` |
| `activity-add-employee.drawio` | The Add Employee flow as a flowchart, with the error paths | see the whole flow in one picture |
| `state-diagram.drawio` | The screens the application moves between | understand navigation and logout |
| `object-diagram.drawio` | A snapshot of real objects while the app runs | see how the objects point to each other |
| `package-diagram.drawio` | The layers (gui, service, storage, model) and who may use whom | know where a new class belongs |

## GUI wireframes (`gui/`)

| File | What it shows |
|---|---|
| `navigation.drawio` | How the screens connect |
| `wireframe-1-login.drawio` | Login screen |
| `wireframe-2-dashboard.drawio` | Dashboard |
| `wireframe-3-add-employee.drawio` | Add Employee form |
| `wireframe-4-view-employees.drawio` | View Employees table |
| `wireframe-5-search-update.drawio` | Search and Update |
| `wireframe-6-departments.drawio` | Departments |
| `theme-and-layout-rules.drawio` | Colors, fonts, spacing and message rules (matches `Theme.java`) |

## Colors

| Color | Meaning |
|---|---|
| Yellow | GUI (Swing windows and panels) |
| Green | Service layer (managers, validator, login check) |
| Red / pink | Storage (file handling, CSV) |
| Blue | Model (class diagram) or a user goal (use case diagram) |
| Orange | Error handling (activity diagram) |
| Cream note | A design decision or an explanation |

**Inside the sequence diagrams** each diagram sits in a blue frame, and the `alt` / `opt` areas are colored by outcome:

| Area color | Meaning |
|---|---|
| Light green, dark green label | **Accepted**: the action goes through |
| Light red, dark red label | **Not accepted**: rejected, an error or a cancel (nothing changes) |

Every diagram has a **Legend** box that explains its own symbols.

## Rules

- The **class diagram is the contract**. Names in the code must match it. If the contract changes, update the diagram in the same commit and tell the group.
- Messages shown on screen (for example `Incorrect username or password`) come from the message catalog in `docs/TEAM-GUIDE.md`, section 9.3. Wireframes and sequence diagrams use the same texts.
- **Only the lead (Omar) edits the diagrams.** Send changes to him in the group. These files are one long line of XML, so two people editing them causes conflicts that are very hard to fix.
- **`00-all-diagrams.drawio` is generated.** Never edit it by hand. After you change any diagram, rebuild it and commit it together with the change:
  `powershell -ExecutionPolicy Bypass -File scripts\build-all-diagrams.ps1`
- In draw.io keep **File > Properties > Compressed** switched off before saving. A compressed file cannot be read or merged.
- Before submission: when the code is finished, we check the class diagram against the real code, then exports it (File > Export as > PDF).
