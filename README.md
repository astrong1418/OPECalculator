# OPECalculator

**A Java desktop application for calculating and tracking Overall Production Efficiency (OPE) in manufacturing operations.**

Developed by Ashley Strong

## Overview

OPECalculator is a desktop application designed to assist production supervisors and team leaders with calculating, monitoring, and documenting Overall Production Efficiency (OPE) across manufacturing shifts.

The application provides a straightforward interface for entering production information, calculating performance metrics, and maintaining shift records for historical reference.

## Features

- **OPE Calculations:** Calculates Availability, Performance, Quality, and Overall Production Efficiency.
- **Production Tracking:** Records scheduled production time, planned breaks, downtime, target production, actual production, and rejected units.
- **Shift Management:** Saves shift records with dates, shifts, supervisor names, and department information.
- **Downtime Tracking:** Categorizes downtime reasons and allows additional notes.
- **Historical Records:** Automatically stores shift history in an Excel workbook.
- **Data Export:** Supports Excel and CSV exports for reporting and recordkeeping.
- **Input Validation:** Helps prevent invalid entries and calculation errors.
- **User-Friendly Interface:** Organized layout designed for practical use in manufacturing environments.

## Technologies Used

- Java 21
- JavaFX 21
- Apache POI 5.4.1
- Apache Maven
- jpackage (Windows application packaging)

## Project Structure

```text
OPECalculator/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/ashleystrong/opecalculator/
│       │       ├── OPECalculator.java
│       │       └── HistoryStore.java
│       └── resources/
│           └── icons/
├── pom.xml
└── README.md
```

## Running the Application

### Requirements
- Java Development Kit (JDK) 21
- Apache Maven

### Run from the command line

Clone the repository:

```bash
git clone https://github.com/astrong1418/OPECalculator.git
```

Navigate to the project directory:

```bash
cd OPECalculator
```

Run the application using Maven:

```bash
mvn clean javafx:run
```

Maven will resolve the required dependencies.

## Shift History Storage

Shift records are stored locally in:

```text
Documents/OPE Calculator/
```

The application maintains an Excel history workbook named `OPE_History.xlsx` and supports exporting records to CSV format.

## Version History

| Version | Updates |
|---|---|
| 1.0 | Initial OPE calculation tool |
| 1.1 | Added shift records, supervisor and department tracking, history options, and user guide |
| 1.2 | Migrated to Maven and Java 21, added application icon, modular project support, and improved performance calculations |
| 1.3 | Redesigned the main application window with separate production, metrics, and shift-record sections; improved readability and spacing |

## Project Purpose

OPECalculator was developed to provide a practical tool for manufacturing production teams to calculate and document shift performance.

The project demonstrates desktop application development, Java programming, graphical user interface design, dependency management, data persistence, spreadsheet integration, and Windows application packaging.

---

**Developer:** Ashley Strong  
**Repository:** https://github.com/astrong1418/OPECalculator
