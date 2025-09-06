
public class JobApplication {
    private int id;
    private String company;
    private String role;
    private String status;
    private String appliedDate;
    private String interviewDate;
    private String notes;

    public JobApplication(int id, String company, String role, String status, String appliedDate, String interviewDate, String notes) {
        this.id = id;
        this.company = company;
        this.role = role;
        this.status = status;
        this.appliedDate = appliedDate;
        this.interviewDate = interviewDate;
        this.notes = notes;
    }

    public JobApplication(String company, String role, String status, String appliedDate, String interviewDate, String notes) {
        this.company = company;
        this.role = role;
        this.status = status;
        this.appliedDate = appliedDate;
        this.interviewDate = interviewDate;
        this.notes = notes;
    }

    // Legacy constructor for backward compatibility
    public JobApplication(int id, String company, String role, String status) {
        this.id = id;
        this.company = company;
        this.role = role;
        this.status = status;
        this.appliedDate = null;
        this.interviewDate = null;
        this.notes = null;
    }

    public JobApplication(String company, String role, String status) {
        this.company = company;
        this.role = role;
        this.status = status;
        this.appliedDate = null;
        this.interviewDate = null;
        this.notes = null;
    }

    public int getId() { return id; }
    public String getCompany() { return company; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
    public String getAppliedDate() { return appliedDate; }
    public String getInterviewDate() { return interviewDate; }
    public String getNotes() { return notes; }
    
    public void setId(int id) { this.id = id; }
    public void setCompany(String company) { this.company = company; }
    public void setRole(String role) { this.role = role; }
    public void setStatus(String status) { this.status = status; }
    public void setAppliedDate(String appliedDate) { this.appliedDate = appliedDate; }
    public void setInterviewDate(String interviewDate) { this.interviewDate = interviewDate; }
    public void setNotes(String notes) { this.notes = notes; }

    // Convert to JSON manually
    public String toJson() {
        return String.format("{\"id\":%d,\"company\":\"%s\",\"role\":\"%s\",\"status\":\"%s\",\"appliedDate\":\"%s\",\"interviewDate\":\"%s\",\"notes\":\"%s\"}",
                id, escape(company), escape(role), escape(status), 
                escape(appliedDate != null ? appliedDate : ""), 
                escape(interviewDate != null ? interviewDate : ""), 
                escape(notes != null ? notes : ""));
    }

    // Simple JSON parser for our structure
    public static JobApplication fromJson(String json) {
        String c = json.replaceAll(".*\"company\"\\s*:\\s*\"([^\"]*)\".*", "$1");
        String r = json.replaceAll(".*\"role\"\\s*:\\s*\"([^\"]*)\".*", "$1");
        String s = json.replaceAll(".*\"status\"\\s*:\\s*\"([^\"]*)\".*", "$1");
        String ad = json.replaceAll(".*\"appliedDate\"\\s*:\\s*\"([^\"]*)\".*", "$1");
        String id = json.replaceAll(".*\"interviewDate\"\\s*:\\s*\"([^\"]*)\".*", "$1");
        String n = json.replaceAll(".*\"notes\"\\s*:\\s*\"([^\"]*)\".*", "$1");
        
        // Handle empty strings as null
        if (ad.isEmpty()) ad = null;
        if (id.isEmpty()) id = null;
        if (n.isEmpty()) n = null;
        
        return new JobApplication(c, r, s, ad, id, n);
    }

    private String escape(String str) {
        return str.replace("\"", "\\\"");
    }
}
