# Company database: Java Swing CRUD app with MS Access

A desktop app for managing departments and employees. You can add, view, edit and delete records (CRUD). It's written in Java with a Swing interface and stores its data in an **MS Access** database through JDBC (using the UCanAccess driver).

## Features

- **Departments tab:** add, update and delete departments. Each one has a title and an address.
- **Employees tab:** add, update and delete employees, and choose an employee's department from a dropdown.
- **JOIN view:** a read-only table that combines each employee with their department using an `INNER JOIN`.
- When a department is deleted, its employees lose their department link instead of keeping a reference that no longer exists.
- On first run, the app creates the database file and its tables and fills them with sample data.

## How it's built

```
src/crud/
├── MainApp.java             Swing UI with three tabs
├── DatabaseConnection.java  Shared JDBC connection, creates the tables if they're missing
├── DepartmentDAO.java       Database queries for departments
├── EmployeeDAO.java         Database queries for employees, plus the JOIN query
├── Department.java          Data class
└── Employee.java            Data class
```

- **Data access objects:** the UI never writes SQL. All database work goes through the two DAO classes.
- **Prepared statements:** every query uses them, which protects against SQL injection.
- **Database location:** the file is created at `~/company.accdb`. To change it, edit `DB_PATH` in `DatabaseConnection.java`.

## Running

You need Java 21. The UCanAccess driver and the libraries it depends on are in `lib/`.

**Eclipse:** go to *File → Import → Existing Projects into Workspace*, then run `crud.MainApp`.

**Command line:**
```sh
javac -cp "lib/*" -d bin src/crud/*.java
java  -cp "bin:lib/*" crud.MainApp      # on Windows, use ; instead of :
```

Made for the database programming course at VAMK.
