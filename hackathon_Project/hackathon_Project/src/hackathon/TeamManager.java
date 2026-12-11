package hackathon;

import hackathon.controller.TeamController;
import hackathon.io.ReportWriter;
import hackathon.io.TeamCsvReader;
import hackathon.model.Team;
import hackathon.model.TeamList;
import hackathon.model.TeamModel;
import hackathon.view.MainWindow;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import javax.swing.SwingUtilities;

/**
 * The manager class: it starts the program, loads the file, produces the
 * report and lets the user look up a team by ID.
 * Stage 6: after the console part, it also opens the GUI (model + view + controller).
 */
public class TeamManager {

    private static final Path DEFAULT_DATA = Paths.get("data", "HackathonTeams.csv");
    private static final Path REPORT_FILE = Paths.get("reports", "final_report.txt");

    private final TeamList teamList;
    private final ReportWriter reportWriter = new ReportWriter();

    public TeamManager(TeamList teamList) {
        this.teamList = teamList;
    }

    /** Loads a file and prints any problems; returns null if the file itself is unusable. */
    public static TeamList load(Path file) {
        try {
            TeamCsvReader.ReadResult result = new TeamCsvReader().read(file);
            for (String problem : result.problems) {
                System.out.println("Skipped -> " + problem);
            }
            return result.teams;
        } catch (NoSuchFileException e) {
            System.out.println("Cannot find the data file: " + file.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Problem reading " + file + ": " + e.getMessage());
        }
        return null;
    }

    /** Prints the report on screen and also saves it to a text file. */
    public void produceReport() {
        System.out.println(reportWriter.buildReport(teamList));
        try {
            reportWriter.writeReport(teamList, REPORT_FILE);
            System.out.println("Report saved to " + REPORT_FILE.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Could not save the report: " + e.getMessage());
        }
    }

    /** Asks for team IDs until the user just presses Enter. */
    public void lookUpTeams(Scanner in) {
        while (true) {
            System.out.print("Enter a team ID to see its short details (blank to stop): ");
            if (!in.hasNextLine()) {
                return;
            }
            String text = in.nextLine().trim();
            if (text.isEmpty()) {
                return;
            }
            try {
                int id = Integer.parseInt(text);
                Team team = teamList.findById(id);
                System.out.println(team == null ? "No team has ID " + id + "." : team.getShortDetails());
            } catch (NumberFormatException e) {
                System.out.println("'" + text + "' is not a valid team ID, please type a number.");
            }
        }
    }

    public static void main(String[] args) {
        Path file = args.length > 0 ? Paths.get(args[0]) : DEFAULT_DATA;
        TeamList list = load(file);
        if (list == null) {
            return;
        }
        TeamManager manager = new TeamManager(list);
        manager.produceReport();
        manager.lookUpTeams(new Scanner(System.in));
        manager.openGui();
    }

    /** Builds the three MVC parts and shows the window on the Swing thread. */
    public void openGui() {
        SwingUtilities.invokeLater(() -> {
            TeamModel model = new TeamModel(teamList);
            MainWindow window = new MainWindow();
            new TeamController(model, window, REPORT_FILE);   // the controller wires everything up
            window.setVisible(true);
        });
    }
}
