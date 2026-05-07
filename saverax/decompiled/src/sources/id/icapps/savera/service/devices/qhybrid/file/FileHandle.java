package id.icapps.savera.service.devices.qhybrid.file;

import id.icapps.savera.devices.lefun.commands.NotificationCommand;

/* loaded from: classes9.dex */
public enum FileHandle {
    OTA_FILE(0, 0),
    ACTIVITY_FILE(1, 0),
    HARDWARE_LOG_FILE(2, 0),
    FONT_FILE(3, 0),
    MUSIC_INFO(4, 0),
    UI_CONTROL(5, 0),
    HAND_ACTIONS(6, 0),
    SETTINGS_BUTTONS(6, 0),
    ASSET_BACKGROUND_IMAGES(7, 0),
    ASSET_NOTIFICATION_IMAGES(7, 1),
    ASSET_TRANSLATIONS(7, 2),
    ASSET_REPLY_IMAGES(7, 3),
    CONFIGURATION(8, 0),
    NOTIFICATION_PLAY(9, 0),
    ALARMS(10, 0),
    DEVICE_INFO(11, 0),
    NOTIFICATION_FILTER(12, 0),
    WATCH_PARAMETERS(14, 0),
    LOOK_UP_TABLE(15, 0),
    RATE(16, 0),
    REPLY_MESSAGES(19, 0),
    APP_CODE(21, NotificationCommand.MAX_MESSAGE_LENGTH);

    private int handle;
    private int subHandle;

    FileHandle(int handle, int subHandle) {
        this.handle = handle;
        this.subHandle = subHandle;
    }

    public static FileHandle fromName(String name) {
        for (FileHandle handle : values()) {
            if (handle.toString().equals(name)) {
                return handle;
            }
        }
        return null;
    }

    public static FileHandle fromHandle(short handleBytes) {
        for (FileHandle handle : values()) {
            if (handle.getHandle() == handleBytes) {
                return handle;
            }
        }
        return null;
    }

    public short getHandle() {
        return (short) ((this.handle << 8) | this.subHandle);
    }

    public byte getMinorHandle() {
        return (byte) this.subHandle;
    }

    public byte getMajorHandle() {
        return (byte) this.handle;
    }
}
