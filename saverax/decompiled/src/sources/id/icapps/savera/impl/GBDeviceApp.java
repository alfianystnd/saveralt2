package id.icapps.savera.impl;

import android.graphics.Bitmap;
import cyanogenmod.app.ProfileManager;
import de.cketti.library.changelog.ChangeLog;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes6.dex */
public class GBDeviceApp {
    private final boolean configurable;
    private final String creator;
    private final boolean inCache;
    private boolean isOnDevice;
    private boolean isUpToDate;
    private final String name;
    private final Bitmap previewImage;
    private final Type type;
    private final UUID uuid;
    private final String version;

    /* loaded from: classes6.dex */
    public enum Type {
        UNKNOWN,
        WATCHFACE,
        WATCHFACE_SYSTEM,
        APP_GENERIC,
        APP_ACTIVITYTRACKER,
        APP_SYSTEM
    }

    public GBDeviceApp(UUID uuid, String name, String creator, String version, Type type, Bitmap previewImage) {
        this.isUpToDate = true;
        this.uuid = uuid;
        this.name = name;
        this.creator = creator;
        this.version = version;
        this.type = type;
        this.previewImage = previewImage;
        this.inCache = false;
        this.configurable = false;
        this.isOnDevice = false;
    }

    public GBDeviceApp(UUID uuid, String name, String creator, String version, Type type) {
        this.isUpToDate = true;
        this.uuid = uuid;
        this.name = name;
        this.creator = creator;
        this.version = version;
        this.type = type;
        this.previewImage = null;
        this.inCache = false;
        this.configurable = false;
        this.isOnDevice = false;
    }

    public GBDeviceApp(JSONObject json, boolean configurable, Bitmap previewImage) {
        this.isUpToDate = true;
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000000");
        String name = "";
        String creator = "";
        String version = "";
        Type type = Type.UNKNOWN;
        try {
            uuid = UUID.fromString(json.getString(ProfileManager.EXTRA_PROFILE_UUID));
            name = json.getString("name");
            creator = json.getString("creator");
            version = json.getString(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION);
            type = Type.valueOf(json.getString("type"));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        this.uuid = uuid;
        this.name = name;
        this.creator = creator;
        this.version = version;
        this.type = type;
        this.previewImage = previewImage;
        this.inCache = true;
        this.configurable = configurable;
    }

    public void setOnDevice(boolean isOnDevice) {
        this.isOnDevice = isOnDevice;
    }

    public boolean isInCache() {
        return this.inCache;
    }

    public boolean isOnDevice() {
        return this.isOnDevice;
    }

    public String getName() {
        return this.name;
    }

    public String getCreator() {
        return this.creator;
    }

    public String getVersion() {
        return this.version;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public Type getType() {
        return this.type;
    }

    public Bitmap getPreviewImage() {
        return this.previewImage;
    }

    public JSONObject getJSON() {
        JSONObject json = new JSONObject();
        try {
            json.put(ProfileManager.EXTRA_PROFILE_UUID, this.uuid.toString());
            json.put("name", this.name);
            json.put("creator", this.creator);
            json.put(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION, this.version);
            json.put("type", this.type.name());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return json;
    }

    public boolean isConfigurable() {
        return this.configurable;
    }

    public void setUpToDate(boolean isUpToDate) {
        this.isUpToDate = isUpToDate;
    }

    public boolean isUpToDate() {
        return this.isUpToDate;
    }
}
