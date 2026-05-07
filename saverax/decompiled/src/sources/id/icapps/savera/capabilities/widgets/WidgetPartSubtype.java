package id.icapps.savera.capabilities.widgets;

import java.io.Serializable;

/* loaded from: classes7.dex */
public class WidgetPartSubtype implements Serializable {

    /* renamed from: id, reason: collision with root package name */
    private String f26id;
    private String name;

    public WidgetPartSubtype(String id2, String name) {
        this.f26id = id2;
        this.name = name;
    }

    public String getId() {
        return this.f26id;
    }

    public void setId(String id2) {
        this.f26id = id2;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
