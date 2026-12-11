# Pearson Institute Registration Application

A distributed **Java RMI (Remote Method Invocation)** and **Swing** desktop application built to streamline remote student registration. A Swing GUI client validates student details and invokes a remote RMI service bound on port `8080`, which persists records into a MySQL relational database using JDBC `PreparedStatement` queries.

## Features

* **Distributed Client-Server Architecture:** Exposes a shared `Remote` interface (`ConnectInterface`) via `UnicastRemoteObject` and binds it to a local RMI registry (`port 8080`).
* **Desktop Swing GUI:** Clean `GridLayout` registration form (`Client.java`) supporting student ID, first name, surname, age, contact number, and degree selection (`JComboBox`), with `JOptionPane` validation and confirmation dialogs.
* **Input & Range Validation:** Validates required text fields, numeric formats, and realistic student age ranges (`16–120`) on both the client and server sides before database execution.
* **Relational Database Persistence:** Inserts student registration records into a MySQL `registrants` database using parameterized SQL (`PreparedStatement`) and automatic resource management (`try-with-resources`).
* **Configurable Environment Variables:** Supports environment overrides (`PIHE_DB_URL`, `PIHE_DB_USER`, `PIHE_DB_PASSWORD`) with local development defaults.

## Tech Stack

* **Language:** Java (JDK 8+)
* **Networking / Distributed Objects:** Java RMI (`java.rmi.registry`, `UnicastRemoteObject`)
* **Desktop UI:** Java Swing (`javax.swing`, `java.awt`)
* **Database & Connectivity:** MySQL, JDBC (`java.sql.Connection`, `PreparedStatement`)

## Project Structure

```text
Pearson_Institute_Registration_App/
├── ConnectInterface.java      # Remote RMI interface defining student registration operations
├── ConnectionImplement.java   # Server-side RMI implementation & JDBC persistence logic
├── Server.java                # RMI registry host exporting ConnectInterface on port 8080
├── Client.java                # Swing desktop GUI client with input validation & RMI lookup
└── README.md                  # Project documentation and setup instructions
```

## Prerequisites

* **Java Development Kit (JDK)** 8 or higher
* **MySQL Server** (e.g., MySQL Community Server, XAMPP, or WAMP)
* **MySQL Connector/J** (JDBC driver added to your classpath)

## Database Setup

Run the following SQL script in MySQL (`phpMyAdmin` or MySQL CLI) before starting the server:

```sql
CREATE DATABASE IF NOT EXISTS registrants;
USE registrants;

CREATE TABLE IF NOT EXISTS students (
    idnumber INT PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    surname VARCHAR(60) NOT NULL,
    age INT NOT NULL,
    cellnumber INT NOT NULL,
    degree VARCHAR(80) NOT NULL
);
```

*(Optional)* Configure custom database credentials via environment variables if your local MySQL setup differs from `root` with an empty password:

```bash
export PIHE_DB_URL="jdbc:mysql://localhost:3306/registrants?useSSL=false&serverTimezone=UTC"
export PIHE_DB_USER="root"
export PIHE_DB_PASSWORD="your_password"
```

## How to Build & Run

1. **Compile all Java source files** (include your MySQL Connector/J `.jar` on the classpath):
   ```bash
   javac -cp ".;mysql-connector-j.jar" *.java
   ```
   *(On macOS/Linux, replace `;` with `:` in `-cp`.)*

2. **Start the RMI Registry Server** (keep this terminal/console open):
   ```bash
   java -cp ".;mysql-connector-j.jar" Server
   ```
   Expected console output:
   ```text
   Pearson Institute RMI Registration Server is ready on port 8080 (object port 8081)...
   ```

3. **Launch the Swing Desktop Client** in a second terminal or IDE run configuration:
   ```bash
   java Client
   ```

4. Fill in the student registration fields in the GUI window and click **Register**.

## Author

**Kaylin Moodley**  
BSc in Information Technology (Magna Cum Laude) — Pearson Institute of Higher Education  
GitHub: [@Kaylin-Moodley](https://github.com/Kaylin-Moodley)
