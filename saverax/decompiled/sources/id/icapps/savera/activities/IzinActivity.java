package id.icapps.savera.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.view.WindowCompat;
import androidx.core.widget.NestedScrollView;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.capabilities.loyaltycards.CatimaContentProvider;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class IzinActivity extends AppCompatActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) IzinActivity.class);
    private RadioButton btnJenis1;
    private RadioButton btnJenis2;
    private RadioButton btnJenis3;
    private ImageButton btnOpen;
    private int companyId;
    private int employeeId;
    private LocalStorage localStorage;
    private LinearLayout my_izin_form;
    private LinearLayout my_izin_print;
    private TextView textDate;
    private TextView textDepartemen;
    private TextView textDetail;
    private TextView textNama;
    private TextView textNik;
    private EditText textNote;
    private EditText textPhone;
    private TextView textShift;
    private TextView textType;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(C1661R.layout.activity_izin);
        ((ActionBar) Objects.requireNonNull(getSupportActionBar())).hide();
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(true);
        this.textNama = (TextView) findViewById(C1661R.id.textNama);
        this.textNik = (TextView) findViewById(C1661R.id.textNik);
        this.textDepartemen = (TextView) findViewById(C1661R.id.textDepartemen);
        this.textShift = (TextView) findViewById(C1661R.id.textShift);
        this.textType = (TextView) findViewById(C1661R.id.textType);
        this.textDetail = (TextView) findViewById(C1661R.id.textDetail);
        this.textDate = (TextView) findViewById(C1661R.id.textDate);
        this.textPhone = (EditText) findViewById(C1661R.id.textPhone);
        this.textNote = (EditText) findViewById(C1661R.id.textNote);
        this.btnJenis1 = (RadioButton) findViewById(C1661R.id.btnJenis1);
        this.btnJenis2 = (RadioButton) findViewById(C1661R.id.btnJenis2);
        this.btnJenis3 = (RadioButton) findViewById(C1661R.id.btnJenis3);
        this.my_izin_form = (LinearLayout) findViewById(C1661R.id.my_izin_form);
        this.my_izin_print = (LinearLayout) findViewById(C1661R.id.my_izin_print);
        this.localStorage = new LocalStorage(this);
        if (!this.localStorage.getEmployee().isEmpty() && !IzinActivity$$ExternalSyntheticBackport0.m445m(this.localStorage.getEmployee())) {
            try {
                JSONObject jsonEmployee = new JSONObject(this.localStorage.getEmployee());
                if (jsonEmployee.has("fullname") && !jsonEmployee.getString("fullname").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textNama.setText(jsonEmployee.getString("fullname"));
                }
                if (jsonEmployee.has("code") && !jsonEmployee.getString("code").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textNik.setText(jsonEmployee.getString("code"));
                }
                if (jsonEmployee.has("department_name") && !jsonEmployee.getString("department_name").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textDepartemen.setText(jsonEmployee.getString("department_name"));
                }
                if (jsonEmployee.has("phone") && !jsonEmployee.getString("phone").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textPhone.setText(jsonEmployee.getString("phone").replaceAll("[^\\d.]", ""));
                }
                if (jsonEmployee.has(PackageConfigHelper.DB_ID) && !jsonEmployee.getString(PackageConfigHelper.DB_ID).equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.companyId = jsonEmployee.getInt("company_id");
                    this.employeeId = jsonEmployee.getInt(PackageConfigHelper.DB_ID);
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
        Button btnSubmit = (Button) findViewById(C1661R.id.btnSubmit);
        btnSubmit.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.IzinActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                IzinActivity.this.m1115lambda$onCreate$0$idicappssaveraactivitiesIzinActivity(view);
            }
        });
        ImageButton btnBack = (ImageButton) findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.IzinActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                IzinActivity.this.onBackPressed();
            }
        });
        this.btnOpen = (ImageButton) findViewById(C1661R.id.btnOpen);
        this.btnOpen.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.IzinActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                IzinActivity.this.take_share_screenshot(IzinActivity.this, true);
            }
        });
        ImageButton btnShare = (ImageButton) findViewById(C1661R.id.btnShare);
        btnShare.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.IzinActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                IzinActivity.this.take_share_screenshot(IzinActivity.this, true);
            }
        });
        ImageButton btnDownload = (ImageButton) findViewById(C1661R.id.btnDownload);
        btnDownload.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.IzinActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                IzinActivity.this.take_share_screenshot(IzinActivity.this, false);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-IzinActivity, reason: not valid java name */
    public /* synthetic */ void m1115lambda$onCreate$0$idicappssaveraactivitiesIzinActivity(View view) {
        submitIzin();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        finish();
    }

    private void submitIzin() {
        this.btnOpen.setVisibility(8);
        this.my_izin_print.setVisibility(8);
        this.my_izin_print.setAlpha(0.0f);
        final JSONObject params = new JSONObject();
        try {
            String type = "";
            if (this.btnJenis1.isChecked()) {
                type = this.btnJenis1.getText().toString();
            } else if (this.btnJenis2.isChecked()) {
                type = this.btnJenis2.getText().toString();
            } else if (this.btnJenis3.isChecked()) {
                type = this.btnJenis3.getText().toString();
            }
            params.put("employee_id", this.employeeId);
            params.put("type", type);
            params.put("phone", this.textPhone.getText().toString());
            params.put(CatimaContentProvider.LoyaltyCardDbIds.NOTE, this.textNote.getText().toString());
            this.textType.setText(type);
            this.textDetail.setText(this.textNote.getText().toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        final String url = getString(C1661R.string.base_url) + "/leave";
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.IzinActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                IzinActivity.this.m1117lambda$submitIzin$2$idicappssaveraactivitiesIzinActivity(url, params);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$submitIzin$2$id-icapps-savera-activities-IzinActivity, reason: not valid java name */
    public /* synthetic */ void m1117lambda$submitIzin$2$idicappssaveraactivitiesIzinActivity(String url, JSONObject params) {
        final Http http = new Http(this, url);
        http.setMethod("post");
        http.setData(params.toString());
        http.setToken(true);
        http.send();
        runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.IzinActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                IzinActivity.this.m1116lambda$submitIzin$1$idicappssaveraactivitiesIzinActivity(http);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$submitIzin$1$id-icapps-savera-activities-IzinActivity, reason: not valid java name */
    public /* synthetic */ void m1116lambda$submitIzin$1$idicappssaveraactivitiesIzinActivity(Http http) {
        Integer code = http.getStatusCode();
        if (code.intValue() == 200) {
            try {
                JSONObject response = new JSONObject(http.getResponse());
                JSONObject data = response.optJSONObject("data");
                if (data == null) {
                    data = new JSONObject(response.get("data").toString());
                }
                if (data.has("shift") && !data.getString("shift").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textShift.setText(data.getString("shift"));
                }
                if (data.has("date") && !data.getString("date").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textDate.setText(data.getString("date"));
                }
                this.my_izin_print.animate().translationY(0.0f).alpha(1.0f).setDuration(500L).setListener(new AnimatorListenerAdapter() { // from class: id.icapps.savera.activities.IzinActivity.5
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        IzinActivity.this.btnOpen.setVisibility(0);
                        IzinActivity.this.my_izin_print.setVisibility(0);
                        IzinActivity.this.my_izin_form.setVisibility(8);
                    }
                });
                return;
            } catch (JSONException e) {
                e.printStackTrace();
                return;
            }
        }
        if (code.intValue() == 422 || code.intValue() == 401 || code.intValue() == 404) {
            try {
                String msg = new JSONObject(http.getResponse()).getString(C2505GB.DISPLAY_MESSAGE_MESSAGE);
                C2505GB.toast(this, msg, 0, 3);
                return;
            } catch (JSONException e2) {
                e2.printStackTrace();
                return;
            }
        }
        C2505GB.toast(this, "Error get user izin", 0, 3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void take_share_screenshot(Context context, boolean share) {
        NestedScrollView layout = (NestedScrollView) findViewById(C1661R.id.my_izin);
        LinearLayout layoutInner = (LinearLayout) findViewById(C1661R.id.my_izin_inner);
        int width = layoutInner.getWidth();
        int height = layout.getHeight() - 370;
        Bitmap screenShot = getScreenShot(layoutInner, width, height, context);
        String fileName = FileUtils.makeValidFileName("Screenshot-Izin-" + DateTimeUtils.formatIso8601(new Date(Calendar.getInstance().getTimeInMillis())) + ".png");
        try {
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            FileOutputStream fOut = new FileOutputStream(targetFile);
            screenShot.compress(Bitmap.CompressFormat.PNG, 85, fOut);
            fOut.flush();
            fOut.close();
            if (share) {
                shareScreenshot(targetFile, context);
            }
            C2505GB.toast(this, "Screenshot saved", 1, 1);
        } catch (IOException e) {
            LOG.error("Error getting screenshot", (Throwable) e);
        }
    }

    private void shareScreenshot(File targetFile, Context context) {
        Uri contentUri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".screenshot_provider", targetFile);
        context.grantUriPermission(context.getApplicationContext().getPackageName(), contentUri, 3);
        Intent sharingIntent = new Intent("android.intent.action.SEND");
        sharingIntent.addFlags(1);
        sharingIntent.setType("image/*");
        String shareBody = "Pengajuan Izin - " + ((Object) this.textDate.getText()) + " - " + ((Object) this.textNik.getText()) + " - " + ((Object) this.textNama.getText());
        sharingIntent.putExtra("android.intent.extra.SUBJECT", getString(C1661R.string.step_streaks_achievements_sharing_title));
        sharingIntent.putExtra("android.intent.extra.TEXT", shareBody);
        sharingIntent.putExtra("android.intent.extra.STREAM", contentUri);
        try {
            startActivity(Intent.createChooser(sharingIntent, "Share via"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, C1661R.string.activity_error_no_app_for_png, 1).show();
        }
    }

    private static Bitmap getScreenShot(View view, int width, int height, Context context) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(GBApplication.getWindowBackgroundColor(context));
        view.draw(canvas);
        return bitmap;
    }
}
