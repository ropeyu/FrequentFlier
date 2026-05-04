# Frequent Flier — Full Stack Loyalty Program Application
## CS 450: Database Concepts | George Mason University | Group Project

A full stack application simulating a frequent flier loyalty program. The backend is a Java Servlet/JSP web server connected to an Oracle relational database via JDBC. The Android frontend (built in Android Studio) communicates with the backend using Volley for HTTP requests, displaying flight information, passenger data, awards, and point transfers.

**My contributions:** Co-designed the normalized relational database schema with the full team. Wrote SQL INSERT statements to populate the database. Built the foundational structure of the Android application, which was later refined by teammates for UI polish.

**Tech stack:** Java, JSP, SQL, Oracle JDBC, Apache Tomcat (backend) · Android Studio, Volley (frontend)

## Setup Instructions

1.  **Clone the repository:**
    ```bash
    git clone <your_repo_url>
    ```
2.  **Database Setup:** run the necessary `FrequentFlier_Impl.sql` (table creation) and `insertions.sql` (data population) scripts. I tested the outputs in sqldeveloper from the Mason Oracle. Refer to the sqlStatementsfortesting.txt file. 
3.  **Install JDBC Driver (IMPORTANT):**
    *   Download the Oracle JDBC driver **ojdbc11.jar** from the Oracle website
    *   Place the downloaded `ojdbc11.jar` file inside the `frequentflier/WEB-INF/lib` directory in your local cloned project. **(This file is not included in the repository due to .gitignore).**
4.  **Configure Connection Details:** Update the placeholder database connection details (URL, username, password) inside the `*.java` and `*.jsp` files to match your Oracle credentials.
5.  **Compile Servlet(s) (If Source Provided):**
    *   This repository contains `Login.java`. Ensure it is compiled into `Login.class` located inside `WEB-INF/classes`.
    *   Open Git Bash/Terminal **inside** the `frequentflier` folder.
    *   Run the compilation command, targeting Java 11 for compatibility with Tomcat 10.0.x:
        ```bash
        # Adjust path to servlet-api.jar if your Tomcat is installed elsewhere relative to the project
        javac --release 11 -cp "WEB-INF/lib/jakarta.servlet-api-5.0.0.jar;WEB-INF/lib/ojdbc11.jar" -d WEB-INF/classes WEB-INF/classes/Login.java
        ```

6.  **Deploy to Tomcat (IMPORTANT):**
    *   Locate your Apache Tomcat installation directory (e.g., `C:\path\to\apache-tomcat-10.0.23`).
    *   Find the `webapps` subdirectory inside your Tomcat installation.
    *   **Copy the entire `frequentflier` folder** (the one you cloned and modified, containing `WEB-INF`, JSPs, etc.) **into the Tomcat `webapps` directory.**
    *   Your Tomcat directory structure should look something like this:
        ```
        apache-tomcat-10.0.23/
        ├── bin/
        ├── conf/
        ├── lib/
        ├── logs/
        ├── temp/
        ├── webapps/
        │   ├── frequentflier/  <-- Your project folder goes here
        │   │   ├── WEB-INF/
        │   │   ├── Info.jsp
        │   │   └── ...
        │   ├── docs/
        │   ├── examples/
        │   ├── host-manager/
        │   ├── manager/
        │   └── ROOT/
        └── work/
        ```

7.  **Start Apache Tomcat:**
    *   Navigate to the `bin` directory of your Tomcat installation in your command line/terminal.
    *   Run `startup.bat` (Windows).
    *   Wait for the server to start up completely. Check the console output for errors, especially regarding the deployment of the `frequentflier` application.
8.  **Test URLs:** Open the text file urls and begin testing the application. Make sure to replace the login information. Access the application via `http://localhost:8080/frequentflier/...`
