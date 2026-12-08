# Team Workload & Implementation Division (4 Members)
## Campus Event Management System (Scenario B)

**Source Architecture:** [SRS.md](./SRS.md) & [Campus_Event_Management_UML.puml](./Campus_Event_Management_UML.puml)  
**Total Assigned Types:** 30 Java types *(excluding `IEventView` and `ConsoleView` as requested)*  

---

## 1. Workload Balancing Summary

Rather than dividing naively by raw class count (where a 5-line `enum` or interface would falsely equal a 160-line `Facade` or `Controller`), the 30 types are grouped by **cohesive modules/design patterns** and balanced by **actual logic complexity and estimated lines of code (~330–370 LOC per member)**:

| Member | Module & Design Pattern Ownership | Type Count | Complexity Breakdown | Est. Effort |
| :--- | :--- | :---: | :--- | :---: |
| **Mariam** | **Accounts & JSON Persistence** (`Template Method`) | **10** | 5 small domain POJOs/enum + 1 CRUD model + 1 abstract template + 3 JSON handlers | **~25%** |
| **Farida** | **Event Catalog & Lifecycle** (`State`) | **8** | 1 enum + 1 interface + 1 context entity + 4 concrete states + 1 event model | **~25%** |
| **Kevin** | **Registrations, Waiting List & Notifications** (`Strategy` + `Observer`) | **9** | 3 interfaces + 2 small entities + 2 strategies + 1 observer + 1 core registration model | **~25%** |
| **3adawy** | **System Integration, Control Flow & Demo** (`Facade` + `MVC Controller`) | **3** | 0 boilerplate POJOs — 3 large, high-logic orchestration & control-flow classes | **~25%** |

> **Excluded from this division (per team decision):** `IEventView` and `ConsoleView`.

---

## 2. Detailed Member Assignments

### Mariam — User Accounts & JSON Persistence Module
**Design Pattern Owned:** **Pattern 5: Template Method** (`JsonHandler<T>` hierarchy)  
**Why Cohesive:** Owns the entire user account hierarchy (`Person` & subclasses), account management (`PersonModel`), and the `Template Method` JSON persistence layer (including polymorphic serialization of `Person` subclasses in `AccountJsonHandler`).

| Class / Type | Kind | Key Implementation Responsibilities | Complexity |
| :--- | :--- | :--- | :---: |
| `Role` | `enum` | Defines `STUDENT`, `STAFFMEMBER`, `EVENTMANAGER`. | Very Low |
| `Person` | `abstract class` | Base user fields (`id`, `name`, `email`, `password`, `role`, `notifications`), `idCounter` helpers, `checkPassword()`, notification getters/adders. | Low–Med |
| `Student` | `class` | Extends `Person`; adds `facultyId` and getters/setters. | Low |
| `StaffMember` | `class` | Extends `Person`; adds `title` and getters/setters. | Low |
| `EventManager` | `class` | Extends `Person`; manager account constructor. | Very Low |
| `PersonModel` | `class` | Manages in-memory `accounts`, duplicate-email check on `createAccount()`, `authenticate()`, `findById()`, `findByEmail()`, and `saveChanges()`. | Medium |
| `JsonHandler<T>` | `abstract class` | **Template Method base:** implements `{final} loadAll()` and `{final} saveAll()`, file creation/existence check, outer JSON array I/O, `IOException` handling, and declares `parseItem()`, `serializeItem()`, `postLoad()`. | High |
| `AccountJsonHandler` | `class` | Extends `JsonHandler<Person>`; polymorphic parsing/serialization (`Role` → `Student` / `StaffMember` / `EventManager`) + user `Notification` array + `postLoad()` ID counter sync. | Med–High |
| `EventJsonHandler` | `class` | Extends `JsonHandler<Event>`; maps `Events.json` fields and overrides `postLoad()` to call `syncStateFromStatus()` and sync `Event` ID counter. | Medium |
| `RegistrationJsonHandler` | `class` | Extends `JsonHandler<Registration>`; maps `Registrations.json` entries preserving list order for the FIFO waiting list. | Low–Med |

---

### Farida — Event Catalog & Lifecycle State Module
**Design Pattern Owned:** **Pattern 6: State** (`EventState` hierarchy & `Event` context)  
**Why Cohesive:** Owns everything related to `Event` entities, their four lifecycle statuses (`Available`, `Fully booked`, `Finished`, `Cancelled`), valid state transitions, state-based rejections, and the `EventModel` catalog.

| Class / Type | Kind | Key Implementation Responsibilities | Complexity |
| :--- | :--- | :--- | :---: |
| `EventStatus` | `enum` | Defines `AVAILABLE`, `FULLY_BOOKED`, `FINISHED`, `CANCELLED`. | Very Low |
| `Event` | `class` | **State Context & Domain Entity:** event attributes, seat counter (`increment`/`decrementAvailableSeats()`), `syncStateFromStatus()`, and delegation of `requestSeat()`, `releaseSeat()`, `updateDetails()`, `cancel()`, `finish()` to `currentState`. | Med–High |
| `EventState` | `interface` | Declares `onRegister()`, `onSeatReleased()`, `onUpdate()`, `onCancel()`, `onFinish()`, `getStatus()`. | Low |
| `AvailableState` | `class` | Allocates confirmed seat, decrements `availableSeats`, transitions `Event` to `FullyBookedState` when seats hit `0`, handles updates/cancellations/finishing. | Medium |
| `FullyBookedState` | `class` | Checks `event.hasWaitingList()` (routes to waitlist if `true`, throws rejection if `false`); on seat release, stays full if a waitlisted user was promoted or transitions back to `AvailableState` if waitlist was empty. | Med–High |
| `FinishedState` | `class` | Rejects new registrations, seat releases, updates, and cancellations with clear error messages (**FR-9**). | Low |
| `CancelledState` | `class` | Rejects new registrations, seat releases, updates, and duplicate cancellations with clear error messages (**FR-9**). | Low |
| `EventModel` | `class` | Manages `events` catalog (`createEvent()`, `updateEvent()`, `cancelEvent()`, `findById()`, `getAllEvents()`, `searchEvents()`), persists via `JsonHandler<Event>`, and implements `EventSubject` to notify participants on event update/cancel. | Med–High |

---

### Kevin — Registrations, Waiting List & Notifications Module
**Design Patterns Owned:** **Pattern 2: Strategy** + **Pattern 3: Observer**  
**Why Cohesive:** `RegistrationModel` is both the **Strategy Context** (applying Student vs. Staff policies during registration/waitlisting) and a primary **Observer Subject** (triggering `ParticipantNotificationObserver` on registration, unregistration, and automatic FIFO waiting-list promotion).

| Class / Type | Kind | Key Implementation Responsibilities | Complexity |
| :--- | :--- | :--- | :---: |
| `Registration` | `class` | Domain record (`eventId`, `participantId`, `waitlisted`, `timestamp`) linking a `Person` to an `Event`. | Low |
| `RegistrationStrategy` | `interface` | Declares `validateEligibility(...)` and `insertIntoWaitlist(...)`. | Low |
| `StudentRegistrationStrategy` | `class` | Enforces student active-registration cap (`MAX_ACTIVE_REGISTRATIONS = 3`) and appends waitlisted students at the end of the FIFO waiting list. | Low–Med |
| `StaffRegistrationStrategy` | `class` | Enforces staff privileges (`MAX_ACTIVE_REGISTRATIONS = 10` and priority waitlist insertion ahead of waitlisted students). | Medium |
| `Notification` | `class` | Value/entity object (`message`, `timestamp`, `toString()`) stored chronologically per user. | Low |
| `EventSubject` | `interface` | Declares `attach()`, `detach()`, `notifyObservers()`. | Very Low |
| `EventObserver` | `interface` | Declares `update(event, recipients, message)`. | Very Low |
| `ParticipantNotificationObserver` | `class` | Creates timestamped `Notification`, appends it in receipt order to each recipient `Person`, and persists via `personModel.saveChanges()`. | Low–Med |
| `RegistrationModel` | `class` | **Core Registration & FIFO Waitlist Engine:** duplicate check (**FR-9**), Strategy execution, seat vs. waitlist placement, `unregister()` with automatic promotion of the 1st waitlisted participant (**FR-6**), confirmed/waitlisted queries, and `EventSubject` notifications. | High |

---

### 3adawy — Facade, MVC Controller & System Integration Module
**Design Patterns Owned:** **Pattern 4: Facade** + **Pattern 1: MVC (`AppController` & Bootstrap)**  
**Why Equal Workload Despite 3 Classes:** Contains **zero** trivial getters/setters or small interfaces—all 3 classes are dense orchestration, menu-routing, authorization, error-handling, and end-to-end integration classes.

| Class / Type | Kind | Key Implementation Responsibilities | Complexity |
| :--- | :--- | :--- | :---: |
| `CampusEventFacade` | `class` | **Unified Subsystem Facade (14 API operations):** wires the 3 models, 3 JSON handlers, and `ParticipantNotificationObserver`; selects `RegistrationStrategy` by role; enforces `ensureManagerRole()` on admin operations; coordinates cross-model workflows (`signUp`, `login`, `addEvent`, `updateEvent`, `cancelEvent`, `registerForEvent`, `unregisterFromEvent`, `getNotifications`, participant view/search, and manager manual register/unregister with custom messages). | Very High |
| `AppController` | `class` | **MVC Controller:** manages `currentUser` session state, drives the `IEventView` contract (`handleAuthLoop`, `handleSignUp`, `handleLogin`, `handleLogout`, `handleStudentOrStaffMenu`, `handleEventManagerMenu`), routes all commands through `CampusEventFacade`, and catches/displays validation rejections cleanly via `view.showError(...)`. | Very High |
| `Main` | `class` | **Application Entry & Minimum Demo Seeder:** bootstraps `CampusEventFacade`, `IEventView`, and `AppController`; implements `seedSampleDataIfNeeded()` and ensures the Scenario B minimum demonstration sequence (Section 6.1 of [SRS.md](./SRS.md)) runs reproducibly out of the box. | Medium |

---

## 3. Recommended Parallel Build Order (Zero Merge Conflicts)

1. **Step 1 — Shared Contracts & Skeletons First (~30 mins):**
   - Commit empty class/interface signatures matching [Campus_Event_Management_UML.puml](./Campus_Event_Management_UML.puml) (`Role`, `EventStatus`, `Person`, `Event`, `Registration`, `Notification`, `EventState`, `RegistrationStrategy`, `EventSubject`, `EventObserver`) so all 4 members can compile and code in parallel immediately.
2. **Step 2 — Parallel Module Implementation:**
   - **Member 1, Member 2, and Member 3** implement and unit-test their respective models, patterns, and JSON handlers independently.
   - **Member 4** implements `CampusEventFacade` and `AppController` against the agreed method signatures (plus `IEventView` once ready).
3. **Step 3 — End-to-End Integration & Discussion Prep:**
   - Connect `Main` → `AppController` → `CampusEventFacade` → Subsystems → JSON files, run the Section 6.1 minimum demonstration checklist, and conduct a short team walkthrough so all 4 members can explain every class and pattern during the individual discussion.
