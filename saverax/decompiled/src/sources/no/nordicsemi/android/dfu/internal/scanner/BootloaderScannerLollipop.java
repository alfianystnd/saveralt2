package no.nordicsemi.android.dfu.internal.scanner;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.os.Build;
import java.util.ArrayList;
import java.util.List;
import no.nordicsemi.android.dfu.DfuDeviceSelector;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes19.dex */
public class BootloaderScannerLollipop extends ScanCallback implements BootloaderScanner {
    private String mBootloaderAddress;
    private final String mDeviceAddress;
    private final String mDeviceAddressIncremented;
    private boolean mFound;
    private final Object mLock = new Object();
    private DfuDeviceSelector mSelector;

    /* JADX INFO: Access modifiers changed from: package-private */
    public BootloaderScannerLollipop(String deviceAddress, String deviceAddressIncremented) {
        this.mDeviceAddress = deviceAddress;
        this.mDeviceAddressIncremented = deviceAddressIncremented;
    }

    @Override // no.nordicsemi.android.dfu.internal.scanner.BootloaderScanner
    public String searchUsing(DfuDeviceSelector selector, final long timeout) {
        BluetoothLeScanner scanner;
        this.mSelector = selector;
        this.mBootloaderAddress = null;
        this.mFound = false;
        new Thread(new Runnable() { // from class: no.nordicsemi.android.dfu.internal.scanner.BootloaderScannerLollipop$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                BootloaderScannerLollipop.this.m2408x4ce227c(timeout);
            }
        }, "Scanner timer").start();
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null || adapter.getState() != 12 || (scanner = adapter.getBluetoothLeScanner()) == null) {
            return null;
        }
        ScanSettings settings = new ScanSettings.Builder().setScanMode(2).build();
        if (adapter.isOffloadedFilteringSupported() && Build.VERSION.SDK_INT >= 27) {
            List<ScanFilter> filters = new ArrayList<>();
            filters.add(new ScanFilter.Builder().build());
            scanner.startScan(filters, settings, this);
        } else {
            scanner.startScan((List<ScanFilter>) null, settings, this);
        }
        try {
            synchronized (this.mLock) {
                while (!this.mFound) {
                    this.mLock.wait();
                }
            }
        } catch (InterruptedException e) {
        }
        scanner.stopScan(this);
        return this.mBootloaderAddress;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$searchUsing$0$no-nordicsemi-android-dfu-internal-scanner-BootloaderScannerLollipop, reason: not valid java name */
    public /* synthetic */ void m2408x4ce227c(long timeout) {
        try {
            Thread.sleep(timeout);
        } catch (InterruptedException e) {
        }
        if (this.mFound) {
            return;
        }
        this.mBootloaderAddress = null;
        this.mFound = true;
        synchronized (this.mLock) {
            this.mLock.notifyAll();
        }
    }

    @Override // android.bluetooth.le.ScanCallback
    public void onScanResult(int callbackType, ScanResult result) {
        String address = result.getDevice().getAddress();
        if (!this.mFound && this.mSelector.matches(result.getDevice(), result.getRssi(), result.getScanRecord().getBytes(), this.mDeviceAddress, this.mDeviceAddressIncremented)) {
            this.mBootloaderAddress = address;
            this.mFound = true;
            synchronized (this.mLock) {
                this.mLock.notifyAll();
            }
        }
    }
}
