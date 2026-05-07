package cyanogenmod.app;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.telephony.SubscriptionInfo;
import java.util.List;

/* loaded from: classes19.dex */
public interface ICMTelephonyManager extends IInterface {
    List<SubscriptionInfo> getSubInformation() throws RemoteException;

    boolean isDataConnectionEnabled() throws RemoteException;

    boolean isDataConnectionSelectedOnSub(int i) throws RemoteException;

    boolean isSubActive(int i) throws RemoteException;

    void setDataConnectionSelectedOnSub(int i) throws RemoteException;

    void setDataConnectionState(boolean z) throws RemoteException;

    void setDefaultPhoneSub(int i) throws RemoteException;

    void setDefaultSmsSub(int i) throws RemoteException;

    void setSubState(int i, boolean z) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements ICMTelephonyManager {
        private static final String DESCRIPTOR = "cyanogenmod.app.ICMTelephonyManager";
        static final int TRANSACTION_getSubInformation_0 = 1;
        static final int TRANSACTION_isDataConnectionEnabled = 4;
        static final int TRANSACTION_isDataConnectionSelectedOnSub = 3;
        static final int TRANSACTION_isSubActive = 2;
        static final int TRANSACTION_setDataConnectionSelectedOnSub = 6;
        static final int TRANSACTION_setDataConnectionState = 7;
        static final int TRANSACTION_setDefaultPhoneSub = 8;
        static final int TRANSACTION_setDefaultSmsSub = 9;
        static final int TRANSACTION_setSubState = 5;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static ICMTelephonyManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof ICMTelephonyManager)) {
                return (ICMTelephonyManager) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    List<SubscriptionInfo> subInformation = getSubInformation();
                    parcel2.writeNoException();
                    parcel2.writeTypedList(subInformation);
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isSubActive = isSubActive(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(isSubActive ? 1 : 0);
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isDataConnectionSelectedOnSub = isDataConnectionSelectedOnSub(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(isDataConnectionSelectedOnSub ? 1 : 0);
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isDataConnectionEnabled = isDataConnectionEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(isDataConnectionEnabled ? 1 : 0);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    setSubState(parcel.readInt(), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    setDataConnectionSelectedOnSub(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    setDataConnectionState(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    setDefaultPhoneSub(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    setDefaultSmsSub(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 1598968902:
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements ICMTelephonyManager {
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

            @Override // cyanogenmod.app.ICMTelephonyManager
            public List<SubscriptionInfo> getSubInformation() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    List<SubscriptionInfo> _result = _reply.createTypedArrayList(SubscriptionInfo.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICMTelephonyManager
            public boolean isSubActive(int subId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(subId);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICMTelephonyManager
            public boolean isDataConnectionSelectedOnSub(int subId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(subId);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICMTelephonyManager
            public boolean isDataConnectionEnabled() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICMTelephonyManager
            public void setSubState(int subId, boolean state) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(subId);
                    _data.writeInt(state ? 1 : 0);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICMTelephonyManager
            public void setDataConnectionSelectedOnSub(int subId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(subId);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICMTelephonyManager
            public void setDataConnectionState(boolean state) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(state ? 1 : 0);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICMTelephonyManager
            public void setDefaultPhoneSub(int subId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(subId);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICMTelephonyManager
            public void setDefaultSmsSub(int subId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(subId);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
