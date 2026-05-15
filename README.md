# Students Management System

A desktop-based CRUD application designed to manage student profiles efficiently. This project links a modern Java GUI frontend to a local relational database backend. It was built as part of the 8th-semester Java Lab curriculum, emphasizing environment configuration, database drivers, and secure code architecture.

## 🚀 Features
* **Full CRUD Operations:** Seamlessly insert, view, update, and delete student data (ID, Name, Department, Age, and Email).
* **Robust Input Validation:** Pre-execution checks block empty inputs, negative numbers, non-numeric values in numeric fields, and incorrectly formatted email structures before querying the database.
* **Leak-Proof Architecture:** Rewritten to utilize Java's modern *Try-With-Resources* syntax, ensuring database connections, statements, and result sets automatically close after processing.
* **UI Stability Control:** Implemented proactive guard filters to prevent application crashes (`NullPointerException`) when clicking on empty table coordinates.
* **Silent Initialization:** Real-time console diagnostics only flag the initial connection state, avoiding terminal clutter during recurring transactions.

## 🛠️ Tech Stack
* **Language:** Java (JDK 21)
* **Framework:** JavaFX 21 (FXML-based layout)
* **Database:** MariaDB / MySQL (Hosted locally via XAMPP Control Panel)
* **Build Tool:** Ant Execution Wrapper
* **IDE:** Apache NetBeans

## 📦 Environment Setup Requirements
1. Run Apache and MySQL servers inside the **XAMPP Control Panel**.
2. Import or build a schema named `university` with a table structure mapping: `students(id INT PRIMARY KEY, name VARCHAR(100), dept VARCHAR(100), age INT, email VARCHAR(150))`.
3. Ensure the project dependencies include the `mysql-connector-j-9.7.0.jar` driver and the native JavaFX library modules path configured via JVM arguments:
   ```text
   --module-path "C:\javafx\lib" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics --sun-misc-unsafe-memory-access=allow
