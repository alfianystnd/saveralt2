package id.icapps.savera.service.btle.profiles.alertnotification;

/* loaded from: classes4.dex */
public class SupportedNewAlertCategory {

    /* renamed from: id */
    private final int f647id;

    public SupportedNewAlertCategory(int id2) {
        this.f647id = id2;
    }

    public int getId() {
        return this.f647id;
    }

    private int realBitNumber() {
        return this.f647id;
    }

    private int bitNumberPerByte() {
        return realBitNumber() % 8;
    }

    private int asBit() {
        return 1 << bitNumberPerByte();
    }

    private int byteNumber() {
        return this.f647id <= 7 ? 0 : 1;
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
