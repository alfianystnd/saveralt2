package lineageos.weatherservice;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import lineageos.weather.RequestInfo;
import lineageos.weatherservice.IWeatherProviderServiceClient;

/* loaded from: classes11.dex */
public interface IWeatherProviderService extends IInterface {
    public static final String DESCRIPTOR = "lineageos.weatherservice.IWeatherProviderService";

    void cancelOngoingRequests() throws RemoteException;

    void cancelRequest(int i) throws RemoteException;

    void processCityNameLookupRequest(RequestInfo requestInfo) throws RemoteException;

    void processWeatherUpdateRequest(RequestInfo requestInfo) throws RemoteException;

    void setServiceClient(IWeatherProviderServiceClient iWeatherProviderServiceClient) throws RemoteException;

    /* loaded from: classes11.dex */
    public static class Default implements IWeatherProviderService {
        @Override // lineageos.weatherservice.IWeatherProviderService
        public void processWeatherUpdateRequest(RequestInfo request) throws RemoteException {
        }

        @Override // lineageos.weatherservice.IWeatherProviderService
        public void processCityNameLookupRequest(RequestInfo request) throws RemoteException {
        }

        @Override // lineageos.weatherservice.IWeatherProviderService
        public void setServiceClient(IWeatherProviderServiceClient client) throws RemoteException {
        }

        @Override // lineageos.weatherservice.IWeatherProviderService
        public void cancelOngoingRequests() throws RemoteException {
        }

        @Override // lineageos.weatherservice.IWeatherProviderService
        public void cancelRequest(int requestId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    /* loaded from: classes11.dex */
    public static abstract class Stub extends Binder implements IWeatherProviderService {
        static final int TRANSACTION_cancelOngoingRequests = 4;
        static final int TRANSACTION_cancelRequest = 5;
        static final int TRANSACTION_processCityNameLookupRequest = 2;
        static final int TRANSACTION_processWeatherUpdateRequest = 1;
        static final int TRANSACTION_setServiceClient = 3;

        public Stub() {
            attachInterface(this, IWeatherProviderService.DESCRIPTOR);
        }

        public static IWeatherProviderService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IWeatherProviderService.DESCRIPTOR);
            if (iin != null && (iin instanceof IWeatherProviderService)) {
                return (IWeatherProviderService) iin;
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
                data.enforceInterface(IWeatherProviderService.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IWeatherProviderService.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            RequestInfo _arg0 = (RequestInfo) _Parcel.readTypedObject(data, RequestInfo.CREATOR);
                            processWeatherUpdateRequest(_arg0);
                            reply.writeNoException();
                            return true;
                        case 2:
                            RequestInfo _arg02 = (RequestInfo) _Parcel.readTypedObject(data, RequestInfo.CREATOR);
                            processCityNameLookupRequest(_arg02);
                            reply.writeNoException();
                            return true;
                        case 3:
                            IWeatherProviderServiceClient _arg03 = IWeatherProviderServiceClient.Stub.asInterface(data.readStrongBinder());
                            setServiceClient(_arg03);
                            reply.writeNoException();
                            return true;
                        case 4:
                            cancelOngoingRequests();
                            reply.writeNoException();
                            return true;
                        case 5:
                            int _arg04 = data.readInt();
                            cancelRequest(_arg04);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        /* loaded from: classes11.dex */
        private static class Proxy implements IWeatherProviderService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IWeatherProviderService.DESCRIPTOR;
            }

            @Override // lineageos.weatherservice.IWeatherProviderService
            public void processWeatherUpdateRequest(RequestInfo request) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IWeatherProviderService.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, request, 0);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // lineageos.weatherservice.IWeatherProviderService
            public void processCityNameLookupRequest(RequestInfo request) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IWeatherProviderService.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, request, 0);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // lineageos.weatherservice.IWeatherProviderService
            public void setServiceClient(IWeatherProviderServiceClient client) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IWeatherProviderService.DESCRIPTOR);
                    _data.writeStrongInterface(client);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // lineageos.weatherservice.IWeatherProviderService
            public void cancelOngoingRequests() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IWeatherProviderService.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // lineageos.weatherservice.IWeatherProviderService
            public void cancelRequest(int requestId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IWeatherProviderService.DESCRIPTOR);
                    _data.writeInt(requestId);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }

    /* loaded from: classes11.dex */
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
