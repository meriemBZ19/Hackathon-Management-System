package hackathon.model;

/** Anything that wants to be told when the team data changes (the controller does). */
public interface ModelListener {
    void modelChanged();
}
