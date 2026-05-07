package id.icapps.savera.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.appmanager.AppManagerActivity;
import id.icapps.savera.impl.GBDevice;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class OpenFwAppInstallerActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppManagerActivity.class);
    private int READ_REQUEST_CODE = 42;
    private GBDevice device;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.device = (GBDevice) extras.getParcelable(GBDevice.EXTRA_DEVICE);
            setContentView(C1661R.layout.activity_open_fw_app_installer);
            Button pickFileButton = (Button) findViewById(C1661R.id.open_fw_installer_pick_button);
            TextView label = (TextView) findViewById(C1661R.id.open_fw_installer_no_device);
            label.setText(String.format(getString(C1661R.string.open_fw_installer_select_file), this.device.getAliasOrName()));
            List<GBDevice> devices = ((GBApplication) getApplicationContext()).getDeviceManager().getSelectedDevices();
            switch (devices.size()) {
                case 0:
                    label.setText(C1661R.string.open_fw_installer_connect_minimum_one_device);
                    pickFileButton.setEnabled(false);
                    break;
                case 1:
                    label.setText(String.format(getString(C1661R.string.open_fw_installer_select_file), this.device.getAliasOrName()));
                    pickFileButton.setEnabled(true);
                    break;
                default:
                    label.setText(C1661R.string.open_fw_installer_connect_maximum_one_device);
                    pickFileButton.setEnabled(false);
                    break;
            }
            pickFileButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.OpenFwAppInstallerActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
                    intent.addCategory("android.intent.category.OPENABLE");
                    intent.setType("*/*");
                    OpenFwAppInstallerActivity.this.startActivityForResult(intent, OpenFwAppInstallerActivity.this.READ_REQUEST_CODE);
                }
            });
            return;
        }
        throw new IllegalArgumentException("Must provide a device when invoking this activity");
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent resultData) {
        super.onActivityResult(requestCode, resultCode, resultData);
        if (requestCode == this.READ_REQUEST_CODE && resultCode == -1) {
            Intent startIntent = new Intent(this, (Class<?>) FwAppInstallerActivity.class);
            startIntent.putExtra(GBDevice.EXTRA_DEVICE, this.device);
            startIntent.setAction("android.intent.action.VIEW");
            startIntent.setDataAndType(resultData.getData(), null);
            startActivity(startIntent);
        }
    }
}
