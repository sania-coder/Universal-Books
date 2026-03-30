# Library Management System

A complete Desktop Application for managing a library's books, users, and borrowing systems. Developed using **Java**, **Java Swing**, and **MySQL**, adhering to Model-View-Controller (MVC) best practices.

## Features
* **Authentication**: Dedicated Admin and Student portal logic.
* **Dashboard**: Dynamic metrics tracking total stock, issued items, and members.
* **Catalog Management**: Admins can add, update, search, and safely remove books.
* **Member Management**: Track active students and personnel.
* **Circulation System**: Issue out books, receive returns, and dynamically restock logic.
* **Fine Calculation**: Overdue fines automatically calculated upon late checks.

## Technology Stack
- **Core Language**: Java
- **Database**: MySQL
- **Database Connectivity**: JDBC (Java Database Connectivity Engine)
- **GUI Framework**: Java Swing
- **Visuals**: FlatLaf (Flat Dark Look and Feel) for modern UI elements.
- **Build System**: Apache Maven (auto-resolves dependencies and builds artifact).

---

## 🚀 Setup Instructions

### 1. Requirements
Ensure you have the following installed on your machine:
* **Java Development Kit (JDK 17+)**
* **MySQL Server** (running locally on port `3306`)
* **Maven** (Not strictly required if running from an IDE like VS Code or IntelliJ that bundles Maven)

### 2. Configure Database
By default, the application will attempt to connect to your local MySQL using the username `root` and password `sania@12`. 

If your root password is different:
1. Open `src/main/java/com/library/database/DatabaseConnection.java`
2. Update the `DB_PASSWORD` or `DB_USER` variable to match your local setup.

### 3. Initialize the Database Schema
You must initialize the database schema and populate the tables before running the app. We have provided two simple ways:

**Option A (Automatic):**
1. Open up `src/main/java/com/library/database/SetupDatabase.java` in your IDE.
2. Click **Run**. It will connect to your MySQL instance directly and generate the full database via `database_schema.sql`.

**Option B (Manual via MySQL Client):**
Run the attached file against your DB:
```sql
SOURCE /path/to/database_schema.sql;
```

---

## 🏃 Running the Application

Once the database is configured, open the **`src/main/java/com/library/Main.java`** file in your IDE (VS Code, Eclipse, or IntelliJ) and press **Run**.

Alternatively, if using the command line with Maven installed, type:
```bash
mvn clean package
java -jar target/LibraryManagementSystem-1.0-SNAPSHOT.jar
```

### Initial Credentials
A default System Administrator account is generated so you can instantly access the system.
- **Email:** `admin@library.com`
- **Password:** `admin123`

---

## Project Architecture
- **`com.library.model`**: Defines pure Java representations of our objects (`Book`, `User`, `IssuedBook`, `Fine`).
- **`com.library.database`**: Manages the persistent JDBC connection streams and table generation.
- **`com.library.service`**: Encapsulates data validation, transactional SQL logic, and fine calculations.
- **`com.library.ui`**: Contains the visual Swing forms (Panels / Frames) interacting strictly cleanly with the `service` layer.