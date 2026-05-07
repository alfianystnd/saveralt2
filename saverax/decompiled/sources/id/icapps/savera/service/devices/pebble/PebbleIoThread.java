package id.icapps.savera.service.devices.pebble;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.ParcelUuid;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.ExternalPebbleJSActivity;
import id.icapps.savera.activities.appmanager.AbstractAppManagerFragment;
import id.icapps.savera.activities.appmanager.AppManagerActivity;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventAppInfo;
import id.icapps.savera.deviceevents.GBDeviceEventAppManagement;
import id.icapps.savera.deviceevents.GBDeviceEventAppMessage;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.deviceevents.pebble.GBDeviceEventDataLogging;
import id.icapps.savera.devices.pebble.PBWReader;
import id.icapps.savera.devices.pebble.PebbleCoordinator;
import id.icapps.savera.devices.pebble.PebbleInstallable;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.service.devices.pebble.ble.PebbleLESupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.PebbleUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.WebViewSingleton;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class PebbleIoThread extends GBDeviceIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebbleIoThread.class);
    private final DevicePrefs devicePrefs;
    private int mAppInstallToken;
    private int mBinarySize;
    private BluetoothAdapter mBtAdapter;
    private BluetoothSocket mBtSocket;
    private int mBytesWritten;
    private int mCRC;
    private int mCurrentInstallableIndex;
    private GBDeviceApp mCurrentlyInstallingApp;
    private final boolean mEnablePebblekit;
    private InputStream mFis;
    private InputStream mInStream;
    private int mInstallSlot;
    private PebbleAppInstallState mInstallState;
    private boolean mIsConnected;
    private boolean mIsInstalling;
    private boolean mIsTCP;
    private OutputStream mOutStream;
    private PBWReader mPBWReader;
    private final PebbleActiveAppTracker mPebbleActiveAppTracker;
    private PebbleInstallable[] mPebbleInstallables;
    private PebbleKitSupport mPebbleKitSupport;
    private PebbleLESupport mPebbleLESupport;
    private final PebbleProtocol mPebbleProtocol;
    private final PebbleSupport mPebbleSupport;
    private boolean mQuit;
    private Socket mTCPSocket;
    private final Prefs prefs;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes8.dex */
    public enum PebbleAppInstallState {
        UNKNOWN,
        WAIT_SLOT,
        START_INSTALL,
        WAIT_TOKEN,
        UPLOAD_CHUNK,
        UPLOAD_COMMIT,
        WAIT_COMMIT,
        UPLOAD_COMPLETE,
        APP_REFRESH
    }

    private void sendAppMessageJS(GBDeviceEventAppMessage appMessage) {
        sendAppMessage(appMessage);
        if (appMessage.type == GBDeviceEventAppMessage.TYPE_APPMESSAGE) {
            write(this.mPebbleProtocol.encodeApplicationMessageAck(appMessage.appUUID, (byte) appMessage.f400id));
        }
    }

    private static void sendAppMessage(GBDeviceEventAppMessage message) {
        final String jsEvent;
        StringBuilder sb;
        String str;
        try {
            WebViewSingleton.getInstance().checkAppRunning(message.appUUID);
            if (message.type != GBDeviceEventAppMessage.TYPE_APPMESSAGE) {
                if (GBDeviceEventAppMessage.TYPE_NACK == GBDeviceEventAppMessage.TYPE_APPMESSAGE) {
                    sb = new StringBuilder();
                    str = "NACK";
                } else {
                    sb = new StringBuilder();
                    str = "ACK";
                }
                jsEvent = sb.append(str).append(message.f400id).toString();
                LOG.debug("WEBVIEW received ACK/NACK:" + message.message + " for uuid: " + message.appUUID + " ID: " + message.f400id);
            } else {
                jsEvent = "appmessage";
            }
            final String appMessage = PebbleUtils.parseIncomingAppMessage(message.message, message.appUUID, message.f400id);
            LOG.debug("to WEBVIEW: event: " + jsEvent + " message: " + appMessage);
            WebViewSingleton.getInstance().invokeWebview(new WebViewSingleton.WebViewRunnable() { // from class: id.icapps.savera.service.devices.pebble.PebbleIoThread.1
                @Override // id.icapps.savera.util.WebViewSingleton.WebViewRunnable
                public void invoke(WebView webView) {
                    webView.evaluateJavascript("if (typeof Pebble == 'object') Pebble.evaluate('" + jsEvent + "',[" + appMessage + "]);", new ValueCallback<String>() { // from class: id.icapps.savera.service.devices.pebble.PebbleIoThread.1.1
                        @Override // android.webkit.ValueCallback
                        public void onReceiveValue(String s) {
                            PebbleIoThread.LOG.debug("Callback from appmessage: " + s);
                        }
                    });
                }
            });
        } catch (IllegalStateException ex) {
            LOG.warn("Unable to send app message: " + message, (Throwable) ex);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public PebbleIoThread(PebbleSupport pebbleSupport, GBDevice gbDevice, GBDeviceProtocol gbDeviceProtocol, BluetoothAdapter btAdapter, Context context) {
        super(gbDevice, context);
        this.prefs = GBApplication.getPrefs();
        this.mIsTCP = false;
        this.mBtAdapter = null;
        this.mBtSocket = null;
        this.mTCPSocket = null;
        this.mInStream = null;
        this.mOutStream = null;
        this.mQuit = false;
        this.mIsConnected = false;
        this.mIsInstalling = false;
        this.mPBWReader = null;
        this.mCurrentlyInstallingApp = null;
        this.mAppInstallToken = -1;
        this.mFis = null;
        this.mInstallState = PebbleAppInstallState.UNKNOWN;
        this.mPebbleInstallables = null;
        this.mCurrentInstallableIndex = -1;
        this.mInstallSlot = -2;
        this.mCRC = -1;
        this.mBinarySize = -1;
        this.mBytesWritten = -1;
        this.devicePrefs = GBApplication.getDevicePrefs(gbDevice);
        this.mPebbleProtocol = (PebbleProtocol) gbDeviceProtocol;
        this.mBtAdapter = btAdapter;
        this.mPebbleSupport = pebbleSupport;
        this.mEnablePebblekit = this.devicePrefs.getBoolean("third_party_apps_set_settings", false);
        this.mPebbleProtocol.setAlwaysACKPebbleKit(this.devicePrefs.getBoolean("pebble_always_ack_pebblekit", false));
        this.mPebbleProtocol.setEnablePebbleKit(this.mEnablePebblekit);
        this.mPebbleActiveAppTracker = new PebbleActiveAppTracker();
    }

    private int readWithException(InputStream inputStream, byte[] buffer, int byteOffset, int byteCount) throws IOException {
        int ret = inputStream.read(buffer, byteOffset, byteCount);
        if (ret == -1) {
            throw new IOException("broken pipe");
        }
        return ret;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread
    protected boolean connect() {
        String deviceAddress = this.gbDevice.getAddress();
        GBDevice.State originalState = this.gbDevice.getState();
        this.gbDevice.setState(GBDevice.State.CONNECTING);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        try {
            int firstColon = deviceAddress.indexOf(":");
            if (firstColon == deviceAddress.lastIndexOf(":")) {
                this.mIsTCP = true;
                InetAddress serverAddr = InetAddress.getByName(deviceAddress.substring(0, firstColon));
                this.mTCPSocket = new Socket(serverAddr, Integer.parseInt(deviceAddress.substring(firstColon + 1)));
                this.mInStream = this.mTCPSocket.getInputStream();
                this.mOutStream = this.mTCPSocket.getOutputStream();
            } else {
                this.mIsTCP = false;
                if (this.gbDevice.getVolatileAddress() != null && this.devicePrefs.getBoolean("pebble_force_le", false)) {
                    deviceAddress = this.gbDevice.getVolatileAddress();
                }
                BluetoothDevice btDevice = this.mBtAdapter.getRemoteDevice(deviceAddress);
                if (btDevice.getType() == 2) {
                    LOG.info("This is a Pebble 2 or Pebble-LE/Pebble Time LE, will use BLE");
                    this.mInStream = new PipedInputStream();
                    this.mOutStream = new PipedOutputStream();
                    this.mPebbleLESupport = new PebbleLESupport(getContext(), this.gbDevice, btDevice, (PipedInputStream) this.mInStream, (PipedOutputStream) this.mOutStream);
                } else {
                    ParcelUuid[] uuids = btDevice.getUuids();
                    if (uuids == null) {
                        return false;
                    }
                    for (ParcelUuid uuid : uuids) {
                        LOG.info("found service UUID " + uuid);
                    }
                    UUID UuidSDP = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");
                    this.mBtSocket = btDevice.createRfcommSocketToServiceRecord(UuidSDP);
                    this.mBtSocket.connect();
                    this.mInStream = this.mBtSocket.getInputStream();
                    this.mOutStream = this.mBtSocket.getOutputStream();
                }
            }
            if (((PebbleCoordinator) this.gbDevice.getDeviceCoordinator()).isBackgroundJsEnabled(this.gbDevice)) {
                Intent startIntent = new Intent(getContext(), (Class<?>) ExternalPebbleJSActivity.class);
                startIntent.setFlags(268435456);
                startIntent.putExtra(GBDevice.EXTRA_DEVICE, this.gbDevice);
                startIntent.putExtra(ExternalPebbleJSActivity.START_BG_WEBVIEW, true);
                getContext().startActivity(startIntent);
            } else {
                LOG.debug("Not enabling background Webview, is disabled in preferences.");
            }
            this.mPebbleProtocol.setForceProtocol(this.devicePrefs.getBoolean("pebble_force_protocol", false));
            this.mIsConnected = true;
            write(this.mPebbleProtocol.encodeFirmwareVersionReq());
            this.gbDevice.setState(GBDevice.State.CONNECTED);
            this.gbDevice.sendDeviceUpdateIntent(getContext());
            return true;
        } catch (IOException e) {
            LOG.warn("error while connecting: " + e.getMessage(), (Throwable) e);
            this.gbDevice.setState(originalState);
            this.gbDevice.sendDeviceUpdateIntent(getContext());
            this.mInStream = null;
            this.mOutStream = null;
            this.mBtSocket = null;
            return false;
        }
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:20:0x004a. Please report as an issue. */
    /* JADX WARN: Removed duplicated region for block: B:101:0x00f2 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:159:0x030f  */
    /* JADX WARN: Removed duplicated region for block: B:163:0x02ce A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:98:0x013c A[SYNTHETIC] */
    @Override // id.icapps.savera.service.serial.GBDeviceIoThread, java.lang.Thread, java.lang.Runnable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void run() {
        /*
            Method dump skipped, instructions count: 820
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.pebble.PebbleIoThread.run():void");
    }

    private void enablePebbleKitSupport(boolean enable) {
        if (enable && this.mEnablePebblekit) {
            this.mPebbleKitSupport = new PebbleKitSupport(getContext(), this, this.mPebbleProtocol);
        } else if (this.mPebbleKitSupport != null) {
            this.mPebbleKitSupport.close();
            this.mPebbleKitSupport = null;
        }
    }

    private void write_real(byte[] bytes) {
        try {
            if (this.mIsTCP) {
                ByteBuffer buf = ByteBuffer.allocate(bytes.length + 8);
                buf.order(ByteOrder.BIG_ENDIAN);
                buf.putShort((short) -275);
                buf.putShort((short) 1);
                buf.putShort((short) bytes.length);
                buf.put(bytes);
                buf.putShort((short) -16657);
                this.mOutStream.write(buf.array());
                this.mOutStream.flush();
            } else {
                this.mOutStream.write(bytes);
                this.mOutStream.flush();
            }
        } catch (IOException e) {
            LOG.error("Error writing.", (Throwable) e);
        }
        try {
            Thread.sleep(100L);
        } catch (InterruptedException e2) {
        }
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread
    public synchronized void write(byte[] bytes) {
        if (bytes == null) {
            return;
        }
        if (this.mIsConnected && (this.mPebbleProtocol.mFwMajor >= 3 || !this.mIsInstalling || this.mInstallState == PebbleAppInstallState.WAIT_SLOT)) {
            write_real(bytes);
        }
    }

    private boolean evaluateGBDeviceEventPebble(GBDeviceEvent deviceEvent) {
        if (deviceEvent instanceof GBDeviceEventVersionInfo) {
            if (this.prefs.getBoolean("datetime_synconconnect", true)) {
                LOG.info("syncing time");
                write(this.mPebbleProtocol.encodeSetTime());
            }
            write(this.mPebbleProtocol.encodeEnableAppLogs(this.devicePrefs.getBoolean("pebble_enable_applogs", false)));
            write(this.mPebbleProtocol.encodeReportDataLogSessions());
            this.gbDevice.setState(GBDevice.State.INITIALIZED);
            return false;
        }
        if (deviceEvent instanceof GBDeviceEventAppManagement) {
            GBDeviceEventAppManagement appMgmt = (GBDeviceEventAppManagement) deviceEvent;
            switch (appMgmt.type) {
                case DELETE:
                    switch (appMgmt.event) {
                        case FAILURE:
                            if (this.mIsInstalling) {
                                if (this.mInstallState == PebbleAppInstallState.WAIT_SLOT) {
                                    writeInstallApp(this.mPebbleProtocol.encodeAppInfoReq());
                                    break;
                                } else {
                                    finishInstall(true);
                                    break;
                                }
                            } else {
                                LOG.info("failure removing app");
                                break;
                            }
                        case SUCCESS:
                            if (this.mIsInstalling) {
                                if (this.mInstallState == PebbleAppInstallState.WAIT_SLOT) {
                                    writeInstallApp(this.mPebbleProtocol.encodeAppInfoReq());
                                    break;
                                } else {
                                    finishInstall(false);
                                    write(this.mPebbleProtocol.encodeAppInfoReq());
                                    break;
                                }
                            } else {
                                LOG.info("successfully removed app");
                                write(this.mPebbleProtocol.encodeAppInfoReq());
                                break;
                            }
                    }
                case INSTALL:
                    switch (appMgmt.event) {
                        case FAILURE:
                            LOG.info("failure installing app");
                            finishInstall(true);
                            break;
                        case SUCCESS:
                            setToken(appMgmt.token);
                            break;
                        case REQUEST:
                            LOG.info("APPFETCH request: " + appMgmt.uuid + " / " + appMgmt.token);
                            try {
                                installApp(Uri.fromFile(new File(PebbleUtils.getPbwCacheDir(), appMgmt.uuid.toString() + ".pbw")), appMgmt.token);
                                break;
                            } catch (IOException e) {
                                LOG.error("Error installing app: " + e.getMessage(), (Throwable) e);
                                break;
                            }
                    }
                case START:
                    LOG.info("got GBDeviceEventAppManagement START event for uuid: " + appMgmt.uuid);
                    if (((PebbleCoordinator) this.gbDevice.getDeviceCoordinator()).isBackgroundJsEnabled(this.gbDevice)) {
                        if (this.mPebbleProtocol.hasAppMessageHandler(appMgmt.uuid)) {
                            WebViewSingleton.getInstance().stopJavascriptInterface();
                        } else {
                            WebViewSingleton.getInstance().runJavascriptInterface(this.gbDevice, appMgmt.uuid);
                        }
                    }
                    this.mPebbleActiveAppTracker.markAppOpened(appMgmt.uuid);
                    break;
                case STOP:
                    this.mPebbleActiveAppTracker.markAppClosed(appMgmt.uuid);
                    break;
            }
            return true;
        }
        if (deviceEvent instanceof GBDeviceEventAppInfo) {
            LOG.info("Got event for APP_INFO");
            GBDeviceEventAppInfo appInfoEvent = (GBDeviceEventAppInfo) deviceEvent;
            setInstallSlot(appInfoEvent.freeSlot);
            return false;
        }
        if (deviceEvent instanceof GBDeviceEventAppMessage) {
            if (((PebbleCoordinator) this.gbDevice.getDeviceCoordinator()).isBackgroundJsEnabled(this.gbDevice)) {
                sendAppMessageJS((GBDeviceEventAppMessage) deviceEvent);
            }
            if (this.mEnablePebblekit) {
                LOG.info("Got AppMessage event");
                if (this.mPebbleKitSupport != null && ((GBDeviceEventAppMessage) deviceEvent).type == GBDeviceEventAppMessage.TYPE_APPMESSAGE) {
                    this.mPebbleKitSupport.sendAppMessageIntent((GBDeviceEventAppMessage) deviceEvent);
                }
            }
        } else if ((deviceEvent instanceof GBDeviceEventDataLogging) && this.mEnablePebblekit) {
            LOG.info("Got Datalogging event");
            if (this.mPebbleKitSupport != null) {
                this.mPebbleKitSupport.sendDataLoggingIntent((GBDeviceEventDataLogging) deviceEvent);
            }
        }
        return false;
    }

    private void setToken(int token) {
        this.mAppInstallToken = token;
    }

    private void setInstallSlot(int slot) {
        if (this.mIsInstalling) {
            this.mInstallSlot = slot;
        }
    }

    private synchronized void writeInstallApp(byte[] bytes) {
        if (this.mIsInstalling) {
            LOG.info("got " + bytes.length + "bytes for writeInstallApp()");
            write_real(bytes);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void installApp(Uri uri, int appId) {
        if (this.mIsInstalling) {
            return;
        }
        String platformName = PebbleUtils.getPlatformName(this.gbDevice.getModel());
        try {
            this.mPBWReader = new PBWReader(uri, getContext(), platformName);
            this.mPebbleInstallables = this.mPBWReader.getPebbleInstallables();
            this.mCurrentInstallableIndex = 0;
            if (this.mPBWReader.isFirmware()) {
                LOG.info("starting firmware installation");
                this.mIsInstalling = true;
                this.mInstallSlot = 0;
                writeInstallApp(this.mPebbleProtocol.encodeInstallFirmwareStart());
                this.mInstallState = PebbleAppInstallState.START_INSTALL;
                writeInstallApp(this.mPebbleProtocol.encodeGetTime());
                return;
            }
            this.mCurrentlyInstallingApp = this.mPBWReader.getGBDeviceApp();
            if (this.mPebbleProtocol.mFwMajor >= 3 && !this.mPBWReader.isLanguage()) {
                if (appId == 0) {
                    write(this.mPebbleProtocol.encodeInstallMetadata(this.mCurrentlyInstallingApp.getUUID(), this.mCurrentlyInstallingApp.getName(), this.mPBWReader.getAppVersion(), this.mPBWReader.getSdkVersion(), this.mPBWReader.getFlags(), this.mPBWReader.getIconId()));
                    write(this.mPebbleProtocol.encodeAppStart(this.mCurrentlyInstallingApp.getUUID(), true));
                    return;
                } else {
                    this.mIsInstalling = true;
                    this.mInstallSlot = appId;
                    this.mInstallState = PebbleAppInstallState.START_INSTALL;
                    writeInstallApp(this.mPebbleProtocol.encodeAppFetchAck());
                    return;
                }
            }
            this.mIsInstalling = true;
            if (this.mPBWReader.isLanguage()) {
                this.mInstallSlot = 0;
                this.mInstallState = PebbleAppInstallState.START_INSTALL;
                writeInstallApp(this.mPebbleProtocol.encodeGetTime());
            } else {
                this.mInstallState = PebbleAppInstallState.WAIT_SLOT;
                writeInstallApp(this.mPebbleProtocol.encodeAppDelete(this.mCurrentlyInstallingApp.getUUID()));
            }
        } catch (FileNotFoundException e) {
            LOG.warn("file not found: " + e.getMessage(), (Throwable) e);
        } catch (IOException e2) {
            LOG.warn("unable to read file: " + e2.getMessage(), (Throwable) e2);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void reopenLastApp(UUID assumedCurrentApp) {
        UUID currentApp = this.mPebbleActiveAppTracker.getCurrentRunningApp();
        UUID previousApp = this.mPebbleActiveAppTracker.getPreviousRunningApp();
        if (previousApp == null || !assumedCurrentApp.equals(currentApp)) {
            write(this.mPebbleProtocol.encodeAppStart(assumedCurrentApp, false));
        } else {
            write(this.mPebbleProtocol.encodeAppStart(previousApp, true));
        }
    }

    private void finishInstall(boolean hadError) {
        String filenameSuffix;
        if (!this.mIsInstalling) {
            return;
        }
        if (hadError) {
            C2505GB.updateInstallNotification(getContext().getString(C1661R.string.installation_failed_), false, 0, getContext());
        } else {
            C2505GB.updateInstallNotification(getContext().getString(C1661R.string.installation_successful), false, 0, getContext());
            if (this.mPebbleProtocol.mFwMajor >= 3 && this.mCurrentlyInstallingApp != null) {
                if (this.mCurrentlyInstallingApp.getType() == GBDeviceApp.Type.WATCHFACE) {
                    filenameSuffix = ".watchfaces";
                } else {
                    filenameSuffix = ".watchapps";
                }
                AppManagerActivity.addToAppOrderFile(this.gbDevice.getAddress() + filenameSuffix, this.mCurrentlyInstallingApp.getUUID());
                Intent refreshIntent = new Intent(AbstractAppManagerFragment.ACTION_REFRESH_APPLIST);
                LocalBroadcastManager.getInstance(getContext()).sendBroadcast(refreshIntent);
            }
        }
        this.mInstallState = PebbleAppInstallState.UNKNOWN;
        if (hadError && this.mAppInstallToken != -1) {
            writeInstallApp(this.mPebbleProtocol.encodeUploadCancel(this.mAppInstallToken));
        }
        this.mPBWReader = null;
        this.mIsInstalling = false;
        this.mCurrentlyInstallingApp = null;
        if (this.mFis != null) {
            try {
                this.mFis.close();
            } catch (IOException e) {
            }
        }
        this.mFis = null;
        this.mAppInstallToken = -1;
        this.mInstallSlot = -2;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread
    public void quit() {
        this.mQuit = true;
        if (this.mBtSocket != null) {
            try {
                this.mBtSocket.close();
            } catch (IOException e) {
            }
            this.mBtSocket = null;
        }
        if (this.mTCPSocket != null) {
            try {
                this.mTCPSocket.close();
            } catch (IOException e2) {
            }
            this.mTCPSocket = null;
        }
        if (this.mPebbleLESupport != null) {
            this.mPebbleLESupport.close();
            this.mPebbleLESupport = null;
        }
    }
}
