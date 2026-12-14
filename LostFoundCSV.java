
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import com.sun.net.httpserver.HttpServer;
import java.net.URLDecoder;
import java.io.InputStream;
import java.time.LocalDate;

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

    // HTTP server on port 8080 that serves API endpoints to the React frontend
    private HttpServer apiServer;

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
                ArrayList<String> data = parseCSVLine(line);

                // Check that each row has seven columns
                if (data.size() != 7) {
                    System.out.println("Skipping invalid row: " + line);
                    continue;
                }

                Report report = new Report(
                        data.get(0),
                        data.get(1),
                        data.get(2),
                        data.get(3),
                        data.get(4),
                        data.get(5),
                        data.get(6)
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
     * Saves a new report to the CSV file so it remains available
     * when the system is run again.
     *
     * @param report the report to save
     * @return true if the report was saved successfully
     */
    private boolean saveReportToCSV(Report report) {

        try (FileWriter writer = new FileWriter(
                "lost_found_1000_records.csv", true)) {

            writer.write(
                    formatCSVField(report.id) + ","
                    + formatCSVField(report.itemName) + ","
                    + formatCSVField(report.category) + ","
                    + formatCSVField(report.description) + ","
                    + formatCSVField(report.location) + ","
                    + formatCSVField(report.date) + ","
                    + formatCSVField(report.contact) + "\n"
            );

            return true;

        } catch (IOException e) {
            System.out.println("Error saving report: " + e.getMessage());
            return false;
        }
    }

    /**
     * Formats a value as a valid CSV field.
     *
     * @param value the text to format
     * @return the escaped CSV field
     */
    private String formatCSVField(String value) {

        if (value.contains(",") || value.contains("\"")
                || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }

    /**
     * Splits a CSV row while preserving commas inside quoted fields.
     *
     * @param line the CSV row to parse
     * @return the individual field values
     */
    private ArrayList<String> parseCSVLine(String line) {

        ArrayList<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char current = line.charAt(i);

            if (current == '"') {

                // Handle escaped quotation marks.
                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (current == ',' && !insideQuotes) {

                fields.add(field.toString());
                field.setLength(0);

            } else {
                field.append(current);
            }
        }

        fields.add(field.toString());

        return fields;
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

        // Save the report to the CSV file.
        if (!saveReportToCSV(report)) {
            reports.remove(report);
            reportsByID.remove(reportID);
            return false;
        }

        // Add the report's keywords to the inverted index.
        invertedIndex.addReport(report);

        return true;
    }


    /**
     * Searches for a report using its unique ID, ignoring letter case.
     *
     * @param id the ID of the report to search for
     * @return the matching Report object, or null if no report is found or if id is null
     */
    private Report searchByID(String id) {
        if (id == null) {
            return null;
        }  
        return reportsByID.get(id.trim().toUpperCase());
    }

    /**
     * Retrieves the most recently reported lost items.
     *
     * @param limit maximum number of reports to return
     * @return lost reports sorted from newest to oldest
     */
    public ArrayList<Report> getRecentLostReports(int limit) {

        ArrayList<Report> recentReports = new ArrayList<>();

        for (Report report : reports) {
            if (report.isLost()) {
                recentReports.add(report);
            }
        }

        recentReports.sort(
            Comparator.comparing((Report report) -> report.date).reversed()
        );

        if (recentReports.size() > limit) {
            return new ArrayList<>(recentReports.subList(0, limit));
        }

        return recentReports;
    }

    /**
     * Starts the HTTP server used by the React frontend.
     */
    private void startApiServer() throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        server.createContext("/api/recent-lost", exchange -> {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "http://localhost:5173"
            );
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods", "GET, OPTIONS"
            );
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type"
            );

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if (!exchange.getRequestMethod().equals("GET")) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            ArrayList<Report> recentReports = getRecentLostReports(6);

            StringBuilder json = new StringBuilder("[");

            for (int i = 0; i < recentReports.size(); i++) {
                Report report = recentReports.get(i);

                if (i > 0) {
                    json.append(",");
                }

                json.append("{")
                    .append("\"id\":\"").append(escapeJSON(report.id)).append("\",")
                    .append("\"itemName\":\"").append(escapeJSON(report.itemName)).append("\",")
                    .append("\"category\":\"").append(escapeJSON(report.category)).append("\",")
                    .append("\"description\":\"").append(escapeJSON(report.description)).append("\",")
                    .append("\"location\":\"").append(escapeJSON(report.location)).append("\",")
                    .append("\"date\":\"").append(escapeJSON(report.date)).append("\"")
                    .append("}");
            }

            json.append("]");

            byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });

        server.createContext("/api/search", exchange -> {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "http://localhost:5173"
            );

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if (!exchange.getRequestMethod().equals("GET")) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            String rawQuery = exchange.getRequestURI().getRawQuery();

            String query = "";

            if (rawQuery != null && rawQuery.startsWith("query=")) {
                query = URLDecoder.decode(
                    rawQuery.substring(6),
                    StandardCharsets.UTF_8
                );
            }

            ArrayList<Report> results = searchReports(query);

            StringBuilder json = new StringBuilder("[");

            for (int i = 0; i < results.size(); i++) {
                Report report = results.get(i);

                if (i > 0) {
                    json.append(",");
                }

                json.append("{")
                    .append("\"id\":\"").append(escapeJSON(report.id)).append("\",")
                    .append("\"itemName\":\"").append(escapeJSON(report.itemName)).append("\",")
                    .append("\"category\":\"").append(escapeJSON(report.category)).append("\",")
                    .append("\"description\":\"").append(escapeJSON(report.description)).append("\",")
                    .append("\"location\":\"").append(escapeJSON(report.location)).append("\",")
                    .append("\"date\":\"").append(escapeJSON(report.date)).append("\"")
                    .append("}");
            }

            json.append("]");

            byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });

        server.createContext("/api/reports", exchange -> {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "http://localhost:5173"
            );
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods", "POST, OPTIONS"
            );
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type"
            );

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if (!exchange.getRequestMethod().equals("POST")) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            // Read the submitted JSON.
            InputStream input = exchange.getRequestBody();
            String body = new String(input.readAllBytes(), StandardCharsets.UTF_8);

            // Extract the submitted fields.
            String type = getJSONValue(body, "type");
            String itemName = getJSONValue(body, "itemName");
            String category = getJSONValue(body, "category");
            String description = getJSONValue(body, "description");
            String location = getJSONValue(body, "location");
            String date = getJSONValue(body, "date");
            String contact = getJSONValue(body, "contact");

            // Validate required fields.
            if (type == null || (!type.equals("lost") && !type.equals("found"))
                    || itemName == null || itemName.isBlank()
                    || category == null || category.isBlank()
                    || description == null || description.isBlank()
                    || location == null || location.isBlank()
                    || date == null || contact == null || contact.isBlank()) {

                exchange.sendResponseHeaders(400, -1);
                exchange.close();
                return;
            }

            try {
                LocalDate.parse(date);
            } catch (Exception e) {
                exchange.sendResponseHeaders(400, -1);
                exchange.close();
                return;
            }

            String prefix = type.equals("lost") ? "L" : "F";
            String id = generateReportID(prefix);

            Report report = new Report(
                id, itemName, category, description,
                location, date, contact
            );

            if (!addReport(report)) {
                exchange.sendResponseHeaders(500, -1);
                exchange.close();
                return;
            }

            ArrayList<Match> rankedMatches = findRankedMatches(report, 5);

            StringBuilder responseJSON = new StringBuilder();

            responseJSON.append("{")
                .append("\"message\":\"Report submitted successfully.\",")
                .append("\"id\":\"").append(escapeJSON(id)).append("\",")
                .append("\"matches\":[");

            for (int i = 0; i < rankedMatches.size(); i++) {

                Match match = rankedMatches.get(i);

                if (i > 0) {
                    responseJSON.append(",");
                }

                responseJSON.append("{")
                    .append("\"score\":").append(match.getScore()).append(",")
                    .append("\"lostReport\":")
                    .append(reportToJSON(match.getLostReport())).append(",")
                    .append("\"foundReport\":")
                    .append(reportToJSON(match.getFoundReport()))
                    .append("}");
            }

            responseJSON.append("]}");

            byte[] response = responseJSON.toString().getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(201, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });

        server.start();
        apiServer = server;

        System.out.println("Frontend API running at http://localhost:8080");
    }

    /**
     * Converts a report into a JSON object for the frontend.
     *
     * @param report the report to convert
     * @return the report represented as JSON
     */
    private String reportToJSON(Report report) {

        return "{"
            + "\"id\":\"" + escapeJSON(report.id) + "\","
            + "\"itemName\":\"" + escapeJSON(report.itemName) + "\","
            + "\"category\":\"" + escapeJSON(report.category) + "\","
            + "\"description\":\"" + escapeJSON(report.description) + "\","
            + "\"location\":\"" + escapeJSON(report.location) + "\","
            + "\"date\":\"" + escapeJSON(report.date) + "\""
            + "}";
    }

    /**
     * Escapes special characters so text can be safely included in JSON.
     */
    private String escapeJSON(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }

    /**
     * Searches for reports containing all the words in the query.
     * Uses the inverted index to find matching reports efficiently.
     *
     * @param query the keywords entered by the user
     * @return an ArrayList containing reports that match all query words
     */
    public ArrayList<Report> searchReports(String query) {

        ArrayList<Report> results = new ArrayList<>();

        Report report = searchByID(query.trim());

        if (report != null) {
            results.add(report);
            return results;
        }
        
        // Use the inverted index to retrieve matching reports.
        return invertedIndex.search(query);
    }

    /**
     * Extracts a string value from a JSON object.
     *
     * @param json the JSON request body
     * @param key the field name to retrieve
     * @return the field value, or null if it is missing or invalid
     */
    private String getJSONValue(String json, String key) {

        String searchKey = "\"" + key + "\"";
        int keyPosition = json.indexOf(searchKey);

        if (keyPosition == -1) {
            return null;
        }

        int colonPosition = json.indexOf(":", keyPosition);

        if (colonPosition == -1) {
            return null;
        }

        int start = json.indexOf("\"", colonPosition + 1);

        if (start == -1) {
            return null;
        }

        StringBuilder value = new StringBuilder();
        boolean escaped = false;

        for (int i = start + 1; i < json.length(); i++) {

            char current = json.charAt(i);

            if (escaped) {

                switch (current) {
                    case '"': value.append('"'); break;
                    case '\\': value.append('\\'); break;
                    case '/': value.append('/'); break;
                    case 'n': value.append('\n'); break;
                    case 'r': value.append('\r'); break;
                    case 't': value.append('\t'); break;
                    case 'b': value.append('\b'); break;
                    case 'f': value.append('\f'); break;

                    case 'u':
                        if (i + 4 >= json.length()) {
                            return null;
                        }

                        try {
                            value.append((char) Integer.parseInt(
                                json.substring(i + 1, i + 5), 16
                            ));
                            i += 4;
                        } catch (NumberFormatException e) {
                            return null;
                        }
                        break;

                    default:
                        return null;
                }

                escaped = false;

            } else if (current == '\\') {
                escaped = true;

            } else if (current == '"') {
                return value.toString();

            } else {
                value.append(current);
            }
        }

        return null;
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
     * Generates a unique report ID based on the report type.
     * Lost reports use the prefix L, while found reports use F.
     * The method finds the highest existing number for that type
     * and increments it to generate the next ID.
     *
     * @param type the report type prefix (L for lost, F for found)
     * @return the next available report ID
     */
    private String generateReportID(String type) {

        int highestNumber = 0;

        for (Report report : reports) {

            if (report.id.startsWith(type)) {

                int number = Integer.parseInt(report.id.substring(1));

                if (number > highestNumber) {
                    highestNumber = number;
                }
            }
        }

        return type + String.format("%03d", highestNumber + 1);
    }

    /**
     * Allows the user to select an existing item category
     * or enter a custom category.
     *
     * @return the selected or custom category
     */
    private String selectCategory() {

        System.out.println("\n===== SELECT ITEM CATEGORY =====");
        System.out.println("1. Accessories");
        System.out.println("2. Bags");
        System.out.println("3. Books");
        System.out.println("4. Clothing");
        System.out.println("5. Electronics");
        System.out.println("6. ID Cards");
        System.out.println("7. Keys");
        System.out.println("8. Other");
        System.out.println("9. Personal Items");
        System.out.println("10. School Supplies");
        System.out.println("11. Water Bottles");
        System.out.println("12. Add a custom category");
        System.out.print("Choose a category: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                return "Accessories";
            case "2":
                return "Bags";
            case "3":
                return "Books";
            case "4":
                return "Clothing";
            case "5":
                return "Electronics";
            case "6":
                return "ID Cards";
            case "7":
                return "Keys";
            case "8":
                return "Other";
            case "9":
                return "Personal Items";
            case "10":
                return "School Supplies";
            case "11":
                return "Water Bottles";
            case "12":
                System.out.print("Enter your custom category: ");
                String customCategory = scanner.nextLine().trim();

                if (customCategory.isEmpty()) {
                    System.out.println("Category cannot be empty. Using Other.");
                    return "Other";
                }

                return customCategory;
            default:
                System.out.println("Invalid option. Using Other.");
                return "Other";
        }
    }

    /**
     * Allows a user to submit a new lost or found item report.
     * Collects the item details, generates a unique report ID,
     * and adds the report to the system.
     */
    private void submitReport() {

        System.out.println("\n===== SUBMIT A REPORT =====");
        System.out.println("1. Lost item");
        System.out.println("2. Found item");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine().trim();

        String type;

        if (choice.equals("1")) {
            type = "L";
        } else if (choice.equals("2")) {
            type = "F";
        } else {
            System.out.println("Invalid option. Please choose 1 or 2.");
            return;
        }

        System.out.print("Enter item name: ");
        String itemName = scanner.nextLine().trim();

        if (itemName.isEmpty()) {
            System.out.println("Item name cannot be empty.");
            return;
        }

        String category = selectCategory();

        System.out.print("Enter description: ");
        String description = scanner.nextLine().trim();

        if (description.isEmpty()) {
            System.out.println("Description cannot be empty.");
            return;
        }

        System.out.print("Enter location: ");
        String location = scanner.nextLine().trim();

        if (location.isEmpty()) {
            System.out.println("Location cannot be empty.");
            return;
        }

        System.out.print("Enter date (YYYY-MM-DD): ");
        String date = scanner.nextLine().trim();

        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            return;
        }

        try {
            java.time.LocalDate.parse(date);
        } catch (java.time.format.DateTimeParseException e) {
            System.out.println("Invalid date. Please enter a real calendar date.");
            return;
        }

        System.out.print("Enter contact information: ");
        String contact = scanner.nextLine().trim();

        if (contact.isEmpty()) {
            System.out.println("Contact information cannot be empty.");
            return;
        }

        String id = generateReportID(type);

        Report newReport = new Report(
            id, itemName, category, description,
            location, date, contact
        
        );

        if (addReport(newReport)) {
            System.out.println("\nReport submitted successfully!");
            System.out.println("Your report ID is: " + id);
            System.out.println(newReport);
        } else {
            System.out.println("Unable to submit report.");
        }
    }

    /**
     * Runs the 5C Lost and Found System.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        LostFoundCSV program = new LostFoundCSV();

        // Load all reports and build the data structures.
        program.loadReports();

        try {
            program.startApiServer();
        } catch (IOException e) {
            System.out.println("Could not start frontend API: " + e.getMessage());
        }
        boolean running = true;

        while (running) {

            System.out.println("\n===== 5C LOST AND FOUND SYSTEM =====");
            System.out.println("1. Search by report ID");
            System.out.println("2. Search by keywords");
            System.out.println("3. Submit a lost or found report");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String choice = program.scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    System.out.print("Enter report ID: ");
                    String id = program.scanner.nextLine();

                    Report result = program.searchByID(id);

                    if (result != null) {
                        System.out.println("\nSearch result:");
                        System.out.println(result);

                        ArrayList<Match> rankedMatches =
                                program.findRankedMatches(result, 5);

                        if (rankedMatches.isEmpty()) {
                            System.out.println("\nNo potential matches found.");
                        } else {
                            System.out.println("\nTop 5 Potential Matches:");

                            for (Match match : rankedMatches) {
                                System.out.println(match);
                                System.out.println("--------------------");
                            }
                        }

                    } else {
                        System.out.println("Report not found.");
                    }
                    break;

                case "2":
                    System.out.print("Enter keywords: ");
                    String query = program.scanner.nextLine();

                    ArrayList<Report> results =
                            program.searchReports(query);

                    if (results.isEmpty()) {
                        System.out.println("No matching reports found.");
                    } else {
                        System.out.println("\nMatching Reports:");

                        for (Report report : results) {
                            System.out.println(report);
                        }

                        System.out.println("Total results: " + results.size());
                    }
                    break;

                case "3":
                    program.submitReport();
                    break;    

                case "4":
                    running = false;
                    System.out.println("Thank you for using the 5C Lost and Found System!");
                    break;

                default:
                    System.out.println("Invalid option. Please choose 1, 2, 3, or 4.");
            }
        }

        if (program.apiServer != null) {
            program.apiServer.stop(0);
        }
    }
}
