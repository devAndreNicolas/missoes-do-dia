package br.edu.ppdm.missoesdodia;

public class Mission {
    public static final int PRIORITY_LOW = 1;
    public static final int PRIORITY_MEDIUM = 2;
    public static final int PRIORITY_HIGH = 3;

    private long id;
    private String title;
    private String description;
    private int priority;
    private String status;
    private long createdAt;
    private long updatedAt;

    public Mission() {
    }

    public Mission(long id, String title, String description, int priority, String status,
                   long createdAt, long updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isCompleted() {
        return AppConstants.STATUS_COMPLETED.equals(status);
    }

    public String getPriorityLabel() {
        switch (priority) {
            case PRIORITY_HIGH:
                return "Alta";
            case PRIORITY_MEDIUM:
                return "Media";
            default:
                return "Baixa";
        }
    }
}

