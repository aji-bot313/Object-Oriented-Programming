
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
