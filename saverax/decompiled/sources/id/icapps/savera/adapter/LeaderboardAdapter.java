package id.icapps.savera.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.android.material.timepicker.TimeModel;
import id.icapps.savera.C1661R;
import id.icapps.savera.model.LeaderboardItem;
import java.util.List;

/* loaded from: classes17.dex */
public class LeaderboardAdapter extends ArrayAdapter<LeaderboardItem> {
    private final Context context;
    private List<LeaderboardItem> leaderboardItems;

    public LeaderboardAdapter(Context context, List<LeaderboardItem> items) {
        super(context, 0, items);
        this.context = context;
        this.leaderboardItems = items;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View view, ViewGroup parent) {
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(C1661R.layout.my_leaderboard_item, parent, false);
        }
        LeaderboardItem item = this.leaderboardItems.get(position);
        TextView textRank = (TextView) view.findViewById(C1661R.id.textRank);
        ImageView imgProfile = (ImageView) view.findViewById(C1661R.id.imgProfile);
        TextView textName = (TextView) view.findViewById(C1661R.id.textName);
        TextView textPosition = (TextView) view.findViewById(C1661R.id.textPosition);
        TextView textAverage = (TextView) view.findViewById(C1661R.id.textAverage);
        TextView textDays = (TextView) view.findViewById(C1661R.id.textDays);
        textRank.setText(String.format(TimeModel.NUMBER_FORMAT, Integer.valueOf(item.getRank())));
        imgProfile.setImageResource(item.getPhoto());
        textName.setText(item.getName());
        textPosition.setText(item.getPosition());
        textAverage.setText(item.getAverageSleep());
        textDays.setText(item.getDays());
        return view;
    }
}
