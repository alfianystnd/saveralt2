package id.icapps.savera.util;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import ch.qos.logback.core.joran.action.Action;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class UriHelper {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) UriHelper.class);
    private final Context context;
    private File file;
    private String fileName;
    private long fileSize;
    private final Uri uri;

    private UriHelper(Uri uri, Context context) {
        this.uri = uri;
        this.context = context;
    }

    public Uri getUri() {
        return this.uri;
    }

    public Context getContext() {
        return this.context;
    }

    public static UriHelper get(Uri uri, Context context) throws FileNotFoundException, IOException {
        UriHelper helper = new UriHelper(uri, context);
        helper.resolveMetadata();
        return helper;
    }

    public InputStream openInputStream() throws FileNotFoundException {
        ContentResolver cr = this.context.getContentResolver();
        InputStream inputStream = cr.openInputStream(this.uri);
        if (inputStream != null) {
            return new BufferedInputStream(inputStream);
        }
        throw new FileNotFoundException("Unable to open inputstream for " + this.uri);
    }

    public long getFileSize() {
        return this.fileSize;
    }

    public String getFileName() {
        return this.fileName;
    }

    public File getFile() {
        return this.file;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void resolveMetadata() throws IOException {
        char c;
        if (this.uri == null) {
            throw new IOException("URI was null, can't query metadata");
        }
        String uriScheme = this.uri.getScheme();
        if (uriScheme == null) {
            throw new IOException("URI scheme was null, can't query metadata");
        }
        switch (uriScheme.hashCode()) {
            case -368816979:
                if (uriScheme.equals("android.resource")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 3143036:
                if (uriScheme.equals(Action.FILE_ATTRIBUTE)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 951530617:
                if (uriScheme.equals("content")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                try {
                    ContentResolver resolver = this.context.getContentResolver();
                    Cursor cursor = resolver.query(this.uri, new String[]{"_display_name", "_size"}, null, null, null);
                    if (cursor == null) {
                        throw new IOException("Unable to query metadata for: " + this.uri);
                    }
                    try {
                        if (cursor.moveToFirst()) {
                            int name_index = cursor.getColumnIndex("_display_name");
                            if (name_index == -1) {
                                throw new IOException("Unable to retrieve name for: " + this.uri);
                            }
                            int size_index = cursor.getColumnIndex("_size");
                            if (size_index == -1) {
                                throw new IOException("Unable to retrieve size for: " + this.uri);
                            }
                            try {
                                this.fileName = cursor.getString(name_index);
                                if (this.fileName == null) {
                                    throw new IOException("Unable to retrieve name for: " + this.uri);
                                }
                                this.fileSize = cursor.getLong(size_index);
                                if (this.fileSize < 0) {
                                    throw new IOException("Unable to retrieve size for: " + this.uri);
                                }
                            } catch (Exception ex) {
                                throw new IOException("Unable to retrieve metadata for: " + this.uri + ": " + ex.getMessage());
                            }
                        }
                        return;
                    } finally {
                        cursor.close();
                    }
                } catch (IllegalStateException e) {
                    LOG.error(e.toString());
                    throw new IOException("IllegalStateException when trying to query metadata for: " + this.uri);
                }
            case 1:
                this.file = new File(this.uri.getPath());
                if (!this.file.exists()) {
                    throw new FileNotFoundException("Does not exist: " + this.file);
                }
                this.fileName = this.file.getName();
                this.fileSize = this.file.length();
                return;
            case 2:
                throw new IOException("Unsupported scheme for uri: " + this.uri);
            default:
                throw new IOException("Unsupported scheme for uri: " + this.uri);
        }
    }
}
