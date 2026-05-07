package id.icapps.savera.capabilities.widgets;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* loaded from: classes7.dex */
public class WidgetPart implements Serializable {

    /* renamed from: id, reason: collision with root package name */
    private String f25id;
    private String name;
    private WidgetPartSubtype subtype;
    private final List<WidgetPartSubtype> supportedSubtypes = new ArrayList();
    private WidgetType type;

    public WidgetPart(String id2, String name, WidgetType type) {
        this.f25id = id2;
        this.name = name;
        this.type = type;
    }

    public String getId() {
        return this.f25id;
    }

    public void setId(String id2) {
        this.f25id = id2;
    }

    public String getName() {
        return this.name;
    }

    public String getFullName() {
        return this.subtype != null ? String.format(Locale.ROOT, "%s (%s)", this.name, this.subtype.getName()) : this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public WidgetType getType() {
        return this.type;
    }

    public void setType(WidgetType type) {
        this.type = type;
    }

    public WidgetPartSubtype getSubtype() {
        return this.subtype;
    }

    public void setSubtype(WidgetPartSubtype subtype) {
        this.subtype = subtype;
    }

    public List<WidgetPartSubtype> getSupportedSubtypes() {
        return this.supportedSubtypes;
    }
}
