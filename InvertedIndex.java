import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * An inverted index that maps individual words to the reports
 * containing them, allowing efficient keyword-based searching and
 * match-finding without scanning every report.
 */
public class InvertedIndex {

    // Each word maps to the reports that contain it.
    private HashMap<String, HashSet<Report>> index;

    /**
     * Creates an empty inverted index.
     */
    public InvertedIndex() {
        index = new HashMap<>();
    }

    /**
     * Adds a report's searchable words to the index.
     *
     * @param report the report to add
     */
    public void addReport(Report report) {
        for (String word : getReportWords(report)) {
            index.putIfAbsent(word, new HashSet<>());
            index.get(word).add(report);
            
        }
    }

    /**
     * Removes a report from the index, for example once its item is claimed.
     *
     * @param report the report to remove
     */
    public void removeReport(Report report) {
        for (String word : getReportWords(report)) {
            HashSet<Report> posting = index.get(word);
            if (posting != null) {
                posting.remove(report);
                // drop words that no longer belong to any report
                if (posting.isEmpty()) {
                    index.remove(word);
                }
            }
        }
    }

    /**
     * Collects all searchable words from a report's fields.
     *
     * @param report the report to read
     * @return the set of lowercase words in the report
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
     * Converts text into individual, lowercase words.
     *
     * @param text the text to split (may be null)
     * @return the set of words in the text
     */
    private HashSet<String> getWords(String text) {
        HashSet<String> words = new HashSet<>();

        if (text == null) {
            return words;
        }

        String[] tokens = text.toLowerCase().split("[^a-z0-9]+");

        for (String token : tokens) {
            if (!token.isEmpty()) {
                words.add(token);
            }
        }

        return words;
    }

    /**
     * Searches for reports that contain every word in the query.
     *
     * @param query the words to search for
     * @return the reports containing all query words
     */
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

    /**
     * Finds the reports that best match the given report, ranked by how many
     * words they share with it. A lost report only matches found reports,
     * and a found report only matches lost reports.
     *
     * @param report     the report to find matches for
     * @param maxResults the most matches to return
     * @return matching reports, best match first
     */
    public ArrayList<Report> findMatches(Report report, int maxResults) {
        // how many words each candidate shares with the report
        HashMap<Report, Integer> scores = new HashMap<>();

        for (String word : getReportWords(report)) {
            HashSet<Report> posting = index.get(word);

            if (posting == null) {
                continue;
            }

            for (Report other : posting) {
                // skip the report itself
                if (other.equals(report)) {
                    continue;
                }
                // skip reports of the same type (lost vs lost, found vs found)
                if (other.isLost() == report.isLost()) {
                    continue;
                }
                // one more shared word for this candidate
                scores.put(other, scores.getOrDefault(other, 0) + 1);
            }
        }

        // sort candidates from most shared words to fewest
        ArrayList<Report> results = new ArrayList<>(scores.keySet());
        results.sort((a, b) -> scores.get(b) - scores.get(a));

        // only keep the top matches
        if (results.size() > maxResults) {
            return new ArrayList<>(results.subList(0, maxResults));
        }
        return results;
    }
}