package id.icapps.savera.service.devices.huawei;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import id.icapps.savera.devices.huawei.HuaweiBinAppParser;
import id.icapps.savera.service.devices.huawei.HuaweiAppManager;
import id.icapps.savera.service.devices.huawei.HuaweiWatchfaceManager;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.GBZipFile;
import id.icapps.savera.util.UriHelper;
import id.icapps.savera.util.ZipFileException;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class HuaweiFwHelper {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiFwHelper.class);
    HuaweiAppManager.AppConfig appConfig;

    /* renamed from: fw */
    private byte[] f686fw;
    Context mContext;
    Bitmap previewBitmap;
    private final Uri uri;
    HuaweiWatchfaceManager.WatchfaceDescription watchfaceDescription;
    private int fileSize = 0;
    private byte fileType = 0;
    String fileName = "";

    public HuaweiFwHelper(Uri uri, Context context) {
        this.uri = uri;
        this.mContext = context;
        try {
            UriHelper.get(uri, context);
            parseFile();
        } catch (IOException e) {
            LOG.error("Failed to get uri helper for {}", uri, e);
        }
    }

    private void parseFile() {
        if (parseAsApp()) {
            if (this.appConfig.bundleName == null) {
                throw new AssertionError();
            }
            this.fileType = (byte) 6;
        } else if (parseAsWatchFace()) {
            if (this.watchfaceDescription.screen == null) {
                throw new AssertionError();
            }
            if (this.watchfaceDescription.title == null) {
                throw new AssertionError();
            }
            this.fileType = (byte) 1;
        }
    }

    boolean parseAsApp() {
        try {
            UriHelper uriHelper = UriHelper.get(this.uri, this.mContext);
            InputStream inputStream = uriHelper.openInputStream();
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[4];
            while (true) {
                int nRead = inputStream.read(data, 0, data.length);
                if (nRead == -1) {
                    break;
                }
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            byte[] appData = buffer.toByteArray();
            inputStream.close();
            HuaweiBinAppParser app = new HuaweiBinAppParser();
            app.parseData(appData);
            byte[] config = app.getEntryContent("config.json");
            if (config == null) {
                return false;
            }
            this.appConfig = new HuaweiAppManager.AppConfig(new String(config));
            this.fileName = app.getPackageName() + "_INSTALL";
            this.f686fw = appData;
            this.fileSize = this.f686fw.length;
            byte[] icon = app.getEntryContent("icon_small.png");
            if (icon != null) {
                this.previewBitmap = BitmapFactory.decodeByteArray(icon, 0, icon.length);
                return true;
            }
            return true;
        } catch (HuaweiBinAppParser.HuaweiBinAppParseError e) {
            LOG.error("Error parsing app File", (Throwable) e);
            return false;
        } catch (FileNotFoundException e2) {
            LOG.error("The app file was not found.", (Throwable) e2);
            return false;
        } catch (IOException e3) {
            LOG.error("General IO error occurred.", (Throwable) e3);
            return false;
        } catch (Exception e4) {
            LOG.error("Unknown error occurred.", (Throwable) e4);
            return false;
        }
    }

    public byte[] getBytes() {
        return this.f686fw;
    }

    public void unsetFwBytes() {
        this.f686fw = null;
    }

    boolean parseAsWatchFace() {
        String xmlDescription;
        try {
            try {
                UriHelper uriHelper = UriHelper.get(this.uri, this.mContext);
                GBZipFile watchfacePackage = new GBZipFile(uriHelper.openInputStream());
                byte[] bytesDescription = watchfacePackage.getFileFromZip("description.xml");
                ByteBuffer bb = ByteBuffer.wrap(bytesDescription);
                byte[] bom = new byte[3];
                bb.get(bom, 0, bom.length);
                String content = new String(C2505GB.hexdump(bom));
                if ("efbbbf".equalsIgnoreCase(content)) {
                    byte[] contentAfterFirst3Bytes = new byte[bytesDescription.length - 3];
                    bb.get(contentAfterFirst3Bytes, 0, contentAfterFirst3Bytes.length);
                    xmlDescription = new String(contentAfterFirst3Bytes);
                } else {
                    xmlDescription = new String(bytesDescription);
                }
                this.watchfaceDescription = new HuaweiWatchfaceManager.WatchfaceDescription(xmlDescription);
                if (watchfacePackage.fileExists("preview/cover.jpg")) {
                    byte[] preview = watchfacePackage.getFileFromZip("preview/cover.jpg");
                    this.previewBitmap = BitmapFactory.decodeByteArray(preview, 0, preview.length);
                }
                byte[] watchfaceZip = watchfacePackage.getFileFromZip("com.huawei.watchface");
                try {
                    GBZipFile watchfaceBinZip = new GBZipFile(watchfaceZip);
                    this.f686fw = watchfaceBinZip.getFileFromZip("watchface.bin");
                } catch (ZipFileException e) {
                    LOG.error("Unable to get watchfaceZip,  it seems older already watchface.bin");
                    this.f686fw = watchfaceZip;
                }
                this.fileSize = this.f686fw.length;
                return true;
            } catch (ZipFileException e2) {
                LOG.error("Unable to read watchface file.", (Throwable) e2);
                return false;
            }
        } catch (FileNotFoundException e3) {
            LOG.error("The watchface file was not found.", (Throwable) e3);
            return false;
        } catch (IOException e4) {
            LOG.error("General IO error occurred.", (Throwable) e4);
            return false;
        } catch (Exception e5) {
            LOG.error("Unknown error occurred.", (Throwable) e5);
            return false;
        }
    }

    public boolean isWatchface() {
        return this.fileType == 1;
    }

    public boolean isAPP() {
        return this.fileType == 6;
    }

    public boolean isValid() {
        return isWatchface() || isAPP();
    }

    public Bitmap getPreviewBitmap() {
        return this.previewBitmap;
    }

    public HuaweiWatchfaceManager.WatchfaceDescription getWatchfaceDescription() {
        return this.watchfaceDescription;
    }

    public HuaweiAppManager.AppConfig getAppConfig() {
        return this.appConfig;
    }

    public byte getFileType() {
        return this.fileType;
    }

    public String getFileName() {
        return this.fileName;
    }
}
