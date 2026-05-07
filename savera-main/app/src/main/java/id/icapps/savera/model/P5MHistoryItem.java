package id.icapps.savera.model;

public class P5MHistoryItem {
    private final String dateLabel;
    private final String scoreLabel;
    private final String statusLabel;

    public P5MHistoryItem(String dateLabel, String scoreLabel, String statusLabel) {
        this.dateLabel = dateLabel;
        this.scoreLabel = scoreLabel;
        this.statusLabel = statusLabel;
    }

    public String getDateLabel() {
        return dateLabel;
    }

    public String getScoreLabel() {
        return scoreLabel;
    }

    public String getStatusLabel() {
        return statusLabel;
    }
}
