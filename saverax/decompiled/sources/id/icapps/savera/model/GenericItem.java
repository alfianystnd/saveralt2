package id.icapps.savera.model;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;
import java.text.Collator;
import p010j$.util.Objects;

/* loaded from: classes15.dex */
public class GenericItem implements ItemWithDetails {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator<GenericItem>() { // from class: id.icapps.savera.model.GenericItem.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GenericItem createFromParcel(Parcel source) {
            GenericItem item = new GenericItem();
            item.setName(source.readString());
            item.setDetails(source.readString());
            item.setIcon(source.readInt());
            return item;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GenericItem[] newArray(int size) {
            return new GenericItem[size];
        }
    };
    private String details;
    private int icon;
    private String name;
    private Bitmap preview;
    private boolean warning = false;

    public GenericItem(String name, String details) {
        this.name = name;
        this.details = details;
    }

    public GenericItem(String name) {
        this.name = name;
    }

    public GenericItem() {
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.name);
        dest.writeString(this.details);
        dest.writeInt(this.icon);
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDetails(String details) {
        if (details == null || details.equals("(Unknown version)")) {
            this.warning = true;
        }
        this.details = details;
    }

    public void setIcon(int icon) {
        this.icon = icon;
    }

    public boolean getWarning() {
        return this.warning;
    }

    public void setWarning(boolean enable) {
        this.warning = enable;
    }

    @Override // id.icapps.savera.model.ItemWithDetails
    public String getName() {
        return this.name;
    }

    @Override // id.icapps.savera.model.ItemWithDetails
    public String getDetails() {
        return this.details;
    }

    @Override // id.icapps.savera.model.ItemWithDetails
    public int getIcon() {
        return this.icon;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public void setPreview(Bitmap preview) {
        this.preview = preview;
    }

    @Override // id.icapps.savera.model.ItemWithDetails
    public Bitmap getPreview() {
        return this.preview;
    }

    @Override // id.icapps.savera.model.ItemWithDetails
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        if (this == o) {
            return true;
        }
        GenericItem that = (GenericItem) o;
        return Objects.equals(this.name, that.name);
    }

    public int hashCode() {
        if (this.name != null) {
            return this.name.hashCode();
        }
        return 0;
    }

    @Override // java.lang.Comparable
    public int compareTo(ItemWithDetails another) {
        if (this.name.equals(another.getName())) {
            return 0;
        }
        if (this.name == null) {
            return 1;
        }
        if (another.getName() == null) {
            return -1;
        }
        return Collator.getInstance().compare(this.name, another.getName());
    }
}
