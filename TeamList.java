package hackathon.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Holds all the teams in an ArrayList and does the calculating for the report:
 * averages, highest, lowest, per-category figures and the score frequency.
 * The report writer only asks this class for answers, it does not calculate.
 */
public class TeamList {

    private final List<Team> teams = new ArrayList<>();

    /** Adds a team unless that team ID is already taken. Returns false when refused. */
    public boolean addTeam(Team team) {
        if (findById(team.getTeamId()) != null) {
            return false;
        }
        teams.add(team);
        return true;
    }

    public int size() {
        return teams.size();
    }

    /** Read-only view, so other classes cannot reorder or empty my list by accident. */
    public List<Team> getTeams() {
        return Collections.unmodifiableList(teams);
    }

    /** Linear search by team ID; returns null if there is no such team. */
    public Team findById(int id) {
        for (Team t : teams) {
            if (t.getTeamId() == id) {
                return t;
            }
        }
        return null;
    }

    public boolean removeById(int id) {
        Team t = findById(id);
        return t != null && teams.remove(t);
    }

    /** A new list sorted the way the caller wants. The original order is left alone. */
    public List<Team> getSortedCopy(Comparator<Team> order) {
        List<Team> copy = new ArrayList<>(teams);
        copy.sort(order);
        return copy;
    }

    /**
     * Returns the teams that match every filter that is set. Passing null for
     * type or category means "don't filter on that". Original order is kept.
     */
    public List<Team> filter(String type, String category, double minOverall) {
        List<Team> matches = new ArrayList<>();
        for (Team t : teams) {
            boolean typeOk = type == null || t.getTeamType().equalsIgnoreCase(type);
            boolean categoryOk = category == null || t.getCategory().equalsIgnoreCase(category);
            if (typeOk && categoryOk && t.getOverallScore() >= minOverall) {
                matches.add(t);
            }
        }
        return matches;
    }

    /** How many teams of each type (University / College) there are. */
    public String getTypeSummary() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Team t : teams) {
            counts.merge(t.getTeamType(), 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            sb.append(String.format("  %-24s %2d team(s)%n", e.getKey(), e.getValue()));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Summary figures used by the report
    // ------------------------------------------------------------------

    /** The team with the best overall score (first one in the list if two tie). Null if empty. */
    public Team getHighestScoringTeam() {
        Team best = null;
        for (Team t : teams) {
            if (best == null || t.getOverallScore() > best.getOverallScore()) {
                best = t;
            }
        }
        return best;
    }

    public Team getLowestScoringTeam() {
        Team worst = null;
        for (Team t : teams) {
            if (worst == null || t.getOverallScore() < worst.getOverallScore()) {
                worst = t;
            }
        }
        return worst;
    }

    public double getAverageOverall() {
        if (teams.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (Team t : teams) {
            sum += t.getOverallScore();
        }
        return sum / teams.size();
    }

    /** How many teams scored strictly above the average of everybody. */
    public int countAboveAverage() {
        double avg = getAverageOverall();
        int count = 0;
        for (Team t : teams) {
            if (t.getOverallScore() > avg) {
                count++;
            }
        }
        return count;
    }

    /** One line per category: number of teams and their average overall score. */
    public String getCategorySummary() {
        Map<String, double[]> perCategory = new TreeMap<>();   // [0] = count, [1] = sum of overall
        for (Team t : teams) {
            double[] box = perCategory.computeIfAbsent(t.getCategory(), k -> new double[2]);
            box[0]++;
            box[1] += t.getOverallScore();
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, double[]> e : perCategory.entrySet()) {
            sb.append(String.format(Locale.US, "  %-24s %2d team(s), average overall %.2f%n",
                    e.getKey(), (int) e.getValue()[0], e.getValue()[1] / e.getValue()[0]));
        }
        return sb.toString();
    }

    /** counts[v] = how many times the value v (0..5) was given across every team and criterion. */
    public int[] getScoreFrequency() {
        int[] counts = new int[Team.MAX_SCORE + 1];
        for (Team t : teams) {
            for (int s : t.getScoreArray()) {
                counts[s]++;
            }
        }
        return counts;
    }

    /** The frequency counts as readable text, with a little bar of stars per value. */
    public String getFrequencyReport() {
        int[] counts = getScoreFrequency();
        StringBuilder sb = new StringBuilder();
        for (int v = 0; v < counts.length; v++) {
            sb.append(String.format("  Score %d awarded %2d time(s)  %s%n", v, counts[v], "*".repeat(counts[v])));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // The table of teams
    // ------------------------------------------------------------------

    /** A text table with one row per team, in the current list order. */
    public String getTableText() {
        StringBuilder sb = new StringBuilder();
        String format = "%-5s %-18s %-24s %-17s %-16s %-22s %-14s %s%n";
        sb.append(String.format(format, "ID", "Team", "Category", "Institution", "State", "Leader", "Scores", "Overall"));
        sb.append("-".repeat(130)).append(System.lineSeparator());
        for (Team t : teams) {
            sb.append(String.format(Locale.US, format, t.getTeamId(), t.getTeamName(), t.getCategory(),
                    t.getInstitution(), t.getState(), t.getLeader().getName().getFullName(),
                    java.util.Arrays.toString(t.getScoreArray()), String.format(Locale.US, "%.2f", t.getOverallScore())));
        }
        return sb.toString();
    }
}
