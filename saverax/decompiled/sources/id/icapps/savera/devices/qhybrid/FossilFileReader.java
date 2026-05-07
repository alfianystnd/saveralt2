package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import cyanogenmod.app.ProfileManager;
import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image.ImageConverter;
import id.icapps.savera.util.BitmapUtil;
import id.icapps.savera.util.UriHelper;
import java.io.BufferedInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class FossilFileReader {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FossilFileReader.class);
    private GBDeviceApp app;
    private int appIconStart;
    private int config_start;
    private int display_name_start;
    private int display_name_start_2;
    private int file_end;
    ArrayList<String> filenamesConfig;
    ArrayList<String> filenamesDisplayName;
    ArrayList<String> filenamesIcons;
    ArrayList<String> filenamesLayout;
    private boolean isApp;
    private boolean isFirmware;
    private boolean isValid;
    private int jerryStart;
    private int layout_start;
    private JSONObject mAppKeys;
    private Uri uri;
    private final UriHelper uriHelper;
    private boolean isWatchface = false;
    private String foundVersion = "(Unknown version)";
    private String foundName = "(unknown)";

    public FossilFileReader(Uri uri, Context context) throws IOException {
        this.isValid = false;
        this.isFirmware = false;
        this.isApp = false;
        this.uri = uri;
        this.uriHelper = UriHelper.get(uri, context);
        try {
            InputStream in = new BufferedInputStream(this.uriHelper.openInputStream());
            try {
                byte[] bytes = new byte[32];
                int read = in.read(bytes);
                in.close();
                if (read < 32) {
                    this.isValid = false;
                    in.close();
                    return;
                }
                ByteBuffer buf = ByteBuffer.wrap(bytes);
                buf.order(ByteOrder.LITTLE_ENDIAN);
                short handle = buf.getShort();
                byte version = buf.get();
                if (handle == 5630 && version == 3) {
                    this.isValid = true;
                    this.isApp = true;
                    parseApp();
                    in.close();
                    return;
                }
                buf.rewind();
                int header0 = buf.getInt();
                buf.getInt();
                int header2 = buf.getInt();
                int header3 = buf.getInt();
                if (header0 == 1 && ((header2 == 73728 || header2 == 131072) && (header3 == 73728 || header3 == 131072))) {
                    buf.getInt();
                    this.isValid = true;
                    this.isFirmware = true;
                    parseFirmware();
                    in.close();
                    return;
                }
                in.close();
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Error during Fossil file parsing", (Throwable) e);
        }
    }

    private void parseFirmware() throws IOException {
        InputStream in = new BufferedInputStream(this.uriHelper.openInputStream());
        byte[] bytes = new byte[in.available()];
        in.read(bytes);
        in.close();
        ByteBuffer buf = ByteBuffer.wrap(bytes);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.position(20);
        int version1 = buf.get() % 255;
        int version2 = buf.get() & 255;
        this.foundVersion = version1 + "." + version2;
        this.foundName = "Fossil/Skagen Hybrid HR firmware";
    }

    private void parseApp() throws IOException, JSONException {
        this.mAppKeys = new JSONObject();
        this.mAppKeys.put("creator", "(unknown)");
        InputStream in = new BufferedInputStream(this.uriHelper.openInputStream());
        byte[] bytes = new byte[in.available()];
        in.read(bytes);
        in.close();
        ByteBuffer buf = ByteBuffer.wrap(bytes);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.position(8);
        buf.getInt();
        buf.get();
        this.foundVersion = ((int) buf.get()) + "." + ((int) buf.get());
        buf.get();
        this.mAppKeys.put(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION, this.foundVersion);
        buf.position(buf.position() + 8);
        this.jerryStart = buf.getInt();
        this.appIconStart = buf.getInt();
        this.layout_start = buf.getInt();
        this.display_name_start = buf.getInt();
        this.display_name_start_2 = buf.getInt();
        this.config_start = buf.getInt();
        this.file_end = buf.getInt();
        buf.position(this.jerryStart);
        ArrayList<String> filenamesCode = parseAppFilenames(buf, this.appIconStart, false);
        if (filenamesCode.size() > 0) {
            this.foundName = filenamesCode.get(0);
            this.mAppKeys.put("name", this.foundName);
            this.mAppKeys.put(ProfileManager.EXTRA_PROFILE_UUID, UUID.nameUUIDFromBytes(this.foundName.getBytes(StandardCharsets.UTF_8)));
        }
        this.filenamesIcons = parseAppFilenames(buf, this.layout_start, false);
        this.filenamesLayout = parseAppFilenames(buf, this.display_name_start, true);
        this.filenamesDisplayName = parseAppFilenames(buf, this.config_start, true);
        this.filenamesConfig = parseAppFilenames(buf, this.file_end, true);
        if (this.filenamesDisplayName.contains("theme_class")) {
            this.isApp = false;
            this.isWatchface = true;
            this.mAppKeys.put("type", "WATCHFACE");
        } else {
            this.mAppKeys.put("type", "APP_GENERIC");
        }
        this.app = new GBDeviceApp(this.mAppKeys, false, null);
    }

    private ArrayList<String> parseAppFilenames(ByteBuffer buf, int untilPosition, boolean cutTrailingNull) {
        ArrayList<String> list = new ArrayList<>();
        while (buf.position() < untilPosition) {
            int filenameLength = buf.get();
            byte[] filenameBytes = new byte[filenameLength - 1];
            buf.get(filenameBytes);
            buf.get();
            list.add(new String(filenameBytes, Charset.forName("UTF8")));
            int filesize = buf.getShort();
            if (cutTrailingNull) {
                filesize--;
            }
            buf.position(buf.position() + filesize);
            if (cutTrailingNull) {
                buf.get();
            }
        }
        return list;
    }

    public JSONObject getConfigJSON(String filename) throws IOException, JSONException {
        byte[] fileBytes = getFileContentsByName(filename, this.config_start, this.file_end, true);
        String fileString = new String(fileBytes, StandardCharsets.UTF_8);
        JSONTokener jsonTokener = new JSONTokener(fileString);
        return new JSONObject(jsonTokener);
    }

    public Bitmap getPreview() {
        try {
            if (this.filenamesIcons != null && this.filenamesIcons.contains("!preview.rle")) {
                return BitmapUtil.getCircularBitmap(ImageConverter.decodeFromRLEImage(getImageFileContents("!preview.rle")));
            }
            if (this.filenamesIcons != null && this.filenamesIcons.contains("!preview")) {
                return BitmapUtil.getCircularBitmap(ImageConverter.decodeFromRLEImage(getImageFileContents("!preview")));
            }
            LOG.warn("No preview image found in wapp file");
            return null;
        } catch (IOException e) {
            LOG.warn("Couldn't read preview image from wapp file: ", (Throwable) e);
            return null;
        }
    }

    public Bitmap getBackground() {
        try {
            if (this.filenamesIcons != null) {
                String filename = null;
                if (!this.filenamesIcons.contains("background.raw")) {
                    if (this.filenamesIcons.contains("background")) {
                        filename = "background";
                    } else {
                        JSONObject config = getConfigJSON("customWatchFace");
                        JSONArray layout = config.getJSONArray("layout");
                        JSONObject firstLayoutItem = layout.getJSONObject(0);
                        if (firstLayoutItem.getString("type").equals("image")) {
                            filename = firstLayoutItem.getString("name");
                        }
                    }
                } else {
                    filename = "background.raw";
                }
                if (filename != null) {
                    byte[] rawImage = getImageFileContents(filename);
                    Bitmap decodedImage = ImageConverter.decodeFromRAWImage(rawImage, 240, 240);
                    return BitmapUtil.getCircularBitmap(decodedImage);
                }
            }
            LOG.warn("No background image found in wapp file");
            return null;
        } catch (Exception e) {
            LOG.warn("Couldn't read background image from wapp file: ", (Throwable) e);
            return null;
        }
    }

    private byte[] getImageFileContents(String filename) throws IOException {
        return getFileContentsByName(filename, this.appIconStart, this.layout_start, false);
    }

    private byte[] getFileContentsByName(String filename, int startPos, int endPos, boolean cutTrailingNull) throws IOException {
        InputStream in = new BufferedInputStream(this.uriHelper.openInputStream());
        byte[] bytes = new byte[in.available()];
        in.read(bytes);
        in.close();
        ByteBuffer buf = ByteBuffer.wrap(bytes);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.position(startPos);
        while (buf.position() < endPos) {
            int filenameLength = buf.get();
            byte[] filenameBytes = new byte[filenameLength - 1];
            buf.get(filenameBytes);
            buf.get();
            String foundFilename = new String(filenameBytes, StandardCharsets.UTF_8);
            int filesize = buf.getShort();
            if (cutTrailingNull) {
                filesize--;
            }
            if (foundFilename.equals(filename)) {
                byte[] fileBytes = new byte[filesize];
                buf.get(fileBytes);
                return fileBytes;
            }
            buf.position(buf.position() + filesize);
            if (cutTrailingNull) {
                buf.get();
            }
        }
        throw new FileNotFoundException();
    }

    public boolean isValid() {
        return this.isValid;
    }

    public boolean isFirmware() {
        return this.isFirmware;
    }

    public boolean isApp() {
        return this.isApp;
    }

    public boolean isWatchface() {
        return this.isWatchface;
    }

    public Uri getUri() {
        return this.uri;
    }

    public String getVersion() {
        return this.foundVersion;
    }

    public String getName() {
        return this.foundName;
    }

    public GBDeviceApp getGBDeviceApp() {
        return this.app;
    }

    public JSONObject getAppKeysJSON() {
        return this.mAppKeys;
    }
}
