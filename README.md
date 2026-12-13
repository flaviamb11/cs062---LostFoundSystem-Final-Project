# 5C Lost and Found System

**Team Members:** Vincent, Xitlaly, Flavia, and Grace

## Project Overview

The 5C Lost and Found System is a Java application with a React-based user interface designed to help students across the Five Claremont Colleges organize and locate lost and found items. The system loads item reports from a CSV dataset and uses data structures to support report storage, ID-based lookup, keyword searching, and the identification of potential matches between lost and found items.

Its search functionality uses an inverted index to retrieve reports containing specified keywords without scanning the entire dataset. The project also compares the performance of linear search and inverted-index search. Users can interact with the system through a web interface to submit lost or found reports, browse reports, search for items, and view potential matches.

## Features

- **CSV Data Loading:** Reads lost and found reports from a CSV file and creates `Report` objects.
- **Report Management:** Stores reports and supports adding new reports while preventing duplicate IDs.
- **ID-Based Lookup:** Uses a hash map to retrieve reports by their unique IDs.
- **Keyword Searching:** Uses an inverted index to find reports containing all the words in a search query.
- **Potential Match Identification:** Finds reports of the opposite type (lost or found) that share keywords with a given report.
- **Match Ranking:** Uses a priority queue to prioritize potential matches with higher similarity scores.
- **Search Performance Comparison:** Compares the average execution time of linear search and inverted-index search.
- **Web Interface:** Provides a React frontend for submitting, browsing, and searching lost and found reports.

## Data Structures and Implementation

The project uses several data structures, each serving a different purpose:

| Data Structure | Purpose |
|---|---|
| `ArrayList<Report>` | Stores all reports loaded into the system. |
| `HashMap<String, Report>` | Maps report IDs to their corresponding reports for efficient lookup. |
| `HashMap<String, HashSet<Report>>` | Implements the inverted index by mapping each searchable word to the reports containing it. |
| `PriorityQueue<Match>` | Organizes potential matches according to their similarity scores. |

### Inverted Index

The inverted index is the primary data structure used for keyword searching. Instead of examining every report whenever a user enters a query, the system maps individual words to the reports containing them.

Searchable words are collected from each report's item name, description, category, and location. Words are converted to lowercase and punctuation is used as a separator, allowing searches to be case-insensitive and less sensitive to punctuation.

When a user enters a multi-word query, the system retrieves the posting list for each word and returns only reports that appear in every list. It begins with the smallest posting list to reduce the number of reports that need to be checked.

### Potential Match Identification

The system also uses the inverted index to identify possible matches between lost and found reports. It counts the number of shared searchable words between a report and other reports in the index. Reports of the same type and the report itself are excluded. The remaining candidates are ranked by the number of shared words, with the highest-scoring candidates returned first.

The `Match` class represents a potential match between a lost report and a found report. It stores both reports and a similarity score. Its `compareTo` method allows higher-scoring matches to receive priority in the priority queue.

## Dataset

The project uses `lost_found_1000_records.csv`, a dataset containing 1,000 sample lost and found reports from across the Five Claremont Colleges:

- Pomona College
- Claremont McKenna College
- Scripps College
- Harvey Mudd College
- Pitzer College

Each report contains seven fields: an ID, item name, category, description, location, date, and contact information.

The CSV file is included in the repository and is loaded when the backend application starts.

## Getting Started

### Requirements

- Java Development Kit (JDK)
- Node.js and npm
- Git
- A terminal or Java-compatible IDE

### Clone the Repository

```bash
git clone https://github.com/flaviamb11/cs062---LostFoundSystem-Final-Project.git
cd cs062---LostFoundSystem-Final-Project
```

### Running the Backend

Compile the Java source files:

```bash
javac *.java
```

Run the backend:

```bash
java LostFoundCSV
```

The backend API runs at:

```text
http://localhost:8080
```

Make sure `lost_found_1000_records.csv` is in the same directory from which you run the Java application.

### Running the Frontend

Open a second terminal window and navigate to the frontend directory:

```bash
cd frontend
npm install
npm run dev
```

Vite will display a local development URL in the terminal, typically:

```text
http://localhost:5173
```

Open the URL in your browser to access the application.

**Important:** Both the Java backend and React frontend must be running for the complete application to work.

### Building the Frontend

To create a production build:

```bash
cd frontend
npm run build
```

## Example Usage

### Running a Keyword Search

The `InvertedIndex` class provides a `search` method that returns reports containing every word in a query.

```java
InvertedIndex index = new InvertedIndex();

// Add reports to the index
index.addReport(report1);
index.addReport(report2);

// Search for reports containing both words
ArrayList<Report> results = index.search("black laptop");
```

The search is case-insensitive. For example, `"Black Laptop"` and `"black laptop"` are treated as the same query.

### Adding a Report

The `LostFoundCSV` class provides an `addReport` method that adds a report to the system's report list, ID lookup map, and inverted index.

```java
boolean added = system.addReport(newReport);
```

The method returns `true` if the report is successfully added and `false` if the report is invalid or its ID already exists.

### Finding Potential Matches

The `InvertedIndex` class provides a `findMatches` method that returns reports of the opposite type ranked by the number of shared words.

```java
ArrayList<Report> matches = index.findMatches(lostReport, 5);
```

This example requests up to five potential matches for a lost-item report.

### Comparing Search Performance

The application includes a method for comparing linear search with inverted-index search:

```java
system.compareSearchPerformance("black laptop");
```

The method checks that both approaches return the same reports, then measures their average execution times over repeated searches.

## Testing

`InvertedIndexTest.java` contains tests for the inverted index implementation. These tests help verify that reports can be added to and removed from the index and that keyword searches return the expected results.

Compile the Java source files, including the test source:

```bash
javac *.java
```

## JavaDoc Documentation

HTML documentation is generated from the JavaDoc comments in the source files.

To generate the documentation:

```bash
javadoc -d docs *.java
```

After generating the documentation, open `docs/index.html` in a browser.

**[View the JavaDoc Documentation](docs/index.html)**

## Project Structure

```text
cs062---LostFoundSystem-Final-Project/
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   └── App.css
│   ├── package.json
│   └── ...
│
├── docs/
│   └── index.html
│
├── InvertedIndex.java
├── InvertedIndexTest.java
├── LostFoundCSV.java
├── Match.java
├── Report.java
├── lost_found_1000_records.csv
└── README.md
```

## Course

**CSCI 062: Data Structures and Advanced Programming**

**Fall 2026 Final Project**
