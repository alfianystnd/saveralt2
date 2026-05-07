package id.icapps.savera.activities;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class GpxReceiverActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySummaryDetail.class);
    boolean toOverwrite = false;
    ArrayList<FileToProcess> fileList = new ArrayList<>();

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_gpx_receiver);
        Button gpx_receiver_ok = (Button) findViewById(C1661R.id.gpx_receiver_ok);
        Button gpx_receiver_cancel = (Button) findViewById(C1661R.id.gpx_receiver_cancel);
        View gpx_receiver_overwrite_label = findViewById(C1661R.id.gpx_receiver_overwrite_label);
        TextView gpx_receiver_files_listing = (TextView) findViewById(C1661R.id.gpx_receiver_files_listing);
        TextView gpx_receiver_received_label = (TextView) findViewById(C1661R.id.gpx_receiver_received_label);
        gpx_receiver_cancel.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.GpxReceiverActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                GpxReceiverActivity.this.finish();
            }
        });
        gpx_receiver_ok.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.GpxReceiverActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Iterator<FileToProcess> it = GpxReceiverActivity.this.fileList.iterator();
                while (it.hasNext()) {
                    FileToProcess fileToProcess = it.next();
                    GpxReceiverActivity.this.save_file(fileToProcess.source, fileToProcess.destination);
                }
                GpxReceiverActivity.this.finish();
            }
        });
        Intent intent = getIntent();
        ClipData intentClipData = intent.getClipData();
        StringBuilder fileListingText = new StringBuilder();
        ArrayList<Uri> documentUris = new ArrayList<>();
        if (savedInstanceState == null) {
            if (intent.getData() != null) {
                documentUris.add(intent.getData());
            } else if (intentClipData != null && intentClipData.getItemCount() > 0) {
                for (int i = 0; i < intentClipData.getItemCount(); i++) {
                    documentUris.add(intentClipData.getItemAt(i).getUri());
                }
            }
        }
        Iterator<Uri> it = documentUris.iterator();
        while (it.hasNext()) {
            Uri uri = it.next();
            if (uri != null && uri.getPath().toLowerCase().endsWith(".gpx")) {
                FileToProcess file = new FileToProcess(uri);
                this.fileList.add(file);
                fileListingText.append(String.format("%s %s\n\n", file.name, file.exists ? getString(C1661R.string.dbmanagementactivity_overwrite) : ""));
            }
        }
        if (this.toOverwrite) {
            gpx_receiver_overwrite_label.setVisibility(0);
        } else {
            gpx_receiver_overwrite_label.setVisibility(8);
        }
        gpx_receiver_received_label.setText(String.format("%s %s", getString(C1661R.string.gpx_receiver_files_received), Integer.valueOf(this.fileList.toArray().length)));
        gpx_receiver_files_listing.setText(fileListingText.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String get_file_name(Uri source) {
        int cut = source.getPath().lastIndexOf("/");
        if (cut == -1) {
            return null;
        }
        String fileName = source.getPath().substring(cut + 1);
        return fileName;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public File create_file_from_uri(Uri source) {
        try {
            File external = FileUtils.getExternalFilesDir();
            String fileName = get_file_name(source);
            if (fileName == null) {
                return null;
            }
            File destination = new File(external + "/" + fileName);
            return destination;
        } catch (IOException exception) {
            LOG.error("Error creating file", (Throwable) exception);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save_file(Uri source, File destination) {
        try {
            String fileName = get_file_name(source);
            if (fileName != null) {
                FileUtils.copyURItoFile(this, source, destination);
            }
        } catch (IOException exception) {
            LOG.error("Error copying file", (Throwable) exception);
        }
    }

    /* loaded from: classes5.dex */
    private class FileToProcess {
        File destination;
        boolean exists;
        String name;
        Uri source;

        FileToProcess(Uri file) {
            this.name = GpxReceiverActivity.this.get_file_name(file);
            this.source = file;
            this.destination = GpxReceiverActivity.this.create_file_from_uri(file);
            this.exists = this.destination.exists();
            if (this.exists) {
                GpxReceiverActivity.this.toOverwrite = true;
            }
        }
    }
}
