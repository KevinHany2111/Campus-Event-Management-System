# Software Requirements Specification (SRS)
## Campus Event Management System (Scenario B)

**Course:** CSE336s — Software Design Patterns (Fall 2026)  
**Technology Stack:** Java (NetBeans) • Local JSON File Persistence  
**Team Size:** 4 Members  
**Assigned Scenario:** Scenario B — Campus Event Management  

---

## 1. Project Overview & Guiding Principle

The **Campus Event Management System** is a lightweight Java application for creating, discovering, registering for, and managing university campus events. 

### Core Design Philosophy: Simplicity First
The primary objective of this project is the **clean, accurate, and justifiable application of six object-oriented design patterns** rather than feature volume or UI/infrastructure complexity:
- **Zero Scope Creep:** Only the exact features defined in the team's functional requirements and course specification are included.
- **Shortest Design & Implementation Path:** Every requirement is fulfilled using the most direct, cohesive, and loosely coupled object-oriented structure possible so all four team members can easily implement, trace, and explain every class and relationship.

---

## 2. Project Scope & Boundaries

### 2.1 In-Scope
- Account **Sign Up** and **Login** across three user roles: **Student**, **Staff**, and **Event Manager**.
- **Event lifecycle management** by Event Managers (add, update, cancel events; search/view registered participants; manually register/unregister participants).
- **Event discovery and seat counter tracking** for Students and Staff (search events and check available seats using a simple integer counter).
- **Role-based event registration & unregistration** applying distinct registration policies for Students vs. Staff.
- **FIFO Waiting List** (infinite capacity when enabled on an event) with **automatic seat promotion** when a registered participant unregisters.
- **Chronological in-app notifications** triggered on registration, unregistration, waitlist promotion, and event updates/cancellations.
- **Input & business rule validation** rejecting duplicate registrations, full-event registrations when no waiting list is allowed, and invalid cancellations.
- **Lightweight local persistence** using three JSON files (`Accounts.json`, `Events.json`, `Registrations.json`).

### 2.2 Out-of-Scope (Explicit Exclusions)
- **No Seat IDs or Venue Seat Maps:** Capacity is tracked strictly as an integer (`availableSeats` increasing/decreasing between `0` and `capacity`).
- **No External Databases or Servers:** No SQL/NoSQL database servers, networking, or third-party REST APIs.
- **No Real External Messaging:** No real email, SMS, or push notification gateways (notifications are stored and viewed inside the system).
- **Scenario B Exclusions:** No online payments/fees, QR-code scanning, ticket printing, or external calendar integration.

---

## 3. User Roles & Functional Requirements

### 3.1 User Roles
| Role | Description |
| :--- | :--- |
| **Student** | Browses/searches events, registers/unregisters under the **Student Registration Policy**, joins waiting lists when applicable, and views notifications in order received. |
| **Staff** (`StaffMember`) | Browses/searches events, registers/unregisters under the **Staff Registration Policy**, joins waiting lists when applicable, and views notifications in order received. |
| **Event Manager** (`EventManager`) | Creates, updates, and cancels campus events; views/searches registered participants; manually registers or unregisters specific participants with notification messages. |

---

### 3.2 Detailed Features

#### FR-1: Account Sign Up & Login (All Roles)
1. Any user (`Student`, `Staff`, `Event Manager`) can **Sign Up** for a new account (storing `id`, `name`, `email`, `password`, `role`, and minimal role attributes such as `facultyId` for Students or `title` for Staff).
2. Duplicate account sign-ups using an already registered email must be rejected.
3. Existing users can **Log In** using their `email` and `password` to access role-appropriate operations.

#### FR-2: Event Creation, Update & Cancellation (Event Manager)
1. **Add Event:** An Event Manager can create an event with:
   - `id` (unique identifier)
   - `title`
   - `date`
   - `location`
   - `capacity` (maximum integer number of confirmed seats)
   - `availableSeats` (initialized equal to `capacity`)
   - `registrationStatus` — one of: `Available`, `Fully booked`, `Finished`, `Cancelled`
   - `hasWaitingList` (`boolean` — whether the event accepts waitlisted participants once full)
2. **Update Event:** An Event Manager can modify event details (e.g., `date`, `location`, `title`, or status). Updating an event **automatically notifies all currently registered participants**.
3. **Cancel Event:** An Event Manager can cancel an event (`registrationStatus = Cancelled`), which **automatically notifies all currently registered participants**.

#### FR-3: Participant Inspection & Manual Management (Event Manager)
1. **View & Search Participants:** An Event Manager can view and search all registered participants of an event, displaying each participant's `name`, `email`, and `Role`.
2. **Manual Register / Unregister:** An Event Manager can manually register or unregister any participant for an event and **notify that participant with a descriptive message**.

#### FR-4: Event Search & Seat Availability (Student & Staff)
1. Students and Staff can list or search events (e.g., by title or ID) and view event details including `registrationStatus` and the current `availableSeats` count.

#### FR-5: Event Registration & Role Policies (Student & Staff)
1. Students and Staff can request to register for an event.
2. Eligibility and registration rules are evaluated dynamically based on the participant's role (**Student Policy** vs. **Staff Policy**).
3. If valid and `availableSeats > 0`:
   - The participant is registered.
   - `availableSeats` decreases by `1` (if `availableSeats` reaches `0`, status becomes `Fully booked`).
   - A confirmation notification is dispatched to the participant via the notification observer.

#### FR-6: Waiting List & Automatic Promotion
1. When an event is full (`availableSeats == 0`):
   - **If `hasWaitingList == true`:** Any newly registering participant is placed at the end of an **unbounded (infinite-capacity) FIFO waiting list** for that event and notified of their waitlist status.
   - **If `hasWaitingList == false`:** The registration attempt is **rejected** with a clear message.
2. When a confirmed participant unregisters from a full event:
   - **If the waiting list is non-empty:** The **first participant** on the waiting list is **automatically registered** into the freed seat (`availableSeats` remains `0`) and **notified** of their confirmed registration.
   - **If the waiting list is empty:** `availableSeats` increases by `1`, and if the event was `Fully booked`, its status returns to `Available`.

#### FR-7: Event Unregistration (Student & Staff)
1. Students and Staff can cancel their existing registration (or leave a waiting list) for an event.
2. Unregistering notifies the participant and triggers seat release or automatic waiting-list promotion (FR-6).

#### FR-8: Viewing Notifications (Student & Staff)
1. Students and Staff can view all their notifications **in the exact chronological order they were received** (FIFO / append order).

#### FR-9: System-Wide Validation & Error Handling
The system must explicitly check and reject invalid operations:
1. **Duplicate Registration:** Reject registering a participant who is already confirmed or already on the waiting list for that same event.
2. **Full Event Without Waiting List:** Reject registration when `availableSeats == 0` and `hasWaitingList == false`.
3. **Unavailable Event Status:** Reject participant registrations for events marked `Cancelled` or `Finished`.
4. **Invalid Cancellation / Unregistration:** Reject unregistering a participant who is neither registered nor waitlisted for the event, or cancelling an already `Cancelled`/`Finished` event.

---

## 4. Data Persistence & User Interface Decisions

### 4.1 Local JSON File Persistence (No Database Server)
Data persistence is handled locally via three structured JSON files managed through a **Template Method** persistence hierarchy (`abstract class JsonHandler<T>` and three concrete handlers):

| JSON File | Concrete Handler | Responsibility |
| :--- | :--- | :--- |
| **`Accounts.json`** | `AccountJsonHandler` | Stores all signed-up user accounts (`Student`, `StaffMember`, `EventManager`), credentials, role metadata, and each participant's ordered notification list. *(Used for account Sign Up, Login, and user lookup.)* |
| **`Events.json`** | `EventJsonHandler` | Stores all campus events (`id`, `title`, `date`, `location`, `capacity`, `availableSeats`, `registrationStatus`, `hasWaitingList`). |
| **`Registrations.json`** | `RegistrationJsonHandler` | Stores **event registrations only** (confirmed participant–event registrations and ordered waiting-list entries per event — *not* account sign-ups). |

### 4.2 User Interface (UI Status: TBD — Console vs. GUI)
- **Current Status:** Undecided between a **Console/CLI menu interface** and a simple **Swing/JavaFX GUI**.
- **Course Specification Alignment:** A console interface completely satisfies all grading criteria (no extra marks are given solely for adding a GUI).
- **Architectural Impact:** Because **MVC** strictly isolates presentation (`View`) from domain logic (`Model`) and request coordination (`Controller`), the team can build a **Console View first** (shortest path to a working, testable demo) and optionally attach or swap a GUI View later without modifying `Model` or `JsonHandler` code.

---

## 5. Design Patterns Specification & Application (Main Focus)

### 5.1 Course Pattern Requirements & Finalized Selection
Per Section 3 of the course specification, the system integrates **6 finalized design patterns**:

| Category | Rule | Team's Finalized Selection |
| :--- | :--- | :--- |
| **3 Compulsory Patterns** | Must implement **MVC**, **Strategy**, and **Observer**. | **1. MVC** *(View, Controller, Model boundaries)*<br>**2. Strategy** *(Student vs. Staff registration policies)*<br>**3. Observer** *(Participant notifications)* |
| **3 Additional Patterns** | Choose 3 distinct patterns from: `Decorator`, `Facade`, `Command`, `State`, `Proxy`, `Adapter`, `Template Method`, `Composite`, `Iterator`. | **4. Facade** *(Unified subsystem coordination)*<br>**5. Template Method** *(`JsonHandler<T>` persistence)*<br>**6. State** *(`Event` status lifecycle)* |
| **Breadth Condition** | At least **2 of the 3 additional patterns** must come from: `Command`, `State`, `Proxy`, `Adapter`, `Template Method`, `Composite`, `Iterator`. | **Fully Satisfied:** Both **`Template Method`** and **`State`** belong to the required breadth list. |
| **Supporting Idioms** | `Singleton` and `Simple Factory` may be used when justified, **but do NOT count toward the 6 required patterns**. | Optional helper use only (e.g., `Person` creation by `Role`). |

---

### 5.2 Detailed Application of the 6 Finalized Design Patterns

#### Pattern 1: Model–View–Controller (MVC) — *Compulsory*
- **Design Problem Solved:** Separates user interaction (Console or GUI menus) from core campus event rules, registration policies, waiting-list processing, and JSON persistence—preventing business logic from leaking into UI code or raw data entities.
- **Application & Roles in Our Project:**
  - **Model (`Person` hierarchy, `Event`, `Registration`, `EventModel` / `PersonModel` / `RegistrationModel`):**
    - Encapsulates domain state, validation rules (duplicate check, seat counter updates, FIFO waiting-list promotion), Strategy policy execution, and Observer notifications.
    - Has **zero knowledge** of `Scanner`, `System.out` menus, or Swing/JavaFX components.
    - *Design Refinement Note from Draft UML:* Domain entity classes (`Person`, `Student`, `StaffMember`, `EventManager`, `Event`) should remain clean data/domain objects; CRUD and persistence coordination (`addEvent`, `updateEvent`, `cancelEvent`) belong in the Model/Service layer rather than coupling `EventManager` directly to `JsonHandler` or UI.
  - **View (`ConsoleView` or `GuiView` implementing a clean View boundary):**
    - Renders menus, event lists, available seat counts, participant lists, error messages, and ordered notifications.
    - Captures user inputs and forwards requests to the Controller.
  - **Controller (`AppController` / `EventController` holding `currentUser`):**
    - Receives user commands from the View, verifies role permissions (`Student` vs. `Staff` vs. `EventManager`), selects the appropriate registration `Strategy`, invokes Model/Facade operations, and instructs the View what result to display.

---

#### Pattern 2: Strategy — *Compulsory*
- **Design Problem Solved:** Students and Staff follow different eligibility/priority policies when registering for campus events. Hardcoding `if (user.getRole() == STUDENT) ... else if (user.getRole() == STAFFMEMBER)` inside event registration logic violates the Open/Closed Principle and tangles policy rules with seat counting.
- **Application & Roles in Our Project:**
  - **Strategy Interface (`RegistrationPolicy` / `RegistrationStrategy`):**
    - Declares a clean policy contract, e.g., `validateEligibility(Person participant, Event event, List<Registration> activeRegistrations)` and/or waitlist placement priority rule.
  - **Concrete Strategy 1 (`StudentRegistrationPolicy`):**
    - Applies standard student rules (e.g., enforces a maximum cap on concurrent active event registrations per student, such as max 3 active events, and standard FIFO placement at the tail of the waiting list).
  - **Concrete Strategy 2 (`StaffRegistrationPolicy`):**
    - Applies staff privileges (e.g., higher/unrestricted concurrent event limit, or priority placement ahead of students on an event's waiting list).
  - **Context (`RegistrationService` / `EventModel`):**
    - Holds or receives a `RegistrationPolicy` reference (selected dynamically based on whether the registering participant is a `Student` or `StaffMember`) and delegates policy validation/handling to the strategy before finalizing registration.

---

#### Pattern 3: Observer — *Compulsory*
- **Design Problem Solved:** Multiple meaningful state changes occur in the system—a participant registers or unregisters, a waitlisted user is auto-promoted when a seat opens, or an Event Manager updates/cancels an event or manually modifies a registration. Participant notifications must be triggered automatically without tightly coupling `EventModel` or `RegistrationModel` to notification delivery/storage details.
- **Application & Roles in Our Project:**
  - **Subject (`EventSubject` interface implemented by `EventModel` / `RegistrationModel`):**
    - Maintains a list of `EventObserver` instances (`attach`, `detach`, `notifyObservers`) and broadcasts events whenever registrations, waiting-list promotions, or event details/statuses change.
  - **Observer Interface (`EventObserver`):**
    - Defines the notification callback, e.g., `update(Event event, List<Person> targetParticipants, String message)`.
  - **Concrete Observer (`ParticipantNotificationObserver`):**
    - Appends the notification message with timestamp/order to each affected `Student` or `StaffMember`'s notification list (persisted so users can view all notifications in exact chronological order of receipt).

---

#### Pattern 4: Facade — *Additional Pattern #1*
- **Design Problem Solved:** Executing high-level operations (like registering a user, unregistering with automatic waitlist promotion, or cancelling an event) touches multiple subsystems simultaneously: account lookup (`PersonModel`), event seat/status updates (`EventModel`), registration/waitlist records (`RegistrationModel`), observer notification dispatch, and syncing three JSON files (`JsonHandler<T>` subclasses). Exposing all of these directly to the `Controller` creates tight coupling and bloated controller methods.
- **Application & Roles in Our Project:**
  - **Facade (`CampusEventFacade`):**
    - Provides a single, simple, unified API to the `Controller` (e.g., `signUp(...)`, `login(...)`, `createEvent(...)`, `updateEvent(...)`, `cancelEvent(...)`, `registerForEvent(...)`, `unregisterFromEvent(...)`, `getNotifications(...)`).
  - **Subsystem Classes (`PersonModel`, `EventModel`, `RegistrationModel`, `JsonHandler<T>` handlers, `RegistrationPolicy` selector, `EventObserver` setup):**
    - Perform their focused internal responsibilities behind the `CampusEventFacade` and synchronize changes cleanly to `Accounts.json`, `Events.json`, and `Registrations.json`.

---

#### Pattern 5: Template Method — *Additional Pattern #2*
- **Linked SRS Requirements & Features:** **Section 4.1 (Local JSON Persistence)** across `Accounts.json` (**FR-1, FR-8**), `Events.json` (**FR-2, FR-4**), and `Registrations.json` (**FR-5, FR-6, FR-7**).
- **Design Problem Solved:** A monolithic `JsonHandler` with 6 separate methods (3 loads and 3 saves) duplicates the exact same file-existence checks, file reading/writing streams, outer JSON array looping, and `IOException` handling—even though only the per-object JSON mapping differs across the three JSON schemas.
- **Application & Roles in Our Project:**
  - **Abstract Class (`abstract class JsonHandler<T>`):**
    - Defines **2 `final` template methods** containing the invariant persistence skeleton:
      1. **`final loadAll(): List<T>`** — verifies/initializes the target file at `getFilePath()`, reads and parses the outer JSON array, loops through elements calling `parseItem(...)`, invokes the optional `postLoad(items)` hook, and handles I/O errors uniformly.
      2. **`final saveAll(items: List<T>): void`** — builds the outer JSON array, loops through `items` calling `serializeItem(...)`, and writes formatted JSON safely to `getFilePath()`.
    - Declares abstract primitive operations (`getFilePath(): String`, `parseItem(jsonObj): T`, `serializeItem(item: T)`) and an optional hook (`postLoad(items: List<T>): void`).
  - **Concrete Subclass 1 (`AccountJsonHandler extends JsonHandler<Person>`):**
    - Maps `Accounts.json`, handling **polymorphic** creation of `Student` (`facultyId`), `StaffMember` (`title`), or `EventManager` based on `Role`, plus each user's chronological `Notification` list.
  - **Concrete Subclass 2 (`EventJsonHandler extends JsonHandler<Event>`):**
    - Maps `Events.json` attributes and uses `postLoad(...)` to restore runtime event state/status consistency and `idCounter`.
  - **Concrete Subclass 3 (`RegistrationJsonHandler extends JsonHandler<Registration>`):**
    - Maps `Registrations.json` entries (`eventId`, `participantId`, `waitlisted`, `timestamp`), preserving exact list order for FIFO waiting-list processing.

---

#### Pattern 6: State — *Additional Pattern #3*
- **Linked SRS Requirements & Features:**
  - **FR-2 (Event Lifecycle Statuses):** Events explicitly maintain one of four statuses: `Available`, `Fully booked`, `Finished`, or `Cancelled`.
  - **FR-5 & FR-6 (Capacity & Waiting List Transitions):** Automatically transitioning an event between `Available` ↔ `Fully booked` as `availableSeats` reaches `0` or opens up, and routing new registrations on a `Fully booked` event to the FIFO waiting list (if `hasWaitingList == true`) or rejecting them (if `hasWaitingList == false`).
  - **FR-9 (Invalid Operation Rejection):** Rejecting participant registrations when an event is `Cancelled` or `Finished`, and rejecting invalid cancellations or updates on already `Cancelled` or `Finished` events.
- **Design Problem Solved:** Without `State`, `Event` and `EventModel` require repetitive, error-prone `if/else` or `switch (registrationStatus)` blocks inside every `register()`, `unregister()`, `update()`, and `cancel()` method.
- **Application & Roles in Our Project:**
  - **Context (`Event`):** Maintains a reference to its current `EventState` object and delegates state-dependent behavior (`requestSeat()`, `releaseSeat()`, `updateDetails()`, `cancel()`, `finish()`) to it.
  - **State Interface (`EventState`):** Declares lifecycle operations (`onRegister(...)`, `onSeatReleased(...)`, `onUpdate(...)`, `onCancel(...)`, `onFinish(...)`, `getStatus()`).
  - **Concrete States (`AvailableState`, `FullyBookedState`, `FinishedState`, `CancelledState`):** Each class cleanly encapsulates which operations are permitted in that status, performs valid state transitions (e.g., `AvailableState` → `FullyBookedState` when the last seat is taken, and back to `AvailableState` if a seat opens with an empty waiting list), and rejects invalid operations with clear error messages.

---

## 6. Minimum Demonstration Flow & Project Deliverables

### 6.1 Required Minimum Demonstration Sequence
Per Section 6 of the course specification, the runnable `Main` demonstration must reproducibly execute and show:
1. **Setup / Accounts:** Load or sign up sample `EventManager`, `Student`, and `StaffMember` accounts.
2. **Create Limited-Capacity Event:** Event Manager creates an event (e.g., `capacity = 2`, `hasWaitingList = true`) and a second event without a waiting list (`hasWaitingList = false`).
3. **Apply Two Registration Policies (Strategy):** Register both `Student` and `StaffMember` participants so both `StudentRegistrationPolicy` and `StaffRegistrationPolicy` are visibly exercised.
4. **Trigger Full Capacity & Waiting List:** Register an additional participant once `availableSeats == 0` to show status becoming `Fully booked` and automatic placement onto the waiting list.
5. **Reject Invalid Operations:** Attempt a duplicate registration, attempt registering for a full event where `hasWaitingList == false`, and attempt an invalid unregistration—verifying clear rejections.
6. **Unregister & Automatic Seat Promotion:** Cancel an existing confirmed registration on the full event; verify the first waitlisted participant is **automatically registered** into the freed seat.
7. **Event Update / Cancellation & Participant Notifications (Observer):** Update or cancel an event as Event Manager and display **chronological participant notifications** (plus demonstrate all 6 claimed patterns in action).

---

### 6.2 Official Course Deliverables & Grading Breakdown

| Deliverable | Required Contents |
| :--- | :--- |
| **1. Source Code** | Complete, compilable Java / NetBeans project with a runnable `Main` class and sample JSON data (`Accounts.json`, `Events.json`, `Registrations.json`). |
| **2. UML Class Diagram** | Legible diagram clearly showing main domain classes, **MVC boundaries**, and **all 6 claimed patterns** with identifiable pattern roles. |
| **3. Design Report (3–5 pages)** | • Problem overview<br>• Six design problems addressed<br>• Chosen 6 patterns and rationale<br>• Role-to-concrete-class mapping table<br>• How to run the demonstration<br>• Honest summary of each of the 4 team members' contributions |
| **4. README** | • Team ID and 4 member names<br>• Assigned scenario (`Scenario B — Campus Event Management`)<br>• Java version & NetBeans run instructions<br>• Exact step-by-step sequence used to demonstrate all features and all 6 patterns |

#### Grading Summary (10 Marks Total — Submission & 10–15 Min Discussion: 12–18 Dec 2026)
- **Design Pattern Implementation (4.0 marks):** Six real, correctly implemented, executed patterns interacting coherently.
- **Software Design & UML (2.0 marks):** Separation of concerns (MVC), clean abstractions, accurate UML, clear class responsibilities.
- **Functionality & Integration (1.0 mark):** Core Scenario B operations and invalid-case rejections work end-to-end.
- **Report & Justification (1.0 mark):** Concise rationale for the 6 patterns and exact traceability to code.
- **Individual Discussion (2.0 marks):** Each team member's individual ability to explain any class, pattern, UML link, or runtime behavior.
