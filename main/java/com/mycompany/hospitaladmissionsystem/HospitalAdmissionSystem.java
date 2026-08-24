/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.hospitaladmissionsystem;

/**
 *
 * @author User
 */
import java.util.ArrayList;
import java.util.Scanner;

public class HospitalAdmissionSystem {

    private static final int TOTAL_BEDS = 20;
    private static final String WARD_NUMBER = "Ward 1";

    private static ArrayList<Patient> patients = new ArrayList<>();
    private static Bed[] beds = new Bed[TOTAL_BEDS];

    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        initialiseBeds();

        int choice;

        do {
            displayMenu();
            choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    registerPatient();
                    break;

                case 2:
                    searchPatient();
                    break;

                case 3:
                    updatePatient();
                    break;

                case 4:
                    deletePatient();
                    break;

                case 5:
                    displayAllPatients();
                    break;

                case 6:
                    allocateBed();
                    break;

                case 7:
                    releaseBed();
                    break;

                case 8:
                    displayWardLayout();
                    break;

                case 9:
                    displayAvailableBeds();
                    break;

                case 10:
                    displayOccupiedBeds();
                    break;

                case 11:
                    generateReport();
                    break;

                case 0:
                    System.out.println("\nThank you for using MediCare Hospital System.");
                    break;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }

        } while (choice != 0);

        scanner.close();
    }

    // =========================================================
    // MENU
    // =========================================================

    private static void displayMenu() {

        System.out.println("\n==========================================");
        System.out.println("       MEDICARE HOSPITAL SYSTEM");
        System.out.println("==========================================");
        System.out.println("PATIENT MANAGEMENT");
        System.out.println("1. Register New Patient");
        System.out.println("2. Search Patient");
        System.out.println("3. Update Patient");
        System.out.println("4. Delete Patient");
        System.out.println("5. Display All Patients");
        System.out.println();
        System.out.println("BED MANAGEMENT");
        System.out.println("6. Allocate Bed");
        System.out.println("7. Release Bed");
        System.out.println("8. Display Ward Layout");
        System.out.println("9. Display Available Beds");
        System.out.println("10. Display Occupied Beds");
        System.out.println();
        System.out.println("REPORTS");
        System.out.println("11. Generate Ward Report");
        System.out.println();
        System.out.println("0. Exit");
        System.out.println("==========================================");
    }

    // =========================================================
    // BED INITIALISATION
    // =========================================================

    private static void initialiseBeds() {

        for (int i = 0; i < TOTAL_BEDS; i++) {

            String bedNumber = String.format("B%02d", i + 1);

            beds[i] = new Bed(bedNumber);
        }
    }

    // =========================================================
    // FEATURE 1 - PATIENT MANAGEMENT
    // =========================================================

    private static void registerPatient() {

        System.out.println("\n========== REGISTER PATIENT ==========");

        String patientId = readNonEmptyString("Enter Patient ID: ");

        if (findPatient(patientId) != null) {
            System.out.println("A patient with this ID already exists.");
            return;
        }

        String firstName = readNonEmptyString("Enter First Name: ");
        String lastName = readNonEmptyString("Enter Last Name: ");

        int age = readPositiveInt("Enter Age: ");

        String gender = readNonEmptyString("Enter Gender: ");

        String medicalCondition =
                readNonEmptyString("Enter Medical Condition: ");

        PatientCategory category = readCategory();

        Patient patient;

        if (category == PatientCategory.INPATIENT) {

            patient = new Inpatient(
                    patientId,
                    firstName,
                    lastName,
                    age,
                    gender,
                    medicalCondition,
                    WARD_NUMBER,
                    null
            );

        } else {

            patient = new Patient(
                    patientId,
                    firstName,
                    lastName,
                    age,
                    gender,
                    medicalCondition,
                    category
            );
        }

        patients.add(patient);

        System.out.println("\nPatient registered successfully.");

        // Offer immediate bed allocation for an inpatient
        if (patient instanceof Inpatient) {

            String answer = readNonEmptyString(
                    "Would you like to allocate a bed now? (Y/N): ");

            if (answer.equalsIgnoreCase("Y")) {
                allocateBedToPatient((Inpatient) patient);
            }
        }
    }

    private static void searchPatient() {

        System.out.println("\n========== SEARCH PATIENT ==========");

        String patientId = readNonEmptyString("Enter Patient ID: ");

        Patient patient = findPatient(patientId);

        if (patient == null) {
            System.out.println("Patient not found.");
        } else {
            patient.displayDetails();
        }
    }

    private static void updatePatient() {

        System.out.println("\n========== UPDATE PATIENT ==========");

        String patientId = readNonEmptyString("Enter Patient ID: ");

        Patient oldPatient = findPatient(patientId);

        if (oldPatient == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println("Enter the new patient details.");

        String firstName = readNonEmptyString("Enter First Name: ");
        String lastName = readNonEmptyString("Enter Last Name: ");
        int age = readPositiveInt("Enter Age: ");
        String gender = readNonEmptyString("Enter Gender: ");
        String medicalCondition =
                readNonEmptyString("Enter Medical Condition: ");

        PatientCategory newCategory = readCategory();

        boolean wasInpatient = oldPatient instanceof Inpatient;

        String oldBedNumber = null;

        if (wasInpatient) {
            oldBedNumber = ((Inpatient) oldPatient).getBedNumber();
        }

        // Remove the old patient
        patients.remove(oldPatient);

        Patient updatedPatient;

        if (newCategory == PatientCategory.INPATIENT) {

            updatedPatient = new Inpatient(
                    patientId,
                    firstName,
                    lastName,
                    age,
                    gender,
                    medicalCondition,
                    WARD_NUMBER,
                    oldBedNumber
            );

        } else {

            updatedPatient = new Patient(
                    patientId,
                    firstName,
                    lastName,
                    age,
                    gender,
                    medicalCondition,
                    newCategory
            );
        }

        // If the patient was changed from inpatient to another category,
        // release their existing bed.
        if (wasInpatient && newCategory != PatientCategory.INPATIENT) {

            if (oldBedNumber != null) {
                Bed bed = findBed(oldBedNumber);

                if (bed != null) {
                    bed.release();
                }
            }
        }

        // If still an inpatient, update the bed's patient reference.
        if (newCategory == PatientCategory.INPATIENT
                && oldBedNumber != null) {

            Bed bed = findBed(oldBedNumber);

            if (bed != null) {
                bed.allocate((Inpatient) updatedPatient);
            }
        }

        patients.add(updatedPatient);

        System.out.println("Patient updated successfully.");
    }

    private static void deletePatient() {

        System.out.println("\n========== DELETE PATIENT ==========");

        String patientId = readNonEmptyString("Enter Patient ID: ");

        Patient patient = findPatient(patientId);

        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        // Release bed automatically if patient is an inpatient
        if (patient instanceof Inpatient) {

            Inpatient inpatient = (Inpatient) patient;

            if (inpatient.getBedNumber() != null) {

                Bed bed = findBed(inpatient.getBedNumber());

                if (bed != null) {
                    bed.release();
                }
            }
        }

        patients.remove(patient);

        System.out.println("Patient deleted successfully.");
    }

    private static void displayAllPatients() {

        System.out.println("\n========== ALL REGISTERED PATIENTS ==========");

        if (patients.isEmpty()) {
            System.out.println("No patients are currently registered.");
            return;
        }

        for (Patient patient : patients) {
            patient.displayDetails();
        }
    }

    // =========================================================
    // FEATURE 2 - BED MANAGEMENT
    // =========================================================

    private static void allocateBed() {

        System.out.println("\n========== ALLOCATE BED ==========");

        String patientId =
                readNonEmptyString("Enter Inpatient Patient ID: ");

        Patient patient = findPatient(patientId);

        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        if (!(patient instanceof Inpatient)) {
            System.out.println(
                    "Only Inpatient patients can be allocated a bed."
            );
            return;
        }

        allocateBedToPatient((Inpatient) patient);
    }

    private static void allocateBedToPatient(Inpatient inpatient) {

        if (inpatient.getBedNumber() != null) {

            System.out.println(
                    "This patient already has bed "
                    + inpatient.getBedNumber()
            );

            return;
        }

        Bed availableBed = findAvailableBed();

        if (availableBed == null) {

            System.out.println(
                    "No beds are currently available."
            );

            return;
        }

        availableBed.allocate(inpatient);

        inpatient.setWardNumber(WARD_NUMBER);
        inpatient.setBedNumber(availableBed.getBedNumber());

        System.out.println(
                "Bed " + availableBed.getBedNumber()
                + " successfully allocated to "
                + inpatient.getFirstName() + " "
                + inpatient.getLastName()
        );
    }

    private static void releaseBed() {

        System.out.println("\n========== RELEASE BED ==========");

        String bedNumber =
                readNonEmptyString("Enter Bed Number: ");

        Bed bed = findBed(bedNumber);

        if (bed == null) {
            System.out.println("Invalid bed number.");
            return;
        }

        if (!bed.isOccupied()) {
            System.out.println("This bed is already available.");
            return;
        }

        Inpatient patient = bed.getPatient();

        patient.setBedNumber(null);

        bed.release();

        System.out.println(
                "Bed " + bedNumber + " has been released."
        );
    }

    private static void displayWardLayout() {

        System.out.println("\n========== WARD LAYOUT ==========");

        for (int i = 0; i < TOTAL_BEDS; i++) {

            Bed bed = beds[i];

            String status;

            if (bed.isOccupied()) {
                status = "OCCUPIED";
            } else {
                status = "AVAILABLE";
            }

            System.out.printf(
                    "%-5s %-12s",
                    bed.getBedNumber(),
                    status
            );

            // Five beds per row
            if ((i + 1) % 5 == 0) {
                System.out.println();
            }
        }
    }

    private static void displayAvailableBeds() {

        System.out.println("\n========== AVAILABLE BEDS ==========");

        boolean found = false;

        for (Bed bed : beds) {

            if (!bed.isOccupied()) {

                System.out.println(bed.getBedNumber());

                found = true;
            }
        }

        if (!found) {
            System.out.println("No beds are available.");
        }
    }

    private static void displayOccupiedBeds() {

        System.out.println("\n========== OCCUPIED BEDS ==========");

        boolean found = false;

        for (Bed bed : beds) {

            if (bed.isOccupied()) {

                Inpatient patient = bed.getPatient();

                System.out.println(
                        bed.getBedNumber()
                        + " - "
                        + patient.getPatientId()
                        + " - "
                        + patient.getFirstName()
                        + " "
                        + patient.getLastName()
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("No beds are currently occupied.");
        }
    }

    // =========================================================
    // FEATURE 3 - REPORTS
    // =========================================================

    private static void generateReport() {

        System.out.println("\n==========================================");
        System.out.println("             WARD REPORT");
        System.out.println("==========================================");

        int registeredPatients = patients.size();
        int occupiedBeds = countOccupiedBeds();
        int availableBeds = TOTAL_BEDS - occupiedBeds;

        double occupancyPercentage =
                ((double) occupiedBeds / TOTAL_BEDS) * 100;

        System.out.println(
                "Total Registered Patients: "
                + registeredPatients
        );

        System.out.println(
                "Total Available Beds: "
                + availableBeds
        );

        System.out.println(
                "Total Occupied Beds: "
                + occupiedBeds
        );

        System.out.printf(
                "Ward Occupancy: %.2f%%%n",
                occupancyPercentage
        );

        System.out.println("==========================================");

        displayAllPatients();

        displayAvailableBeds();

        displayOccupiedBeds();
    }

    private static int countOccupiedBeds() {

        int count = 0;

        for (Bed bed : beds) {

            if (bed.isOccupied()) {
                count++;
            }
        }

        return count;
    }

    // =========================================================
    // HELPER METHODS
    // =========================================================

    private static Patient findPatient(String patientId) {

        for (Patient patient : patients) {

            if (patient.getPatientId().equalsIgnoreCase(patientId)) {
                return patient;
            }
        }

        return null;
    }

    private static Bed findBed(String bedNumber) {

        for (Bed bed : beds) {

            if (bed.getBedNumber().equalsIgnoreCase(bedNumber)) {
                return bed;
            }
        }

        return null;
    }

    private static Bed findAvailableBed() {

        for (Bed bed : beds) {

            if (!bed.isOccupied()) {
                return bed;
            }
        }

        return null;
    }

    private static PatientCategory readCategory() {

        while (true) {

            System.out.println("\nSelect Patient Category:");
            System.out.println("1. Inpatient");
            System.out.println("2. Outpatient");
            System.out.println("3. Emergency");

            int choice = readInt("Enter category: ");

            switch (choice) {

                case 1:
                    return PatientCategory.INPATIENT;

                case 2:
                    return PatientCategory.OUTPATIENT;

                case 3:
                    return PatientCategory.EMERGENCY;

                default:
                    System.out.println(
                            "Invalid category. Please choose 1, 2 or 3."
                    );
            }
        }
    }

    private static String readNonEmptyString(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    private static int readPositiveInt(String message) {

        while (true) {

            int value = readInt(message);

            if (value > 0) {
                return value;
            }

            System.out.println("Please enter a positive number.");
        }
    }

    private static int readInt(String message) {

        while (true) {

            System.out.print(message);

            try {

                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Please enter a number."
                );
            }
        }
    }
}