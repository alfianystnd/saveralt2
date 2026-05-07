package no.nordicsemi.android.dfu.internal.scanner;

import java.util.Locale;

/* loaded from: classes19.dex */
public final class BootloaderScannerFactory {
    private static final int ADDRESS_DIFF = 1;

    private BootloaderScannerFactory() {
    }

    public static String getIncrementedAddress(String deviceAddress) {
        String firstBytes = deviceAddress.substring(0, 15);
        String lastByte = deviceAddress.substring(15);
        String lastByteIncremented = String.format(Locale.US, "%02X", Integer.valueOf((Integer.valueOf(lastByte, 16).intValue() + 1) & 255));
        return firstBytes + lastByteIncremented;
    }

    public static BootloaderScanner getScanner(String deviceAddress) {
        String deviceAddressIncremented = getIncrementedAddress(deviceAddress);
        return new BootloaderScannerLollipop(deviceAddress, deviceAddressIncremented);
    }
}
