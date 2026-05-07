package id.icapps.savera.service.btle.profiles.alertnotification;

/* loaded from: classes4.dex */
public class SupportedNewAlertCategory {

    /* renamed from: id, reason: collision with root package name */
    private final int f200id;

    public SupportedNewAlertCategory(int id2) {
        this.f200id = id2;
    }

    public int getId() {
        return this.f200id;
    }

    private int realBitNumber() {
        return this.f200id;
    }

    private int bitNumberPerByte() {
        return realBitNumber() % 8;
    }

    private int asBit() {
        return 1 << bitNumberPerByte();
    }

    private int byteNumber() {
        return this.f200id <= 7 ? 0 : 1;
    }

    public static byte[] toBitmask(SupportedNewAlertCategory... categories) {
        byte[] result = new byte[2];
        for (SupportedNewAlertCategory category : categories) {
            int byteNumber = category.byteNumber();
            result[byteNumber] = (byte) (result[byteNumber] | category.asBit());
        }
        return result;
    }
}
