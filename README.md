# Pharmacy Information System – Sprint 1

**Course project:** CSE 305 – Software Engineering  
**Project:** Pharmacy Information System  
**Student:** Taha Öztürk (231805043)

## 1. Overview

This is a web-based, single-pharmacy information system developed for the Agile Sprint 1 increment. It uses Java 21, Spring Boot, Maven, SQLite, and a browser-based HTML/CSS/JavaScript interface.

The application supports:
- Employee account creation, login/logout, and role assignment.
- Role-based access for `ADMIN`, `PHARMACIST`, and `CASHIER`.
- Medicine creation, editing, and current-stock viewing.
- Supplier registration.
- Medicine batch receiving and batch listing.
- Purchase recording with multiple medicine items and stock increases.
- Sales recording with multiple medicine items, stock deductions, and insufficient-stock validation.
- FEFO (first-expiry-first-out) batch deduction when recording sales.

## 2. Requirements

Install the following before running the application:
- Java Development Kit (JDK) 21
- Apache Maven 3.9 or later
- A modern web browser

Check the installations from Command Prompt:

```bat
java -version
mvn -version
```

## 3. Run the application on Windows

1. Extract the ZIP archive.
2. Open the `PharmacyInformationSystem_Sprint1` folder (the folder containing `pom.xml`).
3. Click the File Explorer address bar, type `cmd`, and press Enter.
4. In the opened Command Prompt, run:

```bat
mvn spring-boot:run
```

5. Wait until Spring Boot reports that the application has started.
6. Open this address in a browser:

```text
http://localhost:8080
```

Keep the Command Prompt window open while using the application. To stop the application, return to that window and press `Ctrl+C`.

## 4. Initial administrator account

On the first run, the application creates this local demonstration administrator account if no employee account exists:

- **Username:** `admin`
- **Password:** `admin123`
- **Role:** `ADMIN`

Use this account to create employee accounts and assign roles. These credentials are intended only for local coursework demonstration, not for deployment in a real pharmacy.

## 5. Run automated tests

From the project folder (where `pom.xml` is located), run:

```bat
mvn clean test
```

Maven runs the JUnit tests and prints the test summary and build result in the terminal. A successful run ends with `BUILD SUCCESS`.

## 6. Suggested manual acceptance checks

The following checks can be used to review the main Sprint 1 workflows:

1. Sign in with the initial administrator account.
2. Create an employee account and assign an allowed role (`ADMIN`, `PHARMACIST`, or `CASHIER`).
3. Sign in as a pharmacist and add a medicine with a name and selling price.
4. Register a supplier.
5. Record a purchase containing more than one medicine item; confirm that stock increases.
6. Record a sale containing more than one medicine item; confirm that stock decreases.
7. Attempt a sale with a quantity greater than available stock; confirm that the application rejects it.
8. Sign in as a cashier and confirm that cashier access is restricted to the permitted medicine-viewing and sales operations.

## 7. Project documentation

The `docs` folder contains:
- `sprint-backlog.md` – Sprint 1 stories and tasks.
- `IMPLEMENTATION_STATUS.md` – summary of implemented workflows.
- `class-diagram.png`, `class-diagram.mmd`, and `class-diagram.dot` – class diagram in rendered and source formats.
- SSD diagrams for medicine creation, batch receiving, and sales (`.png`, `.mmd`, and `.dot`).
- `ssd-scope.md` – scope notes for the sequence diagrams.
- `trello-sprint1-final-board.webp` – Trello Sprint 1 board evidence.

## 8. Database

The application uses a local SQLite database file named `pharmacy.db`, created in the working directory when the application starts. Keep this file if you want to retain locally entered data between runs. For a fresh demonstration database, stop the application and remove `pharmacy.db`; it will be recreated on the next start.

## 9. Scope note

This is an academic Sprint 1 increment for a single pharmacy. It is not intended for production use and does not provide external payment-gateway integration, insurance processing, external medicine-database integration, or multi-branch inventory transfers.
