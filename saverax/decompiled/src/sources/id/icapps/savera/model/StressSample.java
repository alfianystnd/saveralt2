package id.icapps.savera.model;

/* loaded from: classes15.dex */
public interface StressSample extends TimeSample {
    int getStress();

    Type getType();

    /* loaded from: classes15.dex */
    public enum Type {
        MANUAL(0),
        AUTOMATIC(1),
        UNKNOWN(2);

        private final int num;

        Type(int num) {
            this.num = num;
        }

        public int getNum() {
            return this.num;
        }

        public static Type fromNum(int num) {
            for (Type value : values()) {
                if (value.getNum() == num) {
                    return value;
                }
            }
            throw new IllegalArgumentException("Unknown num " + num);
        }
    }
}
