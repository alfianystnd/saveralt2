package id.icapps.savera.model;

/* loaded from: classes15.dex */
public class LeaderboardItem {
    private final String averageSleep;
    private final String days;
    private final String fullname;
    private final int photo;
    private final String position;
    private final int rank;

    public LeaderboardItem(int rank, String fullname, String position, String averageSleep, String days, int photo) {
        this.rank = rank;
        this.fullname = fullname;
        this.position = position;
        this.averageSleep = averageSleep;
        this.days = days;
        this.photo = photo;
    }

    public int getRank() {
        return this.rank;
    }

    public String getName() {
        return this.fullname;
    }

    public String getPosition() {
        return this.position;
    }

    public String getAverageSleep() {
        return this.averageSleep;
    }

    public String getDays() {
        return this.days;
    }

    public int getPhoto() {
        return this.photo;
    }
}
