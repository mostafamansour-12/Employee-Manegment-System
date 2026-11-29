# Employee Management System (Lab 7 - Programming II, Fall 2026)

## Group members
| Name | ID |
|------|----|
| (fill in) | (fill in) |
| (fill in) | (fill in) |
| (fill in) | (fill in) |
| (fill in) | (fill in) |

Group number: G__

## Description
A Java Swing desktop application that lets an HR administrator manage a company's
employees and departments. Employees are either **Full-Time** (salary = basic salary + bonus)
or **Part-Time** (salary = hourly rate x hours worked). The application supports login/logout,
adding, viewing, updating, deleting, searching (by name, ID or department) and filtering
employees, department management, and saves everything to files so the data is still there
after the application is closed.

OOP principles used:
- **Encapsulation:** private fields with validating getters/setters (`Employee`, `Department`, ...).
- **Inheritance:** `FullTimeEmployee` and `PartTimeEmployee` extend the abstract `Employee`.
- **Polymorphism:** each employee type overrides `calculateSalary()` / `getEmployeeType()`; the table and the
  manager only ever call them through `Employee`.
- **Abstraction:** `Employee` is abstract with the abstract methods `calculateSalary()` and `getEmployeeType()`.

## Project structure (`src/`)
| Package | Classes | Role |
|---------|---------|------|
| `model` | `Employee`, `FullTimeEmployee`, `PartTimeEmployee`, `Department` | data + behaviour |
| `service` | `EmployeeManager`, `DepartmentManager`, `Validator`, `ValidationException`, `AuthService` | business logic, validation, login check |
| `io` | `FileHandler` | reading / writing the data files |
| `gui` | `Main`, `LoginFrame`, `MainFrame`, `DashboardPanel`, `AddEmployeePanel`, `ViewEmployeesPanel`, `SearchUpdatePanel`, `DepartmentPanel`, `EmployeeTableModel` | Swing user interface |

The GUI only handles display and user events; all rules (unique IDs, validation, salary, saving) live in `service`, `model` and `io`.

## How to compile and run
Requires JDK 8 or newer.

From the folder that contains `src/`:

Linux / macOS:
```
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out gui.Main
```

Windows (Command Prompt):
```
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out gui.Main
```

Or open the project in NetBeans and run `gui.Main`.

## Login
- Username: `admin`
- Password: `1234`

## Data files
- Format: **Java object serialization** (binary `.dat` files).
- Files: `employee.dat` (all employees, including their type-specific salary data) and `department.dat` (all departments).
- Location: the **working directory** the application is started from (the folder you run `java` in; the project folder in NetBeans).
- On the first launch the files do not exist and the application starts with empty lists.
- Every add / update / delete (employees) and add / delete (departments) is saved immediately.
- File errors (missing, unreadable or unwritable files) are shown in a message dialog and do not close the application.

Start by adding at least one department in **Departments**, then add employees.

## Screenshots
See the `screenshots/` folder (login, wrong password, dashboard, add full-time / part-time employee, success and
duplicate-ID messages, view all, filter by department, delete confirmation, search/update, case-insensitive search by
department, departments, blocked department deletion).

## UML class diagram
`UML_Class_Diagram.pdf` (2 pages: 1 = model, service and io packages; 2 = gui package). PNG copies are included.
