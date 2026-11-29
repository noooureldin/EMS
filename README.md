# Employee Management System (EMS)

![build](https://github.com/noooureldin/EMS/actions/workflows/build.yml/badge.svg)

Desktop application for managing a company's employees and departments.
Programming II, Lab 7, Alexandria University (Faculty of Engineering, CCE), Fall 2026.

**Stack:** Java (JDK 11 or newer, any version) · Swing · CSV file storage · OOP (encapsulation, inheritance, polymorphism, abstraction)

## Start here

| I want to... | Go to |
|---|---|
| Set up my IDE and run the app | [Team guide: local setup](docs/TEAM-GUIDE.md#3-local-setup-in-any-ide) |
| Know how to pull, commit and push | [Team guide: daily workflow](docs/TEAM-GUIDE.md#4-daily-workflow) |
| See what I have to build (every class and method) | [Team guide: team split](docs/TEAM-GUIDE.md#8-team-split-and-build-order) |
| Test my work before pushing | [Team guide: testing](docs/TEAM-GUIDE.md#5-how-to-test-your-work-before-pushing) |
| Check the shared rules, messages and file format | [Team guide: shared reference](docs/TEAM-GUIDE.md#9-shared-reference) |
| Run the final checklist | [Team guide: integration checklist](docs/TEAM-GUIDE.md#14-integration-checklist) |

## Quick start

```bash
git clone https://github.com/noooureldin/EMS.git
cd EMS
```
Open the folder in your IDE, mark `src` as the source root, run `ems.gui.Main` with the project folder as the working directory.
Command line (Mac / Linux / Git Bash): `./scripts/run.sh`

Demo login: `admin` / `admin123`

## Every time you work

```bash
git pull --rebase
# ... code and test ...
git add .
git commit -m "feat: short description"
git push
```
Always pull before you push, and only edit your own classes.

## Repository map

| Path | Content |
|---|---|
| `src/ems/model` | Employee types and Department |
| `src/ems/service` | Managers, validation, login logic |
| `src/ems/storage` | File reading and writing (CSV) |
| `src/ems/gui` | Swing windows and panels |
| `data/` | CSV files created at run time (git-ignored) |
| `docs/` | Team guide, class diagram, screenshots |

Use the repository **Issues** to track tasks.
