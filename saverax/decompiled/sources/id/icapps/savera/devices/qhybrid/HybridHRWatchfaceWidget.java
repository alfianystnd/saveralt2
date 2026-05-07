package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import id.icapps.savera.C1661R;
import id.icapps.savera.util.BitmapUtil;
import java.io.IOException;
import java.io.Serializable;
import java.util.LinkedHashMap;
import org.json.JSONObject;

/* loaded from: classes13.dex */
public class HybridHRWatchfaceWidget implements Serializable {
    private String background = "";
    private int color;
    private String extraConfigJSON;
    private int height;
    private int posX;
    private int posY;
    private String widgetType;
    private int width;
    public static int COLOR_WHITE = 0;
    public static int COLOR_BLACK = 1;
    static HybridHRWidgetPosition[] defaultPositions = {new HybridHRWidgetPosition(120, 58, C1661R.string.watchface_dialog_widget_preset_top), new HybridHRWidgetPosition(182, 120, C1661R.string.watchface_dialog_widget_preset_right), new HybridHRWidgetPosition(120, 182, C1661R.string.watchface_dialog_widget_preset_bottom), new HybridHRWidgetPosition(58, 120, C1661R.string.watchface_dialog_widget_preset_left)};

    public HybridHRWatchfaceWidget(String widgetType, int posX, int posY, int width, int height, int color, JSONObject extraConfig) {
        this.widgetType = widgetType;
        this.posX = posX;
        this.posY = posY;
        this.width = width;
        this.height = height;
        this.color = color;
        try {
            this.extraConfigJSON = extraConfig.toString();
        } catch (Exception e) {
            this.extraConfigJSON = "{}";
        }
    }

    public static LinkedHashMap<String, String> getAvailableWidgetTypes(Context context) {
        LinkedHashMap<String, String> widgetTypes = new LinkedHashMap<>();
        widgetTypes.put("widgetDate", context.getString(C1661R.string.watchface_widget_type_date));
        widgetTypes.put("widgetWeather", context.getString(C1661R.string.watchface_widget_type_weather));
        widgetTypes.put("widgetSteps", context.getString(C1661R.string.watchface_widget_type_steps));
        widgetTypes.put("widgetHR", context.getString(C1661R.string.watchface_widget_type_heart_rate));
        widgetTypes.put("widgetBattery", context.getString(C1661R.string.watchface_widget_type_battery));
        widgetTypes.put("widgetCalories", context.getString(C1661R.string.watchface_widget_type_calories));
        widgetTypes.put("widget2ndTZ", context.getString(C1661R.string.watchface_widget_type_2nd_tz));
        widgetTypes.put("widgetActiveMins", context.getString(C1661R.string.watchface_widget_type_active_mins));
        widgetTypes.put("widgetChanceOfRain", context.getString(C1661R.string.watchface_widget_type_chance_rain));
        widgetTypes.put("widgetUV", context.getString(C1661R.string.watchface_widget_type_uv_index));
        widgetTypes.put("widgetCustom", context.getString(C1661R.string.watchface_widget_type_custom));
        return widgetTypes;
    }

    public void setWidgetType(String widgetType) {
        this.widgetType = widgetType;
    }

    public String getWidgetType() {
        return this.widgetType;
    }

    public Bitmap getPreviewImage(Context context) throws IOException {
        Bitmap preview = BitmapFactory.decodeStream(context.getAssets().open("fossil_hr/" + this.widgetType + "_preview.png"));
        if (getBackground() != "") {
            try {
                Bitmap background = BitmapFactory.decodeStream(context.getAssets().open("fossil_hr/" + getBackground() + ".png"));
                preview = BitmapUtil.overlay(background, preview);
            } catch (Exception e) {
            }
        }
        if (this.color == COLOR_WHITE) {
            return preview;
        }
        return BitmapUtil.invertBitmapColors(preview);
    }

    public int getPosX() {
        return this.posX;
    }

    public int getPosY() {
        return this.posY;
    }

    public void setPosX(int posX) {
        this.posX = posX;
    }

    public void setPosY(int posY) {
        this.posY = posY;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public String getBackground() {
        return this.background;
    }

    public void setBackground(String background) {
        this.background = background;
    }

    public int getExtraConfigInt(String name, int fallback) {
        try {
            return new JSONObject(this.extraConfigJSON).optInt(name, fallback);
        } catch (Exception e) {
            return fallback;
        }
    }

    public String getExtraConfigString(String name, String fallback) {
        try {
            return new JSONObject(this.extraConfigJSON).optString(name, fallback);
        } catch (Exception e) {
            return fallback;
        }
    }

    public Boolean getExtraConfigBoolean(String name, Boolean fallback) {
        try {
            return Boolean.valueOf(new JSONObject(this.extraConfigJSON).optBoolean(name, fallback.booleanValue()));
        } catch (Exception e) {
            return fallback;
        }
    }

    public void setExtraConfigInt(String name, int value) {
        JSONObject extraConfig;
        try {
            extraConfig = new JSONObject(this.extraConfigJSON);
        } catch (Exception e) {
            extraConfig = new JSONObject();
        }
        try {
            extraConfig.put(name, value);
            this.extraConfigJSON = extraConfig.toString();
        } catch (Exception e2) {
        }
    }

    public void setExtraConfigString(String name, String value) {
        JSONObject extraConfig;
        try {
            extraConfig = new JSONObject(this.extraConfigJSON);
        } catch (Exception e) {
            extraConfig = new JSONObject();
        }
        try {
            extraConfig.put(name, value);
            this.extraConfigJSON = extraConfig.toString();
        } catch (Exception e2) {
        }
    }

    public void setExtraConfigBoolean(String name, Boolean value) {
        JSONObject extraConfig;
        try {
            extraConfig = new JSONObject(this.extraConfigJSON);
        } catch (Exception e) {
            extraConfig = new JSONObject();
        }
        try {
            extraConfig.put(name, value);
            this.extraConfigJSON = extraConfig.toString();
        } catch (Exception e2) {
        }
    }
}
