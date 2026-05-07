package id.icapps.savera.model;

/* loaded from: classes15.dex */
public interface HrvSummarySample extends TimeSample {
    Integer getBaselineBalancedLower();

    Integer getBaselineBalancedUpper();

    Integer getBaselineLowUpper();

    Integer getLastNight5MinHigh();

    Integer getLastNightAverage();

    Status getStatus();

    Integer getWeeklyAverage();

    /* loaded from: classes15.dex */
    public enum Status {
        NONE(0),
        POOR(1),
        LOW(2),
        UNBALANCED(3),
        BALANCED(4);

        private final int num;

        Status(int num) {
            this.num = num;
        }

        public int getNum() {
            return this.num;
        }

        public static Status fromNum(int num) {
            for (Status value : values()) {
                if (value.getNum() == num) {
                    return value;
                }
            }
            throw new IllegalArgumentException("Unknown hrv status num " + num);
        }
    }
}
