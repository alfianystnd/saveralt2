package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.commute;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.json.JsonPutRequest;
import id.icapps.savera.util.GB;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes4.dex */
public class CommuteConfigPutRequest extends JsonPutRequest {
    public CommuteConfigPutRequest(String[] menuItems, FossilHRWatchAdapter adapter) {
        super(createObject(menuItems), adapter);
    }

    private static JSONObject createObject(String[] menuItems) {
        try {
            return new JSONObject().put("push", new JSONObject().put("set", new JSONObject().put("commuteApp._.config.destinations", new JSONArray(menuItems))));
        } catch (JSONException e) {
            GB.toast("error creating json", 1, 3, e);
            return null;
        }
    }
}
