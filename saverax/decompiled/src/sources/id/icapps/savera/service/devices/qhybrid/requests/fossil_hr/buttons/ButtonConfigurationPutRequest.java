package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.buttons;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.json.JsonPutRequest;
import id.icapps.savera.util.GB;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes13.dex */
public class ButtonConfigurationPutRequest extends JsonPutRequest {
    public ButtonConfigurationPutRequest(ButtonConfiguration[] buttonConfigurations, FossilHRWatchAdapter adapter) {
        super(createObject(buttonConfigurations), adapter);
    }

    private static JSONObject createObject(ButtonConfiguration[] buttonConfigurations) {
        try {
            JSONArray configuration = new JSONArray();
            for (ButtonConfiguration buttonConfiguration : buttonConfigurations) {
                configuration.put(buttonConfiguration.toJsonObject());
            }
            return new JSONObject().put("push", new JSONObject().put("set", new JSONObject().put("master._.config.buttons", configuration)));
        } catch (JSONException e) {
            GB.toast("error creating json", 1, 3, e);
            return null;
        }
    }
}
