package br.edu.ppdm.missoesdodia;

public class MissionReport {
    private final int total;
    private final int pending;
    private final int completed;
    private final int criticalPending;
    private final String highlightedMission;

    public MissionReport(int total, int pending, int completed, int criticalPending,
                         String highlightedMission) {
        this.total = total;
        this.pending = pending;
        this.completed = completed;
        this.criticalPending = criticalPending;
        this.highlightedMission = highlightedMission;
    }

    public int getTotal() {
        return total;
    }

    public int getPending() {
        return pending;
    }

    public int getCompleted() {
        return completed;
    }

    public int getCriticalPending() {
        return criticalPending;
    }

    public String getHighlightedMission() {
        return highlightedMission;
    }
}

