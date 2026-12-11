package hackathon.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The "Model" in the MVC pattern for the GUI.
 * It wraps the TeamList, applies every change the user makes, and tells the
 * listeners (the controller) afterwards so the screens can refresh.
 * Nothing in here knows about Swing.
 */
public class TeamModel {

    // The four contest categories from the case study, used by the edit form.
    public static final String[] CATEGORIES =
            {"Web Development", "Mobile Applications", "Artificial Intelligence", "Cybersecurity"};

    private final TeamList teamList;
    private final List<ModelListener> listeners = new ArrayList<>();

    public TeamModel(TeamList teamList) {
        this.teamList = teamList;
    }

    public TeamList getTeamList() {
        return teamList;
    }

    public Team findTeam(int id) {
        return teamList.findById(id);
    }

    public void addListener(ModelListener listener) {
        listeners.add(listener);
    }

    private void fireChanged() {
        for (ModelListener l : listeners) {
            l.modelChanged();
        }
    }

    /** @return true if a team was removed, false if the ID did not exist */
    public boolean removeTeam(int id) {
        boolean removed = teamList.removeById(id);
        if (removed) {
            fireChanged();
        }
        return removed;
    }

    /** @throws IllegalArgumentException if the team does not exist or a score is outside 0-5 */
    public void updateScores(int id, int[] newScores) {
        Team team = requireTeam(id);
        team.setScoreArray(newScores);      // this checks the 0-5 range itself
        fireChanged();
    }

    /** @throws IllegalArgumentException if the team does not exist or a text field is blank */
    public void updateDetails(int id, String name, String category, String institution,
                              String state, String extraInfo) {
        Team team = requireTeam(id);
        if (name.isBlank() || institution.isBlank() || state.isBlank() || extraInfo.isBlank()) {
            throw new IllegalArgumentException("Name, institution, state and the extra field cannot be empty");
        }
        team.setTeamName(name.trim());
        team.setCategory(category);
        team.setInstitution(institution.trim());
        team.setState(state.trim());
        team.setExtraInfo(extraInfo.trim());
        fireChanged();
    }

    private Team requireTeam(int id) {
        Team team = teamList.findById(id);
        if (team == null) {
            throw new IllegalArgumentException("There is no team with ID " + id);
        }
        return team;
    }
}
