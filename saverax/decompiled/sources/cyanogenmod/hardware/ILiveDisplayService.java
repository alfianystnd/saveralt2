package cyanogenmod.hardware;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes19.dex */
public interface ILiveDisplayService extends IInterface {
    float[] getColorAdjustment() throws RemoteException;

    int getColorTemperature() throws RemoteException;

    LiveDisplayConfig getConfig() throws RemoteException;

    int getDayColorTemperature() throws RemoteException;

    HSIC getDefaultPictureAdjustment() throws RemoteException;

    int getMode() throws RemoteException;

    int getNightColorTemperature() throws RemoteException;

    HSIC getPictureAdjustment() throws RemoteException;

    boolean isAutoContrastEnabled() throws RemoteException;

    boolean isAutomaticOutdoorModeEnabled() throws RemoteException;

    boolean isCABCEnabled() throws RemoteException;

    boolean isColorEnhancementEnabled() throws RemoteException;

    boolean setAutoContrastEnabled(boolean z) throws RemoteException;

    boolean setAutomaticOutdoorModeEnabled(boolean z) throws RemoteException;

    boolean setCABCEnabled(boolean z) throws RemoteException;

    boolean setColorAdjustment(float[] fArr) throws RemoteException;

    boolean setColorEnhancementEnabled(boolean z) throws RemoteException;

    boolean setDayColorTemperature(int i) throws RemoteException;

    boolean setMode(int i) throws RemoteException;

    boolean setNightColorTemperature(int i) throws RemoteException;

    boolean setPictureAdjustment(HSIC hsic) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements ILiveDisplayService {
        private static final String DESCRIPTOR = "cyanogenmod.hardware.ILiveDisplayService";
        static final int TRANSACTION_getColorAdjustment = 4;
        static final int TRANSACTION_getColorTemperature = 16;
        static final int TRANSACTION_getConfig_0 = 1;
        static final int TRANSACTION_getDayColorTemperature = 12;
        static final int TRANSACTION_getDefaultPictureAdjustment = 20;
        static final int TRANSACTION_getMode_1 = 2;
        static final int TRANSACTION_getNightColorTemperature = 14;
        static final int TRANSACTION_getPictureAdjustment = 19;
        static final int TRANSACTION_isAutoContrastEnabled = 6;
        static final int TRANSACTION_isAutomaticOutdoorModeEnabled = 17;
        static final int TRANSACTION_isCABCEnabled = 8;
        static final int TRANSACTION_isColorEnhancementEnabled = 10;
        static final int TRANSACTION_setAutoContrastEnabled = 7;
        static final int TRANSACTION_setAutomaticOutdoorModeEnabled = 18;
        static final int TRANSACTION_setCABCEnabled = 9;
        static final int TRANSACTION_setColorAdjustment = 5;
        static final int TRANSACTION_setColorEnhancementEnabled = 11;
        static final int TRANSACTION_setDayColorTemperature = 13;
        static final int TRANSACTION_setMode = 3;
        static final int TRANSACTION_setNightColorTemperature = 15;
        static final int TRANSACTION_setPictureAdjustment = 21;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static ILiveDisplayService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof ILiveDisplayService)) {
                return (ILiveDisplayService) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            HSIC hsic;
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    LiveDisplayConfig config = getConfig();
                    parcel2.writeNoException();
                    if (config != null) {
                        parcel2.writeInt(1);
                        config.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    int mode = getMode();
                    parcel2.writeNoException();
                    parcel2.writeInt(mode);
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean mode2 = setMode(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(mode2 ? 1 : 0);
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    float[] colorAdjustment = getColorAdjustment();
                    parcel2.writeNoException();
                    parcel2.writeFloatArray(colorAdjustment);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean colorAdjustment2 = setColorAdjustment(parcel.createFloatArray());
                    parcel2.writeNoException();
                    parcel2.writeInt(colorAdjustment2 ? 1 : 0);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isAutoContrastEnabled = isAutoContrastEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(isAutoContrastEnabled ? 1 : 0);
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean autoContrastEnabled = setAutoContrastEnabled(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    parcel2.writeInt(autoContrastEnabled ? 1 : 0);
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isCABCEnabled = isCABCEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(isCABCEnabled ? 1 : 0);
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean cABCEnabled = setCABCEnabled(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    parcel2.writeInt(cABCEnabled ? 1 : 0);
                    return true;
                case 10:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isColorEnhancementEnabled = isColorEnhancementEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(isColorEnhancementEnabled ? 1 : 0);
                    return true;
                case 11:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean colorEnhancementEnabled = setColorEnhancementEnabled(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    parcel2.writeInt(colorEnhancementEnabled ? 1 : 0);
                    return true;
                case 12:
                    parcel.enforceInterface(DESCRIPTOR);
                    int dayColorTemperature = getDayColorTemperature();
                    parcel2.writeNoException();
                    parcel2.writeInt(dayColorTemperature);
                    return true;
                case 13:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean dayColorTemperature2 = setDayColorTemperature(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(dayColorTemperature2 ? 1 : 0);
                    return true;
                case 14:
                    parcel.enforceInterface(DESCRIPTOR);
                    int nightColorTemperature = getNightColorTemperature();
                    parcel2.writeNoException();
                    parcel2.writeInt(nightColorTemperature);
                    return true;
                case 15:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean nightColorTemperature2 = setNightColorTemperature(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(nightColorTemperature2 ? 1 : 0);
                    return true;
                case 16:
                    parcel.enforceInterface(DESCRIPTOR);
                    int colorTemperature = getColorTemperature();
                    parcel2.writeNoException();
                    parcel2.writeInt(colorTemperature);
                    return true;
                case 17:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isAutomaticOutdoorModeEnabled = isAutomaticOutdoorModeEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(isAutomaticOutdoorModeEnabled ? 1 : 0);
                    return true;
                case 18:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean automaticOutdoorModeEnabled = setAutomaticOutdoorModeEnabled(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    parcel2.writeInt(automaticOutdoorModeEnabled ? 1 : 0);
                    return true;
                case 19:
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
                case 20:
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
                case 21:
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
                case 1598968902:
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements ILiveDisplayService {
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

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public LiveDisplayConfig getConfig() throws RemoteException {
                LiveDisplayConfig _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = LiveDisplayConfig.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public int getMode() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setMode(int mode) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(mode);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public float[] getColorAdjustment() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    float[] _result = _reply.createFloatArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setColorAdjustment(float[] adj) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeFloatArray(adj);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean isAutoContrastEnabled() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setAutoContrastEnabled(boolean enabled) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(enabled ? 1 : 0);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean isCABCEnabled() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setCABCEnabled(boolean enabled) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(enabled ? 1 : 0);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean isColorEnhancementEnabled() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setColorEnhancementEnabled(boolean enabled) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(enabled ? 1 : 0);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public int getDayColorTemperature() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setDayColorTemperature(int temperature) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(temperature);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public int getNightColorTemperature() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setNightColorTemperature(int temperature) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(temperature);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public int getColorTemperature() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean isAutomaticOutdoorModeEnabled() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setAutomaticOutdoorModeEnabled(boolean enabled) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(enabled ? 1 : 0);
                    this.mRemote.transact(18, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public HSIC getPictureAdjustment() throws RemoteException {
                HSIC _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(19, _data, _reply, 0);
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

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public HSIC getDefaultPictureAdjustment() throws RemoteException {
                HSIC _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(20, _data, _reply, 0);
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

            @Override // cyanogenmod.hardware.ILiveDisplayService
            public boolean setPictureAdjustment(HSIC adj) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (adj != null) {
                        _data.writeInt(1);
                        adj.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
