package id.icapps.savera.devices.qhybrid;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.devices.qhybrid.CommuteActionsListAdapter;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class CommuteActionsActivity extends AbstractGBActivity implements CommuteActionsListAdapter.ItemClickListener, DialogInterface.OnClickListener, View.OnClickListener {
    public static final String CONFIG_KEY_Q_ACTIONS = "Q_ACTIONS";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CommuteActionsActivity.class);
    private ItemTouchHelper actionTouchHelper;
    protected final List<String> actionsList = new ArrayList();
    private CommuteActionsListAdapter actionsListAdapter;
    private SharedPreferences sharedPreferences;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_commute_actions);
        this.sharedPreferences = GBApplication.getPrefs().getPreferences();
        findViewById(C1661R.id.actionAddFab).setOnClickListener(this);
        RecyclerView recyclerView = (RecyclerView) findViewById(C1661R.id.actionsListView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.actionsListAdapter = new CommuteActionsListAdapter(this, this.actionsList);
        this.actionsListAdapter.setClickListener(this);
        recyclerView.setAdapter(this.actionsListAdapter);
        refreshActions();
        ItemTouchHelper.Callback actionTouchHelperCallback = new ActionTouchHelperCallback(this.actionsListAdapter);
        this.actionTouchHelper = new ItemTouchHelper(actionTouchHelperCallback);
        this.actionTouchHelper.attachToRecyclerView(recyclerView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshActions() {
        try {
            JSONArray actionArray = new JSONArray(this.sharedPreferences.getString(CONFIG_KEY_Q_ACTIONS, "[]"));
            this.actionsList.clear();
            for (int i = 0; i < actionArray.length(); i++) {
                this.actionsList.add(actionArray.getString(i));
            }
            this.actionsListAdapter.notifyDataSetChanged();
        } catch (JSONException e) {
            LOG.error("Error retrieving commute actions", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putActionItems(List<String> actions) {
        JSONArray array = new JSONArray();
        for (String action : actions) {
            array.put(action);
        }
        this.sharedPreferences.edit().putString(CONFIG_KEY_Q_ACTIONS, array.toString()).apply();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        if (v.getId() == C1661R.id.actionAddFab) {
            EditText input = new EditText(this);
            input.setId(0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -1);
            input.setLayoutParams(lp);
            new MaterialAlertDialogBuilder(this).setView((View) input).setNegativeButton(C1661R.string.fossil_hr_new_action_cancel, (DialogInterface.OnClickListener) null).setPositiveButton(C1661R.string.f362ok, (DialogInterface.OnClickListener) this).setTitle(C1661R.string.fossil_hr_new_action).show();
        }
    }

    @Override // id.icapps.savera.devices.qhybrid.CommuteActionsListAdapter.ItemClickListener
    public void onItemClick(View view, final int position) {
        final EditText input = new EditText(this);
        input.setId(0);
        input.setText(this.actionsListAdapter.getItem(position));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -1);
        input.setLayoutParams(lp);
        new MaterialAlertDialogBuilder(this).setView((View) input).setNegativeButton(C1661R.string.fossil_hr_edit_action_delete, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.CommuteActionsActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                CommuteActionsActivity.this.actionsList.remove(position);
                CommuteActionsActivity.this.putActionItems(CommuteActionsActivity.this.actionsList);
                CommuteActionsActivity.this.refreshActions();
                LocalBroadcastManager.getInstance(CommuteActionsActivity.this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_OVERWRITE_BUTTONS));
            }
        }).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.CommuteActionsActivity.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                CommuteActionsActivity.this.actionsList.set(position, input.getText().toString());
                CommuteActionsActivity.this.putActionItems(CommuteActionsActivity.this.actionsList);
                CommuteActionsActivity.this.refreshActions();
                LocalBroadcastManager.getInstance(CommuteActionsActivity.this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_OVERWRITE_BUTTONS));
            }
        }).setTitle(C1661R.string.fossil_hr_edit_action).show();
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialog, int which) {
        EditText actionEditText = (EditText) ((AlertDialog) dialog).findViewById(0);
        String action = actionEditText.getText().toString();
        try {
            JSONArray actionArray = new JSONArray(this.sharedPreferences.getString(CONFIG_KEY_Q_ACTIONS, "[]"));
            actionArray.put(action);
            this.sharedPreferences.edit().putString(CONFIG_KEY_Q_ACTIONS, actionArray.toString()).apply();
            refreshActions();
            LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_OVERWRITE_BUTTONS));
        } catch (JSONException e) {
            LOG.error("Error adding new commute action", (Throwable) e);
        }
    }

    public void startDragging(RecyclerView.ViewHolder viewHolder) {
        this.actionTouchHelper.startDrag(viewHolder);
    }

    /* loaded from: classes13.dex */
    public class ActionTouchHelperCallback extends ItemTouchHelper.Callback {
        private final CommuteActionsListAdapter actionsListAdapter;

        public ActionTouchHelperCallback(CommuteActionsListAdapter actionsListAdapter) {
            this.actionsListAdapter = actionsListAdapter;
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
            return makeMovementFlags(3, 0);
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public boolean isLongPressDragEnabled() {
            return false;
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder source, RecyclerView.ViewHolder target) {
            this.actionsListAdapter.onItemMove(source.getAdapterPosition(), target.getAdapterPosition());
            CommuteActionsActivity.this.putActionItems(CommuteActionsActivity.this.actionsList);
            return true;
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public void clearView(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
            super.clearView(recyclerView, viewHolder);
            CommuteActionsActivity.this.putActionItems(CommuteActionsActivity.this.actionsList);
            LocalBroadcastManager.getInstance(CommuteActionsActivity.this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_OVERWRITE_BUTTONS));
        }
    }
}
