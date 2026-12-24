# Campus Event Management System

A desktop application for managing campus events and registrations, built with **Java** and **JavaFX** to demonstrate object-oriented design patterns.

| | |
|---|---|
| **Course** | CSE336s: Software Design Patterns (Fall 2026) |
| **Assigned scenario** | Scenario B: Campus Event Management |
| **Team ID** | `[Add Team ID]` |
| **Java version** | JDK 17 or newer |

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Team Members](#team-members)
- [Design Patterns](#design-patterns)
- [Project Structure](#project-structure)
- [Requirements and Dependencies](#requirements-and-dependencies)
- [Getting Started](#getting-started)
- [Sample Accounts](#sample-accounts)
- [User Guide](#user-guide)
- [Demo Walkthrough](#demo-walkthrough)
- [Data Storage](#data-storage)
- [Troubleshooting](#troubleshooting)
- [Documentation](#documentation)

## Overview

Campus events have limited seats and different kinds of users. This system lets students and staff find and register for events, and lets event managers create and manage them.

The application follows the **Model–View–Controller** architecture and stores its data in local JSON files, so no database server is needed.

## Features

**Students and staff**

- Create an account and log in.
- Browse events, search by title or ID, and filter by status.
- See the number of available seats.
- Register, join a waiting list, or unregister.
- Receive notifications about registrations and event changes.

**Event managers**

- Create, edit, and cancel events.
- View and search the participants of an event.
- Register or remove a user, with an optional message.

**Business rules**

| Rule | Behaviour |
|---|---|
| Student limit | Up to 3 confirmed registrations |
| Staff limit | Up to 10 confirmed registrations |
| Waiting list | Optional for each event. The first waiting user is promoted when a seat is freed. |
| Priority | Staff are placed ahead of students on the waiting list. |
| Invalid requests | Duplicate, full, and closed-event requests are rejected. |

## Team Members

| Name | ID | Main responsibility |
|---|---|---|
| Mariam Maged | 2300670 | Accounts and JSON storage (Template Method) |
| Asmaa Salaheldin | 2300181 | Event lifecycle (State) |
| Youssef Mohamed Ahmed Eladawy | 2300578 | Integration (Facade, MVC controller) |
| Kevin Hany Beshara | 2300381 | Registration and notifications (Strategy, Observer) |

## Design Patterns

| Pattern | Problem it solves | Main classes |
|---|---|---|
| **MVC** | Keeps the user interface separate from business rules and data. | `JavaFxView`, `AppController`, model package |
| **Strategy** | Students and staff follow different registration rules. | `RegistrationStrategy`, `StudentRegistrationStrategy`, `StaffRegistrationStrategy` |
| **Observer** | Users must be informed of changes without coupling the models to notification logic. | `EventSubject`, `EventObserver`, `ParticipantNotificationObserver` |
| **Facade** | One user action involves several models, rules, and files. | `CampusEventFacade` |
| **Template Method** | All JSON files share the same load and save steps. | `JsonHandler<T>` and its three subclasses |
| **State** | The allowed operations depend on the event status. | `EventState`, `AvailableState`, `FullyBookedState`, `FinishedState`, `CancelledState` |

MVC, Strategy, and Observer are the compulsory patterns. Facade, Template Method, and State are the additional patterns.

**Event status flow:** `Available` and `Fully booked` change with the number of free seats. `Finished` and `Cancelled` are final.

## Project Structure

```text
Campus-Event-Management-System/
├── src/
│   ├── Main.java            # Application entry point
│   ├── controller/          # AppController
│   ├── view/                # JavaFX screens, dialogs, and styles
│   └── model/
│       ├── entity/          # Domain classes
│       ├── facade/          # Facade
│       ├── service/         # Person, Event, and Registration models
│       ├── strategy/        # Registration policies
│       ├── observer/        # Notifications
│       ├── state/           # Event states
│       └── persistence/     # JSON handlers
├── data/                    # Sample data (JSON)
├── lib/                     # Third-party JAR files
└── Docs/                    # Specification, SRS, UML, and report
```

## Requirements and Dependencies

| Dependency | Version | Notes |
|---|---|---|
| JDK | 17 or newer | Required |
| [JavaFX SDK](https://openjfx.io/) | 20 or newer (21 recommended) | Download separately |
| [JSON-java](https://github.com/stleary/JSON-java) | 20251224 | Included in `lib/` |
| Apache NetBeans | Recent version | Optional |

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/KevinHany2111/Campus-Event-Management-System.git
cd Campus-Event-Management-System
```

### 2. Run with NetBeans

1. Select **File > New Project > Java with Ant > Java Project with Existing Sources**.
2. Add the `src` folder as the source folder.
3. Open **Project Properties > Libraries** and add `lib/json-20251224.jar` and the JAR files from the JavaFX SDK `lib` folder.
4. Under **Run**, set the main class to `Main`.
5. Set **VM Options**, using your own JavaFX path:

   ```text
   --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls
   ```

6. Set the **Working Directory** to the repository root, so the `data/` folder is found.
7. Run the project.

### 3. Or run from the command line

Run these commands from the repository root. Replace the JavaFX path with your own.

**Windows (PowerShell)**

```powershell
$FX = "C:\javafx-sdk-21\lib"
$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }

javac --module-path $FX --add-modules javafx.controls -cp lib/json-20251224.jar -d out $sources
Copy-Item src/view/styles.css out/view/
java --module-path $FX --add-modules javafx.controls -cp "out;lib/json-20251224.jar" Main
```

**macOS / Linux**

```bash
FX=/path/to/javafx-sdk-21/lib

javac --module-path "$FX" --add-modules javafx.controls -cp lib/json-20251224.jar -d out $(find src -name "*.java")
cp src/view/styles.css out/view/
java --module-path "$FX" --add-modules javafx.controls -cp "out:lib/json-20251224.jar" Main
```

## Sample Accounts

| Role | Email | Password |
|---|---|---|
| Event Manager | `1234` | `1234` |
| Student | `mona@uni.edu` | `1234` |
| Staff | `ahmed@uni.edu` | `1234` |

These accounts are for demonstration only.

## User Guide

### Create an account and log in

1. Open the application and select **Sign up**.
2. Enter your full name, email, and password.
3. Choose your role. Students enter a **Faculty ID**, and staff enter a **Job title**.
4. Select **Create account**. Next time, use **Log in**.

### Students and staff

| Task | Steps |
|---|---|
| Find an event | Open **Events**, then search by title or ID, or filter by status. |
| Register | Select an event and choose **Register**. |
| Join a waiting list | Select a fully booked event and choose **Join waiting list**. |
| Unregister | Select the event, choose **Unregister**, and confirm. |
| Read notifications | Open **Notifications**. |

### Event managers

| Task | Steps |
|---|---|
| Create an event | Choose **New event**, fill in the details, then **Create event**. |
| Edit or finish an event | Select the event, choose **Edit**, change the details or status, then **Save changes**. |
| Cancel an event | Select the event, choose **Cancel event**, and confirm. This cannot be undone. |
| View participants | Select the event and choose **Participants**. |
| Add or remove a user | In **Participants**, choose **Register a user** or **Unregister a user**, then enter the user ID. |

The capacity and waiting list setting cannot be changed after an event is created.

## Demo Walkthrough

**Before you start:** use the original data files, so the two new events receive IDs **7** and **8**. To restore them, run `git checkout -- data/`.

| # | Action | Expected result | Patterns |
|---|---|---|---|
| 1 | **Manager:** create "Demo Talk" (1 seat, with waiting list) and "Demo Lab" (1 seat, no waiting list). | Two new events appear. | MVC, Facade |
| 2 | Sign up **Student 1** and register for Demo Talk. | Registration is confirmed. The event is now fully booked. | State |
| 3 | Sign up **Student 2**, join the waiting list, then click again. | Student 2 is waitlisted. The duplicate request is rejected. | Strategy |
| 4 | Sign up a **Staff** user and join the waiting list. | Staff is placed ahead of Student 2. | Strategy |
| 5 | **Student 1:** unregister from Demo Talk, then open Notifications. | Staff is promoted and notified. | Strategy, Observer |
| 6 | **Student 1:** register for Demo Lab. **Student 2:** try the same. | Student 2 is rejected: the event is full and has no waiting list. | State |
| 7 | **Student 2:** register for events 3, 4, and 6, then 5. | The fourth registration is rejected (limit of 3). | Strategy |
| 8 | **Manager:** view Demo Talk participants, edit its date, cancel it, then cancel it again. | Users are notified. The second cancellation is rejected. | Observer, State |
| 9 | **Student 2:** open Notifications. **Student 1:** register for Demo Talk. | Update and cancellation notices appear. The registration is rejected. | Observer, State |
| 10 | Close the application and open it again. | All changes are still there. | Template Method |

## Data Storage

| File | Content |
|---|---|
| `data/Accounts.json` | Users and their notifications |
| `data/Events.json` | Event details, seats, and status |
| `data/Registrations.json` | Confirmed and waitlisted registrations |

The application updates these files automatically.

## Troubleshooting

| Problem | Solution |
|---|---|
| "JavaFX runtime components are missing" | Add the `--module-path` and `--add-modules` VM options. |
| `cannot find symbol: CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN` | Use JavaFX 20 or newer. |
| Sample events or accounts do not appear | Run the application from the repository root. |
| The window has no styling | Make sure `styles.css` is copied to `out/view/`. |

## Documentation

- [Software Requirements Specification](Docs/SRS.md)
- [UML Class Diagram (PDF)](Docs/Campus_Event_Management_Final_UML.pdf)
- [UML Class Diagram (SVG)](Docs/Campus_Event_Management_Final_UML.svg)
- [Design Report](Docs/Campus_Event_Management_Design_Report.pdf)
- [Course Project Specification](Docs/CSE336s_Fall_2026_Course_Project_Specification.pdf)
