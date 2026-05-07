package no.nordicsemi.android.dfu;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelUuid;
import android.os.Parcelable;
import java.security.InvalidParameterException;
import java.util.UUID;

/* loaded from: classes19.dex */
public final class DfuServiceInitiator {
    public static final int DEFAULT_MBR_SIZE = 4096;
    public static final int DEFAULT_PRN_VALUE = 12;
    public static final long DEFAULT_SCAN_TIMEOUT = 5000;
    public static final int SCOPE_APPLICATION = 2;
    public static final int SCOPE_SYSTEM_COMPONENTS = 1;
    private Parcelable[] buttonlessDfuWithBondSharingUuids;
    private Parcelable[] buttonlessDfuWithoutBondSharingUuids;
    private final String deviceAddress;
    private String deviceName;
    private Parcelable[] experimentalButtonlessDfuUuids;
    private String filePath;
    private int fileResId;
    private Uri fileUri;
    private String initFilePath;
    private int initFileResId;
    private Uri initFileUri;
    private boolean keepBond;
    private Parcelable[] legacyDfuUuids;
    private String mimeType;
    private Boolean packetReceiptNotificationsEnabled;
    private boolean restoreBond;
    private Parcelable[] secureDfuUuids;
    private boolean disableNotification = false;
    private boolean startAsForegroundService = true;
    private int fileType = -1;
    private boolean forceDfu = false;
    private boolean forceScanningForNewAddressInLegacyDfu = false;
    private boolean enableUnsafeExperimentalButtonlessDfu = false;
    private boolean disableResume = false;
    private int numberOfRetries = 0;
    private int mbrSize = 4096;
    private long dataObjectDelay = 0;
    private long rebootTime = 0;
    private long scanTimeout = DEFAULT_SCAN_TIMEOUT;
    private int numberOfPackets = 12;
    private int mtu = 517;
    private int currentMtu = 23;

    public DfuServiceInitiator(String deviceAddress) {
        this.deviceAddress = deviceAddress;
    }

    public DfuServiceInitiator setDeviceName(String name) {
        this.deviceName = name;
        return this;
    }

    public DfuServiceInitiator setDisableNotification(boolean disableNotification) {
        this.disableNotification = disableNotification;
        return this;
    }

    public DfuServiceInitiator setForeground(boolean foreground) {
        this.startAsForegroundService = foreground;
        return this;
    }

    public DfuServiceInitiator setKeepBond(boolean keepBond) {
        this.keepBond = keepBond;
        return this;
    }

    public DfuServiceInitiator setRestoreBond(boolean restoreBond) {
        this.restoreBond = restoreBond;
        return this;
    }

    public DfuServiceInitiator setPrepareDataObjectDelay(long delay) {
        this.dataObjectDelay = delay;
        return this;
    }

    public DfuServiceInitiator setPacketsReceiptNotificationsEnabled(boolean enabled) {
        this.packetReceiptNotificationsEnabled = Boolean.valueOf(enabled);
        return this;
    }

    public DfuServiceInitiator setPacketsReceiptNotificationsValue(int number) {
        this.numberOfPackets = number > 0 ? number : 12;
        return this;
    }

    public DfuServiceInitiator setForceDfu(boolean force) {
        this.forceDfu = force;
        return this;
    }

    public DfuServiceInitiator setRebootTime(long rebootTime) {
        this.rebootTime = rebootTime;
        return this;
    }

    public DfuServiceInitiator setScanTimeout(long scanTimeout) {
        this.scanTimeout = scanTimeout;
        return this;
    }

    public DfuServiceInitiator setForceScanningForNewAddressInLegacyDfu(boolean force) {
        this.forceScanningForNewAddressInLegacyDfu = force;
        return this;
    }

    public DfuServiceInitiator disableResume() {
        this.disableResume = true;
        return this;
    }

    public DfuServiceInitiator setNumberOfRetries(int max) {
        this.numberOfRetries = max;
        return this;
    }

    public DfuServiceInitiator setMtu(int mtu) {
        this.mtu = mtu;
        return this;
    }

    public DfuServiceInitiator setCurrentMtu(int mtu) {
        this.currentMtu = mtu;
        return this;
    }

    public DfuServiceInitiator disableMtuRequest() {
        this.mtu = 0;
        return this;
    }

    public DfuServiceInitiator setScope(int scope) {
        if (!DfuBaseService.MIME_TYPE_ZIP.equals(this.mimeType)) {
            throw new UnsupportedOperationException("Scope can be set only for a ZIP file");
        }
        if (scope == 2) {
            this.fileType = 4;
        } else if (scope == 1) {
            this.fileType = 3;
        } else if (scope == 3) {
            this.fileType = 0;
        } else {
            throw new UnsupportedOperationException("Unknown scope");
        }
        return this;
    }

    public DfuServiceInitiator setMbrSize(int mbrSize) {
        this.mbrSize = mbrSize;
        return this;
    }

    public DfuServiceInitiator setUnsafeExperimentalButtonlessServiceInSecureDfuEnabled(boolean enable) {
        this.enableUnsafeExperimentalButtonlessDfu = enable;
        return this;
    }

    public DfuServiceInitiator setCustomUuidsForLegacyDfu(UUID dfuServiceUuid, UUID dfuControlPointUuid, UUID dfuPacketUuid, UUID dfuVersionUuid) {
        ParcelUuid[] uuids = new ParcelUuid[4];
        uuids[0] = dfuServiceUuid != null ? new ParcelUuid(dfuServiceUuid) : null;
        uuids[1] = dfuControlPointUuid != null ? new ParcelUuid(dfuControlPointUuid) : null;
        uuids[2] = dfuPacketUuid != null ? new ParcelUuid(dfuPacketUuid) : null;
        uuids[3] = dfuVersionUuid != null ? new ParcelUuid(dfuVersionUuid) : null;
        this.legacyDfuUuids = uuids;
        return this;
    }

    public DfuServiceInitiator setCustomUuidsForSecureDfu(UUID dfuServiceUuid, UUID dfuControlPointUuid, UUID dfuPacketUuid) {
        ParcelUuid[] uuids = new ParcelUuid[3];
        uuids[0] = dfuServiceUuid != null ? new ParcelUuid(dfuServiceUuid) : null;
        uuids[1] = dfuControlPointUuid != null ? new ParcelUuid(dfuControlPointUuid) : null;
        uuids[2] = dfuPacketUuid != null ? new ParcelUuid(dfuPacketUuid) : null;
        this.secureDfuUuids = uuids;
        return this;
    }

    public DfuServiceInitiator setCustomUuidsForExperimentalButtonlessDfu(UUID buttonlessDfuServiceUuid, UUID buttonlessDfuControlPointUuid) {
        ParcelUuid[] uuids = new ParcelUuid[2];
        uuids[0] = buttonlessDfuServiceUuid != null ? new ParcelUuid(buttonlessDfuServiceUuid) : null;
        uuids[1] = buttonlessDfuControlPointUuid != null ? new ParcelUuid(buttonlessDfuControlPointUuid) : null;
        this.experimentalButtonlessDfuUuids = uuids;
        return this;
    }

    public DfuServiceInitiator setCustomUuidsForButtonlessDfuWithBondSharing(UUID buttonlessDfuServiceUuid, UUID buttonlessDfuControlPointUuid) {
        ParcelUuid[] uuids = new ParcelUuid[2];
        uuids[0] = buttonlessDfuServiceUuid != null ? new ParcelUuid(buttonlessDfuServiceUuid) : null;
        uuids[1] = buttonlessDfuControlPointUuid != null ? new ParcelUuid(buttonlessDfuControlPointUuid) : null;
        this.buttonlessDfuWithBondSharingUuids = uuids;
        return this;
    }

    public DfuServiceInitiator setCustomUuidsForButtonlessDfuWithoutBondSharing(UUID buttonlessDfuServiceUuid, UUID buttonlessDfuControlPointUuid) {
        ParcelUuid[] uuids = new ParcelUuid[2];
        uuids[0] = buttonlessDfuServiceUuid != null ? new ParcelUuid(buttonlessDfuServiceUuid) : null;
        uuids[1] = buttonlessDfuControlPointUuid != null ? new ParcelUuid(buttonlessDfuControlPointUuid) : null;
        this.buttonlessDfuWithoutBondSharingUuids = uuids;
        return this;
    }

    public DfuServiceInitiator setZip(Uri uri) {
        return init(uri, null, 0, 0, DfuBaseService.MIME_TYPE_ZIP);
    }

    public DfuServiceInitiator setZip(String path) {
        return init(null, path, 0, 0, DfuBaseService.MIME_TYPE_ZIP);
    }

    public DfuServiceInitiator setZip(int rawResId) {
        return init(null, null, rawResId, 0, DfuBaseService.MIME_TYPE_ZIP);
    }

    public DfuServiceInitiator setZip(Uri uri, String path) {
        return init(uri, path, 0, 0, DfuBaseService.MIME_TYPE_ZIP);
    }

    @Deprecated
    public DfuServiceInitiator setBinOrHex(int fileType, Uri uri) {
        if (fileType == 0) {
            throw new UnsupportedOperationException("You must specify the file type");
        }
        return init(uri, null, 0, fileType, DfuBaseService.MIME_TYPE_OCTET_STREAM);
    }

    @Deprecated
    public DfuServiceInitiator setBinOrHex(int fileType, String path) {
        if (fileType == 0) {
            throw new UnsupportedOperationException("You must specify the file type");
        }
        return init(null, path, 0, fileType, DfuBaseService.MIME_TYPE_OCTET_STREAM);
    }

    @Deprecated
    public DfuServiceInitiator setBinOrHex(int fileType, Uri uri, String path) {
        if (fileType == 0) {
            throw new UnsupportedOperationException("You must specify the file type");
        }
        return init(uri, path, 0, fileType, DfuBaseService.MIME_TYPE_OCTET_STREAM);
    }

    @Deprecated
    public DfuServiceInitiator setBinOrHex(int fileType, int rawResId) {
        if (fileType == 0) {
            throw new UnsupportedOperationException("You must specify the file type");
        }
        return init(null, null, rawResId, fileType, DfuBaseService.MIME_TYPE_OCTET_STREAM);
    }

    @Deprecated
    public DfuServiceInitiator setInitFile(Uri initFileUri) {
        return init(initFileUri, null, 0);
    }

    @Deprecated
    public DfuServiceInitiator setInitFile(String initFilePath) {
        return init(null, initFilePath, 0);
    }

    @Deprecated
    public DfuServiceInitiator setInitFile(int initFileResId) {
        return init(null, null, initFileResId);
    }

    @Deprecated
    public DfuServiceInitiator setInitFile(Uri initFileUri, String initFilePath) {
        return init(initFileUri, initFilePath, 0);
    }

    public DfuServiceController start(Context context, Class<? extends DfuBaseService> service) {
        if (this.fileType == -1) {
            throw new UnsupportedOperationException("You must specify the firmware file before starting the service");
        }
        Intent intent = new Intent(context, service);
        intent.putExtra(DfuBaseService.EXTRA_DEVICE_ADDRESS, this.deviceAddress);
        intent.putExtra(DfuBaseService.EXTRA_DEVICE_NAME, this.deviceName);
        intent.putExtra(DfuBaseService.EXTRA_DISABLE_NOTIFICATION, this.disableNotification);
        intent.putExtra(DfuBaseService.EXTRA_FOREGROUND_SERVICE, this.startAsForegroundService);
        intent.putExtra(DfuBaseService.EXTRA_FILE_MIME_TYPE, this.mimeType);
        intent.putExtra(DfuBaseService.EXTRA_FILE_TYPE, this.fileType);
        intent.putExtra(DfuBaseService.EXTRA_FILE_URI, this.fileUri);
        intent.putExtra(DfuBaseService.EXTRA_FILE_PATH, this.filePath);
        intent.putExtra(DfuBaseService.EXTRA_FILE_RES_ID, this.fileResId);
        intent.putExtra(DfuBaseService.EXTRA_INIT_FILE_URI, this.initFileUri);
        intent.putExtra(DfuBaseService.EXTRA_INIT_FILE_PATH, this.initFilePath);
        intent.putExtra(DfuBaseService.EXTRA_INIT_FILE_RES_ID, this.initFileResId);
        intent.putExtra(DfuBaseService.EXTRA_KEEP_BOND, this.keepBond);
        intent.putExtra(DfuBaseService.EXTRA_RESTORE_BOND, this.restoreBond);
        intent.putExtra(DfuBaseService.EXTRA_FORCE_DFU, this.forceDfu);
        intent.putExtra(DfuBaseService.EXTRA_FORCE_SCANNING_FOR_BOOTLOADER_IN_LEGACY_DFU, this.forceScanningForNewAddressInLegacyDfu);
        intent.putExtra(DfuBaseService.EXTRA_DISABLE_RESUME, this.disableResume);
        intent.putExtra(DfuBaseService.EXTRA_MAX_DFU_ATTEMPTS, this.numberOfRetries);
        intent.putExtra(DfuBaseService.EXTRA_MBR_SIZE, this.mbrSize);
        intent.putExtra(DfuBaseService.EXTRA_DATA_OBJECT_DELAY, this.dataObjectDelay);
        intent.putExtra(DfuBaseService.EXTRA_SCAN_TIMEOUT, this.scanTimeout);
        intent.putExtra(DfuBaseService.EXTRA_SCAN_DELAY, this.rebootTime);
        if (this.mtu > 0) {
            intent.putExtra(DfuBaseService.EXTRA_MTU, this.mtu);
        }
        intent.putExtra(DfuBaseService.EXTRA_CURRENT_MTU, this.currentMtu);
        intent.putExtra(DfuBaseService.EXTRA_UNSAFE_EXPERIMENTAL_BUTTONLESS_DFU, this.enableUnsafeExperimentalButtonlessDfu);
        if (this.packetReceiptNotificationsEnabled != null) {
            intent.putExtra(DfuBaseService.EXTRA_PACKET_RECEIPT_NOTIFICATIONS_ENABLED, this.packetReceiptNotificationsEnabled);
            intent.putExtra(DfuBaseService.EXTRA_PACKET_RECEIPT_NOTIFICATIONS_VALUE, this.numberOfPackets);
        }
        if (this.legacyDfuUuids != null) {
            intent.putExtra(DfuBaseService.EXTRA_CUSTOM_UUIDS_FOR_LEGACY_DFU, this.legacyDfuUuids);
        }
        if (this.secureDfuUuids != null) {
            intent.putExtra(DfuBaseService.EXTRA_CUSTOM_UUIDS_FOR_SECURE_DFU, this.secureDfuUuids);
        }
        if (this.experimentalButtonlessDfuUuids != null) {
            intent.putExtra(DfuBaseService.EXTRA_CUSTOM_UUIDS_FOR_EXPERIMENTAL_BUTTONLESS_DFU, this.experimentalButtonlessDfuUuids);
        }
        if (this.buttonlessDfuWithoutBondSharingUuids != null) {
            intent.putExtra(DfuBaseService.EXTRA_CUSTOM_UUIDS_FOR_BUTTONLESS_DFU_WITHOUT_BOND_SHARING, this.buttonlessDfuWithoutBondSharingUuids);
        }
        if (this.buttonlessDfuWithBondSharingUuids != null) {
            intent.putExtra(DfuBaseService.EXTRA_CUSTOM_UUIDS_FOR_BUTTONLESS_DFU_WITH_BOND_SHARING, this.buttonlessDfuWithBondSharingUuids);
        }
        if (Build.VERSION.SDK_INT >= 26 && this.startAsForegroundService) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
        return new DfuServiceController(context);
    }

    private DfuServiceInitiator init(Uri initFileUri, String initFilePath, int initFileResId) {
        if (DfuBaseService.MIME_TYPE_ZIP.equals(this.mimeType)) {
            throw new InvalidParameterException("Init file must be located inside the ZIP");
        }
        this.initFileUri = initFileUri;
        this.initFilePath = initFilePath;
        this.initFileResId = initFileResId;
        return this;
    }

    private DfuServiceInitiator init(Uri fileUri, String filePath, int fileResId, int fileType, String mimeType) {
        this.fileUri = fileUri;
        this.filePath = filePath;
        this.fileResId = fileResId;
        this.fileType = fileType;
        this.mimeType = mimeType;
        if (DfuBaseService.MIME_TYPE_ZIP.equals(mimeType)) {
            this.initFileUri = null;
            this.initFilePath = null;
            this.initFileResId = 0;
        }
        return this;
    }

    public static void createDfuNotificationChannel(Context context, String dfu_channel_name, String dfu_channel_description, boolean showBadge) {
        NotificationChannel channel = new NotificationChannel(DfuBaseService.NOTIFICATION_CHANNEL_DFU, dfu_channel_name, 2);
        channel.setDescription(dfu_channel_description);
        channel.setShowBadge(showBadge);
        channel.setLockscreenVisibility(1);
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
        }
    }

    public static void createDfuNotificationChannel(Context context) {
        createDfuNotificationChannel(context, context.getString(C2834R.string.dfu_channel_name), context.getString(C2834R.string.dfu_channel_description), false);
    }
}
