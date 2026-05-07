package cyanogenmod.externalviews;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import cyanogenmod.externalviews.IExternalViewProviderFactory;
import cyanogenmod.externalviews.IKeyguardExternalViewCallbacks;
import cyanogenmod.externalviews.IKeyguardExternalViewProvider;
import java.util.LinkedList;

/* loaded from: classes19.dex */
public class KeyguardExternalView extends View implements ViewTreeObserver.OnPreDrawListener, IBinder.DeathRecipient {
    public static final String CATEGORY_KEYGUARD_GRANT_PERMISSION = "org.cyanogenmod.intent.category.KEYGUARD_GRANT_PERMISSION";
    public static final String EXTRA_PERMISSION_LIST = "permissions_list";
    private static final String TAG = KeyguardExternalView.class.getSimpleName();
    private KeyguardExternalViewCallbacks mCallback;
    private Context mContext;
    private final Point mDisplaySize;
    private final ExternalViewProperties mExternalViewProperties;
    private volatile IKeyguardExternalViewProvider mExternalViewProvider;
    private boolean mIsInteractive;
    private final IKeyguardExternalViewCallbacks mKeyguardExternalViewCallbacks;
    private LinkedList<Runnable> mQueue;
    private IBinder mService;
    private ServiceConnection mServiceConnection;
    private OnWindowAttachmentChangedListener mWindowAttachmentListener;

    /* loaded from: classes19.dex */
    public interface KeyguardExternalViewCallbacks {
        void providerDied();

        boolean requestDismiss();

        boolean requestDismissAndStartActivity(Intent intent);

        void slideLockscreenIn();
    }

    /* loaded from: classes19.dex */
    public interface OnWindowAttachmentChangedListener {
        void onAttachedToWindow();

        void onDetachedFromWindow();
    }

    public KeyguardExternalView(Context context, AttributeSet attrs) {
        this(context, attrs, (ComponentName) null);
    }

    public KeyguardExternalView(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs);
    }

    public KeyguardExternalView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        this(context, attrs);
    }

    public KeyguardExternalView(Context context, AttributeSet attributeSet, ComponentName componentName) {
        super(context, attributeSet);
        this.mQueue = new LinkedList<>();
        this.mServiceConnection = new ServiceConnection() { // from class: cyanogenmod.externalviews.KeyguardExternalView.1
            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName name, IBinder service) {
                try {
                    IExternalViewProviderFactory factory = IExternalViewProviderFactory.Stub.asInterface(service);
                    if (factory == null) {
                        Log.e(KeyguardExternalView.TAG, "Unable to get external view provider factory");
                    } else {
                        KeyguardExternalView.this.mExternalViewProvider = IKeyguardExternalViewProvider.Stub.asInterface(factory.createExternalView(null));
                        if (KeyguardExternalView.this.mExternalViewProvider != null) {
                            KeyguardExternalView.this.mExternalViewProvider.registerCallback(KeyguardExternalView.this.mKeyguardExternalViewCallbacks);
                            KeyguardExternalView.this.mService = service;
                            KeyguardExternalView.this.mService.linkToDeath(KeyguardExternalView.this, 0);
                            KeyguardExternalView.this.executeQueue();
                        } else {
                            Log.e(KeyguardExternalView.TAG, "Unable to get external view provider");
                        }
                    }
                } catch (RemoteException | SecurityException e) {
                    Log.e(KeyguardExternalView.TAG, "Unable to connect to service", e);
                }
                if (KeyguardExternalView.this.mService != service && service != null) {
                    KeyguardExternalView.this.mContext.unbindService(KeyguardExternalView.this.mServiceConnection);
                }
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName name) {
                if (KeyguardExternalView.this.mExternalViewProvider != null) {
                    try {
                        KeyguardExternalView.this.mExternalViewProvider.unregisterCallback(KeyguardExternalView.this.mKeyguardExternalViewCallbacks);
                    } catch (RemoteException e) {
                    }
                    KeyguardExternalView.this.mExternalViewProvider = null;
                }
                if (KeyguardExternalView.this.mService != null) {
                    KeyguardExternalView.this.mService.unlinkToDeath(KeyguardExternalView.this, 0);
                    KeyguardExternalView.this.mService = null;
                }
            }
        };
        this.mKeyguardExternalViewCallbacks = new IKeyguardExternalViewCallbacks.Stub() { // from class: cyanogenmod.externalviews.KeyguardExternalView.2
            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public boolean requestDismiss() throws RemoteException {
                if (KeyguardExternalView.this.mCallback != null) {
                    return KeyguardExternalView.this.mCallback.requestDismiss();
                }
                return false;
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public boolean requestDismissAndStartActivity(Intent intent) throws RemoteException {
                if (KeyguardExternalView.this.mCallback != null) {
                    return KeyguardExternalView.this.mCallback.requestDismissAndStartActivity(intent);
                }
                return false;
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void collapseNotificationPanel() throws RemoteException {
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void setInteractivity(boolean isInteractive) {
                KeyguardExternalView.this.mIsInteractive = isInteractive;
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void onAttachedToWindow() {
                if (KeyguardExternalView.this.mWindowAttachmentListener != null) {
                    KeyguardExternalView.this.mWindowAttachmentListener.onAttachedToWindow();
                }
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void onDetachedFromWindow() {
                if (KeyguardExternalView.this.mWindowAttachmentListener != null) {
                    KeyguardExternalView.this.mWindowAttachmentListener.onDetachedFromWindow();
                }
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void slideLockscreenIn() {
                if (KeyguardExternalView.this.mCallback != null) {
                    KeyguardExternalView.this.mCallback.slideLockscreenIn();
                }
            }
        };
        this.mContext = getContext();
        this.mExternalViewProperties = new ExternalViewProperties(this, this.mContext);
        if (componentName != null) {
            this.mContext.bindService(new Intent().setComponent(componentName), this.mServiceConnection, 1);
        }
        this.mDisplaySize = new Point();
        WindowManager wm = (WindowManager) context.getSystemService("window");
        wm.getDefaultDisplay().getRealSize(this.mDisplaySize);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void executeQueue() {
        while (!this.mQueue.isEmpty()) {
            Runnable r = this.mQueue.pop();
            r.run();
        }
    }

    protected void performAction(Runnable r) {
        if (this.mExternalViewProvider != null) {
            r.run();
        } else {
            this.mQueue.add(r);
        }
    }

    @Override // android.view.ViewTreeObserver.OnPreDrawListener
    public boolean onPreDraw() {
        if (!this.mExternalViewProperties.hasChanged()) {
            return true;
        }
        final int x = this.mExternalViewProperties.getX();
        final int y = this.mExternalViewProperties.getY();
        final int width = this.mDisplaySize.x - x;
        final int height = this.mDisplaySize.y - y;
        final boolean visible = this.mExternalViewProperties.isVisible();
        final Rect clipRect = new Rect(x, y, width + x, height + y);
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.alterWindow(x, y, width, height, visible, clipRect);
                } catch (RemoteException e) {
                }
            }
        });
        return true;
    }

    @Override // android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.onDetach();
                } catch (RemoteException e) {
                }
            }
        });
    }

    @Override // android.view.View
    public void onAttachedToWindow() {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.5
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.onAttach(null);
                } catch (RemoteException e) {
                }
            }
        });
    }

    @Override // android.os.IBinder.DeathRecipient
    public void binderDied() {
        if (this.mCallback != null) {
            this.mCallback.providerDied();
        }
    }

    public void setProviderComponent(ComponentName componentName) {
        if (this.mExternalViewProvider != null) {
            this.mContext.unbindService(this.mServiceConnection);
        }
        if (componentName != null) {
            this.mContext.bindService(new Intent().setComponent(componentName), this.mServiceConnection, 1);
        }
    }

    public void onKeyguardShowing(final boolean screenOn) {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.6
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.onKeyguardShowing(screenOn);
                } catch (RemoteException e) {
                }
            }
        });
    }

    public void onKeyguardDismissed() {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.7
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.onKeyguardDismissed();
                } catch (RemoteException e) {
                }
            }
        });
    }

    public void onBouncerShowing(final boolean showing) {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.8
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.onBouncerShowing(showing);
                } catch (RemoteException e) {
                }
            }
        });
    }

    public void onScreenTurnedOn() {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.9
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.onScreenTurnedOn();
                } catch (RemoteException e) {
                }
            }
        });
    }

    public void onScreenTurnedOff() {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.10
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.onScreenTurnedOff();
                } catch (RemoteException e) {
                }
            }
        });
    }

    public void onLockscreenSlideOffsetChanged(final float swipeProgress) {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalView.11
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardExternalView.this.mExternalViewProvider.onLockscreenSlideOffsetChanged(swipeProgress);
                } catch (RemoteException e) {
                }
            }
        });
    }

    public boolean isInteractive() {
        return this.mIsInteractive;
    }

    public void registerKeyguardExternalViewCallback(KeyguardExternalViewCallbacks callback) {
        this.mCallback = callback;
    }

    public void unregisterKeyguardExternalViewCallback(KeyguardExternalViewCallbacks callback) {
        if (this.mCallback != callback) {
            throw new IllegalArgumentException("Callback not registered");
        }
        this.mCallback = null;
    }

    public void registerOnWindowAttachmentChangedListener(OnWindowAttachmentChangedListener listener) {
        this.mWindowAttachmentListener = listener;
    }

    public void unregisterOnWindowAttachmentChangedListener(OnWindowAttachmentChangedListener listener) {
        if (this.mWindowAttachmentListener != listener) {
            throw new IllegalArgumentException("Callback not registered");
        }
        this.mWindowAttachmentListener = null;
    }
}
