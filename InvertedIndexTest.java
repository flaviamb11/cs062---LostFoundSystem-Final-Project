import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Tests for InvertedIndex: keyword search, match-finding, and removing reports.
 */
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

        // The new report should now appear in keyword searches aye aye
        checkSearch(index, "phone", report4);
        checkSearch(index, "red phone", report4);

        System.out.println();
        System.out.println("MATCH-FINDING TESTS");
        System.out.println("-------------------");

        // Test 11: Lost backpack matches the found laptop bag
        // (shares black, laptop, electronics, library).
        checkMatches(index, report1, 5, report3);

        // Test 12: Found laptop bag matches lost reports, best match first.
        // report1 shares 4 words, report4 shares only "electronics".
        checkMatches(index, report3, 5, report1, report4);

        // Test 13: maxResults cuts off the weaker match.
        checkMatches(index, report3, 1, report1);

        // Test 14: Water bottle shares no words with any found report.
        checkMatches(index, report2, 5);

        System.out.println();
        System.out.println("REMOVE TESTS");
        System.out.println("------------");

        // Test 15: Once the laptop bag is claimed, it stops showing up.
        index.removeReport(report3);
        checkSearch(index, "black", report1);
        checkSearch(index, "bag");
        checkMatches(index, report1, 5);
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

    /**
     * Checks whether findMatches returns exactly the expected reports,
     * in the expected order (best match first).
     *
     * @param index the inverted index being tested
     * @param report the report to find matches for
     * @param maxResults the most matches to return
     * @param expectedReports the expected matches, best first
     */
    private static void checkMatches(
        InvertedIndex index,
        Report report,
        int maxResults,
        Report... expectedReports
    ) {

        // Run the match search.
        ArrayList<Report> results = index.findMatches(report, maxResults);
        ArrayList<Report> expected = new ArrayList<>(Arrays.asList(expectedReports));

        // Order matters here, so compare the lists directly.
        boolean passed = results.equals(expected);

        // Print the test outcome.
        System.out.println(
            (passed ? "PASS" : "FAIL") +
            " | Matches for: " + report.id +
            " | Expected: " + expected.size() +
            " | Actual: " + results.size()
        );

        // Print more information if a test fails.
        if (!passed) {
            System.out.println("Expected: " + expected);
            System.out.println("Actual: " + results);
        }
    }
}