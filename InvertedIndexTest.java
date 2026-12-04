
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

public class InvertedIndexTest {

    public static void main(String[] args) {

        InvertedIndex index = new InvertedIndex();

        // Create three sample reports.
        Report report1 = new Report(
            "L001", "Black Backpack", "Electronics",
            "Contains a laptop", "Library", "2026-11-20", "Grace"
        );

        Report report2 = new Report(
            "L002", "Blue Water Bottle", "Accessories",
            "Metal bottle", "Dining Hall", "2026-11-21", "Grace"
        );

        Report report3 = new Report(
            "F001", "Black Laptop Bag", "Electronics",
            "Found near the library", "Library", "2026-11-22", "Grace"
        );

        // Add reports to the inverted index.
        index.addReport(report1);
        index.addReport(report2);
        index.addReport(report3);

        System.out.println("INVERTED INDEX TESTS");
        System.out.println("--------------------");

        // Test 1: Search for one word.
        checkSearch(index, "black", report1, report3);

        // Test 2: Search for multiple words.
        checkSearch(index, "black laptop", report1, report3);

        // Test 3: Search for a word that doesn't exist.
        checkSearch(index, "shoes");

        // Test 4: Search with different capitalization.
        checkSearch(index, "BLACK", report1, report3);

        // Test 5: Search with an empty query.
        checkSearch(index, "");

        // Test 6: Search with spaces only.
        checkSearch(index, "   ");

        // Test 7: Search with repeated keywords.
        checkSearch(index, "black black", report1, report3);

        // Test 8: Search with punctuation.
        checkSearch(index, "black, laptop!", report1, report3);

        // Test 9: Search with a null query.
        checkSearch(index, null);

        // Test 10: Add a new report after the index has been built.
        Report report4 = new Report(
            "L003", "Red Phone", "Electronics",
            "Cracked screen", "Student Center",
            "2026-11-23", "Grace"
        );

        index.addReport(report4);

        // The new report should now appear in keyword searches.
        checkSearch(index, "phone", report4);
        checkSearch(index, "red phone", report4);
    }

    /**
     * Checks whether a search returns exactly the expected reports.
     *
     * @param index the inverted index being tested
     * @param query the search query
     * @param expectedReports the reports expected in the results
     */
    private static void checkSearch(
        InvertedIndex index,
        String query,
        Report... expectedReports
    ) {

        // Run the search.
        ArrayList<Report> results = index.search(query);

        // Convert expected and actual results into sets for comparison.
        HashSet<Report> expected = new HashSet<>(
            Arrays.asList(expectedReports)
        );

        HashSet<Report> actual = new HashSet<>(results);

        // Check both the reports and the number of results.
        boolean passed =
            actual.equals(expected) &&
            results.size() == expectedReports.length;

        // Print the test outcome.
        System.out.println(
            (passed ? "PASS" : "FAIL") +
            " | Query: " + String.valueOf(query) +
            " | Expected: " + expectedReports.length +
            " | Actual: " + results.size()
        );

        // Print more information if a test fails.
        if (!passed) {
            System.out.println("Expected: " + expected);
            System.out.println("Actual: " + actual);
        }
    }
}
