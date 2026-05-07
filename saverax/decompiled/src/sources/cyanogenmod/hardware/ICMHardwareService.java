package cyanogenmod.hardware;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import cyanogenmod.hardware.IThermalListenerCallback;

/* loaded from: classes19.dex */
public interface ICMHardwareService extends IInterface {
    boolean get(int i) throws RemoteException;

    int getColorBalance() throws RemoteException;

    int getColorBalanceMax() throws RemoteException;

    int getColorBalanceMin() throws RemoteException;

    DisplayMode getCurrentDisplayMode() throws RemoteException;

    DisplayMode getDefaultDisplayMode() throws RemoteException;

    HSIC getDefaultPictureAdjustment() throws RemoteException;

    int[] getDisplayColorCalibration() throws RemoteException;

    int[] getDisplayGammaCalibration(int i) throws RemoteException;

    DisplayMode[] getDisplayModes() throws RemoteException;

    String getLtoDestination() throws RemoteException;

    long getLtoDownloadInterval() throws RemoteException;

    String getLtoSource() throws RemoteException;

    int getNumGammaControls() throws RemoteException;

    HSIC getPictureAdjustment() throws RemoteException;

    float[] getPictureAdjustmentRanges() throws RemoteException;

    String getSerialNumber() throws RemoteException;

    int getSupportedFeatures() throws RemoteException;

    int getThermalState() throws RemoteException;

    String getUniqueDeviceId() throws RemoteException;

    int[] getVibratorIntensity() throws RemoteException;

    boolean isSunlightEnhancementSelfManaged() throws RemoteException;

    byte[] readPersistentBytes(String str) throws RemoteException;

    boolean registerThermalListener(IThermalListenerCallback iThermalListenerCallback) throws RemoteException;

    boolean requireAdaptiveBacklightForSunlightEnhancement() throws RemoteException;

    boolean set(int i, boolean z) throws RemoteException;

    boolean setColorBalance(int i) throws RemoteException;

    boolean setDisplayColorCalibration(int[] iArr) throws RemoteException;

    boolean setDisplayGammaCalibration(int i, int[] iArr) throws RemoteException;

    boolean setDisplayMode(DisplayMode displayMode, boolean z) throws RemoteException;

    boolean setPictureAdjustment(HSIC hsic) throws RemoteException;

    boolean setVibratorIntensity(int i) throws RemoteException;

    boolean unRegisterThermalListener(IThermalListenerCallback iThermalListenerCallback) throws RemoteException;

    boolean writePersistentBytes(String str, byte[] bArr) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements ICMHardwareService {
        private static final String DESCRIPTOR = "cyanogenmod.hardware.ICMHardwareService";
        static final int TRANSACTION_get = 2;
        static final int TRANSACTION_getColorBalance = 29;
        static final int TRANSACTION_getColorBalanceMax = 28;
        static final int TRANSACTION_getColorBalanceMin = 27;
        static final int TRANSACTION_getCurrentDisplayMode = 17;
        static final int TRANSACTION_getDefaultDisplayMode = 18;
        static final int TRANSACTION_getDefaultPictureAdjustment = 32;
        static final int TRANSACTION_getDisplayColorCalibration = 4;
        static final int TRANSACTION_getDisplayGammaCalibration = 7;
        static final int TRANSACTION_getDisplayModes = 16;
        static final int TRANSACTION_getLtoDestination = 12;
        static final int TRANSACTION_getLtoDownloadInterval = 13;
        static final int TRANSACTION_getLtoSource = 11;
        static final int TRANSACTION_getNumGammaControls = 6;
        static final int TRANSACTION_getPictureAdjustment = 31;
        static final int TRANSACTION_getPictureAdjustmentRanges = 34;
        static final int TRANSACTION_getSerialNumber = 14;
        static final int TRANSACTION_getSupportedFeatures_0 = 1;
        static final int TRANSACTION_getThermalState = 22;
        static final int TRANSACTION_getUniqueDeviceId = 26;
        static final int TRANSACTION_getVibratorIntensity = 9;
        static final int TRANSACTION_isSunlightEnhancementSelfManaged = 25;
        static final int TRANSACTION_readPersistentBytes = 21;
        static final int TRANSACTION_registerThermalListener = 23;
        static final int TRANSACTION_requireAdaptiveBacklightForSunlightEnhancement = 15;
        static final int TRANSACTION_set = 3;
        static final int TRANSACTION_setColorBalance = 30;
        static final int TRANSACTION_setDisplayColorCalibration = 5;
        static final int TRANSACTION_setDisplayGammaCalibration = 8;
        static final int TRANSACTION_setDisplayMode = 19;
        static final int TRANSACTION_setPictureAdjustment = 33;
        static final int TRANSACTION_setVibratorIntensity = 10;
        static final int TRANSACTION_unRegisterThermalListener = 24;
        static final int TRANSACTION_writePersistentBytes = 20;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static ICMHardwareService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof ICMHardwareService)) {
                return (ICMHardwareService) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            DisplayMode displayMode;
            HSIC hsic;
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    int supportedFeatures = getSupportedFeatures();
                    parcel2.writeNoException();
                    parcel2.writeInt(supportedFeatures);
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean z = get(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(z ? 1 : 0);
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean z2 = set(parcel.readInt(), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    parcel2.writeInt(z2 ? 1 : 0);
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    int[] displayColorCalibration = getDisplayColorCalibration();
                    parcel2.writeNoException();
                    parcel2.writeIntArray(displayColorCalibration);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean displayColorCalibration2 = setDisplayColorCalibration(parcel.createIntArray());
                    parcel2.writeNoException();
                    parcel2.writeInt(displayColorCalibration2 ? 1 : 0);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    int numGammaControls = getNumGammaControls();
                    parcel2.writeNoException();
                    parcel2.writeInt(numGammaControls);
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    int[] displayGammaCalibration = getDisplayGammaCalibration(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeIntArray(displayGammaCalibration);
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean displayGammaCalibration2 = setDisplayGammaCalibration(parcel.readInt(), parcel.createIntArray());
                    parcel2.writeNoException();
                    parcel2.writeInt(displayGammaCalibration2 ? 1 : 0);
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    int[] vibratorIntensity = getVibratorIntensity();
                    parcel2.writeNoException();
                    parcel2.writeIntArray(vibratorIntensity);
                    return true;
                case 10:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean vibratorIntensity2 = setVibratorIntensity(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(vibratorIntensity2 ? 1 : 0);
                    return true;
                case 11:
                    parcel.enforceInterface(DESCRIPTOR);
                    String ltoSource = getLtoSource();
                    parcel2.writeNoException();
                    parcel2.writeString(ltoSource);
                    return true;
                case 12:
                    parcel.enforceInterface(DESCRIPTOR);
                    String ltoDestination = getLtoDestination();
                    parcel2.writeNoException();
                    parcel2.writeString(ltoDestination);
                    return true;
                case 13:
                    parcel.enforceInterface(DESCRIPTOR);
                    long ltoDownloadInterval = getLtoDownloadInterval();
                    parcel2.writeNoException();
                    parcel2.writeLong(ltoDownloadInterval);
                    return true;
                case 14:
                    parcel.enforceInterface(DESCRIPTOR);
                    String serialNumber = getSerialNumber();
                    parcel2.writeNoException();
                    parcel2.writeString(serialNumber);
                    return true;
                case 15:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean requireAdaptiveBacklightForSunlightEnhancement = requireAdaptiveBacklightForSunlightEnhancement();
                    parcel2.writeNoException();
                    parcel2.writeInt(requireAdaptiveBacklightForSunlightEnhancement ? 1 : 0);
                    return true;
                case 16:
                    parcel.enforceInterface(DESCRIPTOR);
                    DisplayMode[] displayModes = getDisplayModes();
                    parcel2.writeNoException();
                    parcel2.writeTypedArray(displayModes, 1);
                    return true;
                case 17:
                    parcel.enforceInterface(DESCRIPTOR);
                    DisplayMode currentDisplayMode = getCurrentDisplayMode();
                    parcel2.writeNoException();
                    if (currentDisplayMode != null) {
                        parcel2.writeInt(1);
                        currentDisplayMode.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 18:
                    parcel.enforceInterface(DESCRIPTOR);
                    DisplayMode defaultDisplayMode = getDefaultDisplayMode();
                    parcel2.writeNoException();
                    if (defaultDisplayMode != null) {
                        parcel2.writeInt(1);
                        defaultDisplayMode.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 19:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        displayMode = DisplayMode.CREATOR.createFromParcel(parcel);
                    } else {
                        displayMode = null;
                    }
                    boolean displayMode2 = setDisplayMode(displayMode, parcel.readInt() != 0);
                    parcel2.writeNoException();
                    parcel2.writeInt(displayMode2 ? 1 : 0);
                    return true;
                case 20:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean writePersistentBytes = writePersistentBytes(parcel.readString(), parcel.createByteArray());
                    parcel2.writeNoException();
                    parcel2.writeInt(writePersistentBytes ? 1 : 0);
                    return true;
                case 21:
                    parcel.enforceInterface(DESCRIPTOR);
                    byte[] readPersistentBytes = readPersistentBytes(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeByteArray(readPersistentBytes);
                    return true;
                case 22:
                    parcel.enforceInterface(DESCRIPTOR);
                    int thermalState = getThermalState();
                    parcel2.writeNoException();
                    parcel2.writeInt(thermalState);
                    return true;
                case 23:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean registerThermalListener = registerThermalListener(IThermalListenerCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    parcel2.writeInt(registerThermalListener ? 1 : 0);
                    return true;
                case 24:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean unRegisterThermalListener = unRegisterThermalListener(IThermalListenerCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    parcel2.writeInt(unRegisterThermalListener ? 1 : 0);
                    return true;
                case 25:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isSunlightEnhancementSelfManaged = isSunlightEnhancementSelfManaged();
                    parcel2.writeNoException();
                    parcel2.writeInt(isSunlightEnhancementSelfManaged ? 1 : 0);
                    return true;
                case 26:
                    parcel.enforceInterface(DESCRIPTOR);
                    String uniqueDeviceId = getUniqueDeviceId();
                    parcel2.writeNoException();
                    parcel2.writeString(uniqueDeviceId);
                    return true;
                case 27:
                    parcel.enforceInterface(DESCRIPTOR);
                    int colorBalanceMin = getColorBalanceMin();
                    parcel2.writeNoException();
                    parcel2.writeInt(colorBalanceMin);
                    return true;
                case 28:
                    parcel.enforceInterface(DESCRIPTOR);
                    int colorBalanceMax = getColorBalanceMax();
                    parcel2.writeNoException();
                    parcel2.writeInt(colorBalanceMax);
                    return true;
                case 29:
                    parcel.enforceInterface(DESCRIPTOR);
                    int colorBalance = getColorBalance();
                    parcel2.writeNoException();
                    parcel2.writeInt(colorBalance);
                    return true;
                case 30:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean colorBalance2 = setColorBalance(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(colorBalance2 ? 1 : 0);
                    return true;
                case 31:
                    parcel.enforceInterface(DESCRIPTOR);
                    HSIC pictureAdjustment = getPictureAdjustment();
                    parcel2.writeNoException();
                    if (pictureAdjustment != null) {
                        parcel2.writeInt(1);
                        pictureAdjustment.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 32:
                    parcel.enforceInterface(DESCRIPTOR);
                    HSIC defaultPictureAdjustment = getDefaultPictureAdjustment();
                    parcel2.writeNoException();
                    if (defaultPictureAdjustment != null) {
                        parcel2.writeInt(1);
                        defaultPictureAdjustment.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 33:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        hsic = HSIC.CREATOR.createFromParcel(parcel);
                    } else {
                        hsic = null;
                    }
                    boolean pictureAdjustment2 = setPictureAdjustment(hsic);
                    parcel2.writeNoException();
                    parcel2.writeInt(pictureAdjustment2 ? 1 : 0);
                    return true;
                case 34:
                    parcel.enforceInterface(DESCRIPTOR);
                    float[] pictureAdjustmentRanges = getPictureAdjustmentRanges();
                    parcel2.writeNoException();
                    parcel2.writeFloatArray(pictureAdjustmentRanges);
                    return true;
                case 1598968902:
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements ICMHardwareService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int getSupportedFeatures() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean get(int feature) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(feature);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean set(int feature, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(feature);
                    _data.writeInt(enable ? 1 : 0);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int[] getDisplayColorCalibration() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    int[] _result = _reply.createIntArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean setDisplayColorCalibration(int[] rgb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeIntArray(rgb);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int getNumGammaControls() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int[] getDisplayGammaCalibration(int idx) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(idx);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    int[] _result = _reply.createIntArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean setDisplayGammaCalibration(int idx, int[] rgb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(idx);
                    _data.writeIntArray(rgb);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int[] getVibratorIntensity() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    int[] _result = _reply.createIntArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean setVibratorIntensity(int intensity) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(intensity);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public String getLtoSource() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public String getLtoDestination() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public long getLtoDownloadInterval() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public String getSerialNumber() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean requireAdaptiveBacklightForSunlightEnhancement() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public DisplayMode[] getDisplayModes() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                    DisplayMode[] _result = (DisplayMode[]) _reply.createTypedArray(DisplayMode.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public DisplayMode getCurrentDisplayMode() throws RemoteException {
                DisplayMode _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = DisplayMode.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public DisplayMode getDefaultDisplayMode() throws RemoteException {
                DisplayMode _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(18, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = DisplayMode.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean setDisplayMode(DisplayMode mode, boolean makeDefault) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (mode != null) {
                        _data.writeInt(1);
                        mode.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    _data.writeInt(makeDefault ? 1 : 0);
                    this.mRemote.transact(19, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean writePersistentBytes(String key, byte[] bytes) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(key);
                    _data.writeByteArray(bytes);
                    this.mRemote.transact(20, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public byte[] readPersistentBytes(String key) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(key);
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                    byte[] _result = _reply.createByteArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int getThermalState() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(22, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean registerThermalListener(IThermalListenerCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(callback != null ? callback.asBinder() : null);
                    this.mRemote.transact(23, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean unRegisterThermalListener(IThermalListenerCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(callback != null ? callback.asBinder() : null);
                    this.mRemote.transact(24, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean isSunlightEnhancementSelfManaged() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(25, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public String getUniqueDeviceId() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(26, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int getColorBalanceMin() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(27, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int getColorBalanceMax() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(28, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public int getColorBalance() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(29, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean setColorBalance(int value) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(value);
                    this.mRemote.transact(30, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public HSIC getPictureAdjustment() throws RemoteException {
                HSIC _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(31, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = HSIC.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public HSIC getDefaultPictureAdjustment() throws RemoteException {
                HSIC _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(32, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = HSIC.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public boolean setPictureAdjustment(HSIC hsic) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (hsic != null) {
                        _data.writeInt(1);
                        hsic.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(33, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ICMHardwareService
            public float[] getPictureAdjustmentRanges() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(34, _data, _reply, 0);
                    _reply.readException();
                    float[] _result = _reply.createFloatArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
