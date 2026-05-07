package id.icapps.savera.model;

/* loaded from: classes15.dex */
public interface Vo2MaxSample extends TimeSample {

    /* loaded from: classes15.dex */
    public enum Type {
        ANY,
        RUNNING,
        CYCLING
    }

    Type getType();

    float getValue();
}
