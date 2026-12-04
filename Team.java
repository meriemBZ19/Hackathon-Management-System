package hackathon.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The general team class (Stage 6 refactoring of HackathonTeam).
 *
 * Everything every kind of team has in common lives here: ID, name, category,
 * institution, state, leader, members and the four scores. What differs
 * between team types is left abstract:
 *   - how the overall score is worked out
 *   - the one extra attribute each type has (faculty or programme level)
 */
public abstract class Team {

    // The four criteria from the case study, in the order they sit in the scores array.
    public static final String[] CRITERIA =
            {"Creativity", "Technical implementation", "Teamwork", "Presentation"};
    public static final int MIN_SCORE = 0;
    public static final int MAX_SCORE = 5;

    private int teamId;               // the team number, always an int as the brief asks
    private String teamName;
    private String category;          // Cybersecurity, Web Development, ...
    private String institution;       // university or college name
    private String state;
    private TeamLeader leader;
    private final List<Participant> members = new ArrayList<>();
    private int[] scores = new int[CRITERIA.length];

    protected Team(int teamId, String teamName, String category,
                   String institution, String state, TeamLeader leader) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.category = category;
        this.institution = institution;
        this.state = state;
        this.leader = leader;
    }

    // ------------------------------------------------------------------
    // The parts that differ between subclasses
    // ------------------------------------------------------------------

    /** Overall score on the 0-5 scale, calculated from this team's own scores. */
    public abstract double getOverallScore();

    /**
     * Same calculation but for scores that are NOT stored yet. The GUI uses this
     * so the overall score can update live while a judge is still typing.
     */
    public abstract double calculateOverall(int[] hypotheticalScores);

    /** "University" or "College", used in tables and filters. */
    public abstract String getTeamType();

    /** The value of the type-specific attribute (faculty / programme level). */
    public abstract String getExtraInfo();

    public abstract void setExtraInfo(String extraInfo);

    /** Short sentence about the type-specific attribute, e.g. "Faculty: Computing". */
    public abstract String getExtraDetails();

    // ------------------------------------------------------------------
    // Shared behaviour, written once here instead of once per subclass
    // ------------------------------------------------------------------

    public int getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public String getCategory() { return category; }
    public String getInstitution() { return institution; }
    public String getState() { return state; }
    public TeamLeader getLeader() { return leader; }
    public List<Participant> getMembers() { return members; }

    public void setTeamId(int teamId) { this.teamId = teamId; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public void setCategory(String category) { this.category = category; }
    public void setInstitution(String institution) { this.institution = institution; }
    public void setState(String state) { this.state = state; }
    public void setLeader(TeamLeader leader) { this.leader = leader; }

    public void addMember(Participant p) {
        members.add(p);
    }

    /** Hands back a copy so outside code cannot quietly change my array. */
    public int[] getScoreArray() {
        return scores.clone();
    }

    /** Replaces all four scores at once; every value must be between 0 and 5. */
    public void setScoreArray(int[] newScores) {
        checkScores(newScores);
        scores = newScores.clone();
    }

    /** Changes one criterion (index 0..3). */
    public void setScore(int index, int value) {
        checkRange(value);
        scores[index] = value;
    }

    /** Throws if the array has the wrong length or any value is outside 0-5. */
    public static void checkScores(int[] values) {
        if (values == null || values.length != CRITERIA.length) {
            throw new IllegalArgumentException("Exactly " + CRITERIA.length + " scores are needed");
        }
        for (int v : values) {
            checkRange(v);
        }
    }

    private static void checkRange(int value) {
        if (value < MIN_SCORE || value > MAX_SCORE) {
            throw new IllegalArgumentException("Score " + value + " is outside " + MIN_SCORE + "-" + MAX_SCORE);
        }
    }

    /** First letter of each word in the team name: "Cyber Titans" becomes "CT". */
    public String getInitials() {
        StringBuilder sb = new StringBuilder();
        for (String word : teamName.trim().split("\\s+")) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
            }
        }
        return sb.toString();
    }

    /** Everything about the team in a readable sentence, type-specific part included. */
    public String getFullDetails() {
        return String.format(Locale.US,
                "Team ID %d, name %s (%s). %s is competing in the %s category from %s, %s, "
                        + "led by %s. %s. It received scores %s, resulting in an overall score of %.1f",
                teamId, teamName, institution, teamName, category, institution, state,
                leader.getName().getFullName(), getExtraDetails(),
                Arrays.toString(scores), getOverallScore());
    }

    /** Short form exactly as the brief shows it: TID 101 (CT) has an overall score of 3.6. */
    public String getShortDetails() {
        return String.format(Locale.US, "TID %d (%s) has an overall score of %.1f.",
                teamId, getInitials(), getOverallScore());
    }
}
