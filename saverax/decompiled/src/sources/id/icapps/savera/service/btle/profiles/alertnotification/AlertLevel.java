package id.icapps.savera.service.btle.profiles.alertnotification;

/* loaded from: classes4.dex */
public enum AlertLevel {
    NoAlert(0),
    MildAlert(1),
    HighAlert(2);


    /* renamed from: id, reason: collision with root package name */
    private final int f198id;

    AlertLevel(int id2) {
        this.f198id = id2;
    }

    public int getId() {
        return this.f198id;
    }
}
