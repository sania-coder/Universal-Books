# 📚 Universal Books - Library Management System

![Java](https://img.shields.io/badge/Java-17-orange.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)
![Maven](https://img.shields.io/badge/Maven-3.8-red.svg)
![Platform](https://img.shields.io/badge/Platform-Desktop-lightgrey.svg)

> A robust, modern, and efficient Desktop Application for managing library operations, including book inventory, user memberships, and book circulation. Built with **Java Swing** and **MySQL**, adhering to Model-View-Controller (MVC) best practices.

## ✨ Key Features

- 🔐 **Secure Authentication:** Dedicated portals for Administrators and Students with role-based access control.
- 📊 **Dynamic Dashboard:** Real-time metrics tracking total book stock, active issued items, and registered members.
- 📚 **Catalog Management:** Admins can seamlessly add, update, search, and safely remove books from the library's catalog.
- 👥 **Member Management:** Efficiently track and manage active student and staff memberships.
- 🔄 **Circulation System:** Issue books, process returns, and automatically manage library inventory restocking.
- 💰 **Automated Fine Calculation:** Overdue fines are automatically computed for late returns based on configurable parameters.

## 🛠️ Technology Stack

- **Core Language:** Java 17
- **Database:** MySQL
- **Database Connectivity:** JDBC (Java Database Connectivity)
- **GUI Framework:** Java Swing
- **Modern UI Styling:** FlatLaf (Flat Dark Look and Feel)
- **Build System:** Apache Maven

## 🚀 Getting Started

Follow these instructions to get a copy of the project up and running on your local machine for development and testing.

### Prerequisites

Ensure you have the following installed on your machine:

- **Java Development Kit (JDK 17 or higher)**
- **MySQL Server** (running locally on port `3306`)
- **Apache Maven** (optional if using an IDE with built-in Maven support like IntelliJ IDEA or VS Code)

### Database Configuration

By default, the application connects to a local MySQL instance using:
- **Username:** `root`
- **Password:** `sania@12`

**To update credentials:**
1. Navigate to `src/main/java/com/library/database/DatabaseConnection.java`.
2. Update the `DB_USER` and `DB_PASSWORD` variables to match your local MySQL configuration.

### Initializing the Database

You must initialize the database schema and populate the necessary tables before running the application. Choose one of the following methods:

**Method A: Automatic Initialization (Recommended)**
1. Open `src/main/java/com/library/database/SetupDatabase.java` in your IDE.
2. Run the file. It will automatically connect to your MySQL instance and generate the schema using `database_schema.sql`.

**Method B: Manual Import**
Execute the provided SQL script against your MySQL server:
```bash
mysql -u root -p < database_schema.sql
```

## 🏃‍♂️ Running the Application

Once the database is configured, you can launch the application:

**Via IDE:**
Open `src/main/java/com/library/Main.java` in your preferred IDE and click **Run**.

**Via Command Line (Maven):**
Navigate to the project root directory and execute:
```bash
mvn clean package
java -jar target/LibraryManagementSystem-1.0-SNAPSHOT.jar
```

### 🔑 Default Credentials

A default System Administrator account is pre-configured for instant access:

- **Email:** `admin@library.com`
- **Password:** `admin123`

## 🏗️ Architecture Overview

The project follows a modular structure based on the MVC architectural pattern:

- **`com.library.model`**: Contains POJOs (Plain Old Java Objects) representing core entities like `Book`, `User`, `IssuedBook`, and `Fine`.
- **`com.library.database`**: Manages JDBC connections, connection pooling, and database schema initialization.
- **`com.library.service`**: Encapsulates business logic, data validation, transactional SQL operations, and complex calculations.
- **`com.library.ui`**: Houses the Java Swing visual components (Panels/Frames), ensuring clean separation from the service layer.

---

*Developed with ❤️ by the Universal-Books Team.*