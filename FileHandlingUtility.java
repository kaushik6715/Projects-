import java.io.*;
import java.util.Scanner;

/*
 * ==========================================================
 *  FILE HANDLING UTILITY - CODTECH INTERNSHIP PROJECT
 *  Demonstrates:
 *      ✔ Writing to a file
 *      ✔ Reading from a file
 *      ✔ Modifying/Appending text to a file
 * ==========================================================
 */

public class FileHandlingUtility {

    // Method 1: Write content to a file
    public static void writeFile(String filename, String content) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write(content);
            System.out.println("✔ File written successfully.");
        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }

    // Method 2: Read content from a file
    public static void readFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            System.out.println("\n=== File Content ===");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println("====================\n");
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    // Method 3: Append/Modify content in a file
    public static void appendToFile(String filename, String newContent) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write("\n" + newContent);
            System.out.println("✔ Content appended successfully.");
        } catch (IOException e) {
            System.out.println("Error modifying file: " + e.getMessage());
        }
    }

    // Main program: Menu driven
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String filename = "sample.txt";

        while (true) {
            System.out.println("===== CODTECH FILE HANDLING UTILITY =====");
            System.out.println("1. Write File");
            System.out.println("2. Read File");
            System.out.println("3. Modify (Append) File");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter text to write: ");
                    String writeContent = sc.nextLine();
                    writeFile(filename, writeContent);
                    break;

                case 2:
                    readFile(filename);
                    break;

                case 3:
                    System.out.print("Enter text to append: ");
                    String appendContent = sc.nextLine();
                    appendToFile(filename, appendContent);
                    break;

                case 4:
                    System.out.println("Exiting. Internship task completed!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }
}
