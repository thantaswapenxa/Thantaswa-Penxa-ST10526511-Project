package com.mycompany.medicaresystem;

import java.util.ArrayList;
import java.util.Scanner;

enum PatientCategory {
    INPATIENT,
    OUTPATIENT,
    EMERGENCY
}

class Patient {
    private String patientId;
    private String firstName;
    private String lastName;
    private int age;
    private String gender;
    private String medicalCondition;
    private PatientCategory category;
    public Patient(String patientId, String firstName, String lastName,
                   int age, String gender, String medicalCondition,
                   PatientCategory category) {

        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.medicalCondition = medicalCondition;
        this.category = category;
    }
    public String getPatientId() {
        return patientId;
    }
    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public int getAge() {
        return age;
    }
    public String getGender() {
        return gender;
    }
    public String getMedicalCondition() {
        return medicalCondition;
    }
    public PatientCategory getCategory() {
        return category;
    }
 public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    public void setAge(int age) {
        this.age = age;
    }
    public void setGender(String gender) {
        this.gender = gender;
    }
    public void setMedicalCondition(String medicalCondition) {
        this.medicalCondition = medicalCondition;
    }
    public void displayDetails() {
        System.out.println("-----------------------------------------------");
        System.out.println("Patient ID       : " + patientId);
        System.out.println("Name             : " + firstName + " " + lastName);
        System.out.println("Age              : " + age);
        System.out.println("Gender           : " + gender);
        System.out.println("Medical Condition: " + medicalCondition);
        System.out.println("Category         : " + category);
    }
}

class Inpatient extends Patient {
    private int wardNumber;
    private String bedNumber;
    public Inpatient(String patientId, String firstName, String lastName,
                     int age, String gender, String medicalCondition,
                     int wardNumber) {
        super(patientId, firstName, lastName, age, gender,
              medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = null;
    }
    public int getWardNumber() {
        return wardNumber;
    }
    public String getBedNumber() {
        return bedNumber;
    }
    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }
    public boolean hasBed() {
        return bedNumber != null;
    }
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward Number      : " + wardNumber);
        if (bedNumber == null) {
            System.out.println("Bed Number       : Not Allocated");
        } else {
            System.out.println("Bed Number       : " + bedNumber);
        }
        System.out.println("-----------------------------------------------");
    }
}

class WardManager {
    private static final int ROWS = 4;
    private static final int COLS = 5;
    private Inpatient[][] bedWard;
    private ArrayList<Patient> patientList;
    public WardManager() {
        bedWard = new Inpatient[ROWS][COLS];
        patientList = new ArrayList<>();
    }
    public boolean registerPatient(Patient newPatient) {
        if (searchPatient(newPatient.getPatientId()) != null) {
            System.out.println("Error: Patient ID already exists.");
            return false;
        }
        patientList.add(newPatient);
        return true;
    }

    public Patient searchPatient(String patientId) {
        for (Patient patient : patientList) {
            if (patient.getPatientId().equalsIgnoreCase(patientId)) {
                return patient;
            }
        }
        return null;
    }

    public boolean updatePatientCondition(String patientId,
                                          String newCondition) {
        Patient patient = searchPatient(patientId);
        if (patient == null) {
            return false;
        }
        patient.setMedicalCondition(newCondition);
        return true;
    }

    public boolean removePatient(String patientId) {
        Patient patient = searchPatient(patientId);
        if (patient == null) {
            return false;
        }
        if (patient instanceof Inpatient) {
            Inpatient inpatient = (Inpatient) patient;
            if (inpatient.hasBed()) {
                releaseBed(inpatient);
            }
        }
        patientList.remove(patient);
        return true;
    }

    public void displayAllPatients() {
        if (patientList.isEmpty()) {
            System.out.println("\nNo patients are currently registered.");
            return;
        }
        System.out.println("\n========== ALL REGISTERED PATIENTS ==========");
        for (Patient patient : patientList) {
            patient.displayDetails();
        }
        System.out.println("==============================================");
    }

   public String allocateBed(Inpatient inpatient) {
        if (inpatient.hasBed()) {
            return inpatient.getBedNumber();
        }
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (bedWard[row][col] == null) {
                    String bedLabel =
                            "B" + ((row * COLS) + col + 1);
                    bedWard[row][col] = inpatient;
                    inpatient.setBedNumber(bedLabel);
                    return bedLabel;
                }
            }
        }
        return null;
    }

    public boolean releaseBed(Inpatient inpatient) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (bedWard[row][col] != null
                        && bedWard[row][col].getPatientId()
                        .equalsIgnoreCase(inpatient.getPatientId())) {
                    bedWard[row][col] = null;
                    inpatient.setBedNumber(null);
                    return true;
                }
            }
        }
        return false;
    }

    public void showFullWardLayout() {
        System.out.println("\n============== WARD BED LAYOUT ==============");
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int bedNumber = row * COLS + col + 1;
                if (bedWard[row][col] == null) {
                    System.out.printf("[B%-2d AVAILABLE] ",
                            bedNumber);
                } else {
                    System.out.printf("[B%-2d OCCUPIED ] ",
                            bedNumber);
                }
            }
            System.out.println();
        }
        System.out.println("==============================================");
    }

    public void displayAvailableBeds() {
        int count = 0;
        System.out.println("\n============= AVAILABLE BEDS ================");
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (bedWard[row][col] == null) {
                    int bedNumber = row * COLS + col + 1;
                    System.out.println("Bed B" + bedNumber
                            + " - AVAILABLE");
                    count++;
                }
            }
        }
        if (count == 0) {
            System.out.println("No beds are currently available.");
        }
        System.out.println("----------------------------------------------");
        System.out.println("Total Available Beds: " + count);
        System.out.println("==============================================");
    }

    public void displayOccupiedBeds() {
        int count = 0;
        System.out.println("\n============= OCCUPIED BEDS =================");
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (bedWard[row][col] != null) {
                    Inpatient inpatient = bedWard[row][col];
                    System.out.println(
                            "Bed " + inpatient.getBedNumber()
                            + " - "
                            + inpatient.getFirstName()
                            + " "
                            + inpatient.getLastName()
                            + " (ID: "
                            + inpatient.getPatientId()
                            + ")"
                    );
                    count++;
                }
            }
        }
        if (count == 0) {
            System.out.println("No beds are currently occupied.");
        }
        System.out.println("----------------------------------------------");
        System.out.println("Total Occupied Beds: " + count);
        System.out.println("==============================================");
    }

   public void displayInpatients() {
        boolean found = false;
        System.out.println("\n============== INPATIENTS ====================");
        for (Patient patient : patientList) {
            if (patient instanceof Inpatient) {
                patient.displayDetails();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No inpatients registered.");
        }
        System.out.println("==============================================");
    }

    public void generateWardReports() {
        int availableCount = 0;
        int occupiedCount = 0;
        int inpatientCount = 0;
        int outpatientCount = 0;
        int emergencyCount = 0;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (bedWard[row][col] == null) {
                    availableCount++;
                } else {
                    occupiedCount++;
                }
            }
        }
        for (Patient patient : patientList) {
            switch (patient.getCategory()) {
                case INPATIENT:
                    inpatientCount++;
                    break;
                case OUTPATIENT:
                    outpatientCount++;
                    break;
                case EMERGENCY:
                    emergencyCount++;
                    break;
            }
        }
        int totalBeds = ROWS * COLS;
        double occupancyPercentage =
                (occupiedCount * 100.0) / totalBeds;
        System.out.println("\n=============== HOSPITAL REPORT ==============");
        System.out.println("Total Registered Patients : "
                + patientList.size());
        System.out.println("Inpatients                : "
                + inpatientCount);
        System.out.println("Outpatients               : "
                + outpatientCount);
        System.out.println("Emergency Patients        : "
                + emergencyCount);
        System.out.println("----------------------------------------------");
        System.out.println("Total Ward Beds           : "
                + totalBeds);
        System.out.println("Available Beds            : "
                + availableCount);
        System.out.println("Occupied Beds             : "
                + occupiedCount);
        System.out.printf("Ward Occupancy            : %.1f%%%n",
                occupancyPercentage);
        System.out.println("==============================================");
    }
}

public class MediCareSystem {
    private static Scanner input = new Scanner(System.in);
    public static void main(String[] args) {
        WardManager wardManager = new WardManager();
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1:
                    addPatient(wardManager);
                    break;
                case 2:
                    searchPatient(wardManager);
                    break;
                case 3:
                    updatePatient(wardManager);
                    break;
                case 4:
                    deletePatient(wardManager);
                    break;
                case 5:
                    wardManager.displayAllPatients();
                    break;
                case 6:
                    allocateBed(wardManager);
                    break;
                case 7:
                    releaseBed(wardManager);
                    break;
                case 8:
                    wardManager.showFullWardLayout();
                    break;
                case 9:
                    wardManager.displayAvailableBeds();
                    break;
                case 10:
                    wardManager.displayOccupiedBeds();
                    break;
                case 11:
                    wardManager.displayInpatients();
                    break;
                case 12:
                    wardManager.generateWardReports();
                    break;
                case 0:
                    running = false;
                    System.out.println(
                            "\nProgram ended. Thank you!"
                    );
                    break;
                default:
                    System.out.println(
                            "Invalid choice. Please select 0-12."
                    );
            }
        }
        input.close();
    }

    private static void displayMenu() {
        System.out.println("\n");
        System.out.println("==============================================");
        System.out.println("       MEDICARE HOSPITAL SYSTEM");
        System.out.println("==============================================");
        System.out.println("1.  Add Patient");
        System.out.println("2.  Search Patient");
        System.out.println("3.  Update Patient");
        System.out.println("4.  Delete Patient");
        System.out.println("5.  Display Patients");
        System.out.println("6.  Allocate Bed");
        System.out.println("7.  Release Bed");
        System.out.println("8.  Display Beds");
        System.out.println("9.  Display Available Beds");
        System.out.println("10. Display Occupied Beds");
        System.out.println("11. Display Inpatients");
        System.out.println("12. Generate Report");
        System.out.println("0.  Exit");
        System.out.println("==============================================");
    }

    private static void addPatient(WardManager wardManager) {
        System.out.println("\n========== ADD NEW PATIENT ==========");
        String id = readString("Patient ID: ");
        if (wardManager.searchPatient(id) != null) {
            System.out.println(
                    "Error: A patient with this ID already exists."
            );
            return;
        }
        String firstName = readString("First Name: ");
        String lastName = readString("Last Name: ");
        int age = readInt("Age: ");
        while (age < 0 || age > 120) {
            System.out.println("Please enter a valid age.");
            age = readInt("Age: ");
        }
        String gender = readString("Gender: ");
        String condition =
                readString("Medical Condition: ");
        System.out.println("\nSelect Patient Category:");
        System.out.println("1. INPATIENT");
        System.out.println("2. OUTPATIENT");
        System.out.println("3. EMERGENCY");
        int category =
                readInt("Enter category: ");
        Patient patient;
        switch (category) {
            case 1:
                int wardNumber =
                        readInt("Ward Number: ");
                patient = new Inpatient(
                        id,
                        firstName,
                        lastName,
                        age,
                        gender,
                        condition,
                        wardNumber
                );
                break;
            case 2:
                patient = new Patient(
                        id,
                        firstName,
                        lastName,
                        age,
                        gender,
                        condition,
                        PatientCategory.OUTPATIENT
                );
                break;
            case 3:
                patient = new Patient(
                        id,
                        firstName,
                        lastName,
                        age,
                        gender,
                        condition,
                        PatientCategory.EMERGENCY
                );
                break;
            default:
                System.out.println(
                        "Invalid category."
                );
                return;
        }
        if (wardManager.registerPatient(patient)) {
            System.out.println(
                    "\nPatient registered successfully."
            );
            if (patient instanceof Inpatient) {
                System.out.println(
                        "Note: The inpatient does not have a bed yet."
                );
                System.out.println(
                        "Use option 6 to allocate a bed."
                );
            }
        }
    }

    private static void searchPatient(WardManager wardManager) {
        System.out.println("\n========== SEARCH PATIENT ==========");
        String id =
                readString("Enter Patient ID: ");
        Patient patient =
                wardManager.searchPatient(id);
        if (patient != null) {
            System.out.println(
                    "\nPatient Found:"
            );
            patient.displayDetails();
        } else {
            System.out.println(
                    "Patient record NOT found."
            );
        }
    }

    private static void updatePatient(WardManager wardManager) {
        System.out.println("\n========== UPDATE PATIENT ==========");
        String id =
                readString("Patient ID: ");
        Patient patient =
                wardManager.searchPatient(id);
        if (patient == null) {
            System.out.println(
                    "Patient record NOT found."
            );
            return;
        }
        System.out.println(
                "Current medical condition: "
                        + patient.getMedicalCondition()
        );
        String newCondition =
                readString("New Medical Condition: ");
        if (wardManager.updatePatientCondition(
                id, newCondition)) {
            System.out.println(
                    "Patient medical condition updated successfully."
            );
        }
    }

    private static void deletePatient(WardManager wardManager) {
        System.out.println("\n========== DELETE PATIENT ==========");
        String id =
                readString("Patient ID to delete: ");
        Patient patient =
                wardManager.searchPatient(id);
        if (patient == null) {
            System.out.println(
                    "Patient record NOT found."
            );
            return;
        }
        System.out.println(
                "Patient: "
                        + patient.getFirstName()
                        + " "
                        + patient.getLastName()
        );
        String confirmation =
                readString("Are you sure? (Y/N): ");
        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println(
                    "Delete operation cancelled."
            );
            return;
        }
        if (wardManager.removePatient(id)) {
            System.out.println(
                    "Patient deleted successfully."
            );
            System.out.println(
                    "If the patient had a bed, the bed has been released."
            );
        }
    }

    private static void allocateBed(WardManager wardManager) {
        System.out.println("\n========== ALLOCATE BED ==========");
        String id =
                readString("Inpatient ID: ");
        Patient patient =
                wardManager.searchPatient(id);
        if (patient == null) {
            System.out.println(
                    "Patient record NOT found."
            );
            return;
        }
        if (!(patient instanceof Inpatient)) {
            System.out.println(
                    "Only inpatient patients can be allocated a bed."
            );
            return;
        }
        Inpatient inpatient =
                (Inpatient) patient;
        if (inpatient.hasBed()) {
            System.out.println(
                    "This patient already has bed "
                            + inpatient.getBedNumber()
            );
            return;
        }
        String bed =
                wardManager.allocateBed(inpatient);
        if (bed != null) {
            System.out.println(
                    "Bed allocated successfully."
            );
            System.out.println(
                    "Patient: "
                            + inpatient.getFirstName()
                            + " "
                            + inpatient.getLastName()
            );
            System.out.println(
                    "Assigned Bed: " + bed
            );
        } else {
            System.out.println(
                    "Cannot allocate bed - ALL BEDS ARE FULL."
            );
        }
    }

    private static void releaseBed(WardManager wardManager) {
        System.out.println("\n========== RELEASE BED ==========");
        String id =
                readString("Inpatient ID: ");
        Patient patient =
                wardManager.searchPatient(id);
        if (patient == null) {
            System.out.println(
                    "Patient record NOT found."
            );
            return;
        }
        if (!(patient instanceof Inpatient)) {
            System.out.println(
                    "This patient is not an inpatient."
            );
            return;
        }
        Inpatient inpatient =
                (Inpatient) patient;
        if (!inpatient.hasBed()) {
            System.out.println(
                    "This patient does not currently have a bed."
            );
            return;
        }
        String oldBed =
                inpatient.getBedNumber();
        if (wardManager.releaseBed(inpatient)) {
            System.out.println(
                    "Bed " + oldBed
                            + " released successfully."
            );
        } else {
            System.out.println(
                    "Unable to release the bed."
            );
        }
    }

    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String value =
                    input.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Please enter a number."
                );
            }
        }
    }

    private static String readString(String message) {
        while (true) {
            System.out.print(message);
            String value =
                    input.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println(
                    "Input cannot be empty."
            );
        }
    }
}