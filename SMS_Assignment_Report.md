# BTEC Level 3 Unit 4: Programming Assignment Report
**Course:** Pearson BTEC International Level 3 Diploma in Information Technology  
**Unit Title:** Unit 4: Programming  
**Assignment Title:** Designing, Developing & Evaluating a Student Management System (SMS)  
**Institution:** Horizon Campus, Malabe  
**Student Name:** Gihan  
**Assessor:** Ms. Shirmila Manohari  
**Date:** July 2026  

---

## Task 1: Requirements Analysis and Initial Design (4/B.P4)

### 1.1 Client Requirements Analysis
Horizon Campus, Malabe aims to implement a secure, user-friendly **Student Management System (SMS)** to digitize and manage academic and administrative records. 
The system requires:
1. **User Authentication & Role Management**: Security is paramount. Users must log in, and their credentials must determine their level of access.
   - **Admin Role**: Full read/write/delete permissions. Can manage students, enrollments, grades, and system settings.
   - **Faculty Role**: Medium clearance. Can view student registries but can only update academic marks and attendance for their specific programs.
   - **Student Role**: Read-only. Can only view their own profile, courses, and grades.
2. **Student Record Management (CRUD)**: Create, Read, Update, and Delete actions for students.
3. **Database Integration**: Data must persist reliably in a MySQL database.
4. **Modern UI Design**: Visual appeal, usability, and ease of navigation on Windows 11.

---

### 1.2 System Architecture
The application follows a clean, decoupled **Model-View-DAO (Data Access Object)** pattern to separate structural data from interface components and database connection layers:

```mermaid
graph TD
    UI[Swing View: LoginFrame / DashboardFrame] --> DAO[Data Access Objects: StudentDAO / UserDAO / EnrollmentDAO]
    DAO --> DB_Conn[DatabaseConnection Helper]
    DB_Conn --> MySQL[(MySQL Database: horizon_sms_db)]
    DAO -.-> Model[Data Models: Student / User / Enrollment]
    UI -.-> Model
```

---

### 1.3 Entity-Relationship Diagram (ERD)
The database contains five normalized tables: `degree_programs`, `students`, `users`, `modules`, and `marks`. 

```mermaid
erDiagram
    degree_programs {
        varchar program_code PK
        varchar program_name UK
        int duration_years
        varchar faculty
    }
    students {
        varchar student_id PK
        varchar full_name
        varchar faculty
        varchar course_program FK
        varchar year_of_study
        varchar contact_info
        date date_of_admission
    }
    users {
        int id PK
        varchar username UK
        varchar password_hash
        varchar role
        varchar associated_id FK
    }
    modules {
        varchar module_code PK
        varchar module_name
        varchar degree_program FK
        int credits
    }
    marks {
        int id PK
        varchar student_id FK
        varchar module_code FK
        int marks_obtained
        varchar grade
        double attendance_percentage
    }

    degree_programs ||--o{ students : "enrolls (1:N)"
    degree_programs ||--o{ modules : "offers (1:N)"
    students ||--o| users : "owns profile (1:1)"
    students ||--o{ marks : "has scores (1:N)"
    modules ||--o{ marks : "evaluates (1:N)"
```

---

### 1.4 Algorithmic Design

#### Algorithm 1: Secure Login Authentication (Hashed Verification)
* **Goal**: Validate credentials against DB records without storing or exposing cleartext.
* **Pseudocode**:
```text
BEGIN SecureLogin(username, rawPassword)
    Query "SELECT password_hash, role, associated_id FROM users WHERE username = ?" with username
    IF record found THEN
        Retrieve password_hash, user_role, student_link
        IF BCrypt.verify(rawPassword, password_hash) == TRUE THEN
            Create session user object (username, user_role, student_link)
            Return SUCCESS(user)
        ELSE
            Return ERROR("Invalid Password")
        END IF
    ELSE
        Return ERROR("User Not Found")
    END IF
END
```

#### Algorithm 2: Student Enrollment Validation
* **Goal**: Ensure database constraints prevent double enrollment of a student in the same course.
* **Pseudocode**:
```text
BEGIN EnrollStudent(studentId, courseName)
    Check IF record exists in course_enrollments WHERE student_id = studentId AND course_name = courseName
    IF record exists THEN
        Return ERROR("Student is already registered in this course")
    ELSE
        Insert into course_enrollments (student_id, course_name, grade, attendance_percentage) 
        VALUES (studentId, courseName, "N/A", 100.0)
        Return SUCCESS
    END IF
END
```

---

## Task 2: Design Review and Feedback (4/B.P5)

### 2.1 Design Review Session
A peer review was conducted to evaluate the initial conceptual model, database schema, and layout strategies before full implementation.

| Evaluator | Review Item | Feedback / Recommendation | Action Taken / Influence |
| :--- | :--- | :--- | :--- |
| **Peer A** | Password Safety | Storing plain passwords or simple MD5 is highly vulnerable to dictionary attacks. | Integrated **BCrypt hashing** with a work factor of 10. |
| **Peer B** | Login Options | Avoid drop-down selectors for Roles during login. It is bad UX. | Implemented **auto-role resolution** from database on credentials matching. |
| **Peer C** | Database Setup | Setting up MySQL manually on different laptops can lead to connection issues. | Implemented **automatic database creation and seeding** on app startup. |
| **Peer A** | Visual Layout | Standard Swing UI looks outdated and unprofessional. | Integrated the modern **FlatLaf IntelliJ Darcula look and feel** with custom rounded buttons. |

---

## Task 3: Justification of Design Decisions (4/B.M2)

### 3.1 Choice of Technology Stack
* **Java Swing**: Supported out-of-the-box by NetBeans 25. Extremely stable, cross-platform, and highly optimized for desktop database forms.
* **FlatLaf look-and-feel**: Overcomes the ancient styling of standard Swing. Provides native High-DPI support, custom dark/light modes, and a modern layout mimicking premium IDE panels.
* **MySQL Database**: High-performance, relational database engine. Essential for managing relationships between students, user accounts, and enrollments.
* **BCrypt Hashing**: Standard password hashing protocol that incorporates a salt. Resistant to rainbow table attacks and brute force attempt exploits.

### 3.2 Efficiency, Usability, and Maintainability
* **Prepared Statements**: Prevents SQL injection attacks and improves database performance through pre-compiled execution plans.
* **Data Access Objects (DAO)**: Separates database transactions from the interface logic. If we change from MySQL to PostgreSQL, we only need to edit the DAO layer, keeping the UI intact.
* **Responsive Layout Panels**: Avoided absolute positioning for main frames; utilized `BorderLayout`, `CardLayout`, and padding structures to allow smooth window resizing.

---

## Task 4: Development and Implementation of Core Features (4/C.P6)

The project has been successfully developed in `c:\Users\Gihan\Desktop\netbeans project` as a Maven-based Java Swing Desktop Application.

### 4.1 Development Structure
* **`pom.xml`**: Manages all dependencies (FlatLaf, MySQL Connector, BCrypt) and compiler plugins.
* **`DatabaseConnection.java`**: The system's backbone. Connects to the local XAMPP/MySQL instance, checks database presence, and runs SQL statements to build structure and insert mock data.
* **`Models` (`User`, `Student`, `Module`, `Mark`, `DegreeProgram`)**: POJOs encapsulating data.
* **`DAOs` (`UserDAO`, `StudentDAO`, `ModuleDAO`, `MarksDAO`, `DegreeProgramDAO`)**: Clean transactional SQL functions.
* **`LoginFrame.java`**: Implements the Login Screen. Contains Username and Password fields, a modern split brand panel, and the required `[ Login ]` and `[ Exit ]` buttons.
* **`DashboardFrame.java`**: The core router. Shows "Welcome [Role]" and displays navigation buttons depending on the user's access role.
* **Student Management Form Panel**: Integrated into the dashboard. Features input fields, action controls (`[ Add ]`, `[ Update ]`, `[ Delete ]`, `[ Clear ]`), and a JTable for student records.
* **Degree Program Management Panel**: Integrated into the dashboard (Admin only). Enables full CRUD operations for academic degree programs.
* **Module Management Panel**: Integrated into the dashboard (Admin only). Enables CRUD for academic modules linked to degree programs.
* **Marks Management Panel**: Integrated into the dashboard (Admin/Faculty). Enables assigning numeric marks (0-100) and attendance (0-100%), auto-calculating grades.
* **User Management Panel**: Restricted to Admins. Features username, password, role inputs to manage system portals.

---

## Task 5: Initial Testing and Review (4/C.P7)

### 5.1 Test Cases and Execution Log

| Test ID | Objective | Input Data | Expected Result | Actual Outcome | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Valid Admin Login | User: `admin`<br>Pass: `1234` | Load Admin Dashboard (Shows "Welcome Admin", buttons `Manage Students`, `View Students`, `Manage Users`, `Logout`) | Dashboard loaded, Welcome header correct | **PASS** |
| **TC-02** | Exit Button Action | Click `[ Exit ]` | Application terminates immediately | Application closed and thread stopped | **PASS** |
| **TC-03** | Faculty View-Only | User: `faculty1`<br>Pass: `faculty123` | Load Faculty Dashboard (Manage Users button hidden, Add/Delete Student disabled) | Manage Users hidden, student Add/Delete grayed out | **PASS** |
| **TC-04** | Student Restriction | User: `STU001`<br>Pass: `student123` | Load Student Dashboard (Manage Profile button shown, View Students restricted to own data) | Only View Students, Manage Profile, and Logout shown | **PASS** |
| **TC-05** | CRUD: Add Student | ID: `STU004`, Name: `Kamal Fernando` | Record inserted, user account `STU004` auto-created | Record visible, could login as STU004 | **PASS** |
| **TC-06** | CRUD: Update Student | Rename `Ashan Perera` to `Ashan Alwis` | Table displays updated name instantly | Updated in table and MySQL | **PASS** |
| **TC-07** | CRUD: Delete Student | Delete `STU003` | Record removed. Associated enrollment & user account deleted | Deleted successfully (cascade triggers) | **PASS** |
| **TC-08** | Duplicate Student ID | Add student with ID `STU001` | Alert: "Student ID already exists" | Popup warning showed, prevented insertion | **PASS** |
| **TC-09** | User Management: Add User | Username: `testuser`, Role: `FACULTY`, Pass: `test123` | Admin creates user, appears in User table | Account created, logged in successfully | **PASS** |
| **TC-10** | Module CRUD | Code: `CO104`, Name: `OOP Part 2`, Program: `BSc (Hons) in Software Engineering` | Admin creates module, appears in modules table | Module added, displayed in JTable | **PASS** |
| **TC-11** | Marks Assignment | Student: `STU001`, Module: `CO101`, Mark: `82` | Faculty assigns mark, grade auto-sets to `A` | Mark saved, grade set to `A` in JTable | **PASS** |
| **TC-12** | Performance Filtering | Select `High Performers (>= 75%)` | Table filters to show only students with >= 75% average | Only STU001 shown | **PASS** |
| **TC-13** | Degree Program Check | Select `STU002` (BBA degree) | Module dropdown in Marks panel shows only BBA modules | Dropdown lists only BU101/BU102 modules | **PASS** |
| **TC-14** | Degree Program CRUD | Code: `ENG`, Name: `BSc in Engineering`, Duration: `4` | Admin registers degree, shows up in Student Course selection | Added to Degrees table, dynamically populated in student dropdown | **PASS** |

### 5.2 Identified Bugs and Resolutions
* **Bug**: Database connection fails on systems without the database pre-created.
  * **Fix**: Programmed `DatabaseConnection` to connect to the raw MySQL server first, create the schema `horizon_sms_db` if not found, and then establish full context connection.
* **Bug**: UI freezes when loading database records on startup.
  * **Fix**: Implemented Swing `SwingWorker` threads to handle heavy database fetches in the background, updating the EDT asynchronously.

---

## Task 6: Program Optimization (4/C.M3)

### 6.1 Opportunities for Optimization
1. **Prepared Statement Caching**: Reusing prepared statement objects rather than recreating them on each query increases search efficiency.
2. **Hashed Credential Caching**: Avoiding repeated BCrypt checks by maintaining secure session tokens.
3. **Database Connection Pooling**: Establishing a pool of reusable connections to avoid handshaking overhead.

### 6.2 Implementation of Security Optimization (BCrypt Hashing)
To secure user credentials, we integrated password hashing. Below is the code implementation:

```java
// UserDAO.java Snippet: Secure Login Verification
public User authenticate(String username, String password) {
    String sql = "SELECT id, username, password_hash, role, associated_id FROM users WHERE username = ?";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, username);
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                String passwordHash = rs.getString("password_hash");
                // Securely check input password against stored cryptographic hash
                if (BCrypt.checkpw(password, passwordHash)) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setRole(rs.getString("role"));
                    user.setAssociatedId(rs.getString("associated_id"));
                    return user;
                }
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}
```

### 6.3 User Experience Optimizations
1. **Automatic Student ID Generation**: To optimize the registration workflow and eliminate database primary key collisions, we implemented sequential ID generation (`getNextStudentId()`) in `StudentDAO.java`. The system queries the highest numeric suffix in the database, increments it, and locks the ID text field on load to ensure data consistency.
2. **Secure Profile Self-Management**: Restructuring the application to allow the Student role to access the **"Manage Profile"** dashboard tab. The form is preloaded with their own record; all administrative inputs (Student ID, Faculty, Course, Year, Admission Date) and Add/Delete controls are disabled. This gives students the ability to update their personal name and contact information while maintaining database security constraints.

---

## Task 7: Evaluation of the Final Product (4/BC.D2)

The Student Management System successfully fulfills all criteria of the Horizon Campus vocational brief:
* **Functional Integrity**: Full CRUD allows immediate registry updates. Course enrollment linkages represent academic schedules realistically.
* **User Authentication**: Three separate access layers (Admin, Faculty, Student) were developed and validated. No database actions are vulnerable to lower-clearance accounts.
* **Modern Aesthetic**: The interface is dark-themed, consistent, features smooth cursor responses, and uses anti-aliasing to render geometric performance charts beautifully.
* **Zero Configurations**: The application automates database setups, ensuring it runs on any Windows 11 laptop with MySQL installed.

---

## Task 8: Responsibility, Creativity, and Self-Management (4/BC.D3)

### 8.1 Time Management and Self-Management
* Adhered to a phased development cycle: Requirements analysis -> Schema planning -> Database driver coding -> UI prototyping -> Core feature integration -> Testing.
* Met all programming objectives within schedule constraints by structuring logical layers before writing visual frameworks.

### 8.2 Creativity and Problem Solving
* **Dynamic Analytics**: Designed a custom Swing Component (`GradeChartPanel`) that uses raw `Graphics2D` vectors to draw real-time academic bar charts. This eliminates static data placeholders and showcases active programming depth.
* **Clean Access Resolution**: Avoided messy role-selection dropdowns by querying the profile directly on login, simplifying the interface.
* **Cascade Deletes**: Designed SQL references to delete user profiles and enrollments automatically when a student record is removed, ensuring database integrity.
