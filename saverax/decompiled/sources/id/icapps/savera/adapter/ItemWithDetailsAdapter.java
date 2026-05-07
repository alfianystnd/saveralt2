package id.icapps.savera.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import id.icapps.savera.model.ItemWithDetails;
import java.util.List;

/* loaded from: classes17.dex */
public class ItemWithDetailsAdapter extends AbstractItemAdapter<ItemWithDetails> {
    public ItemWithDetailsAdapter(Context context, List<ItemWithDetails> items) {
        super(context, items);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.adapter.AbstractItemAdapter
    public String getName(ItemWithDetails item) {
        return item.getName();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.adapter.AbstractItemAdapter
    public String getDetails(ItemWithDetails item) {
        return item.getDetails();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.adapter.AbstractItemAdapter
    public int getIcon(ItemWithDetails item) {
        return item.getIcon();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.adapter.AbstractItemAdapter
    public Bitmap getPreview(ItemWithDetails item) {
        return item.getPreview();
    }
}
