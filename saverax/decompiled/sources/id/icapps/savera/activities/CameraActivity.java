package id.icapps.savera.activities;

import android.content.ContentValues;
import android.content.Intent;
import android.os.Bundle;
import android.provider.MediaStore;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.util.C2505GB;
import java.util.concurrent.ExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class CameraActivity extends AppCompatActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CameraActivity.class);
    public static final String intentExtraEvent = "EVENT";
    private ListenableFuture<ProcessCameraProvider> cameraProviderListenableFuture;
    private ImageCapture imageCapture;
    private boolean reportClosing = true;

    public static boolean supportsCamera() {
        return GBApplication.getContext().getPackageManager().hasSystemFeature("android.hardware.camera.any");
    }

    public static boolean hasCameraPermission() {
        return GBApplication.getContext().checkCallingOrSelfPermission("android.permission.CAMERA") == 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_camera);
        if (!supportsCamera()) {
            LOG.error("No camera support");
            C2505GB.toast(getString(C1661R.string.toast_camera_support_required), 0, 3);
            GBApplication.deviceService().onCameraStatusChange(GBDeviceEventCameraRemote.Event.EXCEPTION, null);
            this.reportClosing = false;
            finish();
            return;
        }
        if (!hasCameraPermission()) {
            LOG.info("Requesting camera permission");
            ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), new ActivityResultCallback<Boolean>() { // from class: id.icapps.savera.activities.CameraActivity.1
                @Override // androidx.activity.result.ActivityResultCallback
                public void onActivityResult(Boolean isGranted) {
                    if (isGranted.booleanValue()) {
                        CameraActivity.this.initCamera();
                        return;
                    }
                    CameraActivity.LOG.error("Did not receive camera permission");
                    C2505GB.toast(CameraActivity.this.getString(C1661R.string.toast_camera_permission_required), 0, 3);
                    GBApplication.deviceService().onCameraStatusChange(GBDeviceEventCameraRemote.Event.EXCEPTION, null);
                    CameraActivity.this.reportClosing = false;
                    CameraActivity.this.finish();
                }
            });
            requestPermissionLauncher.launch("android.permission.CAMERA");
            return;
        }
        initCamera();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initCamera() {
        this.cameraProviderListenableFuture = ProcessCameraProvider.getInstance(this);
        this.cameraProviderListenableFuture.addListener(new Runnable() { // from class: id.icapps.savera.activities.CameraActivity.2
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ProcessCameraProvider cameraProvider = (ProcessCameraProvider) CameraActivity.this.cameraProviderListenableFuture.get();
                    PreviewView previewView = (PreviewView) CameraActivity.this.findViewById(C1661R.id.preview);
                    Preview preview = new Preview.Builder().build();
                    CameraSelector cameraSelector = new CameraSelector.Builder().requireLensFacing(1).build();
                    preview.setSurfaceProvider(previewView.getSurfaceProvider());
                    CameraActivity.this.imageCapture = new ImageCapture.Builder().setTargetRotation(preview.getTargetRotation()).build();
                    cameraProvider.bindToLifecycle(CameraActivity.this, cameraSelector, CameraActivity.this.imageCapture, preview);
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException(e);
                }
            }
        }, ContextCompat.getMainExecutor(this));
        handleIntent(getIntent());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent.hasExtra(intentExtraEvent)) {
            GBDeviceEventCameraRemote.Event event = GBDeviceEventCameraRemote.intToEvent(intent.getIntExtra(intentExtraEvent, 0));
            LOG.info("Camera received event: " + event.name());
            if (event == GBDeviceEventCameraRemote.Event.CLOSE_CAMERA) {
                finish();
                return;
            }
            if (event == GBDeviceEventCameraRemote.Event.OPEN_CAMERA) {
                GBApplication.deviceService().onCameraStatusChange(GBDeviceEventCameraRemote.Event.OPEN_CAMERA, null);
                return;
            }
            if (event == GBDeviceEventCameraRemote.Event.TAKE_PICTURE) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(ThemesContract.ThemesColumns.TITLE, "Gadgetbridge photo");
                contentValues.put("mime_type", "image/jpeg");
                ImageCapture.OutputFileOptions outputFileOptions = new ImageCapture.OutputFileOptions.Builder(getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues).build();
                this.imageCapture.m974lambda$takePicture$2$androidxcameracoreImageCapture(outputFileOptions, ContextCompat.getMainExecutor(this), new ImageCapture.OnImageSavedCallback() { // from class: id.icapps.savera.activities.CameraActivity.3
                    @Override // androidx.camera.core.ImageCapture.OnImageSavedCallback
                    public void onImageSaved(ImageCapture.OutputFileResults outputFileResults) {
                        if (outputFileResults.getSavedUri() == null) {
                            GBApplication.deviceService().onCameraStatusChange(GBDeviceEventCameraRemote.Event.EXCEPTION, null);
                        } else {
                            C2505GB.toast(String.format(CameraActivity.this.getString(C1661R.string.toast_camera_photo_taken), outputFileResults.getSavedUri().getPath()), 1, 1);
                            GBApplication.deviceService().onCameraStatusChange(GBDeviceEventCameraRemote.Event.TAKE_PICTURE, outputFileResults.getSavedUri().getPath());
                        }
                    }

                    @Override // androidx.camera.core.ImageCapture.OnImageSavedCallback
                    public void onError(ImageCaptureException exception) {
                        CameraActivity.LOG.error("Failed to save image", (Throwable) exception);
                        GBApplication.deviceService().onCameraStatusChange(GBDeviceEventCameraRemote.Event.EXCEPTION, null);
                    }
                });
                return;
            }
            return;
        }
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        super.onStop();
        if (this.reportClosing) {
            GBApplication.deviceService().onCameraStatusChange(GBDeviceEventCameraRemote.Event.CLOSE_CAMERA, null);
        }
    }
}
