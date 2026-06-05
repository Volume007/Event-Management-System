# Event Management System Backend

This folder contains the Java backend for the Event Management System.

## Prerequisites
1. **Java Development Kit (JDK) 8 or higher**.
2. **MySQL Database** installed and running.
3. **MySQL JDBC Driver** (Download implementation jar like `mysql-connector-j-8.x.x.jar`).

## Setup Database
1. Open your MySQL client (Workbench or Command Line).
2. Run the commands in `schema.sql` to create the database and tables.

## Configuration
1. Open `DatabaseConnection.java`.
2. Update the `PASSWORD` field with your MySQL root password.

## How to Compile and Run
1. Place the `mysql-connector-j-8.x.x.jar` file in this folder (or add to classpath).
2. Open terminal in this folder.
3. Compile the Java files:
   ```bash
   javac -cp ".;mysql-connector-j-8.3.0.jar" *.java
   ```
   *(Note: On Linux/Mac use `:` instead of `;` for classpath separator)*

4. Run the Server:
   ```bash
   java -cp ".;mysql-connector-j-8.3.0.jar" MainServer
   ```
   *Replace `mysql-connector-j-8.3.0.jar` with your actual driver filename.*

## API Endpoints
The server runs on `http://localhost:8080`.

- **POST /api/signup**: Registers a new user.
- **POST /api/login**: Authenticates a user.
- **POST /api/book**: Creates a new event booking.
- **POST /api/contact**: Submits a contact message.

## Frontend Connection
Ensure your HTML forms point to these endpoints (e.g., `action="http://localhost:8080/api/signup"`).
