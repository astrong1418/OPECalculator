package com.ashleystrong.opecalculator;

/*
 * ============================================================================
 * OPE Calculator
 * Version: 1.3
 *
 * Developed by: Ashley Strong
 * Location: Kokomo Transmission Plant
 *
 * Description:
 * The OPE Calculator is a JavaFX desktop application designed to assist
 * production supervisors and team leaders with calculating and tracking
 * Overall Production Efficiency (OPE) metrics for manufacturing operations.
 *
 * Features:
 * - OPE calculation based on production and downtime inputs
 * - Shift record management
 * - Department selection
 * - Supervisor tracking
 * - Downtime reason tracking
 * - History folder access
 * - CSV export functionality
 * - User guide integration
 * - Keyboard shortcuts for common actions
 * - Automatic record storage and retrieval
 *
 * Technologies:
 * - Java 21
 * - JavaFX 21
 * - Maven
 * - jpackage
 *
 * Change Log:
 * ----------------------------------------------------------------------------
 * v1.3
 * - Redesigned the main window with separate production, metrics, and shift-record cards
 * - Improved metrics readability and spacing
 *
 * v1.2
 * - Added application icon support
 * - Migrated project to Maven
 * - Migrated to Java 21 LTS
 * - Added modular project support (module-info.java)
 * - Updated Performance formula to eliminate "double-hit" of downtime (added Adjusted Production Target variable)
 * - Changed application header to an appropriate image
 *
 * v1.1
 * - Added Shift Record functionality
 * - Added History menu options
 * - Added User Guide
 * - Added supervisor and department tracking
 *
 * v1.0
 * - Initial OPE calculation tool
 *
 * ============================================================================
 */

//All the import statements:
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.stage.FileChooser;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

public class OPECalculator extends Application {

    //Create a final variable to hold the version number:
    private static final String VERSION = "1.3";
    private final HistoryStore historyStore = new HistoryStore();

    //List of departments, easy to add/update later:
    private static final String[] DEPARTMENTS = {
    "3100",
    "3500",
    "3600",
    "3700",
    "6100",
    "6500",
    "7100",
    "7500",
    "7600",
    "7700",
    "8810",
    "9400",
    "9450",
    "9600",
    "9700"
    };

    private static final String[] DOWNTIME_REASONS = {
        "Mechanical Failure",
        "Electrical Failure",
        "Material Shortage",
        "Tool Change",
        "Preventive Maintenance",
        "Quality Hold",
        "Operator Shortage",
        "Training",
        "Changeover",
        "Other"
    };

    //Create the labels and text fields for the inputs:
    private Label shiftDateLabel =
        new Label("Shift Date:");

    private DatePicker shiftDatePicker =
        new DatePicker(LocalDate.now());

    private Label shiftLabel =
        new Label("Shift:");

    private ComboBox<String> shiftComboBox =
        new ComboBox<>();

    private Label supervisorLabel =
        new Label("Supervisor:");

    private TextField supervisorTextField =
        new TextField();

    private Label departmentLabel =
        new Label("Department:");

    private ComboBox<String> departmentComboBox =
        new ComboBox<>();    

    private Label scheduledPTLabel = new Label("Scheduled Production Time (in minutes): ");
    private TextField scheduledPTTextField = new TextField();
    
    private Label plannedBreaksLabel = new Label("Planned Breaks (in minutes): ");
    private TextField plannedBreaksTextField = new TextField();

    private Label downtimeLabel = new Label("Downtime (in minutes): ");
    private TextField downtimeTextField = new TextField();

    private Label targetProductionLabel = new Label("Target Production (units): ");
    private TextField targetProductionTextField = new TextField();

    private Label actualProductionLabel = new Label("Good Units Produced: ");
    private TextField actualProductionTextField = new TextField();

    private Label rejectedUnitsLabel = new Label("Rejected Units: ");
    private TextField rejectedUnitsTextField = new TextField();

    //Create the "Save Shift" button:
    private Button saveButton = new Button("Save Shift Record");
    private boolean calculationCurrent;

    //Create the labels for the results:
    private Label metricsTitle = new Label("Shift Performance Metrics");

    private Label availabilityLabel = new Label("Availability: ");
    private Label availabilityResult = new Label("--.--%");

    private Label performanceLabel = new Label("Performance: ");
    private Label performanceResult = new Label("--.--%");

    private Label qualityLabel = new Label("Quality: ");
    private Label qualityResult = new Label("--.--%");
        
    private Label OPELabel = new Label("OPE: ");
    private Label OPEResult = new Label("--.--%");

    //Create the Downtime ComboBox and textAreas:
    private Label downtimeReasonLabel = new Label("Downtime Reason: ");
    private ComboBox<String> downtimeReasonComboBox = new ComboBox<>();
    private Label downtimeNotesLabel = new Label("Notes:");
    private TextArea downtimeNotesTextArea = new TextArea();

    // Clear displayed metrics and prevent saving until inputs are recalculated.
    private void invalidateCalculation() {
        calculationCurrent = false;
        saveButton.setDisable(true);
        availabilityResult.setText("--.--%");
        performanceResult.setText("--.--%");
        qualityResult.setText("--.--%");
        OPEResult.setText("--.--%");
        OPEResult.setStyle("-fx-font-size: 42px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #004B87;");
    }

    /* 
    ********************************** Create helper method for "Calculate" button: *****************************
    */
    private void calculateOPE() {
        invalidateCalculation();

        try {

            //Convert the inputs to double data types:
            double scheduledPT = Double.parseDouble(scheduledPTTextField.getText().trim());
            double downtime = Double.parseDouble(downtimeTextField.getText().trim());
            double plannedBreaks = Double.parseDouble(plannedBreaksTextField.getText().trim());
            double targetProduction = Double.parseDouble(targetProductionTextField.getText().trim());
            double actualProduction = Double.parseDouble(actualProductionTextField.getText().trim());
            double rejects = Double.parseDouble(rejectedUnitsTextField.getText().trim()); 

            //Input validation, throw IllegalFormatException if values are less than zero:
            if (scheduledPT <= 0) {
                throw new IllegalArgumentException(
                    "Scheduled Production Time must be greater than zero."
                );
            }
            if (downtime < 0) {
                throw new IllegalArgumentException(
                    "Downtime cannot be negative."
                );
            }
            if (plannedBreaks < 0) {
                throw new IllegalArgumentException(
                    "Planned Breaks cannot be negative."
                );
            }
            if (targetProduction <= 0) {
                throw new IllegalArgumentException(
                    "Target Production must be greater than zero."
                );
            }
            if (actualProduction < 0) {
                throw new IllegalArgumentException(
                    "Actual Production cannot be negative."
                );
            }
            if (rejects < 0) {
                throw new IllegalArgumentException(
                    "Rejected Units cannot be negative."
                );
            }
            
            // Planned breaks must be less than scheduled production time.
            if (plannedBreaks >= scheduledPT) {
                throw new IllegalArgumentException(
                    "Planned Breaks must be less than Scheduled Production Time."
                );
            }

            // Calculate planned production time and runtime:
            double plannedPT = scheduledPT - plannedBreaks;
            double runTime = plannedPT - downtime;

            // Input validation, in case a line is down the entire shift:
            if (runTime < 0) {
                runTime = 0;
            }

            // Input validation, downtime cannot be larger than plannedPT:
            if (downtime > plannedPT) {
                throw new IllegalArgumentException(
                    "Downtime cannot exceed Planned Production Time."
                );
            }

            // =========================
            // Availability
            // =========================

            double availability = runTime / plannedPT;

            // =========================
            // Performance
            // =========================

            // Determine the expected production rate for the shift:
            double standardRate = targetProduction / plannedPT;

            // Adjust target based on actual runtime:
            double adjustedTarget = standardRate * runTime;

            double performance;

            // If the line never ran, performance is 100%.
            // Availability will already be 0%, driving OPE to 0%.
            if (adjustedTarget == 0) {
                performance = 1.0;
            } else {
                performance = actualProduction / adjustedTarget;
            }

            // Prevent performance from exceeding 100%
            performance = Math.min(performance, 1.0);

            // =========================
            // Quality
            // =========================

            double quality;

            if (actualProduction == 0 && rejects == 0) {
                quality = 1.0;
            } else {
                quality = actualProduction / (actualProduction + rejects);
            }

            // =========================
            // OPE
            // =========================

            double ope = availability * performance * quality;

            //Input validation, in case of Infinite or NaN result:
            if (Double.isNaN(ope) || Double.isInfinite(ope)) {
                throw new IllegalArgumentException(
                    "Calculation produced an invalid result, please check your inputs."
                );
            }

            //Set the result labels to show the calculated results:
            availabilityResult.setText(String.format(
                "%.2f%%", availability * 100));
            performanceResult.setText(String.format(
                "%.2f%%", performance * 100));
            qualityResult.setText(String.format(
                "%.2f%%", quality * 100));

            OPEResult.setText(String.format("%.2f%%", ope * 100));

            //OPEResult Label changes color depending on the result:
            if (ope >= 0.90) {
                    OPEResult.setStyle("-fx-text-fill: green;" + 
                    "-fx-font-size: 42px;" + 
                    "-fx-font-weight: bold;"
            );}
            else if (ope >= 0.80) {
                    OPEResult.setStyle("-fx-text-fill: orange;" + 
                    "-fx-font-size: 42px;" + 
                    "-fx-font-weight: bold;"
            );}
            else {
                    OPEResult.setStyle("-fx-text-fill: red;" + 
                    "-fx-font-size: 42px;" + 
                    "-fx-font-weight: bold;"
            );} 

            //Once a calculation is successful, enable the "Save Shift" button:
            calculationCurrent = true;
            saveButton.setDisable(false);

        }

            catch (NumberFormatException ex) {

                showError("Please enter positive numbers in all fields.");

            }

            catch (IllegalArgumentException iaex) {

               showError(iaex.getMessage());

            }
        }

    /*
    **********************Create helper method that validates user input before saving the shift record: *************************
    */
    private boolean validateShiftRecord() {

        try {

            if (shiftDatePicker.getValue() == null) {
                showError("Please select a shift date.");
                return false;
            }

            if (Double.parseDouble(
                    downtimeTextField.getText()) > 0
                    && downtimeReasonComboBox.getValue() == null) {

                showError(
                    "Please select a downtime reason."
                );

                return false;
            }

            if (supervisorTextField.getText()
                    .trim()
                    .isEmpty()) {

                showError(
                    "Please enter a supervisor name."
                );

                return false;
            }

            if (!calculationCurrent) {

                showError(
                    "Please calculate OPE before saving a shift record."
                );

                return false;
            }

            return true;
        }

        catch (NumberFormatException ex) {

            showError(
                "Invalid downtime value."
            );

            return false;
        }
    }

    /*
    ************************ Save a shift record to Excel history: ********************
    */
    private void saveShiftRecord() {

        if (!validateShiftRecord()) {
            return;
        }

        try {
            HistoryStore.ShiftRecord record = new HistoryStore.ShiftRecord(
                shiftDatePicker.getValue().toString(),
                shiftComboBox.getValue(),
                supervisorTextField.getText().trim(),
                departmentComboBox.getValue(),
                Double.parseDouble(scheduledPTTextField.getText().trim()),
                Double.parseDouble(plannedBreaksTextField.getText().trim()),
                Double.parseDouble(downtimeTextField.getText().trim()),
                Double.parseDouble(targetProductionTextField.getText().trim()),
                Double.parseDouble(actualProductionTextField.getText().trim()),
                Double.parseDouble(rejectedUnitsTextField.getText().trim()),
                downtimeReasonComboBox.getValue() == null
                    ? ""
                    : downtimeReasonComboBox.getValue(),
                downtimeNotesTextArea.getText().trim(),
                Double.parseDouble(availabilityResult.getText().replace("%", "")),
                Double.parseDouble(performanceResult.getText().replace("%", "")),
                Double.parseDouble(qualityResult.getText().replace("%", "")),
                Double.parseDouble(OPEResult.getText().replace("%", ""))
            );

            historyStore.saveRecord(record);
            Alert alert =
                new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText("Shift record saved successfully.");
            alert.showAndWait();
        }
        catch (IOException ex) {
            showError("Unable to save shift record: " + ex.getMessage());
        }
        catch (NumberFormatException ex) {
            showError("Please calculate OPE again before saving.");
        }
    }

    /*
    ************************* Create helper method for "Open History" menuItem: ***********************************
    */
    private void openHistory() {

        try {

            if (!historyStore.hasExcelHistory()) {

                showError(
                    "No history file exists yet."
                );

                return;
            }

            File historyFile = historyStore.excelHistoryFile().toFile();

            if (historyFile.length() == 0) {

                showError(
                    "No history data exists yet."
                );

                return;
            }

            Desktop.getDesktop().open(
                historyFile
            );
        }

        catch (IOException ex) {

            showError(
                "Unable to open history file."
            );

            ex.printStackTrace();
        }
    }

    /*
    ************************* Create helper method for the "Export Excel History" menuItem: ***********************************
    */
        private void exportExcelHistory(Stage stage) {

        try {

            if (!historyStore.hasExcelHistory()) {

                showError(
                    "No history file exists. Save a shift record first.");

                return;
            }

            FileChooser fileChooser = new FileChooser();

            fileChooser.setTitle("Export History");

            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                    "Excel Files",
                    "*.xlsx"
                )
            );

            fileChooser.setInitialFileName(
                "OPE_History_" +
                    LocalDate.now() +
                    ".xlsx"
            );

            File exportFile =
                fileChooser.showSaveDialog(stage);

            if (exportFile == null) {

                return;
            }

            historyStore.exportExcel(exportFile.toPath());

            Alert alert =
                new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("Export Complete");
            alert.setHeaderText(null);
            alert.setContentText(
                "History exported successfully."
            );

            alert.showAndWait();

        }
        catch (IOException ex) {

            showError(
                "Unable to export history."
            );

        }
    }

    /*
    ************************* Export a CSV snapshot of Excel history: ***********************************
    */
    private void exportCSVHistory(Stage stage) {
        if (!historyStore.hasExcelHistory()) {
            showError("No history file exists. Save a shift record first.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export History");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        fileChooser.setInitialFileName(
            "OPE_History_" + LocalDate.now() + ".csv"
        );

        File exportFile = fileChooser.showSaveDialog(stage);
        if (exportFile == null) {
            return;
        }

        try {
            if (!historyStore.exportCsv(exportFile.toPath())) {
                showError("No shift records have been saved yet.");
                return;
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export Complete");
            alert.setHeaderText(null);
            alert.setContentText("History exported successfully.");
            alert.showAndWait();
        }
        catch (IOException ex) {
            showError("Unable to export history: " + ex.getMessage());
        }
    }

    /*
    ************************* Create helper method for the "Clear History" menuItem: ***********************************
    */
    private void clearHistory() {

        Alert confirm =
            new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Clear History");
        confirm.setHeaderText(null);
        confirm.setContentText(
            "Delete all saved history?"
        );

        Optional<ButtonType> result =
            confirm.showAndWait();

        if(result.isPresent()
        && result.get() == ButtonType.OK) {

            if (!historyStore.hasAnyHistory()) {

                showError(
                    "No history files exist."
                );

                return;
            }

            try {
                historyStore.clearHistory();

                Alert confirmDelete =
                    new Alert(Alert.AlertType.INFORMATION);

                confirmDelete.setTitle(
                    "History Cleared"
                );

                confirmDelete.setHeaderText(null);

                confirmDelete.setContentText(
                    "All history cleared."
                );

                confirmDelete.showAndWait();
            }
            catch (IOException ex) {
                showError("Unable to delete history: " + ex.getMessage());
            }
        } 
    }

    /*
    ****** Create helper method for the "About" menuItem showing the alert message giving info about the application: *******
    */
    private void showAppInfo() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("OPE Calculator Information");
        alert.setHeaderText("OPE Calculator");
        alert.setContentText("Version " + VERSION + 
            "\n\nCreated by Ashley Strong\n\nJavaFX Desktop Application\n\n" +
            " *****Designed for shift-level OPE calculations*****\n\n" + "© 2026");

        alert.showAndWait();                
    }

    /*
    ****** Create helper method for the "OPE Formula" menuItem showing the alert message explaining the OPE formula: *******
    */
    private void showOPEInfo() {
        Label title = new Label("How OPE is calculated");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #163A5F;");

        Label introduction = new Label(
            "Three production ratios combine to measure shift-level efficiency."
        );
        introduction.setStyle("-fx-font-size: 13px; -fx-text-fill: #526579;");
        introduction.setWrapText(true);

        Label summaryHeading = new Label("OVERALL PRODUCTION EFFICIENCY");
        summaryHeading.setStyle(
            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #D9E8F5;"
        );
        Label summaryFormula = new Label(
            "OPE = Availability x Performance x Quality"
        );
        summaryFormula.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;"
        );
        VBox summary = new VBox(6, summaryHeading, summaryFormula);
        summary.setPadding(new Insets(14, 16, 14, 16));
        summary.setStyle(
            "-fx-background-color: #164B78;" +
            "-fx-background-radius: 8;"
        );

        VBox content = new VBox(
            12,
            title,
            introduction,
            createFormulaCard(
                "Availability",
                "Run Time / Planned Production Time",
                "Run Time = Planned Production Time - Downtime"
            ),
            createFormulaCard(
                "Performance",
                "Actual Production / Runtime-Adjusted Target",
                "Runtime-Adjusted Target = Shift Target x " +
                    "(Run Time / Planned Production Time)"
            ),
            createFormulaCard(
                "Quality",
                "Actual Production / (Actual Production + Rejected Units)",
                "Actual Production represents good units; rejected units are included in total production."
            ),
            summary
        );
        content.setPadding(new Insets(18));
        content.setStyle("-fx-background-color: #F3F6FA;");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("OPE Formula");
        alert.setHeaderText(null);
        alert.setGraphic(null);
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setPrefWidth(650);
        alert.getDialogPane().setPrefHeight(560);
        alert.getDialogPane().setStyle("-fx-background-color: #F3F6FA;");
        alert.setResizable(true);

        alert.showAndWait();
    }

    // Build a consistently styled card for one OPE component.
    private VBox createFormulaCard(String name, String formula, String detail) {
        Label heading = new Label(name);
        heading.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #164B78;");

        Label formulaText = new Label(formula);
        formulaText.setStyle("-fx-font-size: 14px; -fx-text-fill: #1F2933;");
        formulaText.setWrapText(true);

        Label detailText = new Label(detail);
        detailText.setStyle("-fx-font-size: 12px; -fx-text-fill: #526579;");
        detailText.setWrapText(true);

        VBox card = new VBox(5, heading, formulaText, detailText);
        card.setPadding(new Insets(11, 14, 11, 14));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #D8E1EA;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );
        return card;
    }

    /*
    ****** Create helper method for the "User Guide" menuItem: *******
    */
    private void showUserGuide() {
        Label title = new Label("OPE Calculator User Guide");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #163A5F;");

        Label introduction = new Label(
            "A quick reference for calculating OPE and managing shift history."
        );
        introduction.setStyle("-fx-font-size: 13px; -fx-text-fill: #526579;");
        introduction.setWrapText(true);

        VBox guideContent = new VBox(
            12,
            title,
            introduction,
            createGuideCard(
                "Purpose",
                "This application calculates Overall Production Efficiency (OPE) " +
                    "using Availability, Performance, and Quality. Performance " +
                    "targets are automatically adjusted for downtime so production " +
                    "losses are not counted twice."
            ),
            createGuideCard(
                "Shift workflow",
                "Calculate: Calculates Availability, Performance, Quality, and OPE " +
                    "from the entered data.\n\n" +
                    "Save Shift Record: Saves the current shift to the Excel history " +
                    "workbook.\n\n" +
                    "New Shift Entry: Clears the current inputs for another shift.\n\n" +
                    "Downtime tracking: When downtime is greater than zero, select a " +
                    "reason and optionally add notes describing the event."
            ),
            createGuideCard(
                "History and exports",
                "Open History opens the Excel workbook; Open History Folder opens its " +
                    "containing folder. Export Excel History copies the workbook to a " +
                    "chosen location. Export CSV File Backup creates a CSV snapshot " +
                    "from the workbook. Clear History permanently deletes the workbook " +
                    "and any CSV history left by older versions.\n\n" +
                    "CSV files left by older versions are not updated."
            ),
            createGuideCard(
                "File storage",
                "The Excel workbook is the authoritative history and is stored in:\n" +
                    historyStore.historyFolder() + "\n\n" +
                    "CSV exports are saved to the location selected during export. " +
                    "Older internal CSV history is retained until Clear History."
            ),
            createGuideCard(
                "Keyboard shortcuts",
                "Enter - Calculate\n" +
                    "Esc - New Shift Entry\n" +
                    "Ctrl + S - Save Shift\n" +
                    "Ctrl + H - Open History\n" +
                    "Ctrl + D - Open History Folder\n" +
                    "Ctrl + E - Export History\n" +
                    "Ctrl + Q - Exit Application"
            )
        );
        guideContent.setPadding(new Insets(18));
        guideContent.setStyle("-fx-background-color: #F3F6FA;");

        ScrollPane guideScrollPane = new ScrollPane(guideContent);
        guideScrollPane.setFitToWidth(true);
        guideScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        guideScrollPane.setStyle("-fx-background-color: #F3F6FA;");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("User Guide");
        alert.setHeaderText(null);
        alert.setGraphic(null);
        alert.getDialogPane().setContent(guideScrollPane);
        alert.getDialogPane().setPrefWidth(740);
        alert.getDialogPane().setPrefHeight(600);
        alert.getDialogPane().setStyle("-fx-background-color: #F3F6FA;");
        alert.setResizable(true);
        alert.showAndWait();
    }

    // Build a styled, wrapping card for one user-guide topic.
    private VBox createGuideCard(String heading, String details) {
        Label headingLabel = new Label(heading);
        headingLabel.setStyle(
            "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #164B78;"
        );

        Label detailsLabel = new Label(details);
        detailsLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #1F2933;");
        detailsLabel.setWrapText(true);

        VBox card = new VBox(7, headingLabel, detailsLabel);
        card.setPadding(new Insets(12, 14, 12, 14));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #D8E1EA;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );
        return card;
    }

    /*
    ************************** Create helper method showing an alert message in case of Exceptions: ***********************
    */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Input Error");
            alert.setHeaderText("Invalid Input");
            alert.setContentText(message);

            alert.showAndWait();
        }

    /*
    ************************** Create helper method for clearing the inputs in the textFields: ***********************
    */   
    private void clearInputs() {
        invalidateCalculation();
        shiftDatePicker.setValue(LocalDate.now());
        shiftComboBox.setValue(
            "1st Shift"
        );
        supervisorTextField.clear();
        departmentComboBox.setValue(
            DEPARTMENTS[0]
        );

        scheduledPTTextField.clear();
        plannedBreaksTextField.clear();
        downtimeTextField.clear();
        targetProductionTextField.clear();
        actualProductionTextField.clear();
        rejectedUnitsTextField.clear();

        downtimeReasonComboBox.getSelectionModel().clearSelection();
        downtimeReasonComboBox.setDisable(true);

        downtimeNotesTextArea.clear();
        downtimeNotesTextArea.setDisable(true);    
    }  

    // Stack each form label above a width-filling control for consistent card rows.
    private VBox createLabeledControl(Label label, Region control) {
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: #1F2933;");
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(5, label, control);
    }
    
    /*
    ************************* Create helper method for "Open History Folder" menuItem: ***********************************
    */
    private void openHistoryFolder() {

        try {
            historyStore.ensureHistoryFolderExists();
            Desktop.getDesktop().open(historyStore.historyFolder().toFile());

        }
        catch (IOException ex) {

            showError(
                "Unable to open history folder."
            );

        }
    }

    /*
    ************************************************** Overridden start() method: **********************************************
     */
    @Override
    public void start(Stage stage) { 

        saveButton.setDisable(true);

        //Configure date picker and shift picker:
        shiftComboBox.getItems().addAll(
            "1st Shift",
            "2nd Shift",
            "3rd Shift"
        );

        shiftComboBox.setValue("1st Shift");

        shiftDatePicker.setTooltip(
            new Tooltip("Date the shift occurred")
        );

        shiftComboBox.setTooltip(
            new Tooltip("Select the shift")
        );

        // Let the record-form controls expand to the available width inside their card.
        shiftDatePicker.setMaxWidth(Double.MAX_VALUE);
        shiftComboBox.setMaxWidth(Double.MAX_VALUE);

        //Configure supervisor textField and department comboBox:
        supervisorTextField.setMaxWidth(Double.MAX_VALUE);
        supervisorTextField.setTooltip(
            new Tooltip("Enter supervisor name")
        );

        departmentComboBox.getItems().addAll(
            DEPARTMENTS
        );
        departmentComboBox.setValue(
            DEPARTMENTS[0]
        );
        departmentComboBox.setMaxWidth(Double.MAX_VALUE);
        departmentComboBox.setTooltip(
            new Tooltip("Select department")
        );

        // Let the production-entry fields fill the card while retaining their existing tooltips.
        scheduledPTTextField.setMaxWidth(Double.MAX_VALUE);
        scheduledPTTextField.setTooltip(new Tooltip(
            "Start of shift to end of shift in minutes"));

        plannedBreaksTextField.setMaxWidth(Double.MAX_VALUE);
        plannedBreaksTextField.setTooltip(new Tooltip(
            "Total breaks and lunch in minutes"));

        downtimeTextField.setMaxWidth(Double.MAX_VALUE);
        downtimeTextField.setTooltip(new Tooltip(
            "Total downtime, including breakdowns and microstops, in minutes"));

        targetProductionTextField.setMaxWidth(Double.MAX_VALUE);
        targetProductionTextField.setTooltip(new Tooltip(
            "Planned production target/capacity for the entire shift, in units"));

        actualProductionTextField.setMaxWidth(Double.MAX_VALUE);
        actualProductionTextField.setTooltip(new Tooltip(
            "Total good units produced during the shift"));

        rejectedUnitsTextField.setMaxWidth(Double.MAX_VALUE);
        rejectedUnitsTextField.setTooltip(new Tooltip(
            "Total number of quality rejects, do NOT include units lost due to downtime"));

        scheduledPTTextField.textProperty().addListener(
            (observable, oldValue, newValue) -> invalidateCalculation()
        );
        plannedBreaksTextField.textProperty().addListener(
            (observable, oldValue, newValue) -> invalidateCalculation()
        );
        downtimeTextField.textProperty().addListener(
            (observable, oldValue, newValue) -> invalidateCalculation()
        );
        targetProductionTextField.textProperty().addListener(
            (observable, oldValue, newValue) -> invalidateCalculation()
        );
        actualProductionTextField.textProperty().addListener(
            (observable, oldValue, newValue) -> invalidateCalculation()
        );
        rejectedUnitsTextField.textProperty().addListener(
            (observable, oldValue, newValue) -> invalidateCalculation()
        );

        // Make the metrics heading prominent and keep result alignment consistent.
        metricsTitle.setStyle("-fx-font-size: 22px;" +
            "-fx-font-family: 'Segoe UI Semibold';" +
            "-fx-font-weight: bold;" + 
            "-fx-text-fill: #003366;");
        metricsTitle.setAlignment(Pos.CENTER);

        availabilityResult.setAlignment(Pos.CENTER_RIGHT);
        availabilityResult.setMinWidth(80);

        performanceResult.setAlignment(Pos.CENTER_RIGHT);
        performanceResult.setMinWidth(80);

        qualityResult.setAlignment(Pos.CENTER_RIGHT);
        qualityResult.setMinWidth(80);

        OPELabel.setStyle("-fx-font-size: 30px;" 
        + "-fx-font-weight: bold;" 
        + "-fx-text-fill: #0056A4;");

        OPEResult.setAlignment(Pos.CENTER_RIGHT);
        OPEResult.setMinWidth(150);
        OPEResult.setStyle("-fx-font-size: 42px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #004B87;"
        );

        //Configure the Downtime ComboBox and textArea:
        downtimeReasonComboBox.getItems().addAll(
            DOWNTIME_REASONS
        );

        downtimeReasonComboBox.setPromptText(
            "Select Reason"
        );

        downtimeReasonComboBox.setDisable(true);
        downtimeNotesTextArea.setDisable(true);
        downtimeNotesTextArea.setPrefRowCount(2);
        downtimeNotesTextArea.setWrapText(true);

        //Validation checks (blank and downtime > 0) for Downtime comboBox and textArea:
        downtimeTextField.textProperty().addListener(
            (observable, oldValue, newValue) -> {

                if (newValue.trim().isEmpty()) {
                    downtimeReasonComboBox.setDisable(true);
                    downtimeNotesTextArea.setDisable(true);
                    return;
                }

                try {
                    double downtime =
                        Double.parseDouble(newValue);
                    boolean hasDowntime =
                        downtime > 0;
                    downtimeReasonComboBox.setDisable(
                        !hasDowntime
                    );

                    downtimeNotesTextArea.setDisable(
                        !hasDowntime
                    );

                }
                catch (NumberFormatException ex) {
                    downtimeReasonComboBox.setDisable(true);
                    downtimeNotesTextArea.setDisable(true);

                }
            }
        );

        //Create the BorderPane:
        BorderPane root = new BorderPane();

        //Create the MenuBar:
        MenuBar menubar = new MenuBar();

        //Create Menus:
        Menu file = new Menu("File");
        Menu help = new Menu("Help");

        //Add Menus to MenuBar:
        menubar.getMenus().addAll(file, help);

        //Create separator bars for layout:
        SeparatorMenuItem separator = new SeparatorMenuItem();
        SeparatorMenuItem separator1 = new SeparatorMenuItem();
        SeparatorMenuItem separator2 = new SeparatorMenuItem();
        SeparatorMenuItem separator3 = new SeparatorMenuItem();
        SeparatorMenuItem separator4 = new SeparatorMenuItem();

        //Create Save and Exit MenuItem, add to File Menu:
        MenuItem newShift = new MenuItem("New Shift Entry");
        MenuItem openHistory = new MenuItem("Open History");
        MenuItem openHistoryFolder = new MenuItem("Open History Folder");
        MenuItem exportExcelHistory = new MenuItem("Export Excel History");
        MenuItem exportCSVHistory = new MenuItem("Export CSV File Backup");
        MenuItem clearHistory = new MenuItem("Clear All History");
        MenuItem saveShiftRecord = new MenuItem("Save Shift Record");
        MenuItem exit = new MenuItem("Exit");
        file.getItems().addAll(saveShiftRecord, separator, newShift, openHistory, openHistoryFolder, separator1, 
            exportExcelHistory, exportCSVHistory, separator2, clearHistory, separator3, exit);

        //Create about and opeFormula MenuItems, add to Help menu:
        MenuItem about = new MenuItem("About");
        MenuItem opeFormula = new MenuItem("OPE Formula");
        MenuItem userGuide = new MenuItem("User Guide");
        help.getItems().addAll(opeFormula, userGuide, separator4, about);

        //Create main title for the window:
        ImageView banner = new ImageView(
            new Image(
                getClass().getResourceAsStream(
                    "/icons/OPEBanner.png"
                )
            )
        );

        banner.setFitWidth(430);
        banner.setPreserveRatio(true);

        //Create the Calculate button:
        Button calculateButton = new Button("Calculate");
        calculateButton.setStyle("-fx-background-color: #0078D4;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;" +
                            "-fx-border-color: #b7c2ce;" +
                            "-fx-border-width: 1px;" +
                            "-fx-border-radius: 4px;" +
                            "-fx-background-radius: 4px;" +
                            "-fx-effect: dropshadow(gaussian, rgba(15, 35, 55, 0.25), 2, 0, 2, 2);"
        );
        calculateButton.setPrefWidth(100);
        calculateButton.setPrefHeight(35);

        //Key Code functionality, pressing the Enter button is the same as pressing Calculate button:
        calculateButton.setDefaultButton(true);

        //Configure the Save button:
        saveButton.setStyle(
            "-fx-background-color: #28A745;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: #b7c2ce;" +
            "-fx-border-width: 1px;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-effect: dropshadow(gaussian, rgba(15, 35, 55, 0.25), 2, 0, 2, 2);"
        );

        saveButton.setPrefWidth(130);
        saveButton.setPrefHeight(35);
        saveButton.setDisable(true);

        //Create the Reset button:
        Button clearButton = new Button("New Shift Entry");
        clearButton.setStyle("-fx-background-color: #808080;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-border-color: #b7c2ce;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 4px;" +
                        "-fx-background-radius: 4px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(15, 35, 55, 0.25), 2, 0, 2, 2);"
        );
        clearButton.setPrefWidth(140);
        clearButton.setPrefHeight(35);

        //Key Code functionality, pressing the Esc button is the same as pressing Clear button:
        clearButton.setCancelButton(true);

        //Set the Calculate button event handler:
        calculateButton.setOnAction(e->{
            calculateOPE();
        });

        //Set the Clear button action event handler:
        clearButton.setOnAction(e-> {
            clearInputs();
        });

        //Set the Save button action event handler:
        saveButton.setOnAction(e -> {
            saveShiftRecord();
        });

        //Set the "Exit" MenuItem action event handler:
        exit.setOnAction(e->{
            stage.close();
        });

        //Set the "Save Shift Record" menuItem action event handler:
        saveShiftRecord.setOnAction(e -> {
            saveShiftRecord();
        });

        //Set the "New Shift Entry" MenuItem action event handler:
        newShift.setOnAction(e->{
            clearInputs();
        });

        //Set the "Open History" MenuItem action event handler:
        openHistory.setOnAction(e -> {
            openHistory();
        });

        //Set the "Open History Folder" MenuItem action event handler:
        openHistoryFolder.setOnAction(e -> {
            openHistoryFolder();
        });

        //Set the "Export Excel History" MenuItem action event handler:
        exportExcelHistory.setOnAction(e -> {
            exportExcelHistory(stage);
        });

        //Set the "Export CSV File Backup" MenuItem action event handler:
        exportCSVHistory.setOnAction(e -> {
            exportCSVHistory(stage);
        });

        //Set the "Clear History" MenuItem action event handler:
        clearHistory.setOnAction(e-> {
            clearHistory();
        });

        //Set the "About" MenuItem action event handler:
        about.setOnAction(e->{
            showAppInfo();
        });

        //Set the "OPE Formula" MenuItem action event handler:
        opeFormula.setOnAction(e->{
            showOPEInfo();
        });

        //Set the "User Guide" MenuItem action event handler:
        userGuide.setOnAction(e -> {
            showUserGuide();
        });

        //Create an HBox to hold the main window title, align and pad it:
        HBox titleBox = new HBox(banner);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(0, 0, 10, 0));

        // Keep the calculator actions separated and offset from the last input field.
        HBox buttonBox = new HBox(50, calculateButton, clearButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(30, 0, 0, 0));

        // The first card is for calculating a shift without requiring record details.
        Label inputsTitle = new Label("Production Inputs");
        inputsTitle.setStyle(
            "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #003366;" +
            "-fx-font-family: 'Segoe UI Semibold';"
        );

        VBox inputsBox = new VBox(
            12,
            inputsTitle,
            createLabeledControl(scheduledPTLabel, scheduledPTTextField),
            createLabeledControl(plannedBreaksLabel, plannedBreaksTextField),
            createLabeledControl(downtimeLabel, downtimeTextField),
            createLabeledControl(targetProductionLabel, targetProductionTextField),
            createLabeledControl(actualProductionLabel, actualProductionTextField),
            createLabeledControl(rejectedUnitsLabel, rejectedUnitsTextField),
            buttonBox
        );
        inputsBox.setPadding(new Insets(18));
        inputsBox.setMinWidth(320);
        inputsBox.setPrefWidth(380);
        inputsBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #D8E1EA;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );

        // Give every component metric an explicit, high-contrast label and readable value.
        availabilityLabel.setText("Availability:");
        performanceLabel.setText("Performance:");
        qualityLabel.setText("Quality:");
        availabilityLabel.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #334155;"
        );
        performanceLabel.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #334155;"
        );
        qualityLabel.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #334155;"
        );
        availabilityResult.setMinWidth(90);
        performanceResult.setMinWidth(90);
        qualityResult.setMinWidth(90);
        availabilityResult.setMaxWidth(Double.MAX_VALUE);
        performanceResult.setMaxWidth(Double.MAX_VALUE);
        qualityResult.setMaxWidth(Double.MAX_VALUE);
        availabilityResult.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #164B78;"
        );
        performanceResult.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #164B78;"
        );
        qualityResult.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #164B78;"
        );

        // Use full-width rows so metric names stay on the left and values align on the right.
        HBox availabilityRow = new HBox(12, availabilityLabel, availabilityResult);
        HBox performanceRow = new HBox(12, performanceLabel, performanceResult);
        HBox qualityRow = new HBox(12, qualityLabel, qualityResult);
        availabilityRow.setAlignment(Pos.CENTER_LEFT);
        performanceRow.setAlignment(Pos.CENTER_LEFT);
        qualityRow.setAlignment(Pos.CENTER_LEFT);
        availabilityRow.setPadding(new Insets(10, 12, 10, 12));
        performanceRow.setPadding(new Insets(10, 12, 10, 12));
        qualityRow.setPadding(new Insets(10, 12, 10, 12));
        availabilityRow.setStyle("-fx-background-color: #F3F6FA; -fx-background-radius: 6;");
        performanceRow.setStyle("-fx-background-color: #F3F6FA; -fx-background-radius: 6;");
        qualityRow.setStyle("-fx-background-color: #F3F6FA; -fx-background-radius: 6;");
        HBox.setHgrow(availabilityResult, Priority.ALWAYS);
        HBox.setHgrow(performanceResult, Priority.ALWAYS);
        HBox.setHgrow(qualityResult, Priority.ALWAYS);

        // Expand the component rows vertically so the OPE result is not followed by excess blank space.
        VBox componentMetrics = new VBox(
            12,
            availabilityRow,
            performanceRow,
            qualityRow
        );
        componentMetrics.setAlignment(Pos.CENTER);
        componentMetrics.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(componentMetrics, Priority.ALWAYS);
        VBox.setVgrow(availabilityRow, Priority.ALWAYS);
        VBox.setVgrow(performanceRow, Priority.ALWAYS);
        VBox.setVgrow(qualityRow, Priority.ALWAYS);

        Separator separatorGrid = new Separator();
        separatorGrid.setMaxWidth(Double.MAX_VALUE);
        HBox opeRow = new HBox(8, OPELabel, OPEResult);
        opeRow.setAlignment(Pos.CENTER);
        opeRow.setPadding(new Insets(2, 0, 0, 0));

        VBox resultsBox = new VBox(
            24,
            metricsTitle,
            componentMetrics,
            separatorGrid,
            opeRow
        );
        resultsBox.setAlignment(Pos.TOP_CENTER);
        resultsBox.setPadding(new Insets(18));
        resultsBox.setMinWidth(320);
        resultsBox.setPrefWidth(360);
        resultsBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #D8E1EA;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );

        // Keep all optional shift-record details and the save action together in the third card.
        Label savePrompt = new Label(
            "Would you like to save this shift record? Please enter the following information:"
        );
        savePrompt.setStyle(
            "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #164B78;"
        );
        savePrompt.setWrapText(true);

        VBox recordFields = new VBox(
            12,
            createLabeledControl(shiftDateLabel, shiftDatePicker),
            createLabeledControl(shiftLabel, shiftComboBox),
            createLabeledControl(supervisorLabel, supervisorTextField),
            createLabeledControl(departmentLabel, departmentComboBox),
            createLabeledControl(downtimeReasonLabel, downtimeReasonComboBox),
            createLabeledControl(downtimeNotesLabel, downtimeNotesTextArea)
        );
        // Give shift notes enough visible space for short multi-line entries.
        downtimeNotesTextArea.setPrefRowCount(3);

        HBox saveButtonBox = new HBox(saveButton);
        saveButtonBox.setAlignment(Pos.CENTER);

        VBox recordBox = new VBox(14, savePrompt, recordFields, saveButtonBox);
        recordBox.setPadding(new Insets(18));
        recordBox.setMinWidth(320);
        recordBox.setPrefWidth(380);
        recordBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #D8E1EA;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );

        // Keep the three cards side by side and allow each to grow evenly with the window.
        HBox cards = new HBox(16, inputsBox, resultsBox, recordBox);
        HBox.setHgrow(inputsBox, Priority.ALWAYS);
        HBox.setHgrow(resultsBox, Priority.ALWAYS);
        HBox.setHgrow(recordBox, Priority.ALWAYS);

        // Preserve the horizontal card layout on smaller windows by allowing scrolling.
        ScrollPane cardsScrollPane = new ScrollPane(cards);
        cardsScrollPane.setFitToWidth(true);
        cardsScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        cardsScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        cardsScrollPane.setStyle(
            "-fx-background-color: transparent; -fx-background: transparent;"
        );

        VBox parent = new VBox(10, titleBox, cardsScrollPane);
        parent.setPadding(new Insets(20));
        VBox.setVgrow(cardsScrollPane, Priority.ALWAYS);

        //Set the menuBar at the top and the final VBox in the center:
        root.setTop(menubar);
        root.setCenter(parent);
        root.setStyle("-fx-background-color: #d1dbeb;");

        // Start wide enough to show all three cards together.
        Scene scene = new Scene(root, 1320, 800);

        //Add an icon for the application window:
        stage.getIcons().add(
            new Image(
                getClass().getResourceAsStream(
                    "/icons/OPECalculator.png"
                )
            )
        );

        //Add KeyCodeCombination functionality, pressing Ctrl + S is the same as pressing "Save Shift" button:
        scene.getAccelerators().put(
            new KeyCodeCombination(
                KeyCode.S,
                KeyCombination.CONTROL_DOWN),
            () -> saveShiftRecord()
        );

        //Add KeyCodeCombination functionality, pressing Ctrl + L is the same as pressing "Clear" button:
        scene.getAccelerators().put(
            new KeyCodeCombination(
                KeyCode.L,
                KeyCombination.CONTROL_DOWN),
            () -> clearInputs()
        );

        //Add KeyCodeCombination functionality, pressing Ctrl + H is the same as selecting "Open History" MenuItem:
        scene.getAccelerators().put(
            new KeyCodeCombination(
                KeyCode.H,
                KeyCombination.CONTROL_DOWN),
            () -> openHistory()
        );

        //Add KeyCodeCombination functionality, pressing Ctrl + D is the same as selecting "Open History Folder" MenuItem:
        scene.getAccelerators().put(
            new KeyCodeCombination(
                KeyCode.D,
                KeyCombination.CONTROL_DOWN),
            () -> openHistoryFolder()
        );

        //Add KeyCodeCombination functionality, pressing Ctrl + E is the same as selecting "Export History" MenuItem:
        scene.getAccelerators().put(
            new KeyCodeCombination(
                KeyCode.E,
                KeyCombination.CONTROL_DOWN),
            () -> exportExcelHistory(stage)
        );

        //Add KeyCodeCombination functionality, pressing Ctrl + Q is the same as selecting "Exit" MenuItem:
        scene.getAccelerators().put(
            new KeyCodeCombination(
                KeyCode.Q,
                KeyCombination.CONTROL_DOWN),
            () -> stage.close()
        );

        //Title the window, and show it:
        stage.setTitle("OPE Calculator");
        // Keep enough room for the three-card layout at the window's minimum size.
        stage.setMinWidth(1120);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}