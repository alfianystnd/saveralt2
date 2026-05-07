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
import android.os.Handler;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;
import pl.droidsonroids.gif.GifImageView;

/* loaded from: classes5.dex */
public class TicketActivity extends AppCompatActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) TicketActivity.class);
    private int companyId;
    private int employeeId;
    private GifImageView iconStatus;
    private LinearLayout loading;
    private LocalStorage localStorage;
    private TextView textArea;
    private TextView textDate;
    private TextView textDepartemen;
    private TextView textHauler;
    private TextView textLoader;
    private TextView textMessage;
    private TextView textNama;
    private TextView textNik;
    private TextView textPit;
    private TextView textShift;
    private TextView textSleep;
    private TextView textStatus;
    private TextView textTicketCode;
    private TextView textTime;
    private TextView textTransport;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(C1661R.layout.activity_ticket);
        ((ActionBar) Objects.requireNonNull(getSupportActionBar())).hide();
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(true);
        this.textNama = (TextView) findViewById(C1661R.id.textNama);
        this.textNik = (TextView) findViewById(C1661R.id.textNik);
        this.textDepartemen = (TextView) findViewById(C1661R.id.textDepartemen);
        this.textShift = (TextView) findViewById(C1661R.id.textShift);
        this.textArea = (TextView) findViewById(C1661R.id.textArea);
        this.textPit = (TextView) findViewById(C1661R.id.textPit);
        this.textHauler = (TextView) findViewById(C1661R.id.textHauler);
        this.textLoader = (TextView) findViewById(C1661R.id.textLoader);
        this.textTransport = (TextView) findViewById(C1661R.id.textTransport);
        this.textDate = (TextView) findViewById(C1661R.id.textDate);
        this.textTime = (TextView) findViewById(C1661R.id.textTime);
        this.textStatus = (TextView) findViewById(C1661R.id.textStatus);
        this.textMessage = (TextView) findViewById(C1661R.id.textMessage);
        this.textSleep = (TextView) findViewById(C1661R.id.textSleep);
        this.textTicketCode = (TextView) findViewById(C1661R.id.textTicketCode);
        this.iconStatus = (GifImageView) findViewById(C1661R.id.iconStatus);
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
                if (jsonEmployee.has(PackageConfigHelper.DB_ID) && !jsonEmployee.getString(PackageConfigHelper.DB_ID).equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.companyId = jsonEmployee.getInt("company_id");
                    this.employeeId = jsonEmployee.getInt(PackageConfigHelper.DB_ID);
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
        applyTicketCode();
        View topBar = findViewById(C1661R.id.topBar);
        final int topBarBasePaddingTopPx = topBar.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(topBar, new OnApplyWindowInsetsListener() { // from class: id.icapps.savera.activities.TicketActivity$$ExternalSyntheticLambda0
            @Override // androidx.core.view.OnApplyWindowInsetsListener
            public final WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat windowInsetsCompat) {
                return TicketActivity.lambda$onCreate$0(topBarBasePaddingTopPx, view, windowInsetsCompat);
            }
        });
        ViewCompat.requestApplyInsets(topBar);
        ImageButton btnBack = (ImageButton) findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.TicketActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TicketActivity.this.onBackPressed();
            }
        });
        ImageButton btnShare = (ImageButton) findViewById(C1661R.id.btnShare);
        btnShare.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.TicketActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TicketActivity.this.take_share_screenshot(TicketActivity.this, true);
            }
        });
        ImageButton btnDownload = (ImageButton) findViewById(C1661R.id.btnDownload);
        btnDownload.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.TicketActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TicketActivity.this.take_share_screenshot(TicketActivity.this, false);
            }
        });
        getTicket();
        this.loading = (LinearLayout) findViewById(C1661R.id.loading);
        this.loading.setVisibility(0);
        this.loading.setAlpha(1.0f);
        new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.activities.TicketActivity.4
            @Override // java.lang.Runnable
            public void run() {
                TicketActivity.this.loading.animate().translationY(0.0f).alpha(0.0f).setDuration(500L).setListener(new AnimatorListenerAdapter() { // from class: id.icapps.savera.activities.TicketActivity.4.1
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        TicketActivity.this.loading.setVisibility(8);
                    }
                });
            }
        }, 8000L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ WindowInsetsCompat lambda$onCreate$0(int topBarBasePaddingTopPx, View v, WindowInsetsCompat insets) {
        int statusTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
        v.setPadding(v.getPaddingLeft(), topBarBasePaddingTopPx + statusTop, v.getPaddingRight(), v.getPaddingBottom());
        return insets;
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

    private void getTicket() {
        if (isDeveloperMode()) {
            applyDeveloperDemoTicket();
        } else {
            final String url = getString(C1661R.string.base_url) + "/ticket/" + this.employeeId;
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.TicketActivity$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    TicketActivity.this.m1170lambda$getTicket$2$idicappssaveraactivitiesTicketActivity(url);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$getTicket$2$id-icapps-savera-activities-TicketActivity, reason: not valid java name */
    public /* synthetic */ void m1170lambda$getTicket$2$idicappssaveraactivitiesTicketActivity(String url) {
        final Http http = new Http(this, url);
        http.setMethod("get");
        http.setToken(true);
        http.setCacheTtlSeconds(900);
        http.send();
        runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.TicketActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                TicketActivity.this.m1169lambda$getTicket$1$idicappssaveraactivitiesTicketActivity(http);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$getTicket$1$id-icapps-savera-activities-TicketActivity, reason: not valid java name */
    public /* synthetic */ void m1169lambda$getTicket$1$idicappssaveraactivitiesTicketActivity(Http http) {
        Integer code = http.getStatusCode();
        if (code.intValue() == 200) {
            try {
                JSONObject response = new JSONObject(http.getResponse());
                if (response.has("shift") && !response.getString("shift").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textShift.setText(response.getString("shift"));
                }
                applyFirstAvailableText(this.textArea, response, "area", "area_code", "work_area", "location_area");
                applyFirstAvailableText(this.textPit, response, "pit", "pit_code", "work_pit", "location_pit");
                if (response.has("hauler") && !response.getString("hauler").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textHauler.setText(response.getString("hauler"));
                }
                if (response.has("loader") && !response.getString("loader").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textLoader.setText(response.getString("loader"));
                }
                applyFirstAvailableText(this.textTransport, response, "transport_code", "kode_transport", NotificationCompat.CATEGORY_TRANSPORT, "transportation");
                if (response.has("date") && !response.getString("date").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textDate.setText(response.getString("date"));
                }
                if (response.has("time") && !response.getString("time").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textTime.setText(response.getString("time"));
                }
                long sleepMinutes = extractSleepMinutes(response);
                if (sleepMinutes >= 0) {
                    this.textSleep.setText(formatSleepDuration(sleepMinutes));
                } else if (response.has(C2505GB.DISPLAY_MESSAGE_MESSAGE) && !response.getString(C2505GB.DISPLAY_MESSAGE_MESSAGE).equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.textSleep.setText(response.getString(C2505GB.DISPLAY_MESSAGE_MESSAGE));
                } else {
                    this.textSleep.setText("-");
                }
                int fit1 = extractFitValue(response, "is_fit1", "fit1");
                int fit2 = extractFitValue(response, "is_fit2", "fit2");
                int fit3 = extractFitValue(response, "is_fit3", "fit3");
                applyFitToWorkSummary(fit1 >= 0 ? fit1 : this.localStorage.getFit1(), fit2 >= 0 ? fit2 : this.localStorage.getFit2(), fit3 >= 0 ? fit3 : this.localStorage.getFit3());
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
        C2505GB.toast(this, "Error get user ticket", 0, 3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void take_share_screenshot(Context context, boolean share) {
        NestedScrollView layout = (NestedScrollView) findViewById(C1661R.id.my_ticket);
        LinearLayout layoutInner = (LinearLayout) findViewById(C1661R.id.my_ticket_inner);
        int width = layoutInner.getWidth();
        int height = layoutInner.getHeight();
        if (height <= 0) {
            height = layout.getHeight();
        }
        Bitmap screenShot = getScreenShot(layoutInner, width, height, context);
        String fileName = FileUtils.makeValidFileName("Screenshot-Ticket-" + DateTimeUtils.formatIso8601(new Date(Calendar.getInstance().getTimeInMillis())) + ".png");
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
        String shareBody = "E-Ticket Temporary Assignment - " + ((Object) this.textDate.getText()) + " - " + ((Object) this.textNik.getText()) + " - " + ((Object) this.textNama.getText());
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

    private void applyTicketCode() {
        String nik = this.textNik.getText() == null ? "-" : this.textNik.getText().toString().trim();
        if (nik.isEmpty()) {
            nik = "-";
        }
        Calendar now = Calendar.getInstance();
        String code = String.format(Locale.ROOT, "ETK-%04d%02d%02d-%s", Integer.valueOf(now.get(1)), Integer.valueOf(now.get(2) + 1), Integer.valueOf(now.get(5)), nik.replaceAll("\\s+", ""));
        this.textTicketCode.setText(code);
    }

    private void applyFirstAvailableText(TextView target, JSONObject response, String... keys) {
        if (target == null || response == null || keys == null) {
            return;
        }
        for (String key : keys) {
            if (key != null && !key.trim().isEmpty() && response.has(key) && !response.isNull(key)) {
                String value = response.optString(key, "").trim();
                if (!value.isEmpty() && !BuildConfig.GIT_HASH_SHORT.equalsIgnoreCase(value)) {
                    target.setText(value);
                    return;
                }
            }
        }
    }

    private long extractSleepMinutes(JSONObject response) {
        String[] minuteKeys = {"sleep_minutes", "sleep_total_minutes", "total_sleep_minutes", "sleep_duration_minutes", "sleepMinute"};
        char c = 0;
        for (String key : minuteKeys) {
            if (response.has(key) && !response.isNull(key)) {
                return response.optLong(key, -1L);
            }
        }
        String[] durationKeys = {"sleep_duration", "sleep_total", "sleep"};
        for (String key2 : durationKeys) {
            if (response.has(key2) && !response.isNull(key2)) {
                String duration = response.optString(key2, "").trim();
                if (duration.contains(":")) {
                    String[] parts = duration.split(":");
                    if (parts.length >= 2) {
                        try {
                            int hours = Integer.parseInt(parts[c].trim());
                            int minutes = Integer.parseInt(parts[1].trim());
                            return (hours * 60) + minutes;
                        } catch (NumberFormatException e) {
                        }
                    } else {
                        continue;
                    }
                } else {
                    continue;
                }
            }
        }
        return -1L;
    }

    private int extractFitValue(JSONObject response, String primaryKey, String secondaryKey) {
        if (response.has(primaryKey) && !response.isNull(primaryKey)) {
            return response.optInt(primaryKey, -1);
        }
        if (!response.has(secondaryKey) || response.isNull(secondaryKey)) {
            return -1;
        }
        return response.optInt(secondaryKey, -1);
    }

    private void applyFitToWorkSummary(int fit1, int fit2, int fit3) {
        String fit1Label = fitAnswerLabel(fit1);
        String fit2Label = fitAnswerLabel(fit2);
        String fit3Label = fitAnswerLabel(fit3);
        String fitDetail = "Minum Obat: " + fit1Label + "\nAda Masalah Konsentrasi: " + fit2Label + "\nSiap Bekerja: " + fit3Label;
        this.textMessage.setText(fitDetail);
        boolean siapBekerja = isOperatorReady(fit1, fit2, fit3);
        if (siapBekerja) {
            this.textStatus.setText("Siap Bekerja");
            this.textStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_balanced));
            this.iconStatus.setImageResource(C1661R.drawable.ic_success);
        } else {
            this.textStatus.setText("Tidak Siap Bekerja");
            this.textStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_char_line_color));
            this.iconStatus.setImageResource(C1661R.drawable.ic_error);
        }
    }

    private String formatSleepDuration(long sleepMinutes) {
        long hours = sleepMinutes / 60;
        long minutes = sleepMinutes % 60;
        return String.format(Locale.ROOT, "%d jam %02d menit", Long.valueOf(hours), Long.valueOf(minutes));
    }

    private String fitAnswerLabel(int value) {
        if (value == 1) {
            return "ya";
        }
        if (value == 0) {
            return "tidak";
        }
        return "belum diisi";
    }

    private boolean isOperatorReady(int fit1, int fit2, int fit3) {
        return fit1 == 0 && fit2 == 0 && fit3 == 1;
    }

    private boolean isDeveloperMode() {
        return this.localStorage != null && "developer".equalsIgnoreCase(this.localStorage.getUser()) && "developer_token_offline".equals(this.localStorage.getToken());
    }

    private void applyDeveloperDemoTicket() {
        if (this.textNama.getText() == null || this.textNama.getText().toString().trim().isEmpty() || "-".contentEquals(this.textNama.getText())) {
            this.textNama.setText("Developer Mode");
        }
        if (this.textNik.getText() == null || this.textNik.getText().toString().trim().isEmpty() || "-".contentEquals(this.textNik.getText())) {
            this.textNik.setText("DEV001");
        }
        this.textDepartemen.setText("Engineering");
        this.textShift.setText("Night Shift");
        this.textArea.setText("NORTH BLOCK");
        this.textPit.setText("PIT A1");
        this.textHauler.setText("HD-785-21");
        this.textLoader.setText("EX-305");
        this.textTransport.setText("UDU-BU03");
        Calendar now = Calendar.getInstance();
        this.textDate.setText(String.format(Locale.ROOT, "%1$td %1$tb %1$tY", now));
        this.textTime.setText(String.format(Locale.ROOT, "%1$tH:%1$tM", now));
        this.textSleep.setText(formatSleepDuration(322L));
        applyFitToWorkSummary(0, 0, 1);
        applyTicketCode();
    }
}
