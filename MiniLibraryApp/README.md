# Mini Library - Book Manager (Updated)

## What Was Fixed
1. **Added JDBC URL parameters** (`useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`) in `BookDAO.java` to prevent common MySQL 8/9 connection errors.
2. **Real error messages in popups & status bar** — if anything fails (e.g., wrong password, missing `mini_library` database, MySQL stopped, or missing `.jar`), the app now shows the exact SQL error instead of just "Failed to add book."
3. **Included `run.bat`** for easy one-click compiling and running on Windows.

## How to Run
1. Extract `MiniLibraryApp_Fixed.zip`.
2. Copy your `mysql-connector-j-*.jar` file into the `MiniLibraryApp` folder.
3. Start **MySQL** (in XAMPP/Laragon) and import **`mini_library.sql`** via phpMyAdmin (`http://localhost/phpmyadmin`).
4. Double-click **`run.bat`** (Windows), or run in terminal:
   - **Windows:**
     ```cmd
     javac -cp ".;mysql-connector-j-9.x.x.jar" Book.java BookDAO.java BookGUI.java
     java -cp ".;mysql-connector-j-9.x.x.jar" BookGUI
     ```
   - **macOS / Linux:**
     ```bash
     javac -cp ".:mysql-connector-j-9.x.x.jar" Book.java BookDAO.java BookGUI.java
     java -cp ".:mysql-connector-j-9.x.x.jar" BookGUI
     ```
   *(If your MySQL `root` user has a password, update `PASSWORD` in `BookDAO.java` first.)*
