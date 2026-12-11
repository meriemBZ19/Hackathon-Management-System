package hackathon.model;

/**
 * The participant who registered the team. In the class diagram a team leader
 * is just a participant with extra responsibility, so it extends Participant.
 */
public class TeamLeader extends Participant {

    public TeamLeader(Name name, String studentId) {
        super(name, studentId);
    }

    @Override
    public String toString() {
        return super.toString() + " [leader]";
    }
}
