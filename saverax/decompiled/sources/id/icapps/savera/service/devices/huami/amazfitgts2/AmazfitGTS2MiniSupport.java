package id.icapps.savera.service.devices.huami.amazfitgts2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitgts2.AmazfitGTS2MiniFWHelper;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.HuamiIcon;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class AmazfitGTS2MiniSupport extends AmazfitGTS2Support {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AmazfitGTS2MiniSupport.class);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiSupport setLanguage(TransactionBuilder builder) {
        return setLanguageByIdNew(builder);
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitgts2.AmazfitGTS2Support, id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitGTS2MiniFWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public String getNotificationBody(NotificationSpec notificationSpec) {
        String message;
        String senderOrTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        byte customIconId = HuamiIcon.mapToIconId(notificationSpec.type);
        boolean acceptsSender = HuamiIcon.acceptsSender(customIconId);
        if (!acceptsSender && !senderOrTitle.equals(notificationSpec.sourceName)) {
            message = "-\u0000" + senderOrTitle + org.apache.commons.lang3.StringUtils.f882LF;
        } else {
            message = senderOrTitle + "\u0000";
        }
        if (notificationSpec.subject != null) {
            message = message + StringUtils.truncate(notificationSpec.subject, 128) + "\n\n";
        }
        if (notificationSpec.body != null) {
            message = message + StringUtils.truncate(notificationSpec.body, 512);
        }
        if (notificationSpec.body == null && notificationSpec.subject == null) {
            return message + org.apache.commons.lang3.StringUtils.SPACE;
        }
        return message;
    }
}
