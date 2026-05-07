package no.nordicsemi.android.dfu;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import no.nordicsemi.android.dfu.internal.scanner.BootloaderScannerFactory;
import no.nordicsemi.android.error.GattError;

/* loaded from: classes19.dex */
public class DfuServiceListenerHelper {
    private static LogBroadcastReceiver mLogBroadcastReceiver;
    private static ProgressBroadcastsReceiver mProgressBroadcastReceiver;

    /* loaded from: classes19.dex */
    private static class LogBroadcastReceiver extends BroadcastReceiver {
        private DfuLogListener mGlobalLogListener;
        private final Map<String, DfuLogListener> mListeners;

        private LogBroadcastReceiver() {
            this.mListeners = new HashMap();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLogListener(DfuLogListener globalLogListener) {
            this.mGlobalLogListener = globalLogListener;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLogListener(String deviceAddress, DfuLogListener listener) {
            this.mListeners.put(deviceAddress, listener);
            this.mListeners.put(BootloaderScannerFactory.getIncrementedAddress(deviceAddress), listener);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean removeLogListener(DfuLogListener listener) {
            if (this.mGlobalLogListener == listener) {
                this.mGlobalLogListener = null;
            }
            Iterator<Map.Entry<String, DfuLogListener>> it = this.mListeners.entrySet().iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                Map.Entry<String, DfuLogListener> entry = it.next();
                if (entry.getValue() == listener) {
                    this.mListeners.remove(entry.getKey());
                    break;
                }
            }
            Iterator<Map.Entry<String, DfuLogListener>> it2 = this.mListeners.entrySet().iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Map.Entry<String, DfuLogListener> entry2 = it2.next();
                if (entry2.getValue() == listener) {
                    this.mListeners.remove(entry2.getKey());
                    break;
                }
            }
            return this.mGlobalLogListener == null && this.mListeners.isEmpty();
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String address = intent.getStringExtra(DfuBaseService.EXTRA_DEVICE_ADDRESS);
            DfuLogListener globalListener = this.mGlobalLogListener;
            DfuLogListener deviceListener = this.mListeners.get(address);
            if (globalListener == null && deviceListener == null) {
                return;
            }
            int level = intent.getIntExtra(DfuBaseService.EXTRA_LOG_LEVEL, 0);
            String message = intent.getStringExtra(DfuBaseService.EXTRA_LOG_MESSAGE);
            if (globalListener != null) {
                globalListener.onLogEvent(address, level, message);
            }
            if (deviceListener != null) {
                deviceListener.onLogEvent(address, level, message);
            }
        }
    }

    /* loaded from: classes19.dex */
    private static class ProgressBroadcastsReceiver extends BroadcastReceiver {
        private DfuProgressListener mGlobalProgressListener;
        private final Map<String, DfuProgressListener> mListeners;

        private ProgressBroadcastsReceiver() {
            this.mListeners = new HashMap();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setProgressListener(DfuProgressListener globalProgressListener) {
            this.mGlobalProgressListener = globalProgressListener;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setProgressListener(String deviceAddress, DfuProgressListener listener) {
            this.mListeners.put(deviceAddress, listener);
            this.mListeners.put(BootloaderScannerFactory.getIncrementedAddress(deviceAddress), listener);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean removeProgressListener(DfuProgressListener listener) {
            if (this.mGlobalProgressListener == listener) {
                this.mGlobalProgressListener = null;
            }
            Iterator<Map.Entry<String, DfuProgressListener>> it = this.mListeners.entrySet().iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                Map.Entry<String, DfuProgressListener> entry = it.next();
                if (entry.getValue() == listener) {
                    this.mListeners.remove(entry.getKey());
                    break;
                }
            }
            Iterator<Map.Entry<String, DfuProgressListener>> it2 = this.mListeners.entrySet().iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Map.Entry<String, DfuProgressListener> entry2 = it2.next();
                if (entry2.getValue() == listener) {
                    this.mListeners.remove(entry2.getKey());
                    break;
                }
            }
            return this.mGlobalProgressListener == null && this.mListeners.isEmpty();
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action;
            char c;
            String address = intent.getStringExtra(DfuBaseService.EXTRA_DEVICE_ADDRESS);
            if (address == null) {
                return;
            }
            DfuProgressListener globalListener = this.mGlobalProgressListener;
            DfuProgressListener deviceListener = this.mListeners.get(address);
            if ((globalListener == null && deviceListener == null) || (action = intent.getAction()) == null) {
                return;
            }
            switch (action.hashCode()) {
                case -2021868104:
                    if (action.equals(DfuBaseService.BROADCAST_PROGRESS)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -1282379203:
                    if (action.equals(DfuBaseService.BROADCAST_ERROR)) {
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
                    int progress = intent.getIntExtra(DfuBaseService.EXTRA_DATA, 0);
                    float speed = intent.getFloatExtra(DfuBaseService.EXTRA_SPEED_B_PER_MS, 0.0f);
                    float avgSpeed = intent.getFloatExtra(DfuBaseService.EXTRA_AVG_SPEED_B_PER_MS, 0.0f);
                    int currentPart = intent.getIntExtra(DfuBaseService.EXTRA_PART_CURRENT, 0);
                    int partsTotal = intent.getIntExtra(DfuBaseService.EXTRA_PARTS_TOTAL, 0);
                    switch (progress) {
                        case DfuBaseService.PROGRESS_ABORTED /* -7 */:
                            if (globalListener != null) {
                                globalListener.onDeviceDisconnected(address);
                                globalListener.onDfuAborted(address);
                            }
                            if (deviceListener != null) {
                                deviceListener.onDeviceDisconnected(address);
                                deviceListener.onDfuAborted(address);
                                return;
                            }
                            return;
                        case DfuBaseService.PROGRESS_COMPLETED /* -6 */:
                            if (globalListener != null) {
                                globalListener.onDeviceDisconnected(address);
                                globalListener.onDfuCompleted(address);
                            }
                            if (deviceListener != null) {
                                deviceListener.onDeviceDisconnected(address);
                                deviceListener.onDfuCompleted(address);
                                return;
                            }
                            return;
                        case DfuBaseService.PROGRESS_DISCONNECTING /* -5 */:
                            if (globalListener != null) {
                                globalListener.onDeviceDisconnecting(address);
                            }
                            if (deviceListener != null) {
                                deviceListener.onDeviceDisconnecting(address);
                                return;
                            }
                            return;
                        case -4:
                            if (globalListener != null) {
                                globalListener.onFirmwareValidating(address);
                            }
                            if (deviceListener != null) {
                                deviceListener.onFirmwareValidating(address);
                                return;
                            }
                            return;
                        case -3:
                            if (globalListener != null) {
                                globalListener.onEnablingDfuMode(address);
                            }
                            if (deviceListener != null) {
                                deviceListener.onEnablingDfuMode(address);
                                return;
                            }
                            return;
                        case -2:
                            if (globalListener != null) {
                                globalListener.onDeviceConnected(address);
                                globalListener.onDfuProcessStarting(address);
                            }
                            if (deviceListener != null) {
                                deviceListener.onDeviceConnected(address);
                                deviceListener.onDfuProcessStarting(address);
                                return;
                            }
                            return;
                        case -1:
                            if (globalListener != null) {
                                globalListener.onDeviceConnecting(address);
                            }
                            if (deviceListener != null) {
                                deviceListener.onDeviceConnecting(address);
                                return;
                            }
                            return;
                        default:
                            if (progress == 0) {
                                if (globalListener != null) {
                                    globalListener.onDfuProcessStarted(address);
                                }
                                if (deviceListener != null) {
                                    deviceListener.onDfuProcessStarted(address);
                                }
                            }
                            if (globalListener != null) {
                                globalListener.onProgressChanged(address, progress, speed, avgSpeed, currentPart, partsTotal);
                            }
                            if (deviceListener != null) {
                                deviceListener.onProgressChanged(address, progress, speed, avgSpeed, currentPart, partsTotal);
                                return;
                            }
                            return;
                    }
                case 1:
                    int error = intent.getIntExtra(DfuBaseService.EXTRA_DATA, 0);
                    int errorType = intent.getIntExtra(DfuBaseService.EXTRA_ERROR_TYPE, 0);
                    if (globalListener != null) {
                        globalListener.onDeviceDisconnected(address);
                    }
                    if (deviceListener != null) {
                        deviceListener.onDeviceDisconnected(address);
                    }
                    switch (errorType) {
                        case 1:
                            if (globalListener != null) {
                                globalListener.onError(address, error, errorType, GattError.parseConnectionError(error));
                            }
                            if (deviceListener != null) {
                                deviceListener.onError(address, error, errorType, GattError.parseConnectionError(error));
                                return;
                            }
                            return;
                        case 2:
                        default:
                            if (globalListener != null) {
                                globalListener.onError(address, error, errorType, GattError.parse(error));
                            }
                            if (deviceListener != null) {
                                deviceListener.onError(address, error, errorType, GattError.parse(error));
                                return;
                            }
                            return;
                        case 3:
                            if (globalListener != null) {
                                globalListener.onError(address, error, errorType, GattError.parseDfuRemoteError(error));
                            }
                            if (deviceListener != null) {
                                deviceListener.onError(address, error, errorType, GattError.parseDfuRemoteError(error));
                                return;
                            }
                            return;
                    }
                default:
                    return;
            }
        }
    }

    public static void registerProgressListener(Context context, DfuProgressListener listener) {
        if (mProgressBroadcastReceiver == null) {
            mProgressBroadcastReceiver = new ProgressBroadcastsReceiver();
            IntentFilter filter = new IntentFilter();
            filter.addAction(DfuBaseService.BROADCAST_PROGRESS);
            filter.addAction(DfuBaseService.BROADCAST_ERROR);
            LocalBroadcastManager.getInstance(context).registerReceiver(mProgressBroadcastReceiver, filter);
        }
        mProgressBroadcastReceiver.setProgressListener(listener);
    }

    public static void registerProgressListener(Context context, DfuProgressListener listener, String deviceAddress) {
        if (mProgressBroadcastReceiver == null) {
            mProgressBroadcastReceiver = new ProgressBroadcastsReceiver();
            IntentFilter filter = new IntentFilter();
            filter.addAction(DfuBaseService.BROADCAST_PROGRESS);
            filter.addAction(DfuBaseService.BROADCAST_ERROR);
            LocalBroadcastManager.getInstance(context).registerReceiver(mProgressBroadcastReceiver, filter);
        }
        mProgressBroadcastReceiver.setProgressListener(deviceAddress, listener);
    }

    public static void unregisterProgressListener(Context context, DfuProgressListener listener) {
        if (mProgressBroadcastReceiver != null) {
            boolean empty = mProgressBroadcastReceiver.removeProgressListener(listener);
            if (empty) {
                LocalBroadcastManager.getInstance(context).unregisterReceiver(mProgressBroadcastReceiver);
                mProgressBroadcastReceiver = null;
            }
        }
    }

    public static void registerLogListener(Context context, DfuLogListener listener) {
        if (mLogBroadcastReceiver == null) {
            mLogBroadcastReceiver = new LogBroadcastReceiver();
            IntentFilter filter = new IntentFilter();
            filter.addAction(DfuBaseService.BROADCAST_LOG);
            LocalBroadcastManager.getInstance(context).registerReceiver(mLogBroadcastReceiver, filter);
        }
        mLogBroadcastReceiver.setLogListener(listener);
    }

    public static void registerLogListener(Context context, DfuLogListener listener, String deviceAddress) {
        if (mLogBroadcastReceiver == null) {
            mLogBroadcastReceiver = new LogBroadcastReceiver();
            IntentFilter filter = new IntentFilter();
            filter.addAction(DfuBaseService.BROADCAST_LOG);
            LocalBroadcastManager.getInstance(context).registerReceiver(mLogBroadcastReceiver, filter);
        }
        mLogBroadcastReceiver.setLogListener(deviceAddress, listener);
    }

    public static void unregisterLogListener(Context context, DfuLogListener listener) {
        if (mLogBroadcastReceiver != null) {
            boolean empty = mLogBroadcastReceiver.removeLogListener(listener);
            if (empty) {
                LocalBroadcastManager.getInstance(context).unregisterReceiver(mLogBroadcastReceiver);
                mLogBroadcastReceiver = null;
            }
        }
    }
}
