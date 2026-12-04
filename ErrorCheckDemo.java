package hackathon;

import hackathon.io.TeamCsvReader;

import java.io.IOException;
import java.nio.file.Paths;

/**
 * Shows how the reader copes with a file full of mistakes
 * (data/HackathonTeams_with_errors.csv). Good lines are loaded, bad lines are reported.
 */
public class ErrorCheckDemo {

    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "data/HackathonTeams_with_errors.csv";
        try {
            TeamCsvReader.ReadResult r = new TeamCsvReader().read(Paths.get(file));
            System.out.println("Teams loaded successfully: " + r.teams.size());
            System.out.println("Lines rejected: " + r.problems.size());
            r.problems.forEach(p -> System.out.println("  - " + p));
        } catch (IOException e) {
            System.out.println("Could not open " + file + ": " + e.getMessage());
        }
        // a missing file should give a clear message, not a stack trace
        try {
            new TeamCsvReader().read(Paths.get("data/does_not_exist.csv"));
        } catch (IOException e) {
            System.out.println("Missing file handled: " + e.getClass().getSimpleName());
        }
    }
}
