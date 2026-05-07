package id.icapps.savera.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.app.NavUtils;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.adapter.ItemWithDetailsAdapter;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.model.ItemWithDetails;
import id.icapps.savera.util.GB;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class FwAppInstallerActivity extends AbstractGBActivity implements InstallActivity {
    private static final String ITEM_DETAILS = "details";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FwAppInstallerActivity.class);
    private ItemWithDetailsAdapter detailsAdapter;
    private ListView detailsListView;
    private GBDevice device;
    private TextView fwAppInstallTextView;
    private Button installButton;
    private InstallHandler installHandler;
    private ItemWithDetailsAdapter itemAdapter;
    private ListView itemListView;
    private boolean mayConnect;
    private ImageView previewImage;
    private ProgressBar progressBar;
    private TextView progressText;
    private Uri uri;
    private final List<ItemWithDetails> items = new ArrayList();
    private ArrayList<ItemWithDetails> details = new ArrayList<>();
    private final BroadcastReceiver receiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.FwAppInstallerActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (GBDevice.ACTION_DEVICE_CHANGED.equals(action)) {
                GBDevice changedDevice = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                if (changedDevice != null && changedDevice.equals(FwAppInstallerActivity.this.device)) {
                    FwAppInstallerActivity.this.refreshBusyState(FwAppInstallerActivity.this.device);
                    if (FwAppInstallerActivity.this.device.isInitialized()) {
                        FwAppInstallerActivity.this.validateInstallation();
                        return;
                    }
                    FwAppInstallerActivity.this.setInstallEnabled(false);
                    if (FwAppInstallerActivity.this.mayConnect) {
                        GB.toast(FwAppInstallerActivity.this, FwAppInstallerActivity.this.getString(R.string.connecting), 0, 1);
                        FwAppInstallerActivity.this.connect();
                        return;
                    } else {
                        FwAppInstallerActivity.this.setInfoText(FwAppInstallerActivity.this.getString(R.string.fwappinstaller_connection_state, new Object[]{FwAppInstallerActivity.this.device.getStateString(context)}));
                        return;
                    }
                }
                return;
            }
            if (GB.ACTION_SET_PROGRESS_BAR.equals(action)) {
                if (intent.hasExtra(GB.PROGRESS_BAR_INDETERMINATE)) {
                    FwAppInstallerActivity.this.setProgressIndeterminate(intent.getBooleanExtra(GB.PROGRESS_BAR_INDETERMINATE, false));
                }
                if (intent.hasExtra("progress")) {
                    FwAppInstallerActivity.this.setProgressIndeterminate(false);
                    FwAppInstallerActivity.this.setProgressBar(intent.getIntExtra("progress", 0));
                    return;
                }
                return;
            }
            if (GB.ACTION_SET_PROGRESS_TEXT.equals(action)) {
                if (intent.hasExtra(GB.DISPLAY_MESSAGE_MESSAGE)) {
                    FwAppInstallerActivity.this.setProgressText(intent.getStringExtra(GB.DISPLAY_MESSAGE_MESSAGE));
                }
            } else if (GB.ACTION_SET_INFO_TEXT.equals(action)) {
                if (intent.hasExtra(GB.DISPLAY_MESSAGE_MESSAGE)) {
                    FwAppInstallerActivity.this.setInfoText(intent.getStringExtra(GB.DISPLAY_MESSAGE_MESSAGE));
                }
            } else if (GB.ACTION_DISPLAY_MESSAGE.equals(action)) {
                String message = intent.getStringExtra(GB.DISPLAY_MESSAGE_MESSAGE);
                int severity = intent.getIntExtra(GB.DISPLAY_MESSAGE_SEVERITY, 1);
                FwAppInstallerActivity.this.addMessage(message, severity);
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshBusyState(GBDevice dev) {
        if (dev.isConnecting() || dev.isBusy()) {
            this.progressBar.setVisibility(0);
            return;
        }
        boolean wasBusy = this.progressBar.getVisibility() != 8;
        if (wasBusy) {
            this.progressBar.setVisibility(8);
        }
    }

    public void setProgressIndeterminate(boolean indeterminate) {
        this.progressBar.setVisibility(0);
        this.progressBar.setIndeterminate(indeterminate);
    }

    public void setProgressBar(int progress) {
        this.progressBar.setProgress(progress);
    }

    public void setProgressText(String text) {
        this.progressText.setVisibility(0);
        this.progressText.setText(text);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connect() {
        this.mayConnect = false;
        GBApplication.deviceService(this.device).connect();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void validateInstallation() {
        if (this.installHandler != null) {
            this.installHandler.validateInstallation(this, this.device);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appinstaller);
        GBDevice dev = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        if (dev != null) {
            this.device = dev;
        }
        if (savedInstanceState != null) {
            this.details = savedInstanceState.getParcelableArrayList(ITEM_DETAILS);
            if (this.details == null) {
                this.details = new ArrayList<>();
            }
        }
        this.mayConnect = true;
        this.itemListView = (ListView) findViewById(R.id.itemListView);
        this.itemAdapter = new ItemWithDetailsAdapter(this, this.items);
        this.itemListView.setAdapter((ListAdapter) this.itemAdapter);
        this.fwAppInstallTextView = (TextView) findViewById(R.id.infoTextView);
        this.previewImage = (ImageView) findViewById(R.id.previewImage);
        this.installButton = (Button) findViewById(R.id.installButton);
        this.progressBar = (ProgressBar) findViewById(R.id.installProgressBar);
        this.progressText = (TextView) findViewById(R.id.installProgressText);
        this.detailsListView = (ListView) findViewById(R.id.detailsListView);
        this.detailsAdapter = new ItemWithDetailsAdapter(this, this.details);
        this.detailsAdapter.setSize(1);
        this.detailsListView.setAdapter((ListAdapter) this.detailsAdapter);
        setInstallEnabled(false);
        IntentFilter filter = new IntentFilter();
        filter.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        filter.addAction(GB.ACTION_DISPLAY_MESSAGE);
        filter.addAction(GB.ACTION_SET_PROGRESS_BAR);
        filter.addAction(GB.ACTION_SET_PROGRESS_TEXT);
        filter.addAction(GB.ACTION_SET_INFO_TEXT);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.receiver, filter);
        this.installButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.FwAppInstallerActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FwAppInstallerActivity.this.setInstallEnabled(false);
                FwAppInstallerActivity.this.installHandler.onStartInstall(FwAppInstallerActivity.this.device);
                GBApplication.deviceService(FwAppInstallerActivity.this.device).onInstallApp(FwAppInstallerActivity.this.uri);
            }
        });
        this.uri = getIntent().getData();
        if (this.uri == null) {
            this.uri = (Uri) getIntent().getParcelableExtra("android.intent.extra.STREAM");
        }
        this.installHandler = findInstallHandlerFor(this.uri);
        if (this.installHandler == null) {
            setInfoText(getString(R.string.installer_activity_unable_to_find_handler));
            return;
        }
        setInfoText(getString(R.string.installer_activity_wait_while_determining_status));
        List<GBDevice> selectedDevices = GBApplication.app().getDeviceManager().getSelectedDevices();
        if (selectedDevices.size() == 0) {
            GB.toast(getString(R.string.open_fw_installer_connect_minimum_one_device), 1, 3);
            finish();
        } else {
            if (selectedDevices.size() != 1) {
                GB.toast(getString(R.string.open_fw_installer_connect_maximum_one_device), 1, 3);
                finish();
                return;
            }
            this.device = selectedDevices.get(0);
            if (this.device == null || !this.device.isConnected()) {
                connect();
            } else {
                GBApplication.deviceService(this.device).requestDeviceInfo();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelableArrayList(ITEM_DETAILS, this.details);
    }

    private InstallHandler findInstallHandlerFor(Uri uri) {
        for (DeviceCoordinator coordinator : getAllCoordinatorsConnectedFirst()) {
            InstallHandler handler = coordinator.findInstallHandler(uri, this);
            if (handler != null) {
                LOG.info("Found install handler {} from {}", handler.getClass(), coordinator.getClass());
                return handler;
            }
        }
        return null;
    }

    private List<DeviceCoordinator> getAllCoordinatorsConnectedFirst() {
        DeviceCoordinator coordinator;
        DeviceManager deviceManager = ((GBApplication) getApplicationContext()).getDeviceManager();
        ArrayList arrayList = new ArrayList();
        List<DeviceCoordinator> allCoordinators = new ArrayList<>(DeviceType.values().length);
        for (DeviceType type : DeviceType.values()) {
            allCoordinators.add(type.getDeviceCoordinator());
        }
        List<DeviceCoordinator> sortedCoordinators = new ArrayList<>(allCoordinators.size());
        List<GBDevice> devices = deviceManager.getSelectedDevices();
        for (GBDevice connectedDevice : devices) {
            if (connectedDevice.isConnected() && (coordinator = connectedDevice.getDeviceCoordinator()) != null) {
                arrayList.add(coordinator);
            }
        }
        sortedCoordinators.addAll(arrayList);
        for (DeviceCoordinator coordinator2 : allCoordinators) {
            if (!arrayList.contains(coordinator2)) {
                sortedCoordinators.add(coordinator2);
            }
        }
        return sortedCoordinators;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.receiver);
        super.onDestroy();
    }

    @Override // id.icapps.savera.activities.InstallActivity
    public void setInfoText(String text) {
        this.fwAppInstallTextView.setText(text);
    }

    @Override // id.icapps.savera.activities.InstallActivity
    public void setPreview(Bitmap bitmap) {
        this.previewImage.setImageBitmap(bitmap);
        if (this.previewImage == null) {
            this.previewImage.setVisibility(8);
        } else {
            this.previewImage.setVisibility(0);
        }
    }

    @Override // id.icapps.savera.activities.InstallActivity
    public CharSequence getInfoText() {
        return this.fwAppInstallTextView.getText();
    }

    @Override // id.icapps.savera.activities.InstallActivity
    public void setInstallEnabled(boolean enable) {
        boolean enabled = this.device != null && this.device.isConnected() && enable;
        this.installButton.setEnabled(enabled);
        this.installButton.setVisibility(enabled ? 0 : 8);
    }

    @Override // id.icapps.savera.activities.InstallActivity
    public void clearInstallItems() {
        this.items.clear();
        this.itemAdapter.notifyDataSetChanged();
    }

    @Override // id.icapps.savera.activities.InstallActivity
    public void setInstallItem(ItemWithDetails item) {
        this.items.clear();
        this.items.add(item);
        this.itemAdapter.notifyDataSetChanged();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addMessage(String message, int severity) {
        this.details.add(new GenericItem(message));
        this.detailsAdapter.notifyDataSetChanged();
    }
}
