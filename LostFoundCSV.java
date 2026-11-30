
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class LostFoundCSV {

    // List to store all reports
    private ArrayList<Report> reports = new ArrayList<>();

    // Scanner to read user input
    private Scanner scanner = new Scanner(System.in);

    // Report Class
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

    // Load reports from CSV file
    private void loadReports() {
        try {
            BufferedReader reader = new BufferedReader(
                    new FileReader("lost_found_final.csv"));

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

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
            }

            reader.close();

            System.out.println("Reports loaded successfully!");

        } catch (IOException e) {
            System.out.println("Error loading CSV: " + e.getMessage());
        }
    }

    // Main method
    public static void main(String[] args) {
        LostFoundCSV program = new LostFoundCSV();

        program.loadReports();

        System.out.println("Welcome to the 5C Lost and Found System!");
        System.out.println("This program helps students find lost items.");
        System.out.println("Number of reports loaded: " + program.reports.size());

        for (Report report : program.reports) {
            System.out.println(report);
        }
    }
}
