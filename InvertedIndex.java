
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * An inverted index that maps individual words to the reports
 * containing them, allowing efficient keyword-based searching
 * without scanning every report.
 */

public class InvertedIndex {

    // Each word maps to the reports that contain it.
    private HashMap<String, HashSet<Report>> index;

    public InvertedIndex() {
        index = new HashMap<>();
    }

    // Add a report's searchable words to the index.
    public void addReport(Report report) {

        HashSet<String> words = new HashSet<>();

        words.addAll(getWords(report.itemName));
        words.addAll(getWords(report.description));
        words.addAll(getWords(report.category));
        words.addAll(getWords(report.location));

        for (String word : words) {
            index.putIfAbsent(word, new HashSet<>());
            index.get(word).add(report);
        }
    }

    // Convert text into individual, lowercase words.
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

    // Search for reports containing all the query words.
    public ArrayList<Report> search(String query) {

        ArrayList<Report> results = new ArrayList<>();

        HashSet<String> queryWords = getWords(query);

        if (queryWords.isEmpty()) {
            return results;
        }

        // Find the posting lists for all query words.
        ArrayList<HashSet<Report>> postingLists = new ArrayList<>();

        for (String word : queryWords) {

            HashSet<Report> matchingReports = index.get(word);

            // If even one word does not exist, there are no results.
            if (matchingReports == null) {
                return results;
            }

            postingLists.add(matchingReports);
        }

        // Start with the smallest posting list to reduce comparisons.
        HashSet<Report> smallestList = postingLists.get(0);

        for (HashSet<Report> postingList : postingLists) {
            if (postingList.size() < smallestList.size()) {
                smallestList = postingList;
            }
        }

        // Keep only reports that appear in every posting list.
        for (Report report : smallestList) {

            boolean containsAllWords = true;

            for (HashSet<Report> postingList : postingLists) {
                if (!postingList.contains(report)) {
                    containsAllWords = false;
                    break;
                }
            }

            if (containsAllWords) {
                results.add(report);
            }
        }

        return results;
    }
}
