package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsAppsService extends AbstractZeppOsService {
    private static final byte CMD_APPS = 2;
    private static final byte CMD_APPS_API_LEVEL = 5;
    private static final byte CMD_APPS_DELETE = 3;
    private static final byte CMD_APPS_DELETING = 4;
    private static final byte CMD_APPS_LIST = 1;
    private static final byte CMD_INCOMING = 0;
    private static final byte CMD_JS = 1;
    private static final byte CMD_OUTGOING = 1;
    private static final byte CMD_SCREENSHOT = 3;
    private static final byte CMD_SCREENSHOT_REQUEST = 1;
    private static final short ENDPOINT = 160;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsAppsService.class);
    private final List<GBDeviceApp> apps;

    public ZeppOsAppsService(ZeppOsSupport support) {
        super(support, false);
        this.apps = new ArrayList();
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return ENDPOINT;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 1:
                handleJsPayload(payload);
                return;
            case 2:
                handleAppsPayload(payload);
                return;
            case 3:
                handleScreenshotPayload(payload);
                return;
            default:
                LOG.warn("Unexpected apps byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestApps(builder);
    }

    public List<GBDeviceApp> getApps() {
        return this.apps;
    }

    private void handleJsPayload(byte[] payload) {
        LOG.warn("Handling js payloads not implemented");
    }

    private void handleAppsPayload(byte[] payload) {
        if (payload[1] != 0) {
            LOG.warn("Unexpected non-incoming payload ({})", String.format("0x%02x", Byte.valueOf(payload[1])));
            return;
        }
        switch (payload[2]) {
            case 1:
                parseAppList(payload);
                return;
            case 2:
            default:
                LOG.warn("Unexpected apps payload byte {}", Byte.valueOf(payload[2]));
                return;
            case 3:
                LOG.info("Got app delete");
                return;
            case 4:
                LOG.info("Got app deleting");
                return;
            case 5:
                int apiLevel = payload[17] & 255;
                LOG.info("Got API level: {}", Integer.valueOf(apiLevel));
                return;
        }
    }

    private void handleScreenshotPayload(byte[] payload) {
        if (payload[1] != 0) {
            LOG.warn("Unexpected non-incoming payload ({})", String.format("0x%02x", Byte.valueOf(payload[1])));
            return;
        }
        switch (payload[2]) {
            case 1:
                LOG.info("Got screenshot request ack, status={}", Byte.valueOf(payload[16]));
                return;
            default:
                LOG.warn("Unexpected screenshot payload byte {}", Byte.valueOf(payload[2]));
                return;
        }
    }

    private void parseAppList(byte[] payload) {
        this.apps.clear();
        int i = 16;
        byte[] appListStringBytes = ArrayUtils.subarray(payload, 16, payload.length);
        String appListString = new String(appListStringBytes);
        String[] appListSplit = appListString.split(";");
        int length = appListSplit.length;
        int i2 = 0;
        while (i2 < length) {
            String appString = appListSplit[i2];
            if (!StringUtils.isBlank(appString)) {
                String[] appSplit = appString.split("-", 2);
                if (appSplit.length != 2) {
                    LOG.warn("Failed to parse {}", appString);
                } else {
                    int appId = Integer.parseInt(appSplit[0], i);
                    String appVersion = appSplit[1];
                    LOG.debug("Got app: '{}'", appString);
                    this.apps.add(new GBDeviceApp(UUID.fromString(String.format("%08x-0000-0000-0000-000000000000", Integer.valueOf(appId))), "", "", appVersion, GBDeviceApp.Type.UNKNOWN));
                }
            }
            i2++;
            i = 16;
        }
    }

    public void requestApps(TransactionBuilder builder) {
        LOG.info("Request apps");
        ByteBuffer buf = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 2);
        buf.put((byte) 1);
        buf.put((byte) 1);
        buf.put((byte) 0);
        write(builder, buf.array());
    }

    public void requestApilevel() {
        LOG.info("Request api level");
        ByteBuffer buf = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 2);
        buf.put((byte) 1);
        buf.put((byte) 5);
        write("request api level", buf.array());
    }

    public void deleteApp(UUID uuid) {
        deleteApp(Integer.parseInt(uuid.toString().split("-")[0], 16));
    }

    public void deleteApp(int appId) {
        LOG.info("Delete app {}", String.format("0x%08x", Integer.valueOf(appId)));
        ByteBuffer buf = ByteBuffer.allocate(20).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 2);
        buf.put((byte) 1);
        buf.put((byte) 3);
        buf.put((byte) 0);
        buf.putInt(0);
        buf.putInt(0);
        buf.putInt(0);
        buf.putInt(appId);
        write("delete app", buf.array());
    }

    public void requestScreenshot() {
        LOG.info("Requesting screenshot");
        ByteBuffer buf = ByteBuffer.allocate(20).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 3);
        buf.put((byte) 1);
        buf.put((byte) 1);
        buf.put((byte) 0);
        write("request screenshot", buf.array());
    }
}
