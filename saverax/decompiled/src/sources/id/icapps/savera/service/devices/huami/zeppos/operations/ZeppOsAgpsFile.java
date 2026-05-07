package id.icapps.savera.service.devices.huami.zeppos.operations;

import id.icapps.savera.service.devices.huami.UIHHContainer;
import id.icapps.savera.util.GBZipFile;
import id.icapps.savera.util.ZipFileException;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ZeppOsAgpsFile {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsAgpsFile.class);
    private final byte[] zipBytes;

    public ZeppOsAgpsFile(byte[] zipBytes) {
        this.zipBytes = zipBytes;
    }

    public boolean isValid() {
        if (!GBZipFile.isZipFile(this.zipBytes)) {
            return false;
        }
        GBZipFile zipFile = new GBZipFile(this.zipBytes);
        try {
            byte[] manifestBin = zipFile.getFileFromZip("META-INF/MANIFEST.MF");
            if (manifestBin == null) {
                LOG.warn("Failed to get MANIFEST from zip");
                return false;
            }
            String appJsonString = new String(manifestBin, StandardCharsets.UTF_8).replace("\ufeff", "");
            JSONObject jsonObject = new JSONObject(appJsonString);
            return jsonObject.getString("manifestVersion").equals("2.0") && zipFile.fileExists("EPO_BDS_3.DAT") && zipFile.fileExists("EPO_GAL_7.DAT") && zipFile.fileExists("EPO_GR_3.DAT");
        } catch (Exception e) {
            LOG.error("Failed to parse read MANIFEST or check file", (Throwable) e);
            return false;
        }
    }

    public byte[] getUihhBytes() {
        UIHHContainer uihh = new UIHHContainer();
        GBZipFile zipFile = new GBZipFile(this.zipBytes);
        try {
            uihh.addFile(UIHHContainer.FileType.AGPS_EPO_GR_3, zipFile.getFileFromZip("EPO_GR_3.DAT"));
            uihh.addFile(UIHHContainer.FileType.AGPS_EPO_GAL_7, zipFile.getFileFromZip("EPO_GAL_7.DAT"));
            uihh.addFile(UIHHContainer.FileType.AGPS_EPO_BDS_3, zipFile.getFileFromZip("EPO_BDS_3.DAT"));
            return uihh.toRawBytes();
        } catch (ZipFileException e) {
            throw new IllegalStateException("Failed to read file from zip", e);
        }
    }
}
