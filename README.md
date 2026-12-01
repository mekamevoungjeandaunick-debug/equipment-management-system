# Equipment Management System

Console application (Java 21, Maven, JUnit 5) that manages the equipment of a
university computer laboratory. Data is stored in memory.

## Architecture

| Package | Responsibility |
|---|---|
| model | Equipment (abstract), Laptop, Projector, GenericEquipment, Category and Status enums, EquipmentSummary record |
| repository | EquipmentRepository interface and InMemoryEquipmentRepository (Map based) |
| service | EquipmentService with the business rules (loan, return, broken, statistics) |
| exception | EquipmentNotFoundException (unchecked) |
| ui | ConsoleMenu (Scanner based menu) |

## Run

```
mvn clean compile
mvn test
mvn exec:java
```

Without Maven, from the project root:

```
javac -d out -sourcepath src/main/java src/main/java/com/university/equipment/Main.java
java -cp out com.university.equipment.Main
```

## Menu

1 Register, 2 Display all, 3 Search by ID, 4 Update, 5 Delete, 6 Loan,
7 Return, 8 Mark as broken, 9 Filter by category, 10 Filter by status,
11 Statistics, 0 Exit.
