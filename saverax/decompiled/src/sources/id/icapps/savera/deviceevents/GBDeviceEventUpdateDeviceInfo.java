package id.icapps.savera.deviceevents;

import id.icapps.savera.model.GenericItem;
import id.icapps.savera.model.ItemWithDetails;

/* loaded from: classes8.dex */
public class GBDeviceEventUpdateDeviceInfo extends GBDeviceEvent {
    public ItemWithDetails item;

    public GBDeviceEventUpdateDeviceInfo(ItemWithDetails item) {
        this.item = item;
    }

    public GBDeviceEventUpdateDeviceInfo(String name, String details) {
        this(new GenericItem(name, details));
    }
}
