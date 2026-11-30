/**
 * Represents an individual lost or found item report.
 * Each report contains an ID, item details, location, date,
 * and contact information.
 */
public class Report {

    String id;
    String itemName;
    String category;
    String description;
    String location;
    String date;
    String contact;

    /**
     * Creates a report with the provided item details.
     *
     * @param id the unique report ID
     * @param itemName the name of the item
     * @param category the item's category
     * @param description a description of the item
     * @param location the location where the item was lost or found
     * @param date the date the item was lost or found
     * @param contact the contact information associated with the report
     */
    public Report(String id, String itemName, String category,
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

    /**
     * Checks whether this report is for a lost item.
     *
     * @return true if the report ID starts with L, false otherwise
     */
    public boolean isLost() {
        return id.startsWith("L");
    }

    /**
     * Checks whether this report is for a found item.
     *
     * @return true if the report ID starts with F, false otherwise
     */
    public boolean isFound() {
        return id.startsWith("F");
    }

    /**
     * Creates a readable string containing the report details.
     *
     * @return the report information as a formatted string
     */
    @Override
    public String toString() {
        String type = isLost() ? "Lost" : "Found";

        return id + " | " + type + " | " + itemName + " | "
                + category + " | " + description + " | "
                + location + " | " + date;
    }
}