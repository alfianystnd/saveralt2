package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.theme;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.json.JsonPutRequest;
import id.icapps.savera.util.C2505GB;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes7.dex */
public class SelectedThemePutRequest extends JsonPutRequest {
    public SelectedThemePutRequest(FossilHRWatchAdapter adapter, String themeName) {
        super(createObject(themeName), adapter);
    }

    private static JSONObject createObject(String themeName) {
        try {
            return new JSONObject().put("push", new JSONObject().put("set", new JSONObject().put("themeApp._.config.selected_theme", themeName)));
        } catch (JSONException e) {
            C2505GB.toast("error creating json", 1, 3, e);
            return null;
        }
    }
}
