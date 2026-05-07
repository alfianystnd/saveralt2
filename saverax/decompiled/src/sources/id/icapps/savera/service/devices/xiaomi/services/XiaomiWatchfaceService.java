package id.icapps.savera.service.devices.xiaomi.services;

import id.icapps.savera.R;
import id.icapps.savera.deviceevents.GBDeviceEventAppInfo;
import id.icapps.savera.devices.xiaomi.XiaomiFWHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class XiaomiWatchfaceService extends AbstractXiaomiService implements XiaomiDataUploadService.Callback {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final int CMD_WATCHFACE_DELETE = 2;
    public static final int CMD_WATCHFACE_INSTALL = 4;
    public static final int CMD_WATCHFACE_LIST = 0;
    public static final int CMD_WATCHFACE_SET = 1;
    public static final int COMMAND_TYPE = 4;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiWatchfaceService.class);
    private UUID activeWatchface;
    private final Set<UUID> allWatchfaces;
    private XiaomiFWHelper fwHelper;
    private final Set<UUID> userWatchfaces;

    public XiaomiWatchfaceService(XiaomiSupport support) {
        super(support);
        this.allWatchfaces = new HashSet();
        this.userWatchfaces = new HashSet();
        this.activeWatchface = null;
        this.fwHelper = null;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        switch (cmd.getSubtype()) {
            case 0:
                handleWatchfaceList(cmd.getWatchface().getWatchfaceList());
                return;
            case 1:
                LOG.debug("Got watchface set response, ack={}", Integer.valueOf(cmd.getWatchface().getAck()));
                return;
            case 2:
                LOG.debug("Got watchface delete response, ack={}", Integer.valueOf(cmd.getWatchface().getAck()));
                requestWatchfaceList();
                return;
            case 3:
            default:
                LOG.warn("Unknown watchface command {}", Integer.valueOf(cmd.getSubtype()));
                return;
            case 4:
                int installStatus = cmd.getWatchface().getInstallStatus();
                if (installStatus != 0) {
                    LOG.warn("Invalid watchface install status {} for {}", Integer.valueOf(installStatus), this.fwHelper.getId());
                    return;
                }
                LOG.debug("Watchface install status 0, uploading");
                setDeviceBusy();
                getSupport().getDataUploadService().setCallback(this);
                getSupport().getDataUploadService().requestUpload((byte) 16, this.fwHelper.getBytes());
                return;
        }
    }

    public void requestWatchfaceList() {
        getSupport().sendCommand("request watchface list", 4, 0);
    }

    private void handleWatchfaceList(XiaomiProto.WatchfaceList watchfaceList) {
        LOG.debug("Got {} watchfaces", Integer.valueOf(watchfaceList.getWatchfaceCount()));
        this.allWatchfaces.clear();
        this.userWatchfaces.clear();
        this.activeWatchface = null;
        List<GBDeviceApp> gbDeviceApps = new ArrayList<>();
        for (XiaomiProto.WatchfaceInfo watchface : watchfaceList.getWatchfaceList()) {
            UUID uuid = toWatchfaceUUID(watchface.getId());
            this.allWatchfaces.add(uuid);
            if (watchface.getCanDelete()) {
                this.userWatchfaces.add(uuid);
            }
            if (watchface.getActive()) {
                this.activeWatchface = uuid;
            }
            GBDeviceApp gbDeviceApp = new GBDeviceApp(uuid, watchface.getName(), "", "", GBDeviceApp.Type.WATCHFACE);
            gbDeviceApps.add(gbDeviceApp);
        }
        GBDeviceEventAppInfo appInfoCmd = new GBDeviceEventAppInfo();
        appInfoCmd.apps = (GBDeviceApp[]) gbDeviceApps.toArray(new GBDeviceApp[0]);
        getSupport().evaluateGBDeviceEvent(appInfoCmd);
    }

    public void setWatchface(UUID uuid) {
        String id2 = toWatchfaceId(uuid);
        this.activeWatchface = uuid;
        LOG.debug("Set watchface to {}", id2);
        getSupport().sendCommand("set watchface to " + uuid, XiaomiProto.Command.newBuilder().setType(4).setSubtype(1).setWatchface(XiaomiProto.Watchface.newBuilder().setWatchfaceId(id2)).build());
    }

    public void setWatchface(String watchfaceId) {
        setWatchface(toWatchfaceUUID(watchfaceId));
    }

    public void deleteWatchface(UUID uuid) {
        String id2 = toWatchfaceId(uuid);
        if (!this.userWatchfaces.contains(uuid)) {
            LOG.warn("Refusing to delete non-user watchface {}", id2);
            return;
        }
        if (!this.allWatchfaces.contains(uuid)) {
            LOG.warn("Refusing to delete unknown watchface {}", id2);
            return;
        }
        if (uuid.equals(this.activeWatchface)) {
            LOG.warn("Refusing to delete active watchface {}", id2);
            return;
        }
        LOG.debug("Delete watchface {}", id2);
        this.allWatchfaces.remove(uuid);
        this.userWatchfaces.remove(uuid);
        getSupport().sendCommand("delete watchface " + id2, XiaomiProto.Command.newBuilder().setType(4).setSubtype(2).setWatchface(XiaomiProto.Watchface.newBuilder().setWatchfaceId(id2)).build());
    }

    public void installWatchface(XiaomiFWHelper fwHelper) {
        if (!fwHelper.isValid()) {
            throw new AssertionError();
        }
        if (!fwHelper.isWatchface()) {
            throw new AssertionError();
        }
        this.fwHelper = fwHelper;
        getSupport().sendCommand("install watchface " + fwHelper.getId(), XiaomiProto.Command.newBuilder().setType(4).setSubtype(4).setWatchface(XiaomiProto.Watchface.newBuilder().setWatchfaceInstallStart(XiaomiProto.WatchfaceInstallStart.newBuilder().setId(fwHelper.getId()).setSize(fwHelper.getBytes().length))).build());
    }

    public static UUID toWatchfaceUUID(String id2) {
        String padded = String.format("%-32s", id2).replace(' ', 'F');
        return UUID.fromString(padded.substring(0, 8) + "-" + padded.substring(8, 12) + "-" + padded.substring(12, 16) + "-" + padded.substring(16, 20) + "-" + padded.substring(20, 32));
    }

    public static String toWatchfaceId(UUID uuid) {
        return uuid.toString().replaceAll("-", "").replaceAll("f", "").replaceAll("F", "");
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService.Callback
    public void onUploadFinish(final boolean success) {
        int notificationMessage;
        if (success) {
            notificationMessage = R.string.uploadwatchfaceoperation_complete;
        } else {
            notificationMessage = R.string.uploadwatchfaceoperation_failed;
        }
        onUploadProgress(notificationMessage, 100, false);
        if (getSupport().getConnectionSpecificSupport() != null) {
            getSupport().getConnectionSpecificSupport().runOnQueue("watchface upload finish", new Runnable() { // from class: id.icapps.savera.service.devices.xiaomi.services.XiaomiWatchfaceService$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    XiaomiWatchfaceService.this.m716xdf96aaf3(success);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onUploadFinish$0$id-icapps-savera-service-devices-xiaomi-services-XiaomiWatchfaceService, reason: not valid java name */
    public /* synthetic */ void m716xdf96aaf3(boolean success) {
        LOG.debug("Watchface upload finished: {}", Boolean.valueOf(success));
        getSupport().getDataUploadService().setCallback(null);
        unsetDeviceBusy();
        if (success) {
            setWatchface(this.fwHelper.getId());
            requestWatchfaceList();
        }
        this.fwHelper = null;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService.Callback
    public void onUploadProgress(int progressPercent) {
        onUploadProgress(R.string.uploadwatchfaceoperation_in_progress, progressPercent, true);
    }

    private void onUploadProgress(int stringResource, int progressPercent, boolean ongoing) {
        if (getSupport().getConnectionSpecificSupport() != null) {
            getSupport().getConnectionSpecificSupport().onUploadProgress(stringResource, progressPercent, ongoing);
        }
    }

    private void setDeviceBusy() {
        GBDevice device = getSupport().getDevice();
        device.setBusyTask(getSupport().getContext().getString(R.string.uploading_watchface));
        device.sendDeviceUpdateIntent(getSupport().getContext());
    }

    private void unsetDeviceBusy() {
        GBDevice device = getSupport().getDevice();
        if (device != null && device.isConnected()) {
            if (device.isBusy()) {
                device.unsetBusyTask();
                device.sendDeviceUpdateIntent(getSupport().getContext());
            }
            device.sendDeviceUpdateIntent(getSupport().getContext());
        }
    }
}
