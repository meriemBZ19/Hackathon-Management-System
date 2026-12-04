package hackathon.model;

import java.util.Arrays;

/**
 * A team from a college (diploma or foundation students). Extra attribute: programme level.
 * Overall score = average of the best three scores. College teams are newer to
 * hackathons, so one weak criterion should not drag the whole result down.
 */
public class CollegeTeam extends Team {

    private static final int TOP_SCORES_COUNTED = 3;

    private String programmeLevel;

    public CollegeTeam(int teamId, String teamName, String category, String institution,
                       String state, TeamLeader leader, String programmeLevel) {
        super(teamId, teamName, category, institution, state, leader);
        this.programmeLevel = programmeLevel;
    }

    @Override
    public double getOverallScore() {
        return calculateOverall(getScoreArray());
    }

    @Override
    public double calculateOverall(int[] scores) {
        int[] sorted = scores.clone();
        Arrays.sort(sorted);                       // ascending, so the best ones are at the end
        double sum = 0;
        for (int i = sorted.length - TOP_SCORES_COUNTED; i < sorted.length; i++) {
            sum += sorted[i];
        }
        return sum / TOP_SCORES_COUNTED;
    }

    @Override
    public String getTeamType() { return "College"; }

    @Override
    public String getExtraInfo() { return programmeLevel; }

    @Override
    public void setExtraInfo(String extraInfo) { this.programmeLevel = extraInfo; }

    @Override
    public String getExtraDetails() { return "Programme level: " + programmeLevel; }
}
