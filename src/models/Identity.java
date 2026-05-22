package models;

public class Identity {
    private int id;
    private int userId;
    private String fullName;
    private String dob;
    private String address;
    private String documentPath;
    private String documentHash;
    private String verificationStatus;
    private String docName;
    private String docExpiry;
    private String docCategory;
    private String docUid;
    private String issuedBy;
    private String uploadType;
    // Risk Engine fields (set via setters after construction)
    private int riskScore;
    private String riskFlags;

    public Identity(int id, int userId, String fullName, String dob, String address,
                    String documentPath, String documentHash, String verificationStatus,
                    String docName, String docExpiry, String docCategory, String docUid,
                    String issuedBy, String uploadType) {
        this.id = id;
        this.userId = userId;
        this.fullName = fullName;
        this.dob = dob;
        this.address = address;
        this.documentPath = documentPath;
        this.documentHash = documentHash;
        this.verificationStatus = verificationStatus;
        this.docName = docName;
        this.docExpiry = docExpiry;
        this.docCategory = docCategory;
        this.docUid = docUid;
        this.issuedBy = issuedBy;
        this.uploadType = uploadType;
        this.riskScore = 0;
        this.riskFlags = "";
    }

    // Core getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getDob() { return dob; }
    public String getAddress() { return address; }
    public String getDocumentPath() { return documentPath; }
    public String getDocumentHash() { return documentHash; }
    public String getVerificationStatus() { return verificationStatus; }
    public String getDocName() { return docName; }
    public String getDocExpiry() { return docExpiry; }
    public String getDocCategory() { return docCategory; }
    public String getDocUid() { return docUid; }
    public String getIssuedBy() { return issuedBy; }
    public String getUploadType() { return uploadType; }

    // Risk Engine getters/setters
    public int getRiskScore() { return riskScore; }
    public String getRiskFlags() { return riskFlags; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }
    public void setRiskFlags(String riskFlags) { this.riskFlags = riskFlags; }
}
