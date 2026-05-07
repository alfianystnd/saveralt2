package id.icapps.savera.activities.widgets;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.timepicker.TimeModel;
import id.icapps.savera.R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.capabilities.widgets.WidgetLayout;
import id.icapps.savera.capabilities.widgets.WidgetManager;
import id.icapps.savera.capabilities.widgets.WidgetPart;
import id.icapps.savera.capabilities.widgets.WidgetScreen;
import id.icapps.savera.capabilities.widgets.WidgetType;
import id.icapps.savera.impl.GBDevice;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class WidgetScreensListActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WidgetScreensListActivity.class);
    private final ActivityResultCallback<ActivityResult> configureWidgetCallback = new ActivityResultCallback() { // from class: id.icapps.savera.activities.widgets.WidgetScreensListActivity$$ExternalSyntheticLambda2
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            WidgetScreensListActivity.this.m640x207a608f((ActivityResult) obj);
        }
    };
    private ActivityResultLauncher<Intent> configureWidgetScreenLauncher;
    private GBDevice gbDevice;
    private WidgetScreenListAdapter mGBWidgetScreenListAdapter;
    private WidgetManager widgetManager;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-activities-widgets-WidgetScreensListActivity, reason: not valid java name */
    public /* synthetic */ void m640x207a608f(ActivityResult result) {
        if (result.getResultCode() == -1) {
            updateWidgetScreensFromManager();
            sendWidgetsToDevice();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_widget_screens_list);
        this.gbDevice = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        if (this.gbDevice == null) {
            LOG.error("gbDevice must not be null");
            finish();
            return;
        }
        this.widgetManager = this.gbDevice.getDeviceCoordinator().getWidgetManager(this.gbDevice);
        if (this.widgetManager == null) {
            LOG.error("widgetManager must not be null");
            finish();
            return;
        }
        this.configureWidgetScreenLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this.configureWidgetCallback);
        this.mGBWidgetScreenListAdapter = new WidgetScreenListAdapter(this);
        RecyclerView widgetsRecyclerView = (RecyclerView) findViewById(R.id.widget_screens_list);
        widgetsRecyclerView.setHasFixedSize(true);
        widgetsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        widgetsRecyclerView.setAdapter(this.mGBWidgetScreenListAdapter);
        updateWidgetScreensFromManager();
        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreensListActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetScreensListActivity.this.m641x770831c6(view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$2$id-icapps-savera-activities-widgets-WidgetScreensListActivity, reason: not valid java name */
    public /* synthetic */ void m641x770831c6(View v) {
        int deviceSlots = this.widgetManager.getMaxScreens();
        if (this.mGBWidgetScreenListAdapter.getItemCount() >= deviceSlots) {
            new MaterialAlertDialogBuilder(v.getContext()).setTitle(R.string.reminder_no_free_slots_title).setMessage((CharSequence) getBaseContext().getString(R.string.widget_screen_no_free_slots_description, String.format(Locale.getDefault(), TimeModel.NUMBER_FORMAT, Integer.valueOf(deviceSlots)))).setIcon(R.drawable.ic_warning).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreensListActivity$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    WidgetScreensListActivity.lambda$onCreate$1(dialogInterface, i);
                }
            }).show();
            return;
        }
        WidgetLayout defaultLayout = this.widgetManager.getSupportedWidgetLayouts().get(0);
        ArrayList<WidgetPart> defaultParts = new ArrayList<>();
        for (WidgetType widgetType : defaultLayout.getWidgetTypes()) {
            defaultParts.add(new WidgetPart(null, "", widgetType));
        }
        WidgetScreen widgetScreen = new WidgetScreen(null, defaultLayout, defaultParts);
        configureWidgetScreen(widgetScreen);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$onCreate$1(DialogInterface dialog, int whichButton) {
    }

    private void updateWidgetScreensFromManager() {
        List<WidgetScreen> widgetScreens = this.widgetManager.getWidgetScreens();
        this.mGBWidgetScreenListAdapter.setWidgetScreenList(widgetScreens);
        this.mGBWidgetScreenListAdapter.notifyDataSetChanged();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void configureWidgetScreen(WidgetScreen widgetScreen) {
        Intent startIntent = new Intent(getApplicationContext(), (Class<?>) WidgetScreenDetailsActivity.class);
        startIntent.putExtra(GBDevice.EXTRA_DEVICE, this.gbDevice);
        startIntent.putExtra(WidgetScreen.EXTRA_WIDGET_SCREEN, widgetScreen);
        this.configureWidgetScreenLauncher.launch(startIntent);
    }

    public void deleteWidgetScreen(WidgetScreen widgetScreen) {
        if (this.mGBWidgetScreenListAdapter.getItemCount() - 1 < this.widgetManager.getMinScreens()) {
            new MaterialAlertDialogBuilder(this).setTitle(R.string.widget_screen_delete_confirm_title).setMessage((CharSequence) getString(R.string.widget_screen_min_screens, new Object[]{String.format(Locale.getDefault(), TimeModel.NUMBER_FORMAT, Integer.valueOf(this.widgetManager.getMinScreens()))})).setIcon(R.drawable.ic_warning).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreensListActivity$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    WidgetScreensListActivity.lambda$deleteWidgetScreen$3(dialogInterface, i);
                }
            }).show();
            return;
        }
        this.widgetManager.deleteScreen(widgetScreen);
        updateWidgetScreensFromManager();
        sendWidgetsToDevice();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$deleteWidgetScreen$3(DialogInterface dialog, int whichButton) {
    }

    private void sendWidgetsToDevice() {
        if (this.gbDevice.isInitialized()) {
            this.widgetManager.sendToDevice();
        }
    }
}
