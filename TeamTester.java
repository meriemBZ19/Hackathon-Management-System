package hackathon;

import hackathon.model.CollegeTeam;
import hackathon.model.Name;
import hackathon.model.Participant;
import hackathon.model.Team;
import hackathon.model.TeamLeader;
import hackathon.model.UniversityTeam;

import java.util.Arrays;

/**
 * Manual test for the team classes. Run it and read the output: each line says
 * what is being checked and what came back, so a wrong value is easy to spot.
 */
public class TeamTester {

    public static void main(String[] args) {
        Team t1 = new UniversityTeam(101, "Cyber Titans", "Cybersecurity", "UTM", "Johor",
                new TeamLeader(Name.parse("Aisha binti Rahman"), "S1001"), "Faculty of Computing");
        t1.addMember(new Participant(Name.parse("Daniel Lee"), "S1002"));
        t1.setScoreArray(new int[]{3, 4, 3, 4});

        Team t2 = new CollegeTeam(102, "Pixel Pioneers", "Web Development", "SEGi College", "Selangor",
                new TeamLeader(Name.parse("Wei Jie Tan"), "S2001"), "Diploma in Information Technology");
        t2.setScoreArray(new int[]{5, 5, 4, 2});   // the weak 2 should be ignored by the college rule

        Team t3 = new UniversityTeam(103, "Neural Nomads", "Artificial Intelligence", "UKM", "Selangor",
                new TeamLeader(Name.parse("Priya Nair"), "S3001"), "Faculty of Computer Science");
        // t3 has no scores set yet on purpose: its overall score should be 0.0, not a crash

        for (Team t : new Team[]{t1, t2, t3}) {
            System.out.println(t.getFullDetails());
            System.out.println(t.getShortDetails());
            System.out.println("Type: " + t.getTeamType() + ", scores: " + Arrays.toString(t.getScoreArray()));
            System.out.println();
        }

        // same scores, different rule: University weighted average vs College top-3 average
        int[] same = {2, 5, 3, 4};
        System.out.println("University rule on " + Arrays.toString(same) + " = " + t1.calculateOverall(same));
        System.out.println("College rule on    " + Arrays.toString(same) + " = " + t2.calculateOverall(same));

        // setters should really change the object
        t3.setTeamName("Neural Navigators");
        t3.setScore(1, 4);
        t3.setExtraInfo("Faculty of Information Science");
        System.out.println("After setters: " + t3.getShortDetails() + " / " + t3.getExtraDetails());

        // a bad score must be refused
        try {
            t3.setScore(0, 9);
            System.out.println("ERROR: score 9 was accepted");
        } catch (IllegalArgumentException e) {
            System.out.println("Good, bad score refused: " + e.getMessage());
        }
    }
}
