package id.icapps.savera.activities;

import static id.icapps.savera.util.GB.toast;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import id.icapps.savera.AvatarUploadQueueManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.R;
import id.icapps.savera.ApiRouteManager;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GB;

public class MyProfile extends Fragment {
    private static final Logger LOG = LoggerFactory.getLogger(MyProfile.class);
    private TextView textNama, textNik, textDepartemen, textMess;
    private ImageView imageProfile;
    private LocalStorage localStorage;
    private int companyId;
    private int employeeId;
    private String employeePhoto;
    private final AtomicBoolean avatarQueueFlushInProgress = new AtomicBoolean(false);

    public static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 101;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.my_profile, container, false);

        textNama = view.findViewById(R.id.textNama);
        textNik = view.findViewById(R.id.textNik);
        textDepartemen = view.findViewById(R.id.textDepartemen);
        textMess = view.findViewById(R.id.textMess);

        localStorage = new LocalStorage(view.getContext());
        if (!localStorage.getEmployee().isEmpty() && !localStorage.getEmployee().isBlank()) {
            try {
                JSONObject jsonEmployee = new JSONObject(localStorage.getEmployee());
                if (jsonEmployee.has("fullname") && !jsonEmployee.getString("fullname").equals("null")) {
                    textNama.setText(jsonEmployee.getString("fullname"));
                }
                if (jsonEmployee.has("code") && !jsonEmployee.getString("code").equals("null")) {
                    textNik.setText(jsonEmployee.getString("code"));
                }
                if (jsonEmployee.has("department_name") && !jsonEmployee.getString("department_name").equals("null")) {
                    textDepartemen.setText(jsonEmployee.getString("department_name"));
                }
                if (jsonEmployee.has("mess_name") && !jsonEmployee.getString("mess_name").equals("null")) {
                    textMess.setText(jsonEmployee.getString("mess_name"));
                }
                if (jsonEmployee.has("id") && !jsonEmployee.getString("id").equals("null")) {
                    companyId = jsonEmployee.getInt("company_id");
                    employeeId = jsonEmployee.getInt("id");
                }
                if (jsonEmployee.has("photo") && !jsonEmployee.getString("photo").equals("null")) {
                    employeePhoto = jsonEmployee.getString("photo");
                }
            } catch (JSONException e) {
                LOG.warn("Failed parse employee profile on my profile screen", e);
            }
        }

        imageProfile = view.findViewById(R.id.imageProfile);
        imageProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                chooseImage(getActivity());
            }
        });

        showImage();
        flushAvatarQueueAsync(false);

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                assert getActivity() != null;
                ((HomeActivity) getActivity()).changeViewPagerPostition(0);
            }
        });

        Button btnAbout = view.findViewById(R.id.btnAbout);
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                assert getActivity() != null;
                ((HomeActivity) getActivity()).changeViewPagerPostition(5);
            }
        });

        Button btnTerms = view.findViewById(R.id.btnTerms);
        btnTerms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                assert getActivity() != null;
                ((HomeActivity) getActivity()).changeViewPagerPostition(6);
            }
        });

        Button btnPrivacy = view.findViewById(R.id.btnPrivacy);
        btnPrivacy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                assert getActivity() != null;
                ((HomeActivity) getActivity()).changeViewPagerPostition(7);
            }
        });

        Button btnResetPassword = view.findViewById(R.id.btnResetPassword);
        btnResetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetPasswordDialog();
            }
        });

        Button btnLogout = view.findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                appLogout();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        flushAvatarQueueAsync(false);
    }

    private void appLogout() {
        String url = ApiRouteManager.getPreferredApiBase(requireContext()) + "/logout";

        new Thread(new Runnable() {
            @Override
            public void run() {
                Http http = new Http(requireActivity(), url);
                http.setMethod("post");
                http.setToken(true);
                http.send();

                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            localStorage.setToken("");
                            localStorage.setEmployee("");
                            localStorage.setDevice("");
                            localStorage.setAdmin(false);
                            navigateToLogin();
                        }
                    });
                }
            }
        }).start();
    }

    private void navigateToLogin() {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        GBApplication.deviceService().quit();

        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        activity.finish();
    }

    private void showResetPasswordDialog() {
        Context context = getContext();
        if (context == null) {
            return;
        }

        final LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * context.getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding, padding, padding);

        final EditText oldPassword = new EditText(context);
        oldPassword.setHint("Password lama");
        oldPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        final EditText newPassword = new EditText(context);
        newPassword.setHint("Password baru");
        newPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        final EditText confirmPassword = new EditText(context);
        confirmPassword.setHint("Konfirmasi password baru");
        confirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        container.addView(oldPassword);
        container.addView(newPassword);
        container.addView(confirmPassword);

        new AlertDialog.Builder(context)
                .setTitle("Reset Password")
                .setView(container)
                .setPositiveButton("Simpan", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        resetPassword(
                                oldPassword.getText() == null ? "" : oldPassword.getText().toString(),
                                newPassword.getText() == null ? "" : newPassword.getText().toString(),
                                confirmPassword.getText() == null ? "" : confirmPassword.getText().toString()
                        );
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void resetPassword(String oldPassword, String newPassword, String confirmPassword) {
        if (TextUtils.isEmpty(oldPassword) || TextUtils.isEmpty(newPassword) || TextUtils.isEmpty(confirmPassword)) {
            GB.toast(getActivity(), "Lengkapi semua field password", Toast.LENGTH_LONG, GB.ERROR);
            return;
        }
        if (!TextUtils.equals(newPassword, confirmPassword)) {
            GB.toast(getActivity(), "Konfirmasi password tidak sama", Toast.LENGTH_LONG, GB.ERROR);
            return;
        }
        if (newPassword.length() < 6) {
            GB.toast(getActivity(), "Password baru minimal 6 karakter", Toast.LENGTH_LONG, GB.ERROR);
            return;
        }

        final String url = ApiRouteManager.getPreferredApiBase(requireContext()) + "/profile/password";

        new Thread(() -> {
            Http http = new Http(requireActivity(), url);
            http.setMethod("post");
            http.setToken(true);

            JSONObject payload = new JSONObject();
            try {
                payload.put("old_password", oldPassword);
                payload.put("new_password", newPassword);
                payload.put("confirm_password", confirmPassword);
            } catch (JSONException e) {
                LOG.error("Failed build reset password payload", e);
                return;
            }

            http.setData(payload.toString());
            http.send();

            Activity activity = getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            activity.runOnUiThread(() -> {
                int code = http.getStatusCode();
                if (code == 200) {
                    localStorage.setPassword(newPassword);
                    GB.toast(activity, "Password berhasil diubah", Toast.LENGTH_SHORT, GB.INFO);
                    return;
                }
                if (code == 401 || code == 422 || code == 404) {
                    try {
                        JSONObject response = new JSONObject(http.getResponse());
                        String msg = response.optString("message", "Reset password gagal");
                        GB.toast(activity, msg, Toast.LENGTH_LONG, GB.ERROR);
                        return;
                    } catch (JSONException ignored) {
                    }
                }
                GB.toast(activity, "Reset password gagal", Toast.LENGTH_LONG, GB.ERROR);
            });
        }).start();
    }

    private void chooseImage(Context context) {
        final CharSequence[] optionsMenu = {"Take Photo", "Choose from Gallery", "Exit"};

        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        builder.setItems(optionsMenu, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                if (optionsMenu[i].equals("Take Photo")) {
                    Intent takePicture = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                    startActivityForResult(takePicture, 0);
                } else if (optionsMenu[i].equals("Choose from Gallery")) {
                    Intent pickPhoto = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    startActivityForResult(pickPhoto, 1);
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

            float ratioBitmap = (float) width / (float) height;
            float ratioMax = (float) maxWidth / (float) maxHeight;

            int finalWidth = maxWidth;
            int finalHeight = maxHeight;

            if (ratioMax > ratioBitmap) {
                finalWidth = (int) ((float) maxHeight * ratioBitmap);
            } else {
                finalHeight = (int) ((float) maxWidth / ratioBitmap);
            }

            return Bitmap.createScaledBitmap(image, finalWidth, finalHeight, true);
        } else {
            return image;
        }
    }

    private void saveImage(Bitmap photo) {
        try {
            String fileName = FileUtils.makeValidFileName("Profile-" + textNik.getText() + "-" + (System.currentTimeMillis() / 1000) + ".png");
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            FileOutputStream fOut = new FileOutputStream(targetFile);

            photo = resizeImage(photo, 300, 300);
            photo.compress(Bitmap.CompressFormat.PNG, 85, fOut);

            fOut.flush();
            fOut.close();

            if (targetFile.isFile()) {
                uploadImage(targetFile, fileName);
            }

            // GB.toast(getActivity(), "Profile picture saved", Toast.LENGTH_LONG, GB.INFO);
        } catch (IOException e) {
            LOG.error("Error getting profile picture", e);
        }
    }

    private void uploadImage(File targetFile, String fileName) {
        String lineEnd = "\r\n";
        String twoHyphens = "--";
        String boundary = "*****";

        new Thread(new Runnable() {
            @Override
            public void run() {
                Context context = getContext();
                if (context == null) {
                    return;
                }

                List<String> uploadUrls = ApiRouteManager.buildApiUrlsForPath(
                        context,
                        "/avatar",
                        true,
                        localStorage.getToken()
                );
                if (uploadUrls.isEmpty()) {
                    uploadUrls.add(ApiRouteManager.getPreferredApiUrl(context, "/avatar"));
                }

                int statusCode = 0;
                String responseBody = "";
                String usedUrl = "";
                String avatarIdempotencyKey = "avatar-" + employeeId + "-" + fileName;

                for (String uploadUrl : uploadUrls) {
                    HttpURLConnection conn = null;
                    FileInputStream fileInputStream = null;
                    DataOutputStream dos = null;
                    try {
                        fileInputStream = new FileInputStream(targetFile);
                        URL sUrl = new URL(uploadUrl);
                        conn = (HttpURLConnection) sUrl.openConnection();
                        conn.setRequestMethod("POST");
                        conn.setConnectTimeout(15000);
                        conn.setReadTimeout(20000);
                        conn.setRequestProperty("ENCTYPE", "multipart/form-data");
                        conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
                        conn.setRequestProperty("Accept", "application/json");
                        conn.setRequestProperty("Connection", "Keep-Alive");
                        conn.setRequestProperty("company", context.getResources().getString(R.string.base_company));
                        conn.setRequestProperty("Authorization", "Bearer " + localStorage.getToken());
                        conn.setRequestProperty("Idempotency-Key", avatarIdempotencyKey);
                        conn.setRequestProperty("X-Idempotency-Key", avatarIdempotencyKey);
                        conn.setDoOutput(true);

                        dos = new DataOutputStream(conn.getOutputStream());
                        dos.writeBytes(twoHyphens + boundary + lineEnd);
                        dos.writeBytes("Content-Disposition: form-data; name=\"photo\";filename=\"" + fileName + "\"" + lineEnd);
                        dos.writeBytes(lineEnd);

                        int bytesAvailable = fileInputStream.available();
                        int maxBufferSize = 1024 * 1024;
                        int bufferSize = Math.min(bytesAvailable, maxBufferSize);
                        byte[] buffer = new byte[bufferSize];
                        int bytesRead = fileInputStream.read(buffer, 0, bufferSize);
                        while (bytesRead > 0) {
                            dos.write(buffer, 0, bytesRead);
                            bytesAvailable = fileInputStream.available();
                            bufferSize = Math.min(bytesAvailable, maxBufferSize);
                            bytesRead = fileInputStream.read(buffer, 0, bufferSize);
                        }

                        dos.writeBytes(lineEnd);
                        dos.writeBytes(twoHyphens + boundary + lineEnd);
                        dos.writeBytes("Content-Disposition: form-data; name=\"company_id\"" + lineEnd);
                        dos.writeBytes(lineEnd);
                        dos.writeBytes(String.valueOf(companyId));
                        dos.writeBytes(lineEnd);
                        dos.writeBytes(twoHyphens + boundary + lineEnd);
                        dos.writeBytes("Content-Disposition: form-data; name=\"employee_id\"" + lineEnd);
                        dos.writeBytes(lineEnd);
                        dos.writeBytes(String.valueOf(employeeId));
                        dos.writeBytes(lineEnd);
                        dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);

                        dos.flush();
                        statusCode = conn.getResponseCode();
                        usedUrl = uploadUrl;
                        responseBody = readHttpBody(conn, statusCode);

                        if (statusCode >= 200 && statusCode <= 299) {
                            ApiRouteManager.markBaseHealthy(context, uploadUrl);
                            break;
                        }

                        if (!shouldRetryRoute(statusCode)) {
                            break;
                        }
                    } catch (Exception e) {
                        LOG.error("Upload file to server error: {}", uploadUrl, e);
                        statusCode = 0;
                    } finally {
                        try {
                            if (fileInputStream != null) {
                                fileInputStream.close();
                            }
                            if (dos != null) {
                                dos.close();
                            }
                        } catch (IOException ignored) {
                        }
                        if (conn != null) {
                            conn.disconnect();
                        }
                    }
                }

                Log.d("HttpURL", "Url: " + usedUrl);
                Log.d("HttpURL", "status: " + statusCode);
                Log.d("HttpURL", "response: " + responseBody);

                if (statusCode == 200) {
                    GB.toast(getActivity(), "Profile picture uploaded", Toast.LENGTH_LONG, GB.INFO);
                    getProfile();
                } else {
                    boolean queued = AvatarUploadQueueManager.enqueue(
                            context,
                            targetFile.getAbsolutePath(),
                            fileName,
                            companyId,
                            employeeId,
                            "avatar_auto_retry"
                    );
                    if (queued) {
                        GB.toast(getActivity(), "Upload foto masuk antrian retry otomatis", Toast.LENGTH_LONG, GB.WARN);
                    } else {
                        GB.toast(getActivity(), "Profile picture upload failed", Toast.LENGTH_LONG, GB.ERROR);
                    }
                }
            }
        }).start();
    }

    private void showImage() {
        if (employeePhoto == null || employeePhoto.equals("null")) return;
        try {
            String fileName = FileUtils.makeValidFileName(employeePhoto.replace("avatar/", ""));
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            if (targetFile.exists()) {
                Bitmap photo = BitmapFactory.decodeFile(targetFile.getPath());
                imageProfile.setImageBitmap(photo);
            } else {
                downloadImage();
            }
        } catch (IOException e) {
            LOG.error("show image error: ", e);
        }
    }

    private void downloadImage() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Context context = getContext();
                    if (context == null) {
                        return;
                    }

                    Bitmap photo = null;
                    List<String> imageUrls = ApiRouteManager.buildImageUrls(context, employeePhoto);
                    for (String imageUrlValue : imageUrls) {
                        try {
                            URL imageUrl = new URL(imageUrlValue);
                            photo = BitmapFactory.decodeStream(imageUrl.openConnection().getInputStream());
                            if (photo != null) {
                                ApiRouteManager.markBaseHealthy(context, imageUrlValue.replace("/image/", "/api/"));
                                break;
                            }
                        } catch (Exception ignored) {
                        }
                    }

                    if (photo == null) {
                        return;
                    }

                    String fileName = FileUtils.makeValidFileName(employeePhoto.replace("avatar/", ""));
                    File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
                    FileOutputStream fOut = new FileOutputStream(targetFile);

                    photo.compress(Bitmap.CompressFormat.PNG, 85, fOut);

                    fOut.flush();
                    fOut.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void run() {
                            try {
                                String fileName = FileUtils.makeValidFileName(employeePhoto.replace("avatar/", ""));
                                File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
                                Bitmap photo = BitmapFactory.decodeFile(targetFile.getPath());
                                imageProfile.setImageBitmap(photo);
                            } catch (IOException e) {
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private String readHttpBody(HttpURLConnection conn, int statusCode) {
        try {
            InputStreamReader isr;
            if (statusCode >= 200 && statusCode <= 299) {
                java.io.InputStream input = conn.getInputStream();
                if (input == null) {
                    return "";
                }
                isr = new InputStreamReader(input);
            } else {
                if (conn.getErrorStream() == null) {
                    return "";
                }
                isr = new InputStreamReader(conn.getErrorStream());
            }

            BufferedReader br = new BufferedReader(isr);
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            br.close();
            return sb.toString();
        } catch (IOException ignored) {
            return "";
        }
    }

    private boolean shouldRetryRoute(int statusCode) {
        return statusCode == 0
                || statusCode == 404
                || statusCode == 408
                || statusCode == 429
                || statusCode == 502
                || statusCode == 503
                || statusCode == 504;
    }

    private void flushAvatarQueueAsync(boolean showToast) {
        Context context = getContext();
        if (context == null) {
            return;
        }
        if (avatarQueueFlushInProgress.getAndSet(true)) {
            return;
        }

        new Thread(() -> {
            try {
                AvatarUploadQueueManager.FlushResult result = AvatarUploadQueueManager.flush(context, 2);
                if (showToast && result.succeeded > 0) {
                    Activity activity = getActivity();
                    if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        activity.runOnUiThread(() ->
                                GB.toast(activity,
                                        "Sinkron foto berhasil: " + result.succeeded,
                                        Toast.LENGTH_SHORT,
                                        GB.INFO));
                    }
                }
            } catch (Exception e) {
                LOG.warn("Failed flush avatar queue", e);
            } finally {
                avatarQueueFlushInProgress.set(false);
            }
        }).start();
    }

    private void getProfile() {
        String url = ApiRouteManager.getPreferredApiBase(requireContext()) + "/profile";

        new Thread(new Runnable() {
            @Override
            public void run() {
                Http http = new Http(requireActivity(), url);
                http.setMethod("get");
                http.setToken(true);
                http.send();

                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void run() {
                            Integer code = http.getStatusCode();
                            if (code == 200) {
                                try {
                                    JSONObject response = new JSONObject(http.getResponse());
                                    if (response.has("employee") && !response.getString("employee").equals("null")) {
                                        localStorage.setEmployee(response.getString("employee"));
                                    }
                                    if (response.has("device") && !response.getString("device").equals("null")) {
                                        JSONObject jsonDevice = new JSONObject(response.getString("device"));
                                        localStorage.setDevice(jsonDevice.getString("mac_address"));
                                    }
                                    if (response.has("is_admin") && response.getInt("is_admin") == 1) {
                                        localStorage.setAdmin(true);
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            } else if (code == 422 || code == 401 || code == 404) {
                                try {
                                    JSONObject response = new JSONObject(http.getResponse());
                                    String msg = response.getString("message");
                                    toast(requireActivity(), msg, Toast.LENGTH_SHORT, GB.ERROR);
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            } else {
                                toast(requireActivity(), "Error get user profile", Toast.LENGTH_SHORT, GB.ERROR);
                            }
                        }
                    });
                }
            }
        }).start();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case REQUEST_ID_MULTIPLE_PERMISSIONS:
                if (ContextCompat.checkSelfPermission(requireContext(),
                        Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    GB.toast(getActivity(), "FlagUp Requires Access to Camara.", Toast.LENGTH_LONG, GB.INFO);
                } else if (ContextCompat.checkSelfPermission(requireContext(),
                        Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    GB.toast(getActivity(), "FlagUp Requires Access to Your Storage.", Toast.LENGTH_LONG, GB.INFO);
                } else {
                    chooseImage(requireContext());
                }
                break;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_CANCELED) {
            switch (requestCode) {
                case 0:
                    if (resultCode == Activity.RESULT_OK && data != null) {
                        Bitmap selectedImage = (Bitmap) data.getExtras().get("data");
                        imageProfile.setImageBitmap(selectedImage);

                        if (selectedImage != null) {
                            saveImage(selectedImage);
                        }
                    }
                    break;
                case 1:
                    if (resultCode == Activity.RESULT_OK && data != null) {
                        Uri uriImage = data.getData();
                        String[] filePathColumn = {MediaStore.Images.Media.DATA};
                        if (uriImage != null) {
                            Cursor cursor = requireContext().getContentResolver().query(uriImage, filePathColumn, null, null, null);
                            if (cursor != null) {
                                cursor.moveToFirst();

                                int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                                String picturePath = cursor.getString(columnIndex);
                                Bitmap selectedImage = BitmapFactory.decodeFile(picturePath);
                                imageProfile.setImageBitmap(selectedImage);
                                cursor.close();

                                if (selectedImage != null) {
                                    saveImage(selectedImage);
                                }
                            }
                        }
                    }
                    break;
            }
        }
    }
}
