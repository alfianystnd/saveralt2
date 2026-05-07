package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.buttons;

import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes13.dex */
public class ButtonConfiguration {
    private String action;
    private String triggerEvent;

    public ButtonConfiguration(String triggerEvent, String action) {
        this.triggerEvent = triggerEvent;
        this.action = action;
    }

    public String getAction() {
        return this.action;
    }

    public JSONObject toJsonObject() {
        try {
            return new JSONObject().put("button_evt", this.triggerEvent).put("name", this.action);
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }
}
