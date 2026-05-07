package id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.devices.withingssteelhr.IconHelper;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ImageData;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ImageMetaData;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.SourceAppId;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.WithingsMessage;
import id.icapps.savera.service.devices.withingssteelhr.communication.notification.NotificationProvider;
import id.icapps.savera.util.C2505GB;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class NotificationRequestHandler implements IncomingMessageHandler {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) NotificationRequestHandler.class);
    private Map<String, byte[]> appIconCache = new HashMap();
    private final WithingsSteelHRDeviceSupport support;

    public NotificationRequestHandler(WithingsSteelHRDeviceSupport support) {
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.IncomingMessageHandler
    public void handleMessage(Message message) {
        try {
            SourceAppId appId = (SourceAppId) message.getStructureByType(SourceAppId.class);
            ImageMetaData imageMetaData = (ImageMetaData) message.getStructureByType(ImageMetaData.class);
            Message reply = new WithingsMessage((short) 2404);
            reply.addDataStructure(appId);
            reply.addDataStructure(imageMetaData);
            ImageData imageData = new ImageData();
            imageData.setImageData(getImageData(appId.getAppId()));
            reply.addDataStructure(imageData);
            logger.info("Sending reply to notification request: " + reply);
            this.support.sendToDevice(reply);
        } catch (Exception e) {
            logger.error("Failed to respond to notification request.", (Throwable) e);
            C2505GB.toast("Failed to respond to notification request:" + e.getMessage(), 1, 2);
        }
    }

    private byte[] getImageData(String sourceAppId) {
        byte[] imageData = this.appIconCache.get(sourceAppId);
        if (imageData == null) {
            NotificationSpec notificationSpec = NotificationProvider.getInstance(this.support).getNotificationSpecForSourceAppId(sourceAppId);
            if (notificationSpec != null) {
                int i = notificationSpec.iconId;
                Drawable icon = null;
                try {
                    if (notificationSpec.iconId != 0) {
                        Context sourcePackageContext = this.support.getContext().createPackageContext(sourceAppId, 0);
                        icon = sourcePackageContext.getResources().getDrawable(notificationSpec.iconId);
                    }
                    if (icon == null) {
                        PackageManager pm = this.support.getContext().getPackageManager();
                        icon = pm.getApplicationIcon(sourceAppId);
                    }
                    byte[] imageData2 = IconHelper.getIconBytesFromDrawable(icon);
                    this.appIconCache.put(sourceAppId, imageData2);
                    return imageData2;
                } catch (PackageManager.NameNotFoundException e) {
                    logger.error("Error while updating notification icons", (Throwable) e);
                    return new byte[0];
                }
            }
            return new byte[0];
        }
        return imageData;
    }
}
