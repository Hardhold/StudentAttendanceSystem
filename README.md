# Student Attendance System

Small demo web application (Servlet) to manage students, courses and attendance records.  
This project uses in‑memory storage (DataStore) and is intended for development / learning.

## Features

-   Add / list students
-   Add / list courses
-   Record / list attendance
-   Simple REST-style servlet endpoints:
    -   /students
    -   /courses
    -   /attendance

## Project layout

-   src/ — Java source code (servlets, models, storage)
-   WebContent/WEB-INF/classes — compiled classes (output)
-   README.md — this file

## Prerequisites

-   JDK installed (match Tomcat JVM). Common setups:
    -   If Tomcat runs Java 8 → compile with `--release 8`
    -   If Tomcat runs Java 11/17/21 → compile with corresponding `--release`
-   Apache Tomcat (tested with Tomcat 9 on Windows)
-   curl or Postman for API testing
-   A browser to open `index.html`

## Build & deploy (Windows / simple manual steps)

1. Compile Java sources targeting the JVM version used by Tomcat. Example for Java 8:

```bash
javac --release 8 -classpath "C:\Program Files (x86)\Apache Software Foundation\Tomcat 9.0\lib\servlet-api.jar" -d WebContent\WEB-INF\classes src\com\example\model\*.java src\com\example\storage\*.java src\com\example\servlet\*.java
```

2. Copy compiled classes to the deployed webapp (adjust paths to your Tomcat installation):

```powershell
Remove-Item "C:\Program Files (x86)\Apache Software Foundation\Tomcat 9.0\webapps\StudentAttendanceSystem\WEB-INF\classes\*" -Recurse -Force -ErrorAction SilentlyContinue
Copy-Item -Path ".\WebContent\WEB-INF\classes\*" -Destination "C:\Program Files (x86)\Apache Software Foundation\Tomcat 9.0\webapps\StudentAttendanceSystem\WEB-INF\classes" -Recurse -Force
```

3. Restart or reload Tomcat:

```powershell
& "C:\Program Files (x86)\Apache Software Foundation\Tomcat 9.0\bin\shutdown.bat"
Start-Sleep -Seconds 2
& "C:\Program Files (x86)\Apache Software Foundation\Tomcat 9.0\bin\startup.bat"
```

4. Open the app: http://localhost:8080/StudentAttendanceSystem/index.html

## API (JSON and form examples)

All responses are JSON for GET endpoints. POST endpoints accept form-urlencoded (from HTML forms) and some servlets also accept JSON.

Base path: http://localhost:8080/StudentAttendanceSystem

Students

-   GET /students
    -   Returns JSON array of students: [{ "id":1, "fullName":"...", "email":"..." }, ...]
    -   curl:
        ```bash
        curl http://localhost:8080/StudentAttendanceSystem/students
        ```
-   POST /students
    -   Form (from the HTML form): Content-Type: application/x-www-form-urlencoded
        -   fullName, email
    -   JSON (if servlet accepts it):
        ```json
        { "fullName": "Alice Smith", "email": "alice@example.com" }
        ```

Courses

-   GET /courses
-   POST /courses
    -   Form keys: name, instructor

Attendance

-   GET /attendance (optionally filter by query params studentId and/or courseId)
    -   Example: /attendance?studentId=1&courseId=2
-   POST /attendance
    -   This project includes a servlet that reads JSON body for attendance. Example JSON:
        ```json
        {
            "studentId": 1,
            "courseId": 2,
            "date": "2025-09-19",
            "present": true
        }
        ```

## Data behavior & limitations

-   DataStore is an in-memory singleton. Data is lost on application restart.

## Testing

-   Manual: use Postman or curl examples above.

## Suggestions / Improvements

-   Persist data to a database (H2, SQLite, MySQL) instead of in-memory lists.
-   Use a JSON library (Jackson/Gson) instead of manual string parsing/building.
-   Make DataStore thread-safe or use a proper persistence layer.
-   Add server-side input validation and better error messages.

## License

This is sample/demo code. Use and modify as you like.
