# Library Management System

A Java Swing-based desktop application for managing library operations including book inventory, user registration, and borrowing/returning transactions.

## 📌 Features
- **Admin Dashboard**: Add, update, and delete books; view all registered users; track borrow/return statuses.
- **User Dashboard**: Real-time book search, borrow books, and view personal borrowing history.
- **Database**: MySQL integration for persistent storage.

## ⚙️ Prerequisites
- Java JDK 8 or higher.
- MySQL Server.
- MySQL Connector/J (`mysql-connector-j-9.6.0.jar`).

## 🚀 Setup
1. **Database**: Run the provided SQL queries in your MySQL workbench to set up the tables.
2. **Configuration**: Set `DB_PASSWORD` to your MySQL password. `DB_USER` (default `root`) and `DB_URL` (default `jdbc:mysql://localhost:3306/librarydb`) are optional.
   If your database is from an older version, first run `ALTER TABLE users MODIFY password VARCHAR(255) NOT NULL;`. Existing accounts keep working, and their passwords are hashed the next time they sign in.
3. **Compilation**:
   ```bash
   javac -cp .;mysql-connector-j-9.6.0.jar *.java
   ```
4. **Run**:
   ```bash
   java -cp .;mysql-connector-j-9.6.0.jar LoginGUI
   ```

## 🗄️ Database Design
Refer to `sql_queries.txt` for a full list of queries used in this project."# Library-Management-System" 
"# Library-Management-System" 
