package cyanogenmod.externalviews;

import android.app.Service;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import com.android.internal.policy.PhoneWindow;
import cyanogenmod.externalviews.IExternalViewProviderFactory;
import cyanogenmod.externalviews.IKeyguardExternalViewProvider;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/* loaded from: classes19.dex */
public abstract class KeyguardExternalViewProviderService extends Service {
    private static final boolean DEBUG = false;
    public static final String META_DATA = "cyanogenmod.externalviews.keyguard";
    public static final String SERVICE_INTERFACE = "cyanogenmod.externalviews.KeyguardExternalViewProviderService";
    private static final String TAG = KeyguardExternalViewProviderService.class.getSimpleName();
    private final Handler mHandler = new Handler();
    private WindowManager mWindowManager;

    protected abstract Provider createExternalView(Bundle bundle);

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mWindowManager = (WindowManager) getSystemService("window");
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        return 2;
    }

    @Override // android.app.Service
    public final IBinder onBind(Intent intent) {
        return new IExternalViewProviderFactory.Stub() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.1
            @Override // cyanogenmod.externalviews.IExternalViewProviderFactory
            public IBinder createExternalView(final Bundle options) {
                FutureTask<IBinder> c = new FutureTask<>(new Callable<IBinder>() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.1.1
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.util.concurrent.Callable
                    public IBinder call() throws Exception {
                        return KeyguardExternalViewProviderService.this.createExternalView(options).mImpl;
                    }
                });
                KeyguardExternalViewProviderService.this.mHandler.post(c);
                try {
                    return c.get();
                } catch (InterruptedException | ExecutionException e) {
                    Log.e(KeyguardExternalViewProviderService.TAG, "error: ", e);
                    return null;
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes19.dex */
    public abstract class Provider {
        private final ProviderImpl mImpl = new ProviderImpl(this);
        private final Bundle mOptions;

        protected abstract void onBouncerShowing(boolean z);

        protected abstract View onCreateView();

        protected abstract void onKeyguardDismissed();

        protected abstract void onKeyguardShowing(boolean z);

        protected abstract void onScreenTurnedOff();

        protected abstract void onScreenTurnedOn();

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: classes19.dex */
        public final class ProviderImpl extends IKeyguardExternalViewProvider.Stub implements Window.Callback {
            private final WindowManager.LayoutParams mParams;
            private final Window mWindow;
            private boolean mShouldShow = true;
            private boolean mAskedShow = false;
            private final RemoteCallbackList<IKeyguardExternalViewCallbacks> mCallbacks = new RemoteCallbackList<>();

            public ProviderImpl(Provider provider) {
                this.mWindow = new PhoneWindow(KeyguardExternalViewProviderService.this);
                this.mWindow.setCallback(this);
                ((ViewGroup) this.mWindow.getDecorView()).addView(Provider.this.onCreateView());
                this.mParams = new WindowManager.LayoutParams();
                this.mParams.type = provider.getWindowType();
                this.mParams.flags = provider.getWindowFlags();
                this.mParams.gravity = 51;
                this.mParams.format = -2;
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void onAttach(IBinder windowToken) throws RemoteException {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.1
                    @Override // java.lang.Runnable
                    public void run() {
                        KeyguardExternalViewProviderService.this.mWindowManager.addView(ProviderImpl.this.mWindow.getDecorView(), ProviderImpl.this.mParams);
                        Provider.this.onAttach();
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void onDetach() throws RemoteException {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.2
                    @Override // java.lang.Runnable
                    public void run() {
                        KeyguardExternalViewProviderService.this.mWindowManager.removeView(ProviderImpl.this.mWindow.getDecorView());
                        Provider.this.onDetach();
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void onKeyguardShowing(final boolean screenOn) throws RemoteException {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.3
                    @Override // java.lang.Runnable
                    public void run() {
                        Provider.this.onKeyguardShowing(screenOn);
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void onKeyguardDismissed() throws RemoteException {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.4
                    @Override // java.lang.Runnable
                    public void run() {
                        Provider.this.onKeyguardDismissed();
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void onBouncerShowing(final boolean showing) throws RemoteException {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.5
                    @Override // java.lang.Runnable
                    public void run() {
                        Provider.this.onBouncerShowing(showing);
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void onScreenTurnedOn() throws RemoteException {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.6
                    @Override // java.lang.Runnable
                    public void run() {
                        Provider.this.onScreenTurnedOn();
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void onScreenTurnedOff() throws RemoteException {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.7
                    @Override // java.lang.Runnable
                    public void run() {
                        Provider.this.onScreenTurnedOff();
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void onLockscreenSlideOffsetChanged(final float swipeProgress) throws RemoteException {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.8
                    @Override // java.lang.Runnable
                    public void run() {
                        Provider.this.onLockscreenSlideOffsetChanged(swipeProgress);
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void alterWindow(final int x, final int y, final int width, final int height, final boolean visible, final Rect clipRect) {
                KeyguardExternalViewProviderService.this.mHandler.post(new Runnable() { // from class: cyanogenmod.externalviews.KeyguardExternalViewProviderService.Provider.ProviderImpl.9
                    @Override // java.lang.Runnable
                    public void run() {
                        ProviderImpl.this.mParams.x = x;
                        ProviderImpl.this.mParams.y = y;
                        ProviderImpl.this.mParams.width = width;
                        ProviderImpl.this.mParams.height = height;
                        ProviderImpl.this.mAskedShow = visible;
                        ProviderImpl.this.updateVisibility();
                        View decorView = ProviderImpl.this.mWindow.getDecorView();
                        if (decorView.getVisibility() == 0) {
                            decorView.setClipBounds(clipRect);
                        }
                        if (ProviderImpl.this.mWindow.getDecorView().getVisibility() != 8) {
                            KeyguardExternalViewProviderService.this.mWindowManager.updateViewLayout(ProviderImpl.this.mWindow.getDecorView(), ProviderImpl.this.mParams);
                        }
                    }
                });
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void registerCallback(IKeyguardExternalViewCallbacks callback) {
                this.mCallbacks.register(callback);
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewProvider
            public void unregisterCallback(IKeyguardExternalViewCallbacks callback) {
                this.mCallbacks.unregister(callback);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void updateVisibility() {
                this.mWindow.getDecorView().setVisibility((this.mShouldShow && this.mAskedShow) ? 0 : 8);
            }

            protected final boolean requestDismiss() {
                boolean ret = true;
                int N = this.mCallbacks.beginBroadcast();
                for (int i = 0; i < N; i++) {
                    IKeyguardExternalViewCallbacks callback = this.mCallbacks.getBroadcastItem(0);
                    try {
                        ret &= callback.requestDismiss();
                    } catch (RemoteException e) {
                    }
                }
                this.mCallbacks.finishBroadcast();
                return ret;
            }

            protected final boolean requestDismissAndStartActivity(Intent intent) {
                boolean ret = true;
                int N = this.mCallbacks.beginBroadcast();
                for (int i = 0; i < N; i++) {
                    IKeyguardExternalViewCallbacks callback = this.mCallbacks.getBroadcastItem(0);
                    try {
                        ret &= callback.requestDismissAndStartActivity(intent);
                    } catch (RemoteException e) {
                    }
                }
                this.mCallbacks.finishBroadcast();
                return ret;
            }

            protected final void collapseNotificationPanel() {
                int N = this.mCallbacks.beginBroadcast();
                for (int i = 0; i < N; i++) {
                    IKeyguardExternalViewCallbacks callback = this.mCallbacks.getBroadcastItem(0);
                    try {
                        callback.collapseNotificationPanel();
                    } catch (RemoteException e) {
                    }
                }
                this.mCallbacks.finishBroadcast();
            }

            protected final void setInteractivity(boolean isInteractive) {
                int N = this.mCallbacks.beginBroadcast();
                for (int i = 0; i < N; i++) {
                    IKeyguardExternalViewCallbacks callback = this.mCallbacks.getBroadcastItem(0);
                    try {
                        callback.setInteractivity(isInteractive);
                    } catch (RemoteException e) {
                    }
                }
                this.mCallbacks.finishBroadcast();
            }

            public void slideLockscreenIn() {
                int N = this.mCallbacks.beginBroadcast();
                for (int i = 0; i < N; i++) {
                    IKeyguardExternalViewCallbacks callback = this.mCallbacks.getBroadcastItem(0);
                    try {
                        callback.slideLockscreenIn();
                    } catch (RemoteException e) {
                    }
                }
                this.mCallbacks.finishBroadcast();
            }

            @Override // android.view.Window.Callback
            public boolean dispatchKeyEvent(KeyEvent event) {
                return this.mWindow.superDispatchKeyEvent(event);
            }

            @Override // android.view.Window.Callback
            public boolean dispatchKeyShortcutEvent(KeyEvent event) {
                return this.mWindow.superDispatchKeyShortcutEvent(event);
            }

            @Override // android.view.Window.Callback
            public boolean dispatchTouchEvent(MotionEvent event) {
                return this.mWindow.superDispatchTouchEvent(event);
            }

            @Override // android.view.Window.Callback
            public boolean dispatchTrackballEvent(MotionEvent event) {
                return this.mWindow.superDispatchTrackballEvent(event);
            }

            @Override // android.view.Window.Callback
            public boolean dispatchGenericMotionEvent(MotionEvent event) {
                return this.mWindow.superDispatchGenericMotionEvent(event);
            }

            @Override // android.view.Window.Callback
            public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
                return false;
            }

            @Override // android.view.Window.Callback
            public View onCreatePanelView(int featureId) {
                return null;
            }

            @Override // android.view.Window.Callback
            public boolean onCreatePanelMenu(int featureId, Menu menu) {
                return false;
            }

            @Override // android.view.Window.Callback
            public boolean onPreparePanel(int featureId, View view, Menu menu) {
                return false;
            }

            @Override // android.view.Window.Callback
            public boolean onMenuOpened(int featureId, Menu menu) {
                return false;
            }

            @Override // android.view.Window.Callback
            public boolean onMenuItemSelected(int featureId, MenuItem item) {
                return false;
            }

            @Override // android.view.Window.Callback
            public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) {
            }

            @Override // android.view.Window.Callback
            public void onContentChanged() {
            }

            @Override // android.view.Window.Callback
            public void onWindowFocusChanged(boolean hasFocus) {
            }

            @Override // android.view.Window.Callback
            public void onAttachedToWindow() {
                int N = this.mCallbacks.beginBroadcast();
                for (int i = 0; i < N; i++) {
                    IKeyguardExternalViewCallbacks callback = this.mCallbacks.getBroadcastItem(0);
                    try {
                        callback.onAttachedToWindow();
                    } catch (RemoteException e) {
                    }
                }
                this.mCallbacks.finishBroadcast();
            }

            @Override // android.view.Window.Callback
            public void onDetachedFromWindow() {
                int N = this.mCallbacks.beginBroadcast();
                for (int i = 0; i < N; i++) {
                    IKeyguardExternalViewCallbacks callback = this.mCallbacks.getBroadcastItem(0);
                    try {
                        callback.onDetachedFromWindow();
                    } catch (RemoteException e) {
                    }
                }
                this.mCallbacks.finishBroadcast();
            }

            @Override // android.view.Window.Callback
            public void onPanelClosed(int featureId, Menu menu) {
            }

            @Override // android.view.Window.Callback
            public boolean onSearchRequested() {
                return false;
            }

            @Override // android.view.Window.Callback
            public boolean onSearchRequested(SearchEvent searchEvent) {
                return false;
            }

            @Override // android.view.Window.Callback
            public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
                return null;
            }

            @Override // android.view.Window.Callback
            public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
                return null;
            }

            @Override // android.view.Window.Callback
            public void onActionModeStarted(ActionMode mode) {
            }

            @Override // android.view.Window.Callback
            public void onActionModeFinished(ActionMode mode) {
            }
        }

        protected Provider(Bundle options) {
            this.mOptions = options;
        }

        protected Bundle getOptions() {
            return this.mOptions;
        }

        protected void onAttach() {
        }

        protected void onDetach() {
        }

        protected void onLockscreenSlideOffsetChanged(float swipeProgress) {
        }

        protected final boolean requestDismiss() {
            return this.mImpl.requestDismiss();
        }

        protected final boolean requestDismissAndStartActivity(Intent intent) {
            return this.mImpl.requestDismissAndStartActivity(intent);
        }

        @Deprecated
        protected final void collapseNotificationPanel() {
        }

        protected final void setInteractivity(boolean isInteractive) {
            this.mImpl.setInteractivity(isInteractive);
        }

        protected final void slideLockscreenIn() {
            this.mImpl.slideLockscreenIn();
        }

        final int getWindowType() {
            return 2998;
        }

        final int getWindowFlags() {
            return 526112;
        }
    }
}
