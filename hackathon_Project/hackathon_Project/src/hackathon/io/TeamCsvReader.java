package hackathon.io;

import hackathon.model.CollegeTeam;
import hackathon.model.Name;
import hackathon.model.Participant;
import hackathon.model.Team;
import hackathon.model.TeamLeader;
import hackathon.model.TeamList;
import hackathon.model.UniversityTeam;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the team CSV file into a TeamList.
 *
 * Expected columns (one team per line, first line is a header):
 * teamId,teamType,teamName,category,institution,state,leaderName,leaderStudentId,members,extraInfo,score1,score2,score3,score4
 * where teamType is UNIVERSITY or COLLEGE, extraInfo is the faculty (university) or
 * programme level (college), and members looks like "Daniel Lee:S1002;Nurul Huda:S1003" (can be empty).
 *
 * A broken line does not stop the whole load. It is skipped and described in
 * the problems list, so the user can see exactly which lines to fix.
 */
public class TeamCsvReader {

    private static final int FIELD_COUNT = 14;

    /** What came back from reading: the good teams plus a note for every bad line. */
    public static class ReadResult {
        public final TeamList teams = new TeamList();
        public final List<String> problems = new ArrayList<>();
    }

    /**
     * @throws IOException if the file is missing or cannot be read at all
     *                     (individual bad lines do NOT throw, they go into the problems list)
     */
    public ReadResult read(Path file) throws IOException {
        ReadResult result = new ReadResult();
        // try-with-resources closes the reader even if something goes wrong half way
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.isBlank()) {
                    continue;   // header row or empty line
                }
                try {
                    Team team = parseLine(lineNumber, line);
                    if (!result.teams.addTeam(team)) {
                        throw new InvalidTeamDataException(lineNumber, "team ID " + team.getTeamId() + " is already used");
                    }
                } catch (InvalidTeamDataException e) {
                    result.problems.add(e.getMessage());
                }
            }
        }
        return result;
    }

    /** Turns one CSV line into a team, or explains what is wrong with it. */
    private Team parseLine(int lineNumber, String line) throws InvalidTeamDataException {
        String[] f = line.split(",", -1);   // -1 keeps empty fields at the end
        if (f.length != FIELD_COUNT) {
            throw new InvalidTeamDataException(lineNumber,
                    "expected " + FIELD_COUNT + " fields but found " + f.length);
        }
        int id;
        try {
            id = Integer.parseInt(f[0].trim());
        } catch (NumberFormatException e) {
            throw new InvalidTeamDataException(lineNumber, "team ID '" + f[0] + "' is not a whole number");
        }
        // columns 1-6 and 9 must not be empty: type, name, category, institution, state, leader name, leader id, extra info
        int[] required = {1, 2, 3, 4, 5, 6, 7, 9};
        for (int i : required) {
            if (f[i].isBlank()) {
                throw new InvalidTeamDataException(lineNumber, "a required field is empty (column " + (i + 1) + ")");
            }
        }
        TeamLeader leader = new TeamLeader(Name.parse(f[6]), f[7]);
        String type = f[1].trim().toUpperCase();
        Team team;
        // the type column decides which subclass gets built
        switch (type) {
            case "UNIVERSITY":
                team = new UniversityTeam(id, f[2].trim(), f[3].trim(), f[4].trim(), f[5].trim(), leader, f[9].trim());
                break;
            case "COLLEGE":
                team = new CollegeTeam(id, f[2].trim(), f[3].trim(), f[4].trim(), f[5].trim(), leader, f[9].trim());
                break;
            default:
                throw new InvalidTeamDataException(lineNumber, "unknown team type '" + f[1] + "' (use UNIVERSITY or COLLEGE)");
        }

        for (String member : f[8].split(";")) {
            if (member.isBlank()) {
                continue;
            }
            String[] parts = member.split(":");
            if (parts.length != 2) {
                throw new InvalidTeamDataException(lineNumber, "member '" + member.trim() + "' should look like Name:StudentId");
            }
            team.addMember(new Participant(Name.parse(parts[0]), parts[1]));
        }

        int[] scores = new int[Team.CRITERIA.length];
        for (int i = 0; i < scores.length; i++) {
            try {
                scores[i] = Integer.parseInt(f[10 + i].trim());
            } catch (NumberFormatException e) {
                throw new InvalidTeamDataException(lineNumber, "score '" + f[10 + i] + "' is not a whole number");
            }
            if (scores[i] < Team.MIN_SCORE || scores[i] > Team.MAX_SCORE) {
                throw new InvalidTeamDataException(lineNumber, "score " + scores[i] + " is outside 0-5");
            }
        }
        team.setScoreArray(scores);
        return team;
    }
}
