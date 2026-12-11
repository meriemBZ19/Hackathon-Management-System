package hackathon.io;

import hackathon.model.Team;
import hackathon.model.TeamList;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Builds the final report and writes it to a text file.
 * This class only lays the report out. Every number in it comes from a
 * TeamList method, as the brief asks.
 */
public class ReportWriter {

    public String buildReport(TeamList list) {
        StringBuilder sb = new StringBuilder();
        String nl = System.lineSeparator();
        sb.append("HACKATHON FINAL REPORT").append(nl);
        sb.append("Generated: ")
          .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
          .append(nl).append(nl);

        sb.append("1. ALL TEAMS").append(nl).append(list.getTableText()).append(nl);

        sb.append("2. HIGHEST OVERALL SCORE").append(nl);
        Team best = list.getHighestScoringTeam();
        sb.append(best == null ? "  No teams loaded." : "  " + best.getFullDetails()).append(nl).append(nl);

        sb.append("3. SUMMARY STATISTICS").append(nl);
        if (list.size() > 0) {
            sb.append(String.format(Locale.US, "  Number of teams          : %d%n", list.size()));
            sb.append(String.format(Locale.US, "  Average overall score    : %.2f%n", list.getAverageOverall()));
            sb.append(String.format(Locale.US, "  Lowest overall score     : %s%n", list.getLowestScoringTeam().getShortDetails()));
            sb.append(String.format(Locale.US, "  Teams above the average  : %d%n", list.countAboveAverage()));
        }
        sb.append("  Teams per type (University / College):").append(nl).append(list.getTypeSummary());
        sb.append("  Teams and average score per category:").append(nl).append(list.getCategorySummary()).append(nl);

        sb.append("4. SCORE FREQUENCY (how often each score 0-5 was awarded)").append(nl);
        sb.append(list.getFrequencyReport());
        return sb.toString();
    }

    /** Writes the report; creates the folder if it does not exist yet. */
    public void writeReport(TeamList list, Path target) throws IOException {
        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }
        try (BufferedWriter w = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            w.write(buildReport(list));
        }
    }
}
