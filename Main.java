import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Main {

    static final int MAX_STUDENTS = 100;
    static final String FILE_NAME = "students.txt";

    static Student[] students = new Student[MAX_STUDENTS];
    static int count = 0;
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;

        do {
            printMenu();
            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    deleteStudent();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    displayAllStudents();
                    break;
                case 5:
                    showAverage();
                    break;
                case 6:
                    showHighestAndLowest();
                    break;
                case 7:
                    sortStudents();
                    break;
                case 8:
                    saveToFile();
                    break;
                case 9:
                    loadFromFile();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);

        scanner.close();
    }

    // ---------------------------------------------------------------
    // Menu
    // ---------------------------------------------------------------
    static void printMenu() {
        System.out.println();
        System.out.println("===== STUDENT GRADE MANAGER =====");
        System.out.println("1. Add student");
        System.out.println("2. Delete student");
        System.out.println("3. Search student by ID");
        System.out.println("4. Display all students");
        System.out.println("5. Calculate average");
        System.out.println("6. Highest and lowest score");
        System.out.println("7. Sort students");
        System.out.println("8. Save to file");
        System.out.println("9. Load from file");
        System.out.println("0. Exit");
        System.out.println("=================================");
    }

    // ---------------------------------------------------------------
    // Add / Delete / Search
    // ---------------------------------------------------------------
    static void addStudent() {
        if (count >= MAX_STUDENTS) {
            System.out.println("The list is full. Cannot add more students.");
            return;
        }

        int id = readInt("Enter student ID: ");
        if (findIndexById(id) != -1) {
            System.out.println("A student with this ID already exists.");
            return;
        }

        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim().replace(",", " ");

        double score = readScore("Enter score (0-100): ");

        students[count] = new Student(id, name, score);
        count++;
        System.out.println("Student added successfully.");
    }

    static void deleteStudent() {
        if (count == 0) {
            System.out.println("There are no students to delete.");
            return;
        }

        int id = readInt("Enter the ID of the student to delete: ");
        int index = findIndexById(id);

        if (index == -1) {
            System.out.println("Student not found.");
            return;
        }

        // Shift all following students one position to the left
        for (int i = index; i < count - 1; i++) {
            students[i] = students[i + 1];
        }
        students[count - 1] = null;
        count--;

        System.out.println("Student deleted successfully.");
    }

    static void searchStudent() {
        int id = readInt("Enter the ID to search: ");
        int index = findIndexById(id);

        if (index == -1) {
            System.out.println("Student not found.");
        } else {
            System.out.println(students[index]);
        }
    }

    static int findIndexById(int id) {
        for (int i = 0; i < count; i++) {
            if (students[i].getId() == id) {
                return i;
            }
        }
        return -1;
    }

    // ---------------------------------------------------------------
    // Display and statistics
    // ---------------------------------------------------------------
    static void displayAllStudents() {
        if (count == 0) {
            System.out.println("There are no students.");
            return;
        }

        System.out.println();
        for (int i = 0; i < count; i++) {
            System.out.println(students[i]);
        }
    }

    static void showAverage() {
        if (count == 0) {
            System.out.println("There are no students.");
            return;
        }

        double sum = 0;
        for (int i = 0; i < count; i++) {
            sum += students[i].getScore();
        }
        double average = sum / count;

        System.out.printf("Class average: %.2f%n", average);
    }

    static void showHighestAndLowest() {
        if (count == 0) {
            System.out.println("There are no students.");
            return;
        }

        Student highest = students[0];
        Student lowest = students[0];

        for (int i = 1; i < count; i++) {
            if (students[i].getScore() > highest.getScore()) {
                highest = students[i];
            }
            if (students[i].getScore() < lowest.getScore()) {
                lowest = students[i];
            }
        }

        System.out.println("Highest score: " + highest);
        System.out.println("Lowest score:  " + lowest);
    }

    // ---------------------------------------------------------------
    // Sorting (bubble sort)
    // ---------------------------------------------------------------
    static void sortStudents() {
        if (count == 0) {
            System.out.println("There are no students to sort.");
            return;
        }

        System.out.println("Sort by:");
        System.out.println("1. ID");
        System.out.println("2. Name");
        System.out.println("3. Score (highest first)");
        int option = readInt("Enter your choice: ");

        if (option < 1 || option > 3) {
            System.out.println("Invalid choice.");
            return;
        }

        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                boolean shouldSwap = false;

                if (option == 1) {
                    shouldSwap = students[j].getId() > students[j + 1].getId();
                } else if (option == 2) {
                    shouldSwap = students[j].getName().compareToIgnoreCase(students[j + 1].getName()) > 0;
                } else {
                    shouldSwap = students[j].getScore() < students[j + 1].getScore();
                }

                if (shouldSwap) {
                    Student temp = students[j];
                    students[j] = students[j + 1];
                    students[j + 1] = temp;
                }
            }
        }

        System.out.println("Students sorted.");
        displayAllStudents();
    }

    // ---------------------------------------------------------------
    // File processing
    // ---------------------------------------------------------------
    static void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < count; i++) {
                writer.println(students[i].getId() + "," + students[i].getName() + "," + students[i].getScore());
            }
            System.out.println("Saved " + count + " student(s) to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    static void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("File not found: " + FILE_NAME);
            return;
        }

        // Clear current data
        students = new Student[MAX_STUDENTS];
        count = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null && count < MAX_STUDENTS) {
                String[] parts = line.split(",");
                if (parts.length != 3) {
                    continue; // skip bad lines
                }

                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    double score = Double.parseDouble(parts[2].trim());
                    students[count] = new Student(id, name, score);
                    count++;
                } catch (NumberFormatException e) {
                    // skip lines with invalid numbers
                }
            }
            System.out.println("Loaded " + count + " student(s) from " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // Input helpers
    // ---------------------------------------------------------------
    static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    static double readScore(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                double score = Double.parseDouble(input);
                if (score >= 0 && score <= 100) {
                    return score;
                }
                System.out.println("Score must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}