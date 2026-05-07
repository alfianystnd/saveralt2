package id.icapps.savera.activities.widgets;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.R;
import id.icapps.savera.capabilities.widgets.WidgetPart;
import id.icapps.savera.capabilities.widgets.WidgetScreen;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes4.dex */
public class WidgetScreenListAdapter extends RecyclerView.Adapter<ViewHolder> {
    private final Context mContext;
    private ArrayList<WidgetScreen> widgetScreenList;

    public WidgetScreenListAdapter(Context context) {
        this.mContext = context;
    }

    public void setWidgetScreenList(List<WidgetScreen> widgetScreens) {
        this.widgetScreenList = new ArrayList<>(widgetScreens);
    }

    public ArrayList<WidgetScreen> getWidgetScreenList() {
        return this.widgetScreenList;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_widget_screen, parent, false);
        return new ViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        final WidgetScreen widgetScreen = this.widgetScreenList.get(position);
        holder.container.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenListAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetScreenListAdapter.this.m637x6591e967(widgetScreen, view);
            }
        });
        holder.container.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenListAdapter$$ExternalSyntheticLambda1
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return WidgetScreenListAdapter.this.m639xda7d2a69(widgetScreen, view);
            }
        });
        holder.widgetScreenName.setText(this.mContext.getString(R.string.widget_screen_x, widgetScreen.getId()));
        List<String> widgetNames = new ArrayList<>();
        for (WidgetPart part : widgetScreen.getParts()) {
            if (part.getId() != null) {
                widgetNames.add(part.getFullName());
            }
        }
        if (!widgetNames.isEmpty()) {
            holder.widgetScreenDescription.setText(TextUtils.join(", ", widgetNames));
        } else {
            holder.widgetScreenDescription.setText(R.string.unknown);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$0$id-icapps-savera-activities-widgets-WidgetScreenListAdapter, reason: not valid java name */
    public /* synthetic */ void m637x6591e967(WidgetScreen widgetScreen, View v) {
        ((WidgetScreensListActivity) this.mContext).configureWidgetScreen(widgetScreen);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$2$id-icapps-savera-activities-widgets-WidgetScreenListAdapter, reason: not valid java name */
    public /* synthetic */ boolean m639xda7d2a69(final WidgetScreen widgetScreen, View v) {
        new MaterialAlertDialogBuilder(v.getContext()).setTitle(R.string.widget_screen_delete_confirm_title).setMessage((CharSequence) this.mContext.getString(R.string.widget_screen_delete_confirm_description, this.mContext.getString(R.string.widget_screen_x, widgetScreen.getId()))).setIcon(R.drawable.ic_warning).setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenListAdapter$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WidgetScreenListAdapter.this.m638x200789e8(widgetScreen, dialogInterface, i);
            }
        }).setNegativeButton(android.R.string.no, (DialogInterface.OnClickListener) null).show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$1$id-icapps-savera-activities-widgets-WidgetScreenListAdapter, reason: not valid java name */
    public /* synthetic */ void m638x200789e8(WidgetScreen widgetScreen, DialogInterface dialog, int whichButton) {
        ((WidgetScreensListActivity) this.mContext).deleteWidgetScreen(widgetScreen);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.widgetScreenList.size();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes4.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView container;
        final TextView widgetScreenDescription;
        final TextView widgetScreenName;

        ViewHolder(View view) {
            super(view);
            this.container = (MaterialCardView) view.findViewById(R.id.card_widget_screen);
            this.widgetScreenName = (TextView) view.findViewById(R.id.widget_screen_name);
            this.widgetScreenDescription = (TextView) view.findViewById(R.id.widget_screen_description);
        }
    }
}
