package id.icapps.savera.activities;

import android.content.Intent;
import android.os.Bundle;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class TextReceiverActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) TextReceiverActivity.class);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        String action = intent.getAction();
        if (!"android.intent.action.SEND".equals(action)) {
            LOG.warn("Unknown action '{}'", action);
            finish();
            return;
        }
        String type = intent.getType();
        if (!"text/plain".equals(type)) {
            LOG.warn("Unknown type '{}'", type);
            finish();
            return;
        }
        String text = intent.getStringExtra("android.intent.extra.TEXT");
        if (StringUtils.isBlank(text)) {
            LOG.warn("Text is null or empty");
            finish();
            return;
        }
        LOG.info("Sending '{}' to all devices", text);
        NotificationSpec notificationSpec = new NotificationSpec();
        String appName = getApplicationContext().getApplicationInfo().loadLabel(getApplicationContext().getPackageManager()).toString();
        notificationSpec.title = appName;
        notificationSpec.body = text;
        notificationSpec.sourceAppId = BuildConfig.APPLICATION_ID;
        notificationSpec.sourceName = appName;
        notificationSpec.type = NotificationType.UNKNOWN;
        notificationSpec.pebbleColor = notificationSpec.type.color;
        GBApplication.deviceService().onNotification(notificationSpec);
        finish();
    }
}
