package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image;

import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.AssetFile;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes6.dex */
public class AssetImage extends AssetFile {
    private int angle;
    private int distance;
    private int indexZ;

    /* JADX INFO: Access modifiers changed from: protected */
    public AssetImage(byte[] fileData, int angle, int distance, int indexZ) {
        super(fileData);
        this.angle = angle;
        this.distance = distance;
        this.indexZ = indexZ;
    }

    protected AssetImage(byte[] fileData, String fileName, int angle, int distance, int indexZ) {
        super(fileName, fileData);
        this.angle = angle;
        this.distance = distance;
        this.indexZ = indexZ;
    }

    public String toString() {
        return toJsonObject().toString();
    }

    public JSONObject toJsonObject() {
        try {
            return new JSONObject().put("image_name", getFileName()).put("pos", new JSONObject().put("angle", this.angle).put(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, this.distance).put("z_index", this.indexZ));
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int getAngle() {
        return this.angle;
    }

    public void setAngle(int angle) {
        this.angle = angle;
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public int getIndexZ() {
        return this.indexZ;
    }

    public void setIndexZ(int indexZ) {
        this.indexZ = indexZ;
    }
}
