
/**
 * Represents a possible match between a lost item and a found item.
 * Stores both reports and their calculated match score.
 */
public class Match implements Comparable<Match> {

    private Report lostReport;
    private Report foundReport;
    private double score;

    /**
     * Creates a match between a lost report and a found report.
     *
     * @param lostReport the report describing the lost item
     * @param foundReport the report describing the found item
     * @param score the calculated similarity score
     */
    public Match(Report lostReport, Report foundReport, double score) {
        this.lostReport = lostReport;
        this.foundReport = foundReport;
        this.score = score;
    }

    /**
     * Gets the lost item report.
     *
     * @return the lost report
     */
    public Report getLostReport() {
        return lostReport;
    }

    /**
     * Gets the found item report.
     *
     * @return the found report
     */
    public Report getFoundReport() {
        return foundReport;
    }

    /**
     * Gets the match score.
     *
     * @return the similarity score
     */
    public double getScore() {
        return score;
    }

    /**
     * Compares two matches based on their scores.
     * Higher-scoring matches receive higher priority.
     *
     * @param other the match being compared
     * @return a negative value if this match has a higher score,
     *         zero if the scores are equal,
     *         or a positive value if this match has a lower score
     */
    @Override
    public int compareTo(Match other) {
        return Double.compare(other.score, this.score);
    }

    /**
     * Creates a readable representation of a potential match.
     *
     * @return the lost report, found report, and match score
     */
    @Override
    public String toString() {
        return "Match Score: " + score
                + "\nLost Item: " + lostReport
                + "\nFound Item: " + foundReport;
    }
    
}
