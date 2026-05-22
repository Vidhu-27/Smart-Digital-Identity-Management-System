package models;

public class ActivityLog {
    private int id;
    private int userId;
    private String action;
    private String docUid;
    private String performedBy;
    private String timestamp;

    public ActivityLog(int id, int userId, String action, String docUid, String performedBy, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.action = action;
        this.docUid = docUid;
        this.performedBy = performedBy;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getAction() { return action; }
    public String getDocUid() { return docUid; }
    public String getPerformedBy() { return performedBy; }
    public String getTimestamp() { return timestamp; }
}
