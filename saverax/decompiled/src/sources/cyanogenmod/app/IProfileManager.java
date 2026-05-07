package cyanogenmod.app;

import android.app.NotificationGroup;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.ParcelUuid;
import android.os.RemoteException;

/* loaded from: classes19.dex */
public interface IProfileManager extends IInterface {
    void addNotificationGroup(NotificationGroup notificationGroup) throws RemoteException;

    boolean addProfile(Profile profile) throws RemoteException;

    Profile getActiveProfile() throws RemoteException;

    NotificationGroup getNotificationGroup(ParcelUuid parcelUuid) throws RemoteException;

    NotificationGroup getNotificationGroupForPackage(String str) throws RemoteException;

    NotificationGroup[] getNotificationGroups() throws RemoteException;

    Profile getProfile(ParcelUuid parcelUuid) throws RemoteException;

    Profile getProfileByName(String str) throws RemoteException;

    Profile[] getProfiles() throws RemoteException;

    boolean isEnabled() throws RemoteException;

    boolean notificationGroupExistsByName(String str) throws RemoteException;

    boolean profileExists(ParcelUuid parcelUuid) throws RemoteException;

    boolean profileExistsByName(String str) throws RemoteException;

    void removeNotificationGroup(NotificationGroup notificationGroup) throws RemoteException;

    boolean removeProfile(Profile profile) throws RemoteException;

    void resetAll() throws RemoteException;

    boolean setActiveProfile(ParcelUuid parcelUuid) throws RemoteException;

    boolean setActiveProfileByName(String str) throws RemoteException;

    void updateNotificationGroup(NotificationGroup notificationGroup) throws RemoteException;

    void updateProfile(Profile profile) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements IProfileManager {
        private static final String DESCRIPTOR = "cyanogenmod.app.IProfileManager";
        static final int TRANSACTION_addNotificationGroup = 14;
        static final int TRANSACTION_addProfile = 4;
        static final int TRANSACTION_getActiveProfile = 3;
        static final int TRANSACTION_getNotificationGroup = 18;
        static final int TRANSACTION_getNotificationGroupForPackage = 17;
        static final int TRANSACTION_getNotificationGroups = 13;
        static final int TRANSACTION_getProfile = 7;
        static final int TRANSACTION_getProfileByName = 8;
        static final int TRANSACTION_getProfiles = 9;
        static final int TRANSACTION_isEnabled = 20;
        static final int TRANSACTION_notificationGroupExistsByName = 12;
        static final int TRANSACTION_profileExists = 10;
        static final int TRANSACTION_profileExistsByName = 11;
        static final int TRANSACTION_removeNotificationGroup = 15;
        static final int TRANSACTION_removeProfile = 5;
        static final int TRANSACTION_resetAll = 19;
        static final int TRANSACTION_setActiveProfileByName = 2;
        static final int TRANSACTION_setActiveProfile_0 = 1;
        static final int TRANSACTION_updateNotificationGroup = 16;
        static final int TRANSACTION_updateProfile = 6;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IProfileManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IProfileManager)) {
                return (IProfileManager) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            ParcelUuid parcelUuid;
            Profile profile;
            Profile profile2;
            Profile profile3;
            ParcelUuid parcelUuid2;
            ParcelUuid parcelUuid3;
            NotificationGroup notificationGroup;
            NotificationGroup notificationGroup2;
            NotificationGroup notificationGroup3;
            ParcelUuid parcelUuid4;
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        parcelUuid = (ParcelUuid) ParcelUuid.CREATOR.createFromParcel(parcel);
                    } else {
                        parcelUuid = null;
                    }
                    boolean activeProfile = setActiveProfile(parcelUuid);
                    parcel2.writeNoException();
                    parcel2.writeInt(activeProfile ? 1 : 0);
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean activeProfileByName = setActiveProfileByName(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(activeProfileByName ? 1 : 0);
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    Profile activeProfile2 = getActiveProfile();
                    parcel2.writeNoException();
                    if (activeProfile2 != null) {
                        parcel2.writeInt(1);
                        activeProfile2.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        profile = Profile.CREATOR.createFromParcel(parcel);
                    } else {
                        profile = null;
                    }
                    boolean addProfile = addProfile(profile);
                    parcel2.writeNoException();
                    parcel2.writeInt(addProfile ? 1 : 0);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        profile2 = Profile.CREATOR.createFromParcel(parcel);
                    } else {
                        profile2 = null;
                    }
                    boolean removeProfile = removeProfile(profile2);
                    parcel2.writeNoException();
                    parcel2.writeInt(removeProfile ? 1 : 0);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        profile3 = Profile.CREATOR.createFromParcel(parcel);
                    } else {
                        profile3 = null;
                    }
                    updateProfile(profile3);
                    parcel2.writeNoException();
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        parcelUuid2 = (ParcelUuid) ParcelUuid.CREATOR.createFromParcel(parcel);
                    } else {
                        parcelUuid2 = null;
                    }
                    Profile profile4 = getProfile(parcelUuid2);
                    parcel2.writeNoException();
                    if (profile4 != null) {
                        parcel2.writeInt(1);
                        profile4.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    Profile profileByName = getProfileByName(parcel.readString());
                    parcel2.writeNoException();
                    if (profileByName != null) {
                        parcel2.writeInt(1);
                        profileByName.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    Profile[] profiles = getProfiles();
                    parcel2.writeNoException();
                    parcel2.writeTypedArray(profiles, 1);
                    return true;
                case 10:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        parcelUuid3 = (ParcelUuid) ParcelUuid.CREATOR.createFromParcel(parcel);
                    } else {
                        parcelUuid3 = null;
                    }
                    boolean profileExists = profileExists(parcelUuid3);
                    parcel2.writeNoException();
                    parcel2.writeInt(profileExists ? 1 : 0);
                    return true;
                case 11:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean profileExistsByName = profileExistsByName(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(profileExistsByName ? 1 : 0);
                    return true;
                case 12:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean notificationGroupExistsByName = notificationGroupExistsByName(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(notificationGroupExistsByName ? 1 : 0);
                    return true;
                case 13:
                    parcel.enforceInterface(DESCRIPTOR);
                    NotificationGroup[] notificationGroups = getNotificationGroups();
                    parcel2.writeNoException();
                    parcel2.writeTypedArray(notificationGroups, 1);
                    return true;
                case 14:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        notificationGroup = (NotificationGroup) NotificationGroup.CREATOR.createFromParcel(parcel);
                    } else {
                        notificationGroup = null;
                    }
                    addNotificationGroup(notificationGroup);
                    parcel2.writeNoException();
                    return true;
                case 15:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        notificationGroup2 = (NotificationGroup) NotificationGroup.CREATOR.createFromParcel(parcel);
                    } else {
                        notificationGroup2 = null;
                    }
                    removeNotificationGroup(notificationGroup2);
                    parcel2.writeNoException();
                    return true;
                case 16:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        notificationGroup3 = (NotificationGroup) NotificationGroup.CREATOR.createFromParcel(parcel);
                    } else {
                        notificationGroup3 = null;
                    }
                    updateNotificationGroup(notificationGroup3);
                    parcel2.writeNoException();
                    return true;
                case 17:
                    parcel.enforceInterface(DESCRIPTOR);
                    NotificationGroup notificationGroupForPackage = getNotificationGroupForPackage(parcel.readString());
                    parcel2.writeNoException();
                    if (notificationGroupForPackage != null) {
                        parcel2.writeInt(1);
                        notificationGroupForPackage.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 18:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        parcelUuid4 = (ParcelUuid) ParcelUuid.CREATOR.createFromParcel(parcel);
                    } else {
                        parcelUuid4 = null;
                    }
                    NotificationGroup notificationGroup4 = getNotificationGroup(parcelUuid4);
                    parcel2.writeNoException();
                    if (notificationGroup4 != null) {
                        parcel2.writeInt(1);
                        notificationGroup4.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 19:
                    parcel.enforceInterface(DESCRIPTOR);
                    resetAll();
                    parcel2.writeNoException();
                    return true;
                case 20:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isEnabled = isEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(isEnabled ? 1 : 0);
                    return true;
                case 1598968902:
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements IProfileManager {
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

            @Override // cyanogenmod.app.IProfileManager
            public boolean setActiveProfile(ParcelUuid profileParcelUuid) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (profileParcelUuid != null) {
                        _data.writeInt(1);
                        profileParcelUuid.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public boolean setActiveProfileByName(String profileName) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(profileName);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public Profile getActiveProfile() throws RemoteException {
                Profile _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = Profile.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public boolean addProfile(Profile profile) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (profile != null) {
                        _data.writeInt(1);
                        profile.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public boolean removeProfile(Profile profile) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (profile != null) {
                        _data.writeInt(1);
                        profile.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public void updateProfile(Profile profile) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (profile != null) {
                        _data.writeInt(1);
                        profile.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public Profile getProfile(ParcelUuid parcelUuid) throws RemoteException {
                Profile profile;
                Parcel obtain = Parcel.obtain();
                Parcel obtain2 = Parcel.obtain();
                try {
                    obtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (parcelUuid != null) {
                        obtain.writeInt(1);
                        parcelUuid.writeToParcel(obtain, 0);
                    } else {
                        obtain.writeInt(0);
                    }
                    this.mRemote.transact(7, obtain, obtain2, 0);
                    obtain2.readException();
                    if (obtain2.readInt() != 0) {
                        profile = Profile.CREATOR.createFromParcel(obtain2);
                    } else {
                        profile = null;
                    }
                    return profile;
                } finally {
                    obtain2.recycle();
                    obtain.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public Profile getProfileByName(String profileName) throws RemoteException {
                Profile _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(profileName);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = Profile.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public Profile[] getProfiles() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    Profile[] _result = (Profile[]) _reply.createTypedArray(Profile.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public boolean profileExists(ParcelUuid profileUuid) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (profileUuid != null) {
                        _data.writeInt(1);
                        profileUuid.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public boolean profileExistsByName(String profileName) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(profileName);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public boolean notificationGroupExistsByName(String notificationGroupName) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(notificationGroupName);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public NotificationGroup[] getNotificationGroups() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    NotificationGroup[] _result = (NotificationGroup[]) _reply.createTypedArray(NotificationGroup.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public void addNotificationGroup(NotificationGroup group) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (group != null) {
                        _data.writeInt(1);
                        group.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public void removeNotificationGroup(NotificationGroup group) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (group != null) {
                        _data.writeInt(1);
                        group.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public void updateNotificationGroup(NotificationGroup group) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (group != null) {
                        _data.writeInt(1);
                        group.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public NotificationGroup getNotificationGroupForPackage(String pkg) throws RemoteException {
                NotificationGroup _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(pkg);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = (NotificationGroup) NotificationGroup.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public NotificationGroup getNotificationGroup(ParcelUuid parcelUuid) throws RemoteException {
                NotificationGroup notificationGroup;
                Parcel obtain = Parcel.obtain();
                Parcel obtain2 = Parcel.obtain();
                try {
                    obtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (parcelUuid != null) {
                        obtain.writeInt(1);
                        parcelUuid.writeToParcel(obtain, 0);
                    } else {
                        obtain.writeInt(0);
                    }
                    this.mRemote.transact(18, obtain, obtain2, 0);
                    obtain2.readException();
                    if (obtain2.readInt() != 0) {
                        notificationGroup = (NotificationGroup) NotificationGroup.CREATOR.createFromParcel(obtain2);
                    } else {
                        notificationGroup = null;
                    }
                    return notificationGroup;
                } finally {
                    obtain2.recycle();
                    obtain.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public void resetAll() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(19, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.IProfileManager
            public boolean isEnabled() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(20, _data, _reply, 0);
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
