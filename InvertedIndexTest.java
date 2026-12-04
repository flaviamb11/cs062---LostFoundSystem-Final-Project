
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

        // Test 1: Search for one word.
        System.out.println("Search: black");
        System.out.println(index.search("black"));

        // Test 2: Search for multiple words.
        System.out.println("\nSearch: black laptop");
        System.out.println(index.search("black laptop"));

        // Test 3: Search for a word that doesn't exist.
        System.out.println("\nSearch: shoes");
        System.out.println(index.search("shoes"));

        // Test 4: Search with different capitalization.
        System.out.println("\nSearch: BLACK");
        System.out.println(index.search("BLACK"));
    }
}
