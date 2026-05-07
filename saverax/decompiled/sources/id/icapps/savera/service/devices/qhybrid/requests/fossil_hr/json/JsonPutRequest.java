package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.json;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest;
import org.json.JSONObject;

/* loaded from: classes17.dex */
public class JsonPutRequest extends FilePutRawRequest {
    public JsonPutRequest(JSONObject object, FossilHRWatchAdapter adapter) {
        this(object.toString(), adapter);
    }

    public JsonPutRequest(String json, FossilHRWatchAdapter adapter) {
        super((short) ((adapter.getJsonIndex() & 255) | 1280), json.getBytes(), adapter);
    }
}
