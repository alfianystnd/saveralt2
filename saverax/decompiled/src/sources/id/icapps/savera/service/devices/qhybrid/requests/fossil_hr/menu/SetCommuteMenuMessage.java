package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.menu;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.json.JsonPutRequest;
import id.icapps.savera.util.GB;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes7.dex */
public class SetCommuteMenuMessage extends JsonPutRequest {
    public SetCommuteMenuMessage(String message, boolean finished, FossilHRWatchAdapter adapter) {
        super(createObject(message, finished), adapter);
    }

    private static JSONObject createObject(String message, boolean finished) {
        try {
            return new JSONObject().put("push", new JSONObject().put("set", new JSONObject().put("commuteApp._.config.commute_info", new JSONObject().put(GB.DISPLAY_MESSAGE_MESSAGE, message).put("type", finished ? "end" : "in_progress"))));
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }
}
