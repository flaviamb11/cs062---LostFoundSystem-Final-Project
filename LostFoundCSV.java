
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.HashMap;

/**
 * The LostFoundCSV class manages the 5C Lost and Found System.
 * It loads lost and found item reports from a CSV dataset,
 * stores them as Report objects, and prepares them for searching
 * and matching using data structures.
 */
public class LostFoundCSV {

    // List to store all reports
    private ArrayList<Report> reports = new ArrayList<>();

    // Hashmap to find reports by ID
    private HashMap<String, Report> reportsByID = new HashMap<>();

    // Scanner to read user input
    private Scanner scanner = new Scanner(System.in);

    /**
     * Represents an individual lost or found item report.
     * Each report contains an ID, item details, location, date,
     * and contact information.
     */
    static class Report {
        String id;
        String itemName;
        String category;
        String description;
        String location;
        String date;
        String contact;

        // Constructor for Report
        Report(String id, String itemName, String category,
               String description, String location, String date,
               String contact) {

            this.id = id;
            this.itemName = itemName;
            this.category = category;
            this.description = description;
            this.location = location;
            this.date = date;
            this.contact = contact;
        }

        // Determine report type using ID
        public boolean isLost() {
            return id.startsWith("L");
        }

        public boolean isFound() {
            return id.startsWith("F");
        }

        // Display report information
        public String toString() {
            String type = isLost() ? "Lost" : "Found";

            return id + " | " + type + " | " + itemName + " | "
                    + category + " | " + description + " | "
                    + location + " | " + date;
        }
    }

    /**
     * Reads reports from the CSV file and stores them
     * as Report objects in the reports ArrayList.
     */
    private void loadReports() {
        try {
            BufferedReader reader = new BufferedReader(
                    new FileReader("lost_found_1000_records.csv"));

            String line;

            // Skip the header
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                // Check that each row has seven columns
                if (data.length != 7) {
                    System.out.println("Skipping invalid row: " + line);
                    continue;
                }

                Report report = new Report(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5],
                        data[6]
                );

                reports.add(report);
                reportsByID.put(report.id, report);
            }

            reader.close();

            System.out.println("Reports loaded successfully!");

        } catch (IOException e) {
            System.out.println("Error loading CSV: " + e.getMessage());
        }
    }

    /**
     * Searches for a report using its unique ID, ignoring letter case.
     *
     * @param id the ID of the report to search for
     * @return the matching Report object, or null if no report is found
     */
    private Report searchByID(String id) {
        return reportsByID.get(id.toUpperCase());
    }

    // Main method
    public static void main(String[] args) {
        LostFoundCSV program = new LostFoundCSV();

        program.loadReports();

        System.out.print("Enter report ID to search: ");
        String id = program.scanner.nextLine();

        Report result = program.searchByID(id);

        if (result != null) {
            System.out.println("Search result: " + result);
        } else {
            System.out.println("Report not found.");
        }

        System.out.println("Welcome to the 5C Lost and Found System!");
        System.out.println("This program helps students find lost items.");
        System.out.println("Number of reports loaded: " + program.reports.size());
    }
}
