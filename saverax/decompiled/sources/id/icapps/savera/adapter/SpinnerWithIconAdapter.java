package id.icapps.savera.adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import java.util.ArrayList;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class SpinnerWithIconAdapter extends ArrayAdapter<SpinnerWithIconItem> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SpinnerWithIconAdapter.class);
    Activity context;
    int groupid;
    LayoutInflater inflater;
    ArrayList<SpinnerWithIconItem> list;

    public SpinnerWithIconAdapter(Activity context, int groupid, int id2, ArrayList<SpinnerWithIconItem> list) {
        super(context, id2, list);
        this.list = list;
        this.inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        this.groupid = groupid;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        View itemView = this.inflater.inflate(this.groupid, parent, false);
        ImageView imageView = (ImageView) itemView.findViewById(C1661R.id.spinner_item_icon);
        imageView.setImageResource(this.list.get(position).getImageId());
        TextView textView = (TextView) itemView.findViewById(C1661R.id.spinner_item_text);
        textView.setText(this.list.get(position).getText());
        return itemView;
    }

    @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return getView(position, convertView, parent);
    }

    public int getItemPositionForSelection(SpinnerWithIconItem item) {
        if (item == null) {
            return -1;
        }
        int index = 0;
        Iterator<SpinnerWithIconItem> it = this.list.iterator();
        while (it.hasNext()) {
            SpinnerWithIconItem listItem = it.next();
            if (listItem.f393id.equals(item.f393id)) {
                return index;
            }
            index++;
        }
        return -1;
    }
}
