package id.icapps.savera.devices.qhybrid;

import android.R;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Toast;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.C2505GB;
import java.io.FileInputStream;
import java.io.IOException;

/* loaded from: classes13.dex */
public class FileManagementActivity extends AbstractGBActivity implements View.OnClickListener {
    private MaterialSwitch encryptedFile;
    private Spinner fileTypesSpinner;
    private final int REQUEST_CODE_PICK_UPLOAD_FILE = 0;
    private boolean generateFileHeader = false;
    private boolean warningDisplayed = false;
    BroadcastReceiver fileResultReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.qhybrid.FileManagementActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(QHybridSupport.QHYBRID_ACTION_DOWNLOADED_FILE)) {
                boolean success = intent.getBooleanExtra("EXTRA_SUCCESS", false);
                if (!success) {
                    Toast.makeText(FileManagementActivity.this, "error downloading file, check logcat", 1).show();
                    return;
                } else {
                    String path = intent.getStringExtra("EXTRA_PATH");
                    Toast.makeText(FileManagementActivity.this, "downloaded file " + path, 1).show();
                    return;
                }
            }
            if (intent.getAction().equals(QHybridSupport.QHYBRID_ACTION_UPLOADED_FILE)) {
                boolean success2 = intent.getBooleanExtra("EXTRA_SUCCESS", false);
                if (!success2) {
                    Toast.makeText(FileManagementActivity.this, "error uploading file, check logcat", 1).show();
                } else {
                    Toast.makeText(FileManagementActivity.this, "uploaded file", 1).show();
                }
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_qhybrid_file_management);
        initViews();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter();
        filter.addAction(QHybridSupport.QHYBRID_ACTION_DOWNLOADED_FILE);
        filter.addAction(QHybridSupport.QHYBRID_ACTION_UPLOADED_FILE);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.fileResultReceiver, filter);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.fileResultReceiver);
    }

    private void initViews() {
        FileHandle[] handles = FileHandle.values();
        this.fileTypesSpinner = (Spinner) findViewById(C1661R.id.qhybrid_file_types);
        this.fileTypesSpinner.setAdapter((SpinnerAdapter) new ArrayAdapter(this, R.layout.simple_list_item_1, handles));
        this.encryptedFile = (MaterialSwitch) findViewById(C1661R.id.qhybrid_switch_encrypted_file);
        findViewById(C1661R.id.qhybrid_button_download_file).setOnClickListener(this);
        findViewById(C1661R.id.qhybrid_button_upload_file).setOnClickListener(this);
        ((MaterialSwitch) findViewById(C1661R.id.sqhybrid_switch_generate_file_header)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.devices.qhybrid.FileManagementActivity.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                FileManagementActivity.this.generateFileHeader = isChecked;
                FileManagementActivity.this.fileTypesSpinner.setClickable(isChecked);
                FileManagementActivity.this.fileTypesSpinner.setAlpha(isChecked ? 1.0f : 0.2f);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 0 && resultCode == -1) {
            try {
                String fileName = AndroidUtils.getFilePath(this, data.getData());
                if (fileName == null) {
                    return;
                }
                try {
                    if (!this.warningDisplayed) {
                        FileInputStream fis = new FileInputStream(fileName);
                        short fileHandle = (short) (fis.read() | (fis.read() << 8));
                        fis.close();
                        boolean handleFound = FileHandle.fromHandle(fileHandle) != null;
                        if (handleFound == this.generateFileHeader) {
                            this.warningDisplayed = true;
                            String text = "File seems to contain file handle. Are you sure you want to generate a potentially already existing header?";
                            if (!handleFound) {
                                text = "File does not start with a known handle. Are you sure the header is already generated?";
                            }
                            new MaterialAlertDialogBuilder(this).setTitle((CharSequence) "warning").setMessage((CharSequence) (text + " Repeat to continue anyway.")).setPositiveButton((CharSequence) "ok", (DialogInterface.OnClickListener) null).show();
                            return;
                        }
                    }
                    Intent callIntent = new Intent(QHybridSupport.QHYBRID_COMMAND_UPLOAD_FILE);
                    callIntent.putExtra("EXTRA_HANDLE", (FileHandle) this.fileTypesSpinner.getSelectedItem());
                    callIntent.putExtra("EXTRA_ENCRYPTED", this.encryptedFile.isChecked());
                    callIntent.putExtra("EXTRA_GENERATE_FILE_HEADER", this.generateFileHeader);
                    callIntent.putExtra("EXTRA_PATH", AndroidUtils.getFilePath(this, data.getData()));
                    LocalBroadcastManager.getInstance(this).sendBroadcast(callIntent);
                } catch (IOException e) {
                    C2505GB.toast("cannot open file", 1, 3, e);
                }
            } catch (IllegalArgumentException e2) {
                C2505GB.toast("please choose a local file", 1, 2);
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        boolean isEncrypted = this.encryptedFile.isChecked();
        if (v.getId() == C1661R.id.qhybrid_button_download_file) {
            Intent fileIntent = new Intent();
            fileIntent.putExtra("EXTRA_ENCRYPTED", isEncrypted);
            fileIntent.setAction(QHybridSupport.QHYBRID_COMMAND_DOWNLOAD_FILE);
            fileIntent.putExtra("EXTRA_MAJORHANDLE", ((FileHandle) this.fileTypesSpinner.getSelectedItem()).getMajorHandle());
            fileIntent.putExtra("EXTRA_MINORHANDLE", ((FileHandle) this.fileTypesSpinner.getSelectedItem()).getMinorHandle());
            fileIntent.putExtra("EXTRA_NAME", ((FileHandle) this.fileTypesSpinner.getSelectedItem()).name());
            LocalBroadcastManager.getInstance(this).sendBroadcast(fileIntent);
            return;
        }
        if (v.getId() == C1661R.id.qhybrid_button_upload_file) {
            Intent chooserIntent = new Intent().addCategory("android.intent.category.OPENABLE").setType("*/*").setAction("android.intent.action.GET_CONTENT");
            Intent intent = Intent.createChooser(chooserIntent, "Select a file");
            startActivityForResult(intent, 0);
        }
    }
}
