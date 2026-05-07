package id.icapps.savera.activities;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.ImageUtils;
import id.icapps.savera.util.PendingUploadQueue;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class MyProfile extends Fragment {
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MyProfile.class);
    private static final int MAX_NETWORK_ATTEMPTS = 3;
    private static final long PROFILE_AUTO_REFRESH_MAX_AGE_MS = 900000;
    private static final int PROFILE_UPLOAD_INITIAL_QUALITY = 82;
    private static final int PROFILE_UPLOAD_MAX_DIMENSION = 640;
    private static final int PROFILE_UPLOAD_MIN_QUALITY = 55;
    private static final int PROFILE_UPLOAD_TARGET_MAX_BYTES = 256000;
    private static final int READ_TIMEOUT_MS = 30000;
    public static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 101;
    private static final long RETRY_BACKOFF_BASE_MS = 750;
    private static final String TAG = "MyProfile";
    private int companyId;
    private int employeeId;
    private String employeePhoto;
    private ImageView imageProfile;
    private LocalStorage localStorage;
    private TextView textDepartemen;
    private TextView textLocalSyncDetail;
    private TextView textLocalSyncStatus;
    private TextView textMess;
    private TextView textNama;
    private TextView textNik;
    private TextView textUploadQueueDetail;
    private TextView textUploadQueueStatus;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(C1661R.layout.my_profile, container, false);
        this.textNama = (TextView) view.findViewById(C1661R.id.textNama);
        this.textNik = (TextView) view.findViewById(C1661R.id.textNik);
        this.textDepartemen = (TextView) view.findViewById(C1661R.id.textDepartemen);
        this.textMess = (TextView) view.findViewById(C1661R.id.textMess);
        this.textLocalSyncStatus = (TextView) view.findViewById(C1661R.id.textLocalSyncStatus);
        this.textLocalSyncDetail = (TextView) view.findViewById(C1661R.id.textLocalSyncDetail);
        this.textUploadQueueStatus = (TextView) view.findViewById(C1661R.id.textUploadQueueStatus);
        this.textUploadQueueDetail = (TextView) view.findViewById(C1661R.id.textUploadQueueDetail);
        if (this.textLocalSyncStatus != null) {
            this.textLocalSyncStatus.setVisibility(8);
        }
        if (this.textLocalSyncDetail != null) {
            this.textLocalSyncDetail.setVisibility(8);
        }
        if (this.textUploadQueueStatus != null) {
            this.textUploadQueueStatus.setVisibility(8);
        }
        if (this.textUploadQueueDetail != null) {
            this.textUploadQueueDetail.setVisibility(8);
        }
        this.localStorage = new LocalStorage(view.getContext());
        populateEmployeeFromStorage();
        refreshNetworkSyncStatus();
        refreshUploadQueueStatus();
        this.imageProfile = (ImageView) view.findViewById(C1661R.id.imageProfile);
        this.imageProfile.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyProfile.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MyProfile.this.chooseImage(MyProfile.this.getActivity());
            }
        });
        showImage();
        ImageButton btnBack = (ImageButton) view.findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyProfile.2
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (MyProfile.this.getActivity() == null) {
                    throw new AssertionError();
                }
                ((HomeActivity) MyProfile.this.getActivity()).changeViewPagerPostition(0);
            }
        });
        Button btnAbout = (Button) view.findViewById(C1661R.id.btnAbout);
        btnAbout.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyProfile.3
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (MyProfile.this.getActivity() == null) {
                    throw new AssertionError();
                }
                ((HomeActivity) MyProfile.this.getActivity()).changeViewPagerPostition(5);
            }
        });
        Button btnTerms = (Button) view.findViewById(C1661R.id.btnTerms);
        btnTerms.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyProfile.4
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (MyProfile.this.getActivity() == null) {
                    throw new AssertionError();
                }
                ((HomeActivity) MyProfile.this.getActivity()).changeViewPagerPostition(6);
            }
        });
        Button btnPrivacy = (Button) view.findViewById(C1661R.id.btnPrivacy);
        btnPrivacy.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyProfile.5
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (MyProfile.this.getActivity() == null) {
                    throw new AssertionError();
                }
                ((HomeActivity) MyProfile.this.getActivity()).changeViewPagerPostition(7);
            }
        });
        Button btnLogout = (Button) view.findViewById(C1661R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyProfile.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MyProfile.this.appLogout();
            }
        });
        if (!this.localStorage.getToken().isEmpty() && shouldRefreshProfileOnOpen()) {
            getProfile();
        }
        return view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void appLogout() {
        final String url = getString(C1661R.string.base_url) + "/logout";
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyProfile.7
            @Override // java.lang.Runnable
            public void run() {
                Http http = new Http(MyProfile.this.requireActivity(), url);
                http.setMethod("post");
                http.setToken(true);
                http.send();
                Activity activity = MyProfile.this.getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyProfile.7.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MyProfile.this.localStorage.setToken("");
                            MyProfile.this.localStorage.setEmployee("");
                            MyProfile.this.localStorage.setDevice("");
                            MyProfile.this.localStorage.setLocalProfilePhotoPath("");
                            MyProfile.this.localStorage.setAdmin(false);
                            GBApplication.quit();
                        }
                    });
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void chooseImage(Context context) {
        final CharSequence[] optionsMenu = {"Take Photo", "Choose from Gallery", "Exit"};
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setItems(optionsMenu, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.MyProfile.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (optionsMenu[i].equals("Take Photo")) {
                    Intent takePicture = new Intent("android.media.action.IMAGE_CAPTURE");
                    MyProfile.this.startActivityForResult(takePicture, 0);
                } else if (optionsMenu[i].equals("Choose from Gallery")) {
                    Intent pickPhoto = new Intent("android.intent.action.PICK", MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    MyProfile.this.startActivityForResult(pickPhoto, 1);
                } else if (optionsMenu[i].equals("Exit")) {
                    dialogInterface.dismiss();
                }
            }
        });
        builder.show();
    }

    private static Bitmap resizeImage(Bitmap image, int maxWidth, int maxHeight) {
        if (maxHeight > 0 && maxWidth > 0) {
            int width = image.getWidth();
            int height = image.getHeight();
            float ratioBitmap = width / height;
            float ratioMax = maxWidth / maxHeight;
            int finalWidth = maxWidth;
            int finalHeight = maxHeight;
            if (ratioMax > ratioBitmap) {
                finalWidth = (int) (maxHeight * ratioBitmap);
            } else {
                finalHeight = (int) (maxWidth / ratioBitmap);
            }
            return Bitmap.createScaledBitmap(image, finalWidth, finalHeight, true);
        }
        return image;
    }

    private void saveImage(Bitmap photo) {
        try {
            String fileName = FileUtils.makeValidFileName("Profile-" + ((Object) this.textNik.getText()) + "-" + (System.currentTimeMillis() / 1000) + ".jpg");
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            Bitmap resizedPhoto = resizeImage(photo, PROFILE_UPLOAD_MAX_DIMENSION, PROFILE_UPLOAD_MAX_DIMENSION);
            byte[] compressed = compressBitmapForUpload(resizedPhoto);
            FileOutputStream fOut = new FileOutputStream(targetFile);
            fOut.write(compressed);
            fOut.flush();
            fOut.close();
            if (targetFile.isFile()) {
                LOG.info("Profile photo saved locally: {} bytes", Long.valueOf(targetFile.length()));
                this.localStorage.setLocalProfilePhotoPath(targetFile.getAbsolutePath());
                showImage();
                notifyProfileContextUpdated();
                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyProfile.9
                        @Override // java.lang.Runnable
                        public void run() {
                            C2505GB.toast(MyProfile.this.getActivity(), "Profile picture updated locally", 1, 1);
                        }
                    });
                }
            }
        } catch (IOException e) {
            LOG.error("Error getting profile picture", (Throwable) e);
        }
    }

    private byte[] compressBitmapForUpload(Bitmap photo) {
        byte[] result = new byte[0];
        for (int quality = 82; quality >= 55; quality -= 7) {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            photo.compress(Bitmap.CompressFormat.JPEG, quality, outputStream);
            result = outputStream.toByteArray();
            if (result.length <= PROFILE_UPLOAD_TARGET_MAX_BYTES || quality == 55) {
                break;
            }
        }
        return result;
    }

    private Bitmap decodeScaledBitmapFromUri(Uri uri, int reqWidth, int reqHeight) {
        if (uri == null || getContext() == null) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try {
            InputStream decodeStream = requireContext().getContentResolver().openInputStream(uri);
            if (decodeStream != null) {
                try {
                    BitmapFactory.decodeStream(decodeStream, null, options);
                    if (decodeStream != null) {
                        decodeStream.close();
                    }
                    options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
                    options.inJustDecodeBounds = false;
                    try {
                        decodeStream = requireContext().getContentResolver().openInputStream(uri);
                        if (decodeStream != null) {
                            try {
                                Bitmap decodeStream2 = BitmapFactory.decodeStream(decodeStream, null, options);
                                if (decodeStream != null) {
                                    decodeStream.close();
                                }
                                return decodeStream2;
                            } finally {
                            }
                        }
                        if (decodeStream != null) {
                            decodeStream.close();
                        }
                        return null;
                    } catch (Exception e) {
                        LOG.error("Failed decoding image from uri", (Throwable) e);
                        return null;
                    }
                } finally {
                    if (decodeStream != null) {
                        try {
                            decodeStream.close();
                        } catch (Throwable th) {
                            th.addSuppressed(th);
                        }
                    }
                }
            }
            if (decodeStream != null) {
                decodeStream.close();
            }
            return null;
        } catch (Exception e2) {
            LOG.error("Failed reading image bounds from uri", (Throwable) e2);
            return null;
        }
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return Math.max(inSampleSize, 1);
    }

    private void uploadImage(File targetFile, String fileName) {
        new Thread(new RunnableC181410(targetFile, "*****", "--", "\r\n", fileName)).start();
    }

    /* renamed from: id.icapps.savera.activities.MyProfile$10 */
    /* loaded from: classes5.dex */
    class RunnableC181410 implements Runnable {
        final /* synthetic */ String val$boundary;
        final /* synthetic */ String val$fileName;
        final /* synthetic */ String val$lineEnd;
        final /* synthetic */ File val$targetFile;
        final /* synthetic */ String val$twoHyphens;

        RunnableC181410(File file, String str, String str2, String str3, String str4) {
            this.val$targetFile = file;
            this.val$boundary = str;
            this.val$twoHyphens = str2;
            this.val$lineEnd = str3;
            this.val$fileName = str4;
        }

        /* JADX WARN: Code restructure failed: missing block: B:109:0x0303, code lost:
        
            if (r7 == null) goto L123;
         */
        /* JADX WARN: Code restructure failed: missing block: B:34:0x03a4, code lost:
        
            if (r7 == null) goto L123;
         */
        /* JADX WARN: Code restructure failed: missing block: B:35:0x03a8, code lost:
        
            r18.this$0.sleepBeforeRetry(r5);
         */
        /* JADX WARN: Code restructure failed: missing block: B:37:0x0305, code lost:
        
            r7.disconnect();
         */
        @Override // java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public void run() {
            /*
                Method dump skipped, instructions count: 986
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.MyProfile.RunnableC181410.run():void");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runOnUiThreadSafe(Runnable runnable) {
        Activity activity = getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            activity.runOnUiThread(runnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showImage() {
        Bitmap localPhoto;
        String localPhotoPath = this.localStorage.getLocalProfilePhotoPath();
        if (!localPhotoPath.isEmpty() && (localPhoto = ImageUtils.decodeSampledBitmapFromFile(localPhotoPath, 320, 320)) != null) {
            this.imageProfile.setImageBitmap(localPhoto);
            return;
        }
        if (this.employeePhoto == null || this.employeePhoto.equals(BuildConfig.GIT_HASH_SHORT)) {
            return;
        }
        try {
            String fileName = FileUtils.makeValidFileName(this.employeePhoto.replace("avatar/", ""));
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            if (targetFile.exists()) {
                Bitmap photo = ImageUtils.decodeSampledBitmapFromFile(targetFile.getPath(), 320, 320);
                this.imageProfile.setImageBitmap(photo);
            } else {
                downloadImage();
            }
        } catch (IOException e) {
            LOG.error("show image error: ", (Throwable) e);
        }
    }

    private void downloadImage() {
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyProfile.11
            /* JADX WARN: Code restructure failed: missing block: B:46:0x00c1, code lost:
            
                id.icapps.savera.activities.MyProfile.LOG.error("download image error: unexpected status {}", java.lang.Integer.valueOf(r5));
             */
            /* JADX WARN: Code restructure failed: missing block: B:47:0x00ce, code lost:
            
                if (r2 == null) goto L83;
             */
            /* JADX WARN: Code restructure failed: missing block: B:49:0x00d0, code lost:
            
                r2.disconnect();
             */
            @Override // java.lang.Runnable
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void run() {
                /*
                    Method dump skipped, instructions count: 298
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.MyProfile.RunnableC181511.run():void");
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean shouldRetryNetwork(int statusCode) {
        return statusCode == 408 || statusCode == 500 || statusCode == 502 || statusCode == 503 || statusCode == 504;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sleepBeforeRetry(int attempt) {
        long delay = attempt * RETRY_BACKOFF_BASE_MS;
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String readResponseBody(HttpURLConnection conn, int statusCode) throws IOException {
        InputStreamReader isr;
        if (statusCode >= 200 && statusCode <= 299) {
            isr = new InputStreamReader(conn.getInputStream());
        } else if (conn.getErrorStream() != null) {
            isr = new InputStreamReader(conn.getErrorStream());
        } else {
            return null;
        }
        BufferedReader br = new BufferedReader(isr);
        StringBuilder sb = new StringBuilder();
        while (true) {
            String line = br.readLine();
            if (line != null) {
                sb.append(line);
            } else {
                br.close();
                return sb.toString();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyUploadedPhotoToLocalStorage(String responseBody, File sourceFile, String uploadedFileName) {
        String uploadedPhotoPath = extractUploadedPhotoPath(responseBody, uploadedFileName);
        if (uploadedPhotoPath == null || IzinActivity$$ExternalSyntheticBackport0.m445m(uploadedPhotoPath)) {
            return;
        }
        try {
            String employee = this.localStorage.getEmployee();
            if (employee != null && !IzinActivity$$ExternalSyntheticBackport0.m445m(employee)) {
                JSONObject employeeJson = new JSONObject(employee);
                employeeJson.put("photo", uploadedPhotoPath);
                this.localStorage.setEmployee(employeeJson.toString());
                cacheUploadedPhotoLocally(sourceFile, uploadedPhotoPath);
                this.employeePhoto = uploadedPhotoPath;
                runOnUiThreadSafe(new Runnable() { // from class: id.icapps.savera.activities.MyProfile$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        MyProfile.this.m453xf2860723();
                    }
                });
                notifyProfileContextUpdated();
            }
        } catch (JSONException e) {
            Log.e(TAG, "Failed to update local employee photo after upload", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$applyUploadedPhotoToLocalStorage$0$id-icapps-savera-activities-MyProfile */
    public /* synthetic */ void m453xf2860723() {
        populateEmployeeFromStorage();
        showImage();
    }

    private String extractUploadedPhotoPath(String responseBody, String uploadedFileName) {
        JSONObject response;
        String direct;
        String fallbackPath = normalizePhotoPath("avatar/" + uploadedFileName);
        if (responseBody == null || IzinActivity$$ExternalSyntheticBackport0.m445m(responseBody)) {
            return fallbackPath;
        }
        try {
            response = new JSONObject(responseBody);
            direct = normalizePhotoPath(response.optString("photo", ""));
        } catch (JSONException e) {
            Log.w(TAG, "Could not parse upload response for photo path", e);
        }
        if (!direct.isEmpty()) {
            return direct;
        }
        JSONObject employee = response.optJSONObject("employee");
        if (employee != null) {
            String employeePhotoPath = normalizePhotoPath(employee.optString("photo", ""));
            if (!employeePhotoPath.isEmpty()) {
                return employeePhotoPath;
            }
        }
        JSONObject data = response.optJSONObject("data");
        if (data != null) {
            String dataPhoto = normalizePhotoPath(data.optString("photo", ""));
            if (!dataPhoto.isEmpty()) {
                return dataPhoto;
            }
            JSONObject dataEmployee = data.optJSONObject("employee");
            if (dataEmployee != null) {
                String dataEmployeePhoto = normalizePhotoPath(dataEmployee.optString("photo", ""));
                if (!dataEmployeePhoto.isEmpty()) {
                    return dataEmployeePhoto;
                }
            }
        }
        return fallbackPath;
    }

    private String normalizePhotoPath(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.trim();
        if (normalized.isEmpty() || BuildConfig.GIT_HASH_SHORT.equalsIgnoreCase(normalized)) {
            return "";
        }
        return normalized;
    }

    private void cacheUploadedPhotoLocally(File sourceFile, String uploadedPhotoPath) {
        try {
            String fileName = FileUtils.makeValidFileName(uploadedPhotoPath.replace("avatar/", ""));
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            if (sourceFile.getAbsolutePath().equals(targetFile.getAbsolutePath())) {
                return;
            }
            FileInputStream in = new FileInputStream(sourceFile);
            FileOutputStream out = new FileOutputStream(targetFile);
            byte[] buffer = new byte[65536];
            while (true) {
                int bytesRead = in.read(buffer);
                if (bytesRead != -1) {
                    out.write(buffer, 0, bytesRead);
                } else {
                    out.flush();
                    out.close();
                    in.close();
                    return;
                }
            }
        } catch (IOException e) {
            Log.w(TAG, "Failed caching uploaded profile photo locally", e);
        }
    }

    private void notifyProfileContextUpdated() {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Intent intent = new Intent(MyDashboard.ACTION_PROFILE_CONTEXT_UPDATED);
        LocalBroadcastManager.getInstance(activity).sendBroadcast(intent);
    }

    private void getProfile() {
        List<String> companyCandidates = resolveCompanyCandidates();
        getProfile(false, companyCandidates, 0, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getProfile(boolean bypassCache) {
        List<String> companyCandidates = resolveCompanyCandidates();
        getProfile(bypassCache, companyCandidates, 0, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getProfile(final boolean bypassCache, final List<String> companyCandidates, final int companyIndex, final boolean includeCompanyHeader) {
        final String url = getString(C1661R.string.base_url) + "/profile";
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyProfile.12
            @Override // java.lang.Runnable
            public void run() {
                final Http http = new Http(MyProfile.this.requireActivity(), url);
                http.setMethod("get");
                http.setToken(true);
                http.setCacheTtlSeconds(900);
                http.setBypassCache(bypassCache);
                http.setIncludeCompanyHeader(includeCompanyHeader);
                final String companyHeader = (String) companyCandidates.get(companyIndex);
                Log.d(MyProfile.TAG, "Profile request attempt: includeCompanyHeader=" + includeCompanyHeader + ", company=" + companyHeader + ", bypassCache=" + bypassCache + ", idx=" + companyIndex + "/" + (companyCandidates.size() - 1));
                if (includeCompanyHeader && !companyHeader.isEmpty()) {
                    http.setCompanyHeaderValue(companyHeader);
                }
                http.send();
                Activity activity = MyProfile.this.getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyProfile.12.1
                        @Override // java.lang.Runnable
                        public void run() {
                            String msg;
                            Integer code = http.getStatusCode();
                            Log.d(MyProfile.TAG, "Profile response code=" + code + ", company=" + companyHeader + ", includeCompanyHeader=" + includeCompanyHeader + ", body=" + http.getResponse());
                            if (code.intValue() == 200) {
                                try {
                                    JSONObject response = new JSONObject(http.getResponse());
                                    MyProfile.this.applyProfileContext(response, companyHeader);
                                    MyProfile.this.populateEmployeeFromStorage();
                                    MyProfile.this.showImage();
                                    MyProfile.this.refreshNetworkSyncStatus();
                                    MyProfile.this.refreshUploadQueueStatus();
                                    return;
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                    return;
                                }
                            }
                            if (code.intValue() == 422 || code.intValue() == 401 || code.intValue() == 404) {
                                try {
                                    JSONObject response2 = new JSONObject(http.getResponse());
                                    msg = response2.getString(C2505GB.DISPLAY_MESSAGE_MESSAGE);
                                } catch (JSONException e2) {
                                    e2.printStackTrace();
                                }
                                if (!MyProfile.this.containsCompanyNotFound(msg) || companyIndex + 1 >= companyCandidates.size()) {
                                    if (!MyProfile.this.containsCompanyNotFound(msg) || !includeCompanyHeader) {
                                        if (MyProfile.this.containsCompanyNotFound(msg)) {
                                            MyProfile.this.getProfileFromDeviceFallback(companyCandidates, 0);
                                            return;
                                        }
                                        C2505GB.toast(MyProfile.this.requireActivity(), msg, 0, 3);
                                        MyProfile.this.refreshNetworkSyncStatus();
                                        MyProfile.this.refreshUploadQueueStatus();
                                        return;
                                    }
                                    MyProfile.this.getProfile(bypassCache, companyCandidates, companyIndex, false);
                                    return;
                                }
                                MyProfile.this.getProfile(bypassCache, companyCandidates, companyIndex + 1, true);
                                return;
                            }
                            C2505GB.toast(MyProfile.this.requireActivity(), "Error get user profile", 0, 3);
                            MyProfile.this.refreshNetworkSyncStatus();
                            MyProfile.this.refreshUploadQueueStatus();
                        }
                    });
                }
            }
        }).start();
    }

    private List<String> resolveCompanyCandidates() {
        LinkedHashSet<String> companies = new LinkedHashSet<>();
        String stored = this.localStorage.getStoredCompanyCode();
        if (stored != null) {
            companies.add(stored.trim());
        }
        String configured = this.localStorage.getConfiguredCompanyCode();
        if (configured != null) {
            companies.add(configured.trim());
        }
        companies.add("INDEXIM");
        companies.add("SAVERA");
        companies.add("UDU");
        companies.add("");
        List<String> resolved = new ArrayList<>();
        Iterator<String> it = companies.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value != null) {
                resolved.add(value.trim().toUpperCase(Locale.ROOT));
            }
        }
        if (resolved.isEmpty()) {
            resolved.add("");
        }
        return resolved;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean containsCompanyNotFound(String message) {
        if (message == null) {
            return false;
        }
        return message.toLowerCase(Locale.ROOT).contains("company not found");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyProfileContext(JSONObject response, String companyHeader) throws JSONException {
        if (companyHeader != null && !companyHeader.trim().isEmpty()) {
            this.localStorage.setCompanyCode(companyHeader);
        }
        if (response.has("employee") && !response.get("employee").toString().equals(BuildConfig.GIT_HASH_SHORT)) {
            this.localStorage.setEmployee(response.get("employee").toString());
        }
        if (response.has(GBDevice.EXTRA_DEVICE) && !response.get(GBDevice.EXTRA_DEVICE).toString().equals(BuildConfig.GIT_HASH_SHORT)) {
            JSONObject jsonDevice = new JSONObject(response.get(GBDevice.EXTRA_DEVICE).toString());
            this.localStorage.setDevice(jsonDevice.optString("mac_address", this.localStorage.getDevice()));
        }
        if (response.has("shift") && !response.get("shift").toString().equals(BuildConfig.GIT_HASH_SHORT)) {
            this.localStorage.setShift(response.get("shift").toString());
        }
        if (response.has("is_admin") && response.getInt("is_admin") == 1) {
            this.localStorage.setAdmin(true);
        }
        this.localStorage.markUserContextSynced();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void populateEmployeeFromStorage() {
        this.companyId = 0;
        this.employeeId = 0;
        this.employeePhoto = null;
        String employee = this.localStorage.getEmployee();
        if (employee == null || IzinActivity$$ExternalSyntheticBackport0.m445m(employee)) {
            return;
        }
        try {
            JSONObject jsonEmployee = new JSONObject(employee);
            this.textNama.setText(getEmployeeField(jsonEmployee, "fullname", "-"));
            this.textNik.setText(getEmployeeField(jsonEmployee, "code", "-"));
            this.textDepartemen.setText(getEmployeeField(jsonEmployee, "department_name", "-"));
            this.textMess.setText(getEmployeeField(jsonEmployee, "mess_name", "-"));
            if (jsonEmployee.has("company_id") && !jsonEmployee.getString("company_id").equals(BuildConfig.GIT_HASH_SHORT)) {
                this.companyId = jsonEmployee.getInt("company_id");
            }
            if (jsonEmployee.has(PackageConfigHelper.DB_ID) && !jsonEmployee.getString(PackageConfigHelper.DB_ID).equals(BuildConfig.GIT_HASH_SHORT)) {
                this.employeeId = jsonEmployee.getInt(PackageConfigHelper.DB_ID);
            }
            String profilePhoto = getEmployeeField(jsonEmployee, "photo", "");
            if (!profilePhoto.isEmpty()) {
                this.employeePhoto = profilePhoto;
            }
        } catch (JSONException e) {
            Log.e(TAG, "Failed to parse stored employee context", e);
        }
    }

    private String getEmployeeField(JSONObject employee, String field, String fallback) {
        if (employee == null) {
            return fallback;
        }
        String value = employee.optString(field, fallback);
        if (value == null) {
            return fallback;
        }
        String normalized = value.trim();
        if (normalized.isEmpty() || BuildConfig.GIT_HASH_SHORT.equalsIgnoreCase(normalized)) {
            return fallback;
        }
        return normalized;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getProfileFromDeviceFallback(final List<String> companyCandidates, final int companyIndex) {
        String macAddress = resolveBoundDeviceMac();
        if (macAddress.isEmpty()) {
            C2505GB.toast(requireActivity(), "Profile backend belum cocok dan MAC device belum tersedia.", 1, 3);
            refreshNetworkSyncStatus();
            refreshUploadQueueStatus();
        } else {
            final String companyHeader = companyCandidates.get(companyIndex);
            final String normalizedMacAddress = macAddress.trim().toUpperCase(Locale.ROOT);
            final String url = getString(C1661R.string.base_url) + "/device/" + normalizedMacAddress;
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyProfile$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    MyProfile.this.m455x20ce87eb(url, companyHeader, normalizedMacAddress, companyIndex, companyCandidates);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$getProfileFromDeviceFallback$2$id-icapps-savera-activities-MyProfile */
    public /* synthetic */ void m455x20ce87eb(String url, final String companyHeader, final String normalizedMacAddress, final int companyIndex, final List companyCandidates) {
        final Http http = new Http(requireActivity(), url);
        http.setMethod("get");
        http.setToken(true);
        http.setIncludeCompanyHeader(!companyHeader.isEmpty());
        http.setBypassCache(true);
        if (!companyHeader.isEmpty()) {
            http.setCompanyHeaderValue(companyHeader);
        }
        http.send();
        Activity activity = getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyProfile$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    MyProfile.this.m454x57cd90aa(http, companyHeader, normalizedMacAddress, companyIndex, companyCandidates);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$getProfileFromDeviceFallback$1$id-icapps-savera-activities-MyProfile */
    public /* synthetic */ void m454x57cd90aa(Http http, String companyHeader, String normalizedMacAddress, int companyIndex, List companyCandidates) {
        Integer code = http.getStatusCode();
        Log.d(TAG, "Device profile fallback code=" + code + ", company=" + companyHeader + ", mac=" + normalizedMacAddress + ", body=" + http.getResponse());
        if (code != null && code.intValue() == 200) {
            try {
                JSONObject response = new JSONObject(http.getResponse());
                JSONObject profileLikeResponse = new JSONObject();
                profileLikeResponse.put("employee", response.optJSONObject("employee"));
                profileLikeResponse.put(GBDevice.EXTRA_DEVICE, response);
                applyProfileContext(profileLikeResponse, companyHeader);
                populateEmployeeFromStorage();
                showImage();
                refreshNetworkSyncStatus();
                refreshUploadQueueStatus();
                return;
            } catch (JSONException e) {
                Log.e(TAG, "Failed to parse device fallback profile", e);
            }
        }
        String message = null;
        try {
            String response2 = http.getResponse();
            if (response2 != null && !response2.isEmpty()) {
                message = new JSONObject(response2).optString(C2505GB.DISPLAY_MESSAGE_MESSAGE, null);
            }
        } catch (JSONException e2) {
            Log.e(TAG, "Failed to parse device fallback error body", e2);
        }
        if (containsCompanyNotFound(message) && companyIndex + 1 < companyCandidates.size()) {
            getProfileFromDeviceFallback(companyCandidates, companyIndex + 1);
            return;
        }
        C2505GB.toast(requireActivity(), (message == null || message.isEmpty()) ? "Gagal memuat profile device." : message, 0, 3);
        refreshNetworkSyncStatus();
        refreshUploadQueueStatus();
    }

    private String resolveBoundDeviceMac() {
        String address;
        String storedDevice = this.localStorage.getDevice();
        if (storedDevice != null) {
            String sanitizedStoredDevice = storedDevice.trim();
            if (!sanitizedStoredDevice.isEmpty() && !"00:00:00:00:00:00".equals(sanitizedStoredDevice)) {
                return sanitizedStoredDevice;
            }
        }
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        for (GBDevice device : devices) {
            if (device != null && (address = device.getAddress()) != null) {
                String sanitizedAddress = address.trim();
                if (!sanitizedAddress.isEmpty()) {
                    return sanitizedAddress;
                }
            }
        }
        return "";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshNetworkSyncStatus() {
        if (this.textLocalSyncStatus == null || this.textLocalSyncDetail == null || getContext() == null) {
            return;
        }
        this.textLocalSyncStatus.setVisibility(8);
        this.textLocalSyncDetail.setVisibility(8);
    }

    private boolean shouldRefreshProfileOnOpen() {
        String employee = this.localStorage.getEmployee();
        return employee == null || IzinActivity$$ExternalSyntheticBackport0.m445m(employee) || !this.localStorage.hasFreshUserContext(PROFILE_AUTO_REFRESH_MAX_AGE_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showUploadPendingNotification() {
        Context context = getContext();
        if (context != null) {
            C2505GB.updateUploadFailedNotification(buildUploadPendingNotificationText(context), context);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshUploadNotificationState() {
        Context context = getContext();
        if (context != null) {
            if (PendingUploadQueue.isEmpty(context)) {
                C2505GB.removeUploadFailedNotification(context);
            } else {
                showUploadPendingNotification();
            }
            refreshUploadQueueStatus();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshUploadQueueStatus() {
        if (this.textUploadQueueStatus == null || this.textUploadQueueDetail == null || getContext() == null) {
            return;
        }
        this.textUploadQueueStatus.setVisibility(8);
        this.textUploadQueueDetail.setVisibility(8);
    }

    private String buildUploadPendingNotificationText(Context context) {
        JSONObject summary = PendingUploadQueue.summary(context);
        return "Sinkronisasi tertunda. Pending " + summary.optInt(PendingUploadQueue.STATUS_PENDING, 0) + ", sending " + summary.optInt(PendingUploadQueue.STATUS_SENDING, 0) + ", gagal " + summary.optInt(PendingUploadQueue.STATUS_FAILED, 0) + ".";
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        refreshNetworkSyncStatus();
        refreshUploadQueueStatus();
    }

    @Override // androidx.fragment.app.Fragment
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case 101:
                if (ContextCompat.checkSelfPermission(requireContext(), "android.permission.CAMERA") != 0) {
                    C2505GB.toast(getActivity(), "FlagUp Requires Access to Camara.", 1, 1);
                    return;
                } else if (ContextCompat.checkSelfPermission(requireContext(), "android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
                    C2505GB.toast(getActivity(), "FlagUp Requires Access to Your Storage.", 1, 1);
                    return;
                } else {
                    chooseImage(requireContext());
                    return;
                }
            default:
                return;
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Uri uriImage;
        Bitmap selectedImage;
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != 0) {
            switch (requestCode) {
                case 0:
                    if (resultCode == -1 && data != null) {
                        Bitmap selectedImage2 = (Bitmap) data.getExtras().get("data");
                        this.imageProfile.setImageBitmap(selectedImage2);
                        if (selectedImage2 != null) {
                            saveImage(selectedImage2);
                            return;
                        }
                        return;
                    }
                    return;
                case 1:
                    if (resultCode == -1 && data != null && (uriImage = data.getData()) != null && (selectedImage = decodeScaledBitmapFromUri(uriImage, PROFILE_UPLOAD_MAX_DIMENSION, PROFILE_UPLOAD_MAX_DIMENSION)) != null) {
                        this.imageProfile.setImageBitmap(selectedImage);
                        saveImage(selectedImage);
                        return;
                    }
                    return;
                default:
                    return;
            }
        }
    }
}
