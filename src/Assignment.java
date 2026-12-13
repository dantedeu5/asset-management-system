public class Assignment {
    private String assetCode;
    private String assignedTo;
    private String dateAssigned;
    private String dateReturned;

    public Assignment(String assetCode, String assignedTo, String dateAssigned) {
        this.assetCode = assetCode;
        this.assignedTo = assignedTo;
        this.dateAssigned = dateAssigned;
        this.dateReturned = "";
    }

    public String getAssetCode()    { return assetCode; }
    public String getAssignedTo()   { return assignedTo; }
    public String getDateAssigned() { return dateAssigned; }
    public String getDateReturned() { return dateReturned; }

    public boolean isReturned() {
        return !dateReturned.isEmpty();
    }

    public void markReturned(String date) {
        this.dateReturned = date;
    }
}
