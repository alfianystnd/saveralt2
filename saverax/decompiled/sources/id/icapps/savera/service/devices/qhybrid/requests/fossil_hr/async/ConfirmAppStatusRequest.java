package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.async;

import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.json.JsonPutRequest;
import id.icapps.savera.util.C2505GB;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class ConfirmAppStatusRequest extends JsonPutRequest {
    public ConfirmAppStatusRequest(int requestId, FossilHRWatchAdapter adapter) {
        super(createResponseObject(requestId), adapter);
    }

    private static JSONObject createResponseObject(int requestId) {
        try {
            return new JSONObject().put("res", new JSONObject().put(PackageConfigHelper.DB_ID, requestId).put("set", new JSONObject().put("master._.config.app_status", new JSONObject().put(C2505GB.DISPLAY_MESSAGE_MESSAGE, "").put("type", "success"))));
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }
}
