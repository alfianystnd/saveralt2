package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget;

import id.icapps.savera.C1661R;
import java.io.Serializable;

/* loaded from: classes15.dex */
public class CustomWidgetElement implements Serializable {
    public static final int X_CENTER = 38;
    public static final int Y_LOWER_HALF = 50;
    public static final int Y_UPPER_HALF = 25;

    /* renamed from: id */
    private String f702id;
    private String value;
    private WidgetElementType widgetElementType;

    /* renamed from: x */
    private int f703x;

    /* renamed from: y */
    private int f704y;

    /* loaded from: classes15.dex */
    public enum WidgetElementType {
        TYPE_TEXT(C1661R.id.qhybrid_widget_elements_type_text, "text"),
        TYPE_IMAGE(0, "image"),
        TYPE_BACKGROUND(C1661R.id.qhybrid_widget_elements_type_background, "background");

        private String jsonIdentifier;
        private int radioButtonResource;

        WidgetElementType(int radioButtonResource, String jsonIdentifier) {
            this.radioButtonResource = radioButtonResource;
            this.jsonIdentifier = jsonIdentifier;
        }

        public int getRadioButtonResource() {
            return this.radioButtonResource;
        }

        public String getJsonIdentifier() {
            return this.jsonIdentifier;
        }

        public static WidgetElementType fromRadioButtonRessource(int radioButtonResource) {
            for (WidgetElementType type : values()) {
                if (type.getRadioButtonResource() == radioButtonResource) {
                    return type;
                }
            }
            return null;
        }
    }

    public void setWidgetElementType(WidgetElementType widgetElementType) {
        this.widgetElementType = widgetElementType;
    }

    public void setId(String id2) {
        this.f702id = id2;
    }

    public void setX(int x) {
        this.f703x = x;
    }

    public void setY(int y) {
        this.f704y = y;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public CustomWidgetElement(WidgetElementType widgetElementType, String id2, String value, int x, int y) {
        this.widgetElementType = widgetElementType;
        this.f702id = id2;
        this.value = value;
        this.f703x = x;
        this.f704y = y;
    }

    public int getX() {
        return this.f703x;
    }

    public int getY() {
        return this.f704y;
    }

    public WidgetElementType getWidgetElementType() {
        return this.widgetElementType;
    }

    public String getId() {
        return this.f702id;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
