package net.osmand.aidlapi;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import net.osmand.aidlapi.IOsmAndAidlCallback;
import net.osmand.aidlapi.navigation.ANavigationUpdateParams;
import net.osmand.aidlapi.navigation.ANavigationVoiceRouterMessageParams;

/* loaded from: classes6.dex */
public interface IOsmAndAidlInterface extends IInterface {
    public static final String DESCRIPTOR = "net.osmand.aidlapi.IOsmAndAidlInterface";

    long registerForNavigationUpdates(ANavigationUpdateParams aNavigationUpdateParams, IOsmAndAidlCallback iOsmAndAidlCallback) throws RemoteException;

    long registerForVoiceRouterMessages(ANavigationVoiceRouterMessageParams aNavigationVoiceRouterMessageParams, IOsmAndAidlCallback iOsmAndAidlCallback) throws RemoteException;

    /* loaded from: classes6.dex */
    public static class Default implements IOsmAndAidlInterface {
        @Override // net.osmand.aidlapi.IOsmAndAidlInterface
        public long registerForNavigationUpdates(ANavigationUpdateParams params, IOsmAndAidlCallback callback) throws RemoteException {
            return 0L;
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlInterface
        public long registerForVoiceRouterMessages(ANavigationVoiceRouterMessageParams params, IOsmAndAidlCallback callback) throws RemoteException {
            return 0L;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    /* loaded from: classes6.dex */
    public static abstract class Stub extends Binder implements IOsmAndAidlInterface {
        static final int TRANSACTION_registerForNavigationUpdates = 66;
        static final int TRANSACTION_registerForVoiceRouterMessages = 72;

        public Stub() {
            attachInterface(this, IOsmAndAidlInterface.DESCRIPTOR);
        }

        public static IOsmAndAidlInterface asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IOsmAndAidlInterface.DESCRIPTOR);
            if (iin != null && (iin instanceof IOsmAndAidlInterface)) {
                return (IOsmAndAidlInterface) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IOsmAndAidlInterface.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IOsmAndAidlInterface.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 66:
                            ANavigationUpdateParams _arg0 = (ANavigationUpdateParams) _Parcel.readTypedObject(data, ANavigationUpdateParams.CREATOR);
                            IOsmAndAidlCallback _arg1 = IOsmAndAidlCallback.Stub.asInterface(data.readStrongBinder());
                            long _result = registerForNavigationUpdates(_arg0, _arg1);
                            reply.writeNoException();
                            reply.writeLong(_result);
                            return true;
                        case 72:
                            ANavigationVoiceRouterMessageParams _arg02 = (ANavigationVoiceRouterMessageParams) _Parcel.readTypedObject(data, ANavigationVoiceRouterMessageParams.CREATOR);
                            IOsmAndAidlCallback _arg12 = IOsmAndAidlCallback.Stub.asInterface(data.readStrongBinder());
                            long _result2 = registerForVoiceRouterMessages(_arg02, _arg12);
                            reply.writeNoException();
                            reply.writeLong(_result2);
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        /* loaded from: classes6.dex */
        private static class Proxy implements IOsmAndAidlInterface {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IOsmAndAidlInterface.DESCRIPTOR;
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlInterface
            public long registerForNavigationUpdates(ANavigationUpdateParams params, IOsmAndAidlCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlInterface.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, params, 0);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(66, _data, _reply, 0);
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlInterface
            public long registerForVoiceRouterMessages(ANavigationVoiceRouterMessageParams params, IOsmAndAidlCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlInterface.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, params, 0);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(72, _data, _reply, 0);
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }

    /* loaded from: classes6.dex */
    public static class _Parcel {
        /* JADX INFO: Access modifiers changed from: private */
        public static <T> T readTypedObject(Parcel parcel, Parcelable.Creator<T> c) {
            if (parcel.readInt() != 0) {
                return c.createFromParcel(parcel);
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static <T extends Parcelable> void writeTypedObject(Parcel parcel, T value, int parcelableFlags) {
            if (value != null) {
                parcel.writeInt(1);
                value.writeToParcel(parcel, parcelableFlags);
            } else {
                parcel.writeInt(0);
            }
        }
    }
}
