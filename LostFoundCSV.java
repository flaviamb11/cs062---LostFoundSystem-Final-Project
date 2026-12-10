
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Scanner;

/**
 * The LostFoundCSV class manages the 5C Lost and Found System.
 * It loads lost and found item reports from a CSV dataset,
 * stores them as Report objects, and prepares them for searching
 * and matching using data structures.
 */
public class LostFoundCSV {

    // List to store all reports
    private ArrayList<Report> reports = new ArrayList<>();

    // HashMap to find reports by ID
    private HashMap<String, Report> reportsByID = new HashMap<>();

    // Priority queue to organize potential matches by score
    private PriorityQueue<Match> matches = new PriorityQueue<>();
    
    // Scanner to read user input
    private Scanner scanner = new Scanner(System.in);

    // Inverted index for efficient keyword-based searching.
    // Maps each word to the reports containing that word.
    private InvertedIndex invertedIndex = new InvertedIndex();

    /**
     * Reads reports from the CSV file and stores them
     * in the ArrayList, HashMap, and inverted index
     * for efficient storage, ID lookup, and keyword searching.
     */
    private void loadReports() {
        try (BufferedReader reader = new BufferedReader(
                new FileReader("lost_found_1000_records.csv"))) {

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

                // Store the report in the ArrayList for general report storage.
                reports.add(report);

                // Store the report in the HashMap for efficient ID-based lookup.
                reportsByID.put(report.id.trim().toUpperCase(), report);

                // Add the report to the inverted index for efficient keyword searching.
                invertedIndex.addReport(report);
            }

            System.out.println("Reports loaded successfully!");

        } catch (IOException e) {
            System.out.println("Error loading CSV: " + e.getMessage());
        }
    }

    /**
     * Adds a new report to the system and updates all data structures.
     *
     * @param report the new report to add
     * @return true if the report was successfully added, false otherwise
     */
    public boolean addReport(Report report) {

        // Reject null reports and reports without an ID.
        if (report == null || report.id == null || report.id.trim().isEmpty()) {
            return false;
        }

        // Normalize the ID to prevent duplicate IDs with different capitalization.
        String reportID = report.id.trim().toUpperCase();

        // Do not allow two reports to have the same ID.
        if (reportsByID.containsKey(reportID)) {
            return false;
        }

        // Add the report to the master list.
        reports.add(report);

        // Add the report to the ID lookup map.
        reportsByID.put(reportID, report);

        // Add the report's keywords to the inverted index.
        invertedIndex.addReport(report);

        return true;
    }


    /**
     * Searches for a report using its unique ID, ignoring letter case.
     *
     * @param id the ID of the report to search for
     * @return the matching Report object, or null if no report is found
     */
    private Report searchByID(String id) {
        return reportsByID.get(id.trim().toUpperCase());
    }

    /**
     * Searches for reports containing all the words in the query.
     * Uses the inverted index to find matching reports efficiently.
     *
     * @param query the keywords entered by the user
     * @return an ArrayList containing reports that match all query words
     */
    public ArrayList<Report> searchReports(String query) {

        // Use the inverted index to retrieve matching reports.
        return invertedIndex.search(query);
    }

    /**
     * Searches all reports one by one for reports containing
     * every word in the query.
     *
     * This provides a linear-search baseline for comparing
     * the performance of the inverted index.
     *
     * @param query the keywords entered by the user
     * @return an ArrayList containing matching reports
     */
    private ArrayList<Report> linearSearchReports(String query) {

        ArrayList<Report> results = new ArrayList<>();

        // Convert the query into individual words.
        HashSet<String> queryWords = getWords(query);

        if (queryWords.isEmpty()) {
            return results;
        }

        // Examine every report in the dataset.
        for (Report report : reports) {

            // Collect all searchable words from this report.
            HashSet<String> reportWords = new HashSet<>();

            reportWords.addAll(getWords(report.itemName));
            reportWords.addAll(getWords(report.description));
            reportWords.addAll(getWords(report.category));
            reportWords.addAll(getWords(report.location));

            // Check whether the report contains every query word.
            if (reportWords.containsAll(queryWords)) {
                results.add(report);
            }
        }

        return results;
    }

    /**
     * Converts text into individual lowercase words.
     *
     * @param text the text to tokenize
     * @return a HashSet containing the individual words
     */
    private HashSet<String> getWords(String text) {

        HashSet<String> words = new HashSet<>();

        if (text == null) {
            return words;
        }

        String normalized = text.toLowerCase();

        String[] tokens = normalized.split("[^a-z0-9]+");

        for (String token : tokens) {
            if (!token.isEmpty()) {
                words.add(token);
            }
        }

        return words;
    }

    /**
     * Collects all searchable words from a report.
     *
     * @param report the report to read
     * @return a set of searchable words
     */
    private HashSet<String> getReportWords(Report report) {
        HashSet<String> words = new HashSet<>();

        words.addAll(getWords(report.itemName));
        words.addAll(getWords(report.description));
        words.addAll(getWords(report.category));
        words.addAll(getWords(report.location));

        return words;
    }

    /**
     * Counts the number of words shared between two text fields.
     */
    private int countSharedWords(String first, String second) {
        HashSet<String> firstWords = getWords(first);
        firstWords.retainAll(getWords(second));

        return firstWords.size();
    }

    /**
     * Compares the average search time of linear search
     * and inverted index search.
     *
     * @param query the keywords used for the comparison
     */
    public void compareSearchPerformance(String query) {

        int repetitions = 1000;

        // Verify that both search methods return the same reports.
        ArrayList<Report> linearResults = linearSearchReports(query);
        ArrayList<Report> indexResults = searchReports(query);

        // Compare the results without depending on their order.
        if (!new HashSet<>(linearResults).equals(new HashSet<>(indexResults))) {
            System.out.println("ERROR: Search results do not match!");
            return;
        }

        System.out.println("Both search methods returned identical results.");

        // Warm up both methods before measuring execution time.
        for (int i = 0; i < 100; i++) {
            linearSearchReports(query);
            searchReports(query);
        }

        // Measure linear search.
        long linearStart = System.nanoTime();

        for (int i = 0; i < repetitions; i++) {
            linearSearchReports(query);
        }

        long linearEnd = System.nanoTime();

        // Measure inverted index search.
        long indexStart = System.nanoTime();

        for (int i = 0; i < repetitions; i++) {
            searchReports(query);
        }

        long indexEnd = System.nanoTime();

        // Calculate average execution times in milliseconds.
        double linearAverage =
                (linearEnd - linearStart) / (double) repetitions / 1_000_000;

        double indexAverage =
                (indexEnd - indexStart) / (double) repetitions / 1_000_000;

        // Display the results.
        System.out.println("\nSearch Performance Comparison");
        System.out.println("Query: " + query);
        System.out.println("Linear search average: " + linearAverage + " ms");
        System.out.println("Inverted index average: " + indexAverage + " ms");
    }

    /**
     * Adds a potential match to the priority queue.
     *
     * @param lostReport the report describing the lost item
     * @param foundReport the report describing the found item
     * @param score the calculated similarity score
     */
    private void addMatch(Report lostReport, Report foundReport, double score) {
        Match match = new Match(lostReport, foundReport, score);
        matches.offer(match);
    }

    /**
     * Retrieves and removes the highest-scoring match from the priority queue.
     *
     * @return the highest-scoring Match, or null if the queue is empty
     */
    private Match getBestMatch() {
        return matches.poll();
    }

    /**
     * Finds and ranks potential matches for a report.
     *
     * @param report the report to find matches for
     * @param maxResults the maximum number of matches to return
     * @return potential matches, highest score first
     */
    public ArrayList<Match> findRankedMatches(Report report, int maxResults) {

        ArrayList<Match> rankedMatches = new ArrayList<>();

        // Reject invalid input.
        if (report == null || maxResults <= 0
                || (!report.isLost() && !report.isFound())) {
            return rankedMatches;
        }

        // Clear previous matches before starting a new search.
        matches.clear();

        // Retrieve potential candidates from the inverted index.
        ArrayList<Report> candidates =
                invertedIndex.findMatches(report, reports.size());

        // Calculate a score and add each candidate to the priority queue.
        for (Report candidate : candidates) {

            double score = 0;

            score += 5.0 * countSharedWords(
                    report.itemName, candidate.itemName);

            score += 3.0 * countSharedWords(
                    report.category, candidate.category);

            score += countSharedWords(
                    report.description, candidate.description);

            score += 0.25 * countSharedWords(
                    report.location, candidate.location);

            // Give an additional bonus for an exact item-name match.
            if (report.itemName != null && candidate.itemName != null
                    && report.itemName.trim().equalsIgnoreCase(
                            candidate.itemName.trim())) {
                score += 5.0;
            }

            // Penalize candidates with different categories.
            if (report.category != null && candidate.category != null
                    && !report.category.trim().equalsIgnoreCase(
                            candidate.category.trim())) {
                score -= 4.0;
            }

            // Ensure every Match stores the lost report first
            // and the found report second.
            if (report.isLost()) {
                addMatch(report, candidate, score);
            } else {
                addMatch(candidate, report, score);
            }
        }

        // Retrieve the highest-scoring matches first.
        while (!matches.isEmpty() && rankedMatches.size() < maxResults) {
            rankedMatches.add(getBestMatch());
        }

        return rankedMatches;
    }


    /**
     * Runs the 5C Lost and Found System.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        LostFoundCSV program = new LostFoundCSV();

        // Load all reports and build the inverted index.
        program.loadReports();

        // TEST: Find the five best matches for report L001.
        Report testReport = program.searchByID("L009");

        if (testReport != null) {
            ArrayList<Match> rankedMatches =
                    program.findRankedMatches(testReport, 5);

            System.out.println("\nTop 5 Potential Matches:");

            for (Match match : rankedMatches) {
                System.out.println(match);
                System.out.println("--------------------");
            }
        }    

        // Compare search performance using different queries.
        program.compareSearchPerformance("black laptop");
        program.compareSearchPerformance("water bottle");
        program.compareSearchPerformance("electronics");

        // Ask the user for a report ID.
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
