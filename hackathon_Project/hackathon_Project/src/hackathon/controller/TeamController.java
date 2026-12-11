package hackathon.controller;

import hackathon.io.ReportWriter;
import hackathon.model.ModelListener;
import hackathon.model.Team;
import hackathon.model.TeamList;
import hackathon.model.TeamModel;
import hackathon.view.DetailsPanel;
import hackathon.view.MainWindow;
import hackathon.view.ScorePanel;
import hackathon.view.TeamTablePanel;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Controller: connects the window to the model.
 * It listens to the buttons, reads what the user typed from the views, asks
 * the model to change, and refreshes the views when the model says it changed.
 */
public class TeamController implements ModelListener {

    private final TeamModel model;
    private final MainWindow window;
    private final ReportWriter reportWriter = new ReportWriter();
    private final Path reportFile;

    public TeamController(TeamModel model, MainWindow window, Path reportFile) {
        this.model = model;
        this.window = window;
        this.reportFile = reportFile;
        model.addListener(this);
        wireTablePanel();
        wireScorePanel();
        wireDetailsPanel();
        window.getCloseButton().addActionListener(e -> closeApplication());
        // clicking the window's X does the same as the Close button
        window.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                closeApplication();
            }
        });
        refreshTable();
    }

    // ------------------------------------------------------------------
    // Wiring: which button calls which method
    // ------------------------------------------------------------------

    private void wireTablePanel() {
        TeamTablePanel p = window.getTablePanel();
        p.getApplyButton().addActionListener(e -> refreshTable());
        p.getResetButton().addActionListener(e -> {
            p.resetControls();
            refreshTable();
        });
        p.getRemoveButton().addActionListener(e -> removeFromTable());
    }

    private void wireScorePanel() {
        ScorePanel p = window.getScorePanel();
        p.getLoadButton().addActionListener(e -> loadTeamForScores());
        p.getIdField().addActionListener(e -> loadTeamForScores());   // Enter key
        p.addScoreChangeListener(e -> previewOverall());
        p.getSaveButton().addActionListener(e -> saveScores());
    }

    private void wireDetailsPanel() {
        DetailsPanel p = window.getDetailsPanel();
        p.getFullButton().addActionListener(e -> showDetails(true));
        p.getShortButton().addActionListener(e -> showDetails(false));
        p.getLoadEditButton().addActionListener(e -> loadTeamForEdit());
        p.getSaveButton().addActionListener(e -> saveDetails());
        p.getRemoveButton().addActionListener(e -> removeFromDetails());
    }

    // ------------------------------------------------------------------
    // Teams tab
    // ------------------------------------------------------------------

    /**
     * Filters first, then sorts a COPY of the result. The real list inside the
     * model is never reordered, so other methods (search, report) are not affected.
     */
    private void refreshTable() {
        TeamTablePanel p = window.getTablePanel();
        TeamList list = model.getTeamList();
        List<Team> shown = list.filter(p.getTypeFilter(), p.getCategoryFilter(), p.getMinOverall());
        shown.sort(comparatorFor(p.getSortChoice()));
        p.showTeams(shown);
        p.setStatus("Showing " + shown.size() + " of " + list.size() + " teams");
    }

    private Comparator<Team> comparatorFor(String choice) {
        switch (choice) {
            case "Team name (A-Z)":
                return Comparator.comparing(Team::getTeamName, String.CASE_INSENSITIVE_ORDER);
            case "Overall score (high to low)":
                return Comparator.comparingDouble(Team::getOverallScore).reversed();
            case "Category":
                return Comparator.comparing(Team::getCategory).thenComparingInt(Team::getTeamId);
            case "Institution":
                return Comparator.comparing(Team::getInstitution, String.CASE_INSENSITIVE_ORDER);
            case "Type":
                return Comparator.comparing(Team::getTeamType).thenComparingInt(Team::getTeamId);
            default:
                return Comparator.comparingInt(Team::getTeamId);
        }
    }

    private void removeFromTable() {
        int id = window.getTablePanel().getSelectedTeamId();
        if (id < 0) {
            window.showError("Please select a team in the table first.");
            return;
        }
        removeTeamWithConfirmation(id);
    }

    // ------------------------------------------------------------------
    // Scores tab
    // ------------------------------------------------------------------

    /** The team whose scores are on screen right now (null if none). */
    private Team teamOnScorePanel;

    private void loadTeamForScores() {
        ScorePanel p = window.getScorePanel();
        Integer id = parseId(p.getEnteredId());
        if (id == null) {
            p.setMessage("Please type a whole number as the team ID.");
            return;
        }
        Team team = model.findTeam(id);
        if (team == null) {
            p.setMessage("No team has ID " + id + ".");
            teamOnScorePanel = null;
            p.setEditingEnabled(false);
            p.clearOverall();
            return;
        }
        teamOnScorePanel = team;
        p.setTeamInfo(team.getTeamName() + " (" + team.getTeamType() + " team, " + team.getCategory() + ")");
        p.setSpinnerValues(team.getScoreArray());
        p.setOverall(team.getOverallScore());
        p.setEditingEnabled(true);
        p.setMessage("Team loaded. Change a score to see the overall score move.");
    }

    /** Live preview: uses the team's own rule without storing anything. */
    private void previewOverall() {
        if (teamOnScorePanel == null) {
            return;
        }
        ScorePanel p = window.getScorePanel();
        p.setOverall(teamOnScorePanel.calculateOverall(p.getSpinnerValues()));
    }

    private void saveScores() {
        if (teamOnScorePanel == null) {
            return;
        }
        ScorePanel p = window.getScorePanel();
        try {
            model.updateScores(teamOnScorePanel.getTeamId(), p.getSpinnerValues());
            p.setMessage("Scores saved. Overall score is now "
                    + String.format(Locale.US, "%.2f", teamOnScorePanel.getOverallScore()) + ".");
        } catch (IllegalArgumentException ex) {
            window.showError(ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Details tab
    // ------------------------------------------------------------------

    private void showDetails(boolean full) {
        DetailsPanel p = window.getDetailsPanel();
        Team team = lookUp(p.getEnteredId(), p);
        if (team != null) {
            p.showOutput(full ? team.getFullDetails() : team.getShortDetails());
            p.setMessage(" ");
        }
    }

    private Team teamOnEditForm;

    private void loadTeamForEdit() {
        DetailsPanel p = window.getDetailsPanel();
        Team team = lookUp(p.getEnteredId(), p);
        if (team == null) {
            p.setFormEnabled(false);
            p.clearForm();
            teamOnEditForm = null;
            return;
        }
        teamOnEditForm = team;
        String extraLabel = team.getTeamType().equals("University") ? "Faculty" : "Programme level";
        p.fillForm(team.getTeamName(), team.getCategory(), team.getInstitution(), team.getState(),
                extraLabel, team.getExtraInfo());
        p.setFormEnabled(true);
        p.setMessage("Editing team " + team.getTeamId() + ".");
    }

    private void saveDetails() {
        if (teamOnEditForm == null) {
            return;
        }
        DetailsPanel p = window.getDetailsPanel();
        try {
            model.updateDetails(teamOnEditForm.getTeamId(), p.getNameInput(), p.getCategoryInput(),
                    p.getInstitutionInput(), p.getStateInput(), p.getExtraInput());
            p.setMessage("Details saved.");
        } catch (IllegalArgumentException ex) {
            window.showError(ex.getMessage());
        }
    }

    private void removeFromDetails() {
        if (teamOnEditForm != null) {
            removeTeamWithConfirmation(teamOnEditForm.getTeamId());
        }
    }

    /** Parses the ID text and finds the team; writes a helpful message on the panel if it fails. */
    private Team lookUp(String text, DetailsPanel p) {
        Integer id = parseId(text);
        if (id == null) {
            p.setMessage("Please type a whole number as the team ID.");
            return null;
        }
        Team team = model.findTeam(id);
        if (team == null) {
            p.setMessage("No team has ID " + id + ".");
        }
        return team;
    }

    // ------------------------------------------------------------------
    // Shared helpers
    // ------------------------------------------------------------------

    private void removeTeamWithConfirmation(int id) {
        if (window.confirm("Remove team " + id + "? This cannot be undone (the CSV file is not changed).")) {
            model.removeTeam(id);
        }
    }

    private Integer parseId(String text) {
        try {
            return Integer.valueOf(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Called by the model after any change: bring every screen up to date. */
    @Override
    public void modelChanged() {
        refreshTable();
        // the team on the score tab / edit form may have been removed
        if (teamOnScorePanel != null && model.findTeam(teamOnScorePanel.getTeamId()) == null) {
            teamOnScorePanel = null;
            window.getScorePanel().setEditingEnabled(false);
            window.getScorePanel().clearOverall();
            window.getScorePanel().setTeamInfo("That team was removed.");
        }
        if (teamOnEditForm != null && model.findTeam(teamOnEditForm.getTeamId()) == null) {
            teamOnEditForm = null;
            window.getDetailsPanel().setFormEnabled(false);
            window.getDetailsPanel().clearForm();
            window.getDetailsPanel().showOutput("That team was removed.");
        }
    }

    /** Close button: write the team report first, then shut the program down. */
    private void closeApplication() {
        try {
            reportWriter.writeReport(model.getTeamList(), reportFile);
            window.showInfo("Report saved to " + reportFile.toAbsolutePath());
        } catch (IOException e) {
            window.showError("Could not save the report: " + e.getMessage() + "\nThe program will still close.");
        }
        window.dispose();
        System.exit(0);
    }
}
