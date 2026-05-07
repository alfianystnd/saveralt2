package id.icapps.savera.devices.huami.zeppos;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.service.devices.huami.UIHHContainer;
import id.icapps.savera.util.BitmapUtil;
import id.icapps.savera.util.CheckSums;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GBZipFile;
import id.icapps.savera.util.UriHelper;
import id.icapps.savera.util.ZipFileException;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsFwHelper {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsFwHelper.class);
    private final Context context;
    private int crc32;
    private final String deviceName;
    private final Set<Integer> deviceSources;
    private final Uri uri;
    private HuamiFirmwareType firmwareType = HuamiFirmwareType.INVALID;
    private File file = null;
    private String version = "Unknown";
    private GBDeviceApp gbDeviceApp = null;

    public ZeppOsFwHelper(Uri uri, Context context, String deviceName, Set<Integer> deviceSources) {
        this.uri = uri;
        this.context = context;
        this.deviceName = deviceName;
        this.deviceSources = deviceSources;
        processUri();
    }

    public HuamiFirmwareType getFirmwareType() {
        return this.firmwareType;
    }

    public String getFirmwareVersion() {
        return this.version;
    }

    public File getFile() {
        if (this.file == null) {
            throw new IllegalStateException("file is null");
        }
        return this.file;
    }

    public int getSize() {
        if (this.file == null) {
            throw new IllegalStateException("file is null");
        }
        return (int) this.file.length();
    }

    public int getCrc32() {
        return this.crc32;
    }

    private void processUri() {
        File cacheDir = this.context.getCacheDir();
        File zpkCacheDir = new File(cacheDir, "zeppos");
        zpkCacheDir.mkdir();
        try {
            this.file = File.createTempFile("fwhelper", "bin", this.context.getCacheDir());
            this.file.deleteOnExit();
            try {
                UriHelper uriHelper = UriHelper.get(this.uri, this.context);
                CRC32 crc = new CRC32();
                try {
                    FileOutputStream outputStream = new FileOutputStream(this.file);
                    try {
                        InputStream inputStream = uriHelper.openInputStream();
                        try {
                            byte[] buffer = new byte[65536];
                            while (true) {
                                int len = inputStream.read(buffer);
                                if (len == -1) {
                                    break;
                                }
                                outputStream.write(buffer, 0, len);
                                crc.update(buffer, 0, len);
                            }
                            this.crc32 = (int) crc.getValue();
                            if (inputStream != null) {
                                inputStream.close();
                            }
                            outputStream.close();
                            byte[] header = getHeader(this.file, 4);
                            if (header == null) {
                                return;
                            }
                            if (Arrays.equals(header, GBZipFile.ZIP_HEADER)) {
                                try {
                                    ZipFile zipFile = new ZipFile(this.file, 1);
                                    try {
                                        processZipFile(zipFile);
                                        zipFile.close();
                                        return;
                                    } catch (Throwable th) {
                                        try {
                                            zipFile.close();
                                        } catch (Throwable th2) {
                                            th.addSuppressed(th2);
                                        }
                                        throw th;
                                    }
                                } catch (ZipException e) {
                                    LOG.warn("{} is not a valid zip file", this.uri, e);
                                    return;
                                } catch (IOException e2) {
                                    LOG.warn("Error while processing {}", this.uri, e2);
                                    return;
                                }
                            }
                            if (Arrays.equals(header, UIHHContainer.UIHH_HEADER)) {
                                try {
                                    InputStream in = new BufferedInputStream(uriHelper.openInputStream());
                                    try {
                                        byte[] fullFile = FileUtils.readAll(in, 33554432L);
                                        processAsUihh(fullFile);
                                        in.close();
                                    } finally {
                                    }
                                } catch (IOException e3) {
                                    LOG.error("Failed to read full uihh from file", (Throwable) e3);
                                }
                            }
                        } finally {
                        }
                    } finally {
                    }
                } catch (IOException e4) {
                    LOG.error("Failed to write bytes to temporary file", (Throwable) e4);
                }
            } catch (IOException e5) {
                LOG.error("Failed to get uri helper", (Throwable) e5);
            }
        } catch (IOException e6) {
            LOG.error("Failed to create temp file for zpk", (Throwable) e6);
        }
    }

    private void processAsUihh(byte[] bytes) {
        UIHHContainer uihh = UIHHContainer.fromRawBytes(bytes);
        if (uihh == null) {
            LOG.warn("Invalid UIHH file");
            return;
        }
        Set<UIHHContainer.FileType> agpsEpoTypes = new HashSet<>();
        UIHHContainer.FileEntry uihhFirmwareZipFile = null;
        boolean hasChangelog = false;
        for (UIHHContainer.FileEntry file : uihh.getFiles()) {
            switch (file.getType()) {
                case FIRMWARE_ZIP:
                    uihhFirmwareZipFile = file;
                    break;
                case FIRMWARE_CHANGELOG:
                    hasChangelog = true;
                    break;
                case AGPS_EPO_GR_3:
                case AGPS_EPO_GAL_7:
                case AGPS_EPO_BDS_3:
                    agpsEpoTypes.add(file.getType());
                    break;
                default:
                    LOG.warn("Unexpected file for {}", file.getType());
                    break;
            }
        }
        if (uihhFirmwareZipFile != null && hasChangelog) {
            GBZipFile zipFile = new GBZipFile(uihhFirmwareZipFile.getContent());
            try {
                byte[] firmwareBin = zipFile.getFileFromZip("META/firmware.bin");
                if (isCompatibleFirmwareBin(firmwareBin)) {
                    this.firmwareType = HuamiFirmwareType.FIRMWARE_UIHH_2021_ZIP_WITH_CHANGELOG;
                    return;
                }
                return;
            } catch (ZipFileException e) {
                LOG.error("Failed to read zip from UIHH", (Throwable) e);
                return;
            }
        }
        if (agpsEpoTypes.size() == 3) {
            this.firmwareType = HuamiFirmwareType.AGPS_UIHH;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void processZipFile(ZipFile zipFile) {
        char c;
        GBDeviceApp.Type gbDeviceAppType;
        Bitmap icon;
        byte[] firmwareBin = getFileFromZip(zipFile, "META/firmware.bin");
        if (firmwareBin != null) {
            if (isCompatibleFirmwareBin(firmwareBin)) {
                this.firmwareType = HuamiFirmwareType.FIRMWARE;
                JSONObject fwInfoRoot = getJson(zipFile, "META/fw_info");
                if (fwInfoRoot == null) {
                    this.version = getFirmwareVersion(firmwareBin);
                    return;
                }
                JSONArray fwInfoArr = fwInfoRoot.optJSONArray("fw_info");
                if (fwInfoArr != null) {
                    for (int i = 0; i < fwInfoArr.length(); i++) {
                        JSONObject fwInfo = fwInfoArr.optJSONObject(i);
                        if (fwInfo != null && "firmware".equals(fwInfo.optString("name"))) {
                            this.version = fwInfo.optString(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION);
                            return;
                        }
                    }
                    return;
                }
                return;
            }
            this.firmwareType = HuamiFirmwareType.INVALID;
            return;
        }
        JSONObject appJson = getJson(zipFile, "app.json");
        if (appJson != null) {
            try {
                JSONObject appJsonApp = appJson.getJSONObject("app");
                int appId = appJsonApp.getInt("appId");
                String appName = appJsonApp.getString(PackageConfigHelper.DB_APPNAME);
                String appVersion = appJsonApp.getJSONObject(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION).getString("name");
                String appType = appJsonApp.getString("appType");
                String appCreator = appJsonApp.getString("vender");
                String appIconPath = appJsonApp.getString("icon");
                switch (appType.hashCode()) {
                    case -280126548:
                        if (appType.equals(DeviceSettingsPreferenceConst.PREF_WATCHFACE)) {
                            c = 0;
                            break;
                        }
                        c = 65535;
                        break;
                    case 96801:
                        if (appType.equals("app")) {
                            c = 1;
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
                        this.firmwareType = HuamiFirmwareType.WATCHFACE;
                        gbDeviceAppType = GBDeviceApp.Type.WATCHFACE;
                        this.version = String.format("%s (watchface)", appName);
                        break;
                    case 1:
                        this.firmwareType = HuamiFirmwareType.APP;
                        gbDeviceAppType = GBDeviceApp.Type.APP_GENERIC;
                        this.version = String.format("%s (app)", appName);
                        break;
                    default:
                        LOG.warn("Unknown app type {}", appType);
                        this.firmwareType = HuamiFirmwareType.INVALID;
                        return;
                }
                byte[] iconBytes = getFileFromZip(zipFile, "assets/" + appIconPath);
                if (iconBytes == null) {
                    icon = null;
                } else if (BitmapUtil.isPng(iconBytes)) {
                    Bitmap icon2 = BitmapFactory.decodeByteArray(iconBytes, 0, iconBytes.length);
                    icon = icon2;
                } else {
                    Bitmap icon3 = BitmapUtil.decodeTga(iconBytes);
                    icon = icon3;
                }
                this.gbDeviceApp = new GBDeviceApp(UUID.fromString(String.format("%08x-0000-0000-0000-000000000000", Integer.valueOf(appId))), appName, appCreator, appVersion, gbDeviceAppType, icon);
                return;
            } catch (Exception e) {
                LOG.error("Failed to get appType from app.json", (Throwable) e);
                this.firmwareType = HuamiFirmwareType.INVALID;
                return;
            }
        }
        byte[] zpkBytes = handleZabPackage(zipFile);
        if (zpkBytes != null) {
            File cacheDir = this.context.getCacheDir();
            File zpkCacheDir = new File(cacheDir, "zpk");
            zpkCacheDir.mkdir();
            try {
                File zpkFile = File.createTempFile("zpk", "zip", this.context.getCacheDir());
                zpkFile.deleteOnExit();
                try {
                    FileOutputStream outputStream = new FileOutputStream(zpkFile);
                    try {
                        outputStream.write(zpkBytes);
                        outputStream.close();
                        try {
                            ZipFile zpkZpkFile = new ZipFile(zpkFile, 1);
                            try {
                                processZipFile(zpkZpkFile);
                                zpkZpkFile.close();
                            } finally {
                            }
                        } catch (ZipException e2) {
                            LOG.warn("{} is not a valid zip file", this.uri, e2);
                        } catch (IOException e3) {
                            LOG.warn("Error while processing {}", this.uri, e3);
                        }
                        if (this.firmwareType != HuamiFirmwareType.INVALID) {
                            this.file = zpkFile;
                            this.crc32 = CheckSums.getCRC32(zpkBytes);
                        }
                    } finally {
                    }
                } catch (IOException e4) {
                    LOG.error("Failed to write zpk bytes to temporary file", (Throwable) e4);
                }
            } catch (IOException e5) {
                LOG.error("Failed to create temp file for zpk", (Throwable) e5);
            }
        }
    }

    private byte[] handleZabPackage(ZipFile zipFile) {
        JSONObject manifest = getJson(zipFile, "manifest.json");
        if (manifest == null) {
            return null;
        }
        try {
            JSONArray zpks = manifest.getJSONArray("zpks");
            for (int i = 0; i < zpks.length(); i++) {
                try {
                    JSONObject zpkEntry = zpks.getJSONObject(i);
                    JSONArray platforms = zpkEntry.getJSONArray("platforms");
                    for (int j = 0; j < platforms.length(); j++) {
                        JSONObject platform = platforms.getJSONObject(j);
                        if (this.deviceSources.contains(Integer.valueOf(platform.getInt("deviceSource")))) {
                            String name = zpkEntry.getString("name");
                            byte[] zpkBytes = getFileFromZip(zipFile, name);
                            if (!GBZipFile.isZipFile(zpkBytes)) {
                                LOG.warn("bytes for {} not a zip file", name);
                            } else {
                                GBZipFile zpkFile = new GBZipFile(zpkBytes);
                                byte[] deviceZip = zpkFile.getFileFromZip("device.zip");
                                if (!GBZipFile.isZipFile(zpkBytes)) {
                                    LOG.warn("bytes for device.zip of zpk {} not a zip file", name);
                                } else {
                                    return deviceZip;
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    LOG.warn("Failed to parse zpk", (Throwable) e);
                }
            }
            LOG.warn("No compatible zpk found in zab file");
            return null;
        } catch (Exception e2) {
            LOG.error("Failed to get zpks from manifest.json", (Throwable) e2);
            return null;
        }
    }

    public GBDeviceApp getAppInfo() {
        return this.gbDeviceApp;
    }

    public boolean isValid() {
        return this.firmwareType != HuamiFirmwareType.INVALID;
    }

    public Bitmap getPreview() {
        if (this.gbDeviceApp != null) {
            return this.gbDeviceApp.getPreviewImage();
        }
        return null;
    }

    private boolean isCompatibleFirmwareBin(byte[] firmwareBin) {
        if (firmwareBin == null) {
            LOG.error("firmware bin is null");
            return false;
        }
        if (!searchString(firmwareBin, this.deviceName)) {
            LOG.warn("Failed to find {} in fwBytes", this.deviceName);
            return false;
        }
        return true;
    }

    public static String getFirmwareVersion(byte[] firmwareBin) {
        int endIdx = -1;
        int i = 10;
        while (true) {
            if (i < 10 + 20) {
                byte c = firmwareBin[i];
                if (c == 0) {
                    endIdx = i;
                    break;
                }
                if (c != 46 && (c < 48 || c > 57)) {
                    break;
                }
                i++;
            } else {
                break;
            }
        }
        if (endIdx == -1) {
            LOG.warn("Failed to find firmware version in expected offset");
            return null;
        }
        return new String(Arrays.copyOfRange(firmwareBin, 10, endIdx));
    }

    private static JSONObject getJson(ZipFile zipFile, String path) {
        byte[] appJsonBin = getFileFromZip(zipFile, path);
        if (appJsonBin == null) {
            return null;
        }
        try {
            String appJsonString = new String(appJsonBin, StandardCharsets.UTF_8).replace("\ufeff", "");
            return new JSONObject(appJsonString);
        } catch (Exception e) {
            LOG.error("Failed to parse " + path, (Throwable) e);
            return null;
        }
    }

    private static byte[] getFileFromZip(ZipFile zipFile, String path) {
        try {
            ZipEntry entry = zipFile.getEntry(path);
            if (entry == null) {
                return null;
            }
            return GBZipFile.readAllBytes(zipFile.getInputStream(entry));
        } catch (IOException e) {
            LOG.error("Failed to read " + path, (Throwable) e);
            return null;
        }
    }

    public static byte[] getHeader(File file, int bytes) {
        byte[] header = new byte[bytes];
        try {
            InputStream is = new FileInputStream(file);
            try {
                if (is.read(header) != header.length) {
                    LOG.warn("Read unexpected number of header bytes");
                    is.close();
                    return null;
                }
                is.close();
                return header;
            } finally {
            }
        } catch (IOException e) {
            LOG.error("Error while reading header bytes", (Throwable) e);
            return null;
        }
    }

    public static boolean searchString(byte[] fwBytes, String str) {
        byte[] strBytes = (str + "\u0000").getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < (fwBytes.length - strBytes.length) + 1; i++) {
            boolean found = true;
            int j = 0;
            while (true) {
                if (j >= strBytes.length) {
                    break;
                }
                if (fwBytes[i + j] == strBytes[j]) {
                    j++;
                } else {
                    found = false;
                    break;
                }
            }
            if (found) {
                return true;
            }
        }
        return false;
    }
}
