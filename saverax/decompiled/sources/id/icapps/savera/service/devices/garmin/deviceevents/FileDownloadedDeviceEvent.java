package id.icapps.savera.service.devices.garmin.deviceevents;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.service.devices.garmin.FileTransferHandler;

/* loaded from: classes14.dex */
public class FileDownloadedDeviceEvent extends GBDeviceEvent {
    public FileTransferHandler.DirectoryEntry directoryEntry;
    public String localPath;
}
