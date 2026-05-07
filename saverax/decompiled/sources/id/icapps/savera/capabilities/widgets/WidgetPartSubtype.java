package id.icapps.savera.capabilities.widgets;

import java.io.Serializable;

/* loaded from: classes7.dex */
public class WidgetPartSubtype implements Serializable {

    /* renamed from: id */
    private String f398id;
    private String name;

    public WidgetPartSubtype(String id2, String name) {
        this.f398id = id2;
        this.name = name;
    }

    public String getId() {
        return this.f398id;
    }

    public void setId(String id2) {
        this.f398id = id2;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
