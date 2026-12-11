package hackathon.model;

/**
 * A team of university students. Its extra attribute is the faculty.
 * Overall score = weighted average, because universities are expected to
 * show deeper technical work, so technical implementation counts the most.
 */
public class UniversityTeam extends Team {

    // order: creativity, technical implementation, teamwork, presentation. They add up to 1.
    private static final double[] WEIGHTS = {0.25, 0.35, 0.20, 0.20};

    private String faculty;

    public UniversityTeam(int teamId, String teamName, String category, String institution,
                          String state, TeamLeader leader, String faculty) {
        super(teamId, teamName, category, institution, state, leader);
        this.faculty = faculty;
    }

    @Override
    public double getOverallScore() {
        return calculateOverall(getScoreArray());
    }

    @Override
    public double calculateOverall(int[] scores) {
        double total = 0;
        for (int i = 0; i < scores.length; i++) {
            total += scores[i] * WEIGHTS[i];
        }
        return total;
    }

    @Override
    public String getTeamType() { return "University"; }

    @Override
    public String getExtraInfo() { return faculty; }

    @Override
    public void setExtraInfo(String extraInfo) { this.faculty = extraInfo; }

    @Override
    public String getExtraDetails() { return "Faculty: " + faculty; }
}
