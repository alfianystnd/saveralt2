package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.miband.MiBandConst;
import java.io.Serializable;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes15.dex */
public class Widget implements Serializable {
    private int angle;
    private int distance;
    private String fontColor;
    private WidgetType widgetType;

    public Widget(WidgetType type, int angle, int distance, String fontColor) {
        this.widgetType = type;
        this.angle = angle;
        this.distance = distance;
        this.fontColor = fontColor;
    }

    public WidgetType getWidgetType() {
        return this.widgetType;
    }

    public int getAngle() {
        return this.angle;
    }

    public int getDistance() {
        return this.distance;
    }

    public void setAngle(int angle) {
        this.angle = angle;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public String toString() {
        return toJson().toString();
    }

    public JSONObject toJson() {
        JSONObject object = new JSONObject();
        try {
            String type = this.widgetType == null ? "Custom widget" : this.widgetType.getIdentifier();
            object.put("name", type).put("pos", new JSONObject().put("angle", this.angle).put(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, this.distance)).put("data", new JSONObject()).put("theme", new JSONObject().put("font_color", this.fontColor));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return object;
    }

    /* loaded from: classes15.dex */
    public enum WidgetType {
        HEART_RATE("hrSSE", C1661R.string.hr_widget_heart_rate),
        STEPS("stepsSSE", C1661R.string.hr_widget_steps),
        DATE("dateSSE", C1661R.string.hr_widget_date),
        ACTIVE_MINUTES("activeMinutesSSE", C1661R.string.hr_widget_active_minutes),
        CALORIES("caloriesSSE", C1661R.string.hr_widget_calories),
        BATTERY("batterySSE", C1661R.string.hr_widget_battery),
        WEATHER("weatherSSE", C1661R.string.hr_widget_weather),
        LAST_NOTIFICATION("last_notification", C1661R.string.hr_widget_last_notification, true),
        NOTHING(null, C1661R.string.hr_widget_nothing);

        private boolean custom;
        private String identifier;
        private int stringResource;

        WidgetType(String identifier, int stringResource) {
            this.identifier = identifier;
            this.stringResource = stringResource;
            this.custom = false;
        }

        WidgetType(String identifier, int stringResource, boolean custom) {
            this.identifier = identifier;
            this.stringResource = stringResource;
            this.custom = custom;
        }

        public static WidgetType fromJsonIdentifier(String jsonIdentifier) {
            for (WidgetType type : values()) {
                if (type.getIdentifier() != null && type.getIdentifier().equals(jsonIdentifier)) {
                    return type;
                }
            }
            return null;
        }

        public int getStringResource() {
            return this.stringResource;
        }

        public String getIdentifier() {
            return this.identifier;
        }

        public boolean isCustom() {
            return this.custom;
        }
    }
}
