package id.icapps.savera.service.devices.miband;

/* loaded from: classes9.dex */
public class AbstractInfo {
    protected final byte[] mData;

    public AbstractInfo(byte[] data) {
        this.mData = new byte[data.length];
        System.arraycopy(data, 0, this.mData, 0, data.length);
    }
}
