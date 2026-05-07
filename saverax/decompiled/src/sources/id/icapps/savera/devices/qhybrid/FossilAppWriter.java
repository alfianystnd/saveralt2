package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import id.icapps.savera.util.CRC32C;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class FossilAppWriter {
    private final Logger LOG = LoggerFactory.getLogger((Class<?>) FossilAppWriter.class);
    private LinkedHashMap<String, InputStream> code;
    private LinkedHashMap<String, String> config;
    private LinkedHashMap<String, String> displayName;
    private LinkedHashMap<String, InputStream> icons;
    private LinkedHashMap<String, InputStream> layout;
    private Context mContext;
    private String version;

    public FossilAppWriter(Context context, String version, LinkedHashMap<String, InputStream> code, LinkedHashMap<String, InputStream> icons, LinkedHashMap<String, InputStream> layout, LinkedHashMap<String, String> displayName, LinkedHashMap<String, String> config) {
        this.mContext = context;
        if (this.mContext == null) {
            throw new AssertionError("context cannot be null");
        }
        this.version = version;
        if (!this.version.matches("^[0-9]\\.[0-9]+$")) {
            throw new AssertionError("Version must be in x.x format");
        }
        this.code = code;
        if (this.code.size() == 0) {
            throw new AssertionError("At least one code file InputStream must be supplied");
        }
        this.icons = icons;
        if (this.icons == null) {
            throw new AssertionError("icons cannot be null");
        }
        this.layout = layout;
        if (this.layout == null) {
            throw new AssertionError("layout cannot be null");
        }
        this.displayName = displayName;
        if (this.displayName == null) {
            throw new AssertionError("displayName cannot be null");
        }
        this.config = config;
        if (this.config == null) {
            throw new AssertionError("config cannot be null");
        }
    }

    public byte[] getWapp() throws IOException {
        byte[] codeData = loadFiles(this.code, false);
        byte[] iconsData = loadFiles(this.icons, false);
        byte[] layoutData = loadFiles(this.layout, true);
        byte[] displayNameData = loadStringFiles(this.displayName);
        byte[] configData = loadStringFiles(this.config);
        int offsetIcons = codeData.length + 88;
        int offsetLayout = iconsData.length + offsetIcons;
        int offsetDisplayName = layoutData.length + offsetLayout;
        int offsetConfig = displayNameData.length + offsetDisplayName;
        int offsetFileEnd = configData.length + offsetConfig;
        ByteArrayOutputStream filePart = new ByteArrayOutputStream();
        filePart.write(1);
        String[] versionParts = this.version.split("\\.");
        for (String versionPart : versionParts) {
            filePart.write(Integer.valueOf(versionPart).byteValue());
        }
        filePart.write(0);
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(88));
        filePart.write(intToLEBytes(offsetIcons));
        filePart.write(intToLEBytes(offsetLayout));
        filePart.write(intToLEBytes(offsetDisplayName));
        filePart.write(intToLEBytes(offsetDisplayName));
        filePart.write(intToLEBytes(offsetConfig));
        filePart.write(intToLEBytes(offsetFileEnd));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(intToLEBytes(0));
        filePart.write(codeData);
        filePart.write(iconsData);
        filePart.write(layoutData);
        filePart.write(displayNameData);
        filePart.write(configData);
        byte[] filePartBytes = filePart.toByteArray();
        ByteArrayOutputStream wapp = new ByteArrayOutputStream();
        wapp.write(new byte[]{-2, 21});
        wapp.write(new byte[]{3, 0});
        wapp.write(intToLEBytes(0));
        wapp.write(intToLEBytes(filePartBytes.length));
        wapp.write(filePartBytes);
        CRC32C crc = new CRC32C();
        crc.update(filePartBytes, 0, filePartBytes.length);
        wapp.write(intToLEBytes((int) crc.getValue()));
        return wapp.toByteArray();
    }

    public byte[] loadFiles(LinkedHashMap<String, InputStream> filesMap, boolean appendNull) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (String filename : filesMap.keySet()) {
            InputStream in = filesMap.get(filename);
            output.write(((byte) filename.length()) + 1);
            output.write(StringUtils.terminateNull(filename).getBytes(StandardCharsets.UTF_8));
            int fileLength = in.available();
            if (appendNull) {
                fileLength++;
            }
            output.write(shortToLEBytes((short) fileLength));
            byte[] fileBytes = new byte[in.available()];
            in.read(fileBytes);
            output.write(fileBytes);
            if (appendNull) {
                output.write(0);
            }
        }
        return output.toByteArray();
    }

    public byte[] loadStringFiles(LinkedHashMap<String, String> stringsMap) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (String filename : stringsMap.keySet()) {
            output.write(((byte) filename.length()) + 1);
            output.write(StringUtils.terminateNull(filename).getBytes(StandardCharsets.UTF_8));
            output.write(shortToLEBytes((short) (stringsMap.get(filename).getBytes(StandardCharsets.UTF_8).length + 1)));
            output.write(StringUtils.terminateNull(stringsMap.get(filename)).getBytes(StandardCharsets.UTF_8));
        }
        return output.toByteArray();
    }

    private static byte[] intToLEBytes(int number) {
        byte[] b = {(byte) (number & 255), (byte) ((number >> 8) & 255), (byte) ((number >> 16) & 255), (byte) ((number >> 24) & 255)};
        return b;
    }

    private static byte[] shortToLEBytes(short number) {
        byte[] b = {(byte) (number & 255), (byte) ((number >> 8) & 255)};
        return b;
    }
}
