# Visitor Management System

A desktop application for recording visitor check-ins and check-outs, built with Java Swing and MySQL.

## Features

- Admin sign-up, login, logout and password change
- Add, check out and delete visitor records
- Dashboard showing today's, active and total visitors, and the most active day
- Charts (XChart): visitors per weekday, and checked-in vs checked-out

## Tech stack

- Java (Swing/AWT)
- MySQL, accessed through JDBC
- [XChart](https://knowm.org/open-source/xchart/)

## Prerequisites

- JDK 8 or later
- MySQL Server
- MySQL Connector/J JAR
- XChart JAR

## Setup

### 1. Clone

```bash
git clone https://github.com/harenevm/Visitor_Management.git
cd Visitor_Management
```

### 2. Create the database

```sql
CREATE DATABASE visitor_management;
USE visitor_management;

CREATE TABLE users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE visitors (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    contact       VARCHAR(20),
    purpose       VARCHAR(255),
    checkin_time  DATETIME NOT NULL,
    checkout_time DATETIME NULL
);

-- Optional default admin shown on the login screen
INSERT INTO users (username, password) VALUES ('admin', 'admin123');
```

### 3. Configure the connection

Set your MySQL username and password in `DBConnection.java`.

### 4. Build and run

Place both JARs in a `lib/` folder.

Linux/macOS:

```bash
javac -cp "lib/*" -d out *.java
java -cp "out:lib/*" visitormanagement.WelcomePage
```

Windows:

```bash
javac -encoding UTF-8 -cp "lib/*" -d out *.java
java -cp "out;lib/*" visitormanagement.WelcomePage
```

In an IDE such as NetBeans, put the files in a `visitormanagement` package, add both JARs as libraries and run `WelcomePage`.

## Project structure

| File | Purpose |
|---|---|
| `WelcomePage.java` | Entry screen |
| `SignupPage.java` | Admin registration |
| `LoginPage.java` | Admin authentication |
| `Dashboard.java` | Statistics, visitor records, charts and settings |
| `DBConnection.java` | MySQL connection settings |
| `VisitorManagement.java` | Empty IDE-generated main class |

## Known limitations

- Passwords are stored in plain text.
- Database credentials are hard-coded.
- Visitor input is not validated.
- Anyone who can open the app can create an admin account.
