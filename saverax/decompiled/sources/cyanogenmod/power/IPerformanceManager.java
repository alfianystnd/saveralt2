package cyanogenmod.power;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes19.dex */
public interface IPerformanceManager extends IInterface {
    void cpuBoost(int i) throws RemoteException;

    int getNumberOfProfiles() throws RemoteException;

    int getPowerProfile() throws RemoteException;

    boolean getProfileHasAppProfiles(int i) throws RemoteException;

    boolean setPowerProfile(int i) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements IPerformanceManager {
        private static final String DESCRIPTOR = "cyanogenmod.power.IPerformanceManager";
        static final int TRANSACTION_cpuBoost_0 = 1;
        static final int TRANSACTION_getNumberOfProfiles = 4;
        static final int TRANSACTION_getPowerProfile = 3;
        static final int TRANSACTION_getProfileHasAppProfiles = 5;
        static final int TRANSACTION_setPowerProfile = 2;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IPerformanceManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IPerformanceManager)) {
                return (IPerformanceManager) iin;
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
                    cpuBoost(parcel.readInt());
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean powerProfile = setPowerProfile(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(powerProfile ? 1 : 0);
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    int powerProfile2 = getPowerProfile();
                    parcel2.writeNoException();
                    parcel2.writeInt(powerProfile2);
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    int numberOfProfiles = getNumberOfProfiles();
                    parcel2.writeNoException();
                    parcel2.writeInt(numberOfProfiles);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean profileHasAppProfiles = getProfileHasAppProfiles(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(profileHasAppProfiles ? 1 : 0);
                    return true;
                case 1598968902:
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements IPerformanceManager {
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

            @Override // cyanogenmod.power.IPerformanceManager
            public void cpuBoost(int duration) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(duration);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.power.IPerformanceManager
            public boolean setPowerProfile(int profile) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(profile);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.power.IPerformanceManager
            public int getPowerProfile() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.power.IPerformanceManager
            public int getNumberOfProfiles() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.power.IPerformanceManager
            public boolean getProfileHasAppProfiles(int profile) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(profile);
                    this.mRemote.transact(5, _data, _reply, 0);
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
