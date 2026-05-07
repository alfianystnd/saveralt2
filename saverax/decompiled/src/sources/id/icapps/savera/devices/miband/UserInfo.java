package id.icapps.savera.devices.miband;

import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.service.devices.miband.DeviceInfo;
import id.icapps.savera.util.CheckSums;
import java.util.Arrays;

/* loaded from: classes9.dex */
public class UserInfo {
    private final int age;
    private final String alias;
    private final String btAddress;
    private byte[] data = new byte[20];
    private final int gender;
    private final int height;
    private final int type;
    private final int weight;

    public static UserInfo getDefault(String btAddress) {
        return new UserInfo(btAddress, "1550050550", 0, 0, ActivityUser.defaultUserHeightCm, 70, 0);
    }

    public static UserInfo create(String address, String alias, int gender, int age, int height, int weight, int type) throws IllegalArgumentException {
        if (address == null || address.length() == 0 || alias == null || alias.length() == 0 || gender < 0 || age <= 0 || weight <= 0 || type < 0) {
            throw new IllegalArgumentException("Invalid parameters");
        }
        try {
            return new UserInfo(address, alias, gender, age, height, weight, type);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Illegal user info data", ex);
        }
    }

    private UserInfo(String address, String alias, int gender, int age, int height, int weight, int type) {
        this.btAddress = address;
        this.alias = alias;
        this.gender = gender;
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.type = type;
    }

    private int calculateUidFrom(String alias) {
        try {
            int uid = Integer.parseInt(alias);
            return uid;
        } catch (NumberFormatException e) {
            int uid2 = alias.hashCode();
            return uid2;
        }
    }

    public byte[] getData(DeviceInfo mDeviceInfo) {
        byte[] sequence = new byte[20];
        int uid = calculateUidFrom(this.alias);
        sequence[0] = (byte) uid;
        sequence[1] = (byte) (uid >>> 8);
        sequence[2] = (byte) (uid >>> 16);
        sequence[3] = (byte) (uid >>> 24);
        sequence[4] = (byte) (this.gender & 255);
        sequence[5] = (byte) (this.age & 255);
        sequence[6] = (byte) (this.height & 255);
        sequence[7] = (byte) (this.weight & 255);
        sequence[8] = (byte) (this.type & 255);
        int aliasFrom = 9;
        if (!mDeviceInfo.isMili1()) {
            sequence[9] = (byte) (mDeviceInfo.feature & 255);
            sequence[10] = (byte) (mDeviceInfo.appearance & 255);
            aliasFrom = 11;
        }
        byte[] aliasBytes = this.alias.substring(0, Math.min(this.alias.length(), 19 - aliasFrom)).getBytes();
        System.arraycopy(aliasBytes, 0, sequence, aliasFrom, aliasBytes.length);
        byte[] crcSequence = Arrays.copyOf(sequence, 19);
        sequence[19] = (byte) ((Integer.parseInt(this.btAddress.substring(this.btAddress.length() - 2), 16) ^ CheckSums.getCRC8(crcSequence)) & 255);
        return sequence;
    }
}
