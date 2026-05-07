package id.icapps.savera.service.devices.pebble;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Base64;
import androidx.core.content.ContextCompat;
import cyanogenmod.app.ProfileManager;
import id.icapps.savera.deviceevents.GBDeviceEventAppMessage;
import id.icapps.savera.deviceevents.pebble.GBDeviceEventDataLogging;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
class PebbleKitSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebbleKitSupport.class);
    private static final String PEBBLEKIT_ACTION_APP_ACK = "com.getpebble.action.app.ACK";
    private static final String PEBBLEKIT_ACTION_APP_NACK = "com.getpebble.action.app.NACK";
    private static final String PEBBLEKIT_ACTION_APP_RECEIVE = "com.getpebble.action.app.RECEIVE";
    private static final String PEBBLEKIT_ACTION_APP_RECEIVE_ACK = "com.getpebble.action.app.RECEIVE_ACK";
    private static final String PEBBLEKIT_ACTION_APP_SEND = "com.getpebble.action.app.SEND";
    private static final String PEBBLEKIT_ACTION_APP_START = "com.getpebble.action.app.START";
    private static final String PEBBLEKIT_ACTION_APP_STOP = "com.getpebble.action.app.STOP";
    private static final String PEBBLEKIT_ACTION_DL_ACK_DATA = "com.getpebble.action.dl.ACK_DATA";
    private static final String PEBBLEKIT_ACTION_DL_FINISH_SESSION = "com.getpebble.action.dl.FINISH_SESSION_NEW";
    private static final String PEBBLEKIT_ACTION_DL_RECEIVE_DATA_NEW = "com.getpebble.action.dl.RECEIVE_DATA_NEW";
    private static final String PEBBLEKIT_EXTRA_REOPEN_LAST_APP = "com.getpebble.action.app.REOPEN_LAST_APP";
    private final Context mContext;
    private final PebbleIoThread mPebbleIoThread;
    private final PebbleProtocol mPebbleProtocol;
    private int dataLogTransactionId = 1;
    private final BroadcastReceiver mPebbleKitReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.pebble.PebbleKitSupport.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            if (action == null) {
                PebbleKitSupport.LOG.warn("got empty action from PebbleKit Intent - ignoring");
                return;
            }
            PebbleKitSupport.LOG.info("Got action: " + action);
            switch (action.hashCode()) {
                case -1587964492:
                    if (action.equals(PebbleKitSupport.PEBBLEKIT_ACTION_APP_START)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -1396082085:
                    if (action.equals(PebbleKitSupport.PEBBLEKIT_ACTION_APP_ACK)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -1094330331:
                    if (action.equals(PebbleKitSupport.PEBBLEKIT_ACTION_DL_ACK_DATA)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case -328333354:
                    if (action.equals(PebbleKitSupport.PEBBLEKIT_ACTION_APP_SEND)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -328318896:
                    if (action.equals(PebbleKitSupport.PEBBLEKIT_ACTION_APP_STOP)) {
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
                case 1:
                    UUID uuid = (UUID) intent.getSerializableExtra(ProfileManager.EXTRA_PROFILE_UUID);
                    if (uuid != null) {
                        if (!action.equals(PebbleKitSupport.PEBBLEKIT_ACTION_APP_STOP) || !intent.getBooleanExtra(PebbleKitSupport.PEBBLEKIT_EXTRA_REOPEN_LAST_APP, false)) {
                            PebbleKitSupport.this.mPebbleIoThread.write(PebbleKitSupport.this.mPebbleProtocol.encodeAppStart(uuid, action.equals(PebbleKitSupport.PEBBLEKIT_ACTION_APP_START)));
                            return;
                        } else {
                            PebbleKitSupport.this.mPebbleIoThread.reopenLastApp(uuid);
                            return;
                        }
                    }
                    return;
                case 2:
                    int transaction_id = intent.getIntExtra("transaction_id", -1);
                    UUID uuid2 = (UUID) intent.getSerializableExtra(ProfileManager.EXTRA_PROFILE_UUID);
                    String jsonString = intent.getStringExtra("msg_data");
                    PebbleKitSupport.LOG.info("json string: " + jsonString);
                    try {
                        JSONArray jsonArray = new JSONArray(jsonString);
                        PebbleKitSupport.this.mPebbleIoThread.write(PebbleKitSupport.this.mPebbleProtocol.encodeApplicationMessageFromJSON(uuid2, jsonArray));
                        PebbleKitSupport.this.sendAppMessageAck(transaction_id);
                        return;
                    } catch (JSONException e) {
                        PebbleKitSupport.LOG.error("failed decoding JSON", (Throwable) e);
                        return;
                    }
                case 3:
                    int transaction_id2 = intent.getIntExtra("transaction_id", -1);
                    if (!PebbleKitSupport.this.mPebbleProtocol.mAlwaysACKPebbleKit) {
                        if (transaction_id2 < 0 || transaction_id2 > 255) {
                            PebbleKitSupport.LOG.warn("illegal transaction id " + transaction_id2);
                            return;
                        } else {
                            PebbleKitSupport.this.mPebbleIoThread.write(PebbleKitSupport.this.mPebbleProtocol.encodeApplicationMessageAck(null, (byte) transaction_id2));
                            return;
                        }
                    }
                    return;
                case 4:
                    PebbleKitSupport.LOG.info("GOT DL DATA ACK");
                    return;
                default:
                    PebbleKitSupport.LOG.warn("Unhandled PebbleKit action: " + action);
                    return;
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: package-private */
    public PebbleKitSupport(Context context, PebbleIoThread pebbleIoThread, PebbleProtocol pebbleProtocol) {
        this.mContext = context;
        this.mPebbleIoThread = pebbleIoThread;
        this.mPebbleProtocol = pebbleProtocol;
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(PEBBLEKIT_ACTION_APP_ACK);
        intentFilter.addAction(PEBBLEKIT_ACTION_APP_NACK);
        intentFilter.addAction(PEBBLEKIT_ACTION_APP_SEND);
        intentFilter.addAction(PEBBLEKIT_ACTION_APP_START);
        intentFilter.addAction(PEBBLEKIT_ACTION_APP_STOP);
        intentFilter.addAction(PEBBLEKIT_ACTION_DL_ACK_DATA);
        ContextCompat.registerReceiver(this.mContext, this.mPebbleKitReceiver, intentFilter, 2);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void sendAppMessageIntent(GBDeviceEventAppMessage appMessage) {
        Intent intent = new Intent();
        intent.setAction(PEBBLEKIT_ACTION_APP_RECEIVE);
        intent.putExtra(ProfileManager.EXTRA_PROFILE_UUID, appMessage.appUUID);
        intent.putExtra("msg_data", appMessage.message);
        intent.putExtra("transaction_id", appMessage.f400id);
        LOG.info("broadcasting to uuid " + appMessage.appUUID + " transaction id: " + appMessage.f400id + " JSON: " + appMessage.message);
        this.mContext.sendBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendAppMessageAck(int transactionId) {
        Intent intent = new Intent();
        intent.setAction(PEBBLEKIT_ACTION_APP_RECEIVE_ACK);
        intent.putExtra("transaction_id", transactionId);
        LOG.info("broadcasting ACK (transaction id " + transactionId + ")");
        this.mContext.sendBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void close() {
        try {
            this.mContext.unregisterReceiver(this.mPebbleKitReceiver);
        } catch (IllegalArgumentException e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void sendDataLoggingIntent(GBDeviceEventDataLogging dataLogging) {
        Intent intent = new Intent();
        intent.putExtra("data_log_timestamp", dataLogging.timestamp);
        intent.putExtra(ProfileManager.EXTRA_PROFILE_UUID, dataLogging.appUUID);
        intent.putExtra("data_log_uuid", dataLogging.appUUID);
        intent.putExtra("data_log_tag", dataLogging.tag);
        switch (dataLogging.command) {
            case 1:
                intent.setAction(PEBBLEKIT_ACTION_DL_RECEIVE_DATA_NEW);
                intent.putExtra("pbl_data_type", dataLogging.pebbleDataType);
                for (Object dataObject : dataLogging.data) {
                    int i = this.dataLogTransactionId;
                    this.dataLogTransactionId = i + 1;
                    intent.putExtra("pbl_data_id", i);
                    switch (dataLogging.pebbleDataType) {
                        case 0:
                            intent.putExtra("pbl_data_object", Base64.encodeToString((byte[]) dataObject, 2));
                            break;
                        case 2:
                            intent.putExtra("pbl_data_object", (Long) dataObject);
                            break;
                        case 3:
                            intent.putExtra("pbl_data_object", (Integer) dataObject);
                            break;
                    }
                    LOG.info("broadcasting datalogging to uuid " + dataLogging.appUUID + " tag: " + dataLogging.tag + "transaction id: " + this.dataLogTransactionId + " type: " + ((int) dataLogging.pebbleDataType));
                    this.mContext.sendBroadcast(intent);
                }
                return;
            case 2:
                intent.setAction(PEBBLEKIT_ACTION_DL_FINISH_SESSION);
                LOG.info("broadcasting datalogging finish session to uuid " + dataLogging.appUUID + " tag: " + dataLogging.tag);
                this.mContext.sendBroadcast(intent);
                return;
            default:
                LOG.warn("invalid datalog command");
                return;
        }
    }
}
