package id.icapps.savera.capabilities.widgets;

import java.io.Serializable;
import java.util.List;

/* loaded from: classes7.dex */
public class WidgetScreen implements Serializable {
    public static final String EXTRA_WIDGET_SCREEN = "widget_screen";

    /* renamed from: id */
    private String f399id;
    private WidgetLayout layout;
    private List<WidgetPart> parts;

    public WidgetScreen(String id2, WidgetLayout layout, List<WidgetPart> parts) {
        this.f399id = id2;
        this.layout = layout;
        this.parts = parts;
    }

    public String getId() {
        return this.f399id;
    }

    public void setId(String id2) {
        this.f399id = id2;
    }

    public WidgetLayout getLayout() {
        return this.layout;
    }

    public void setLayout(WidgetLayout layout) {
        this.layout = layout;
    }

    public List<WidgetPart> getParts() {
        return this.parts;
    }

    public void setParts(List<WidgetPart> parts) {
        this.parts = parts;
    }
}
