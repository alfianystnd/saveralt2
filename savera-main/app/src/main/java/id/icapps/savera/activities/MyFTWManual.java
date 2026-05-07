package id.icapps.savera.activities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import id.icapps.savera.ApiRouteManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.util.GB;

public class MyFTWManual extends Fragment {
    private static final Logger LOG = LoggerFactory.getLogger(MyFTWManual.class);
    private static final int MAX_RECORDS_PER_SYNC = 3;
    private static final long API_HEALTH_CACHE_MS = 120_000L;
    private static final long SYNC_INTER_RECORD_DELAY_MS = 250L;

    private static final String[] FTW_ENDPOINTS = new String[]{
            "/fit-to-work/manual",
            "/fit-to-work",
            "/fatigue/manual",
            "/fatigue",
            "/p5m/manual"
    };
    private static volatile String cachedWorkingEndpoint = "";
    private static volatile long cachedApiHealthTimestamp = 0L;
    private static volatile boolean cachedApiHealthy = false;

    private LocalStorage localStorage;

    private EditText etJumlahJamTidur;
    private EditText etNikUsername;
    private EditText etJabatan;
    private EditText etMess;
    private EditText etHariKerja;
    private EditText etQ1Reason;
    private EditText etQ2Reason;
    private EditText etQ3Reason;
    private EditText etQ4Reason;
    private RadioGroup rgFitStatus;
    private RadioGroup rgQ1;
    private RadioGroup rgQ2;
    private RadioGroup rgQ3;
    private RadioGroup rgQ4;
    private RadioGroup rgQ5;
    private CheckBox cbAgreement;
    private TextView tvSyncStatus;
    private TextView tvHistoryEmpty;
    private LinearLayout llHistoryList;
    private LinearLayout llFtwFormContainer;
    private ProgressBar progress;

    private String employeeCode = "";
    private String employeeName = "";
    private int employeeId = 0;
    private int companyId = 0;
    private long sleepMinutes = 0;
    private String baseUrl = "";
    private volatile String lastSyncServerMessage = "";
    private volatile String lastApiResponseBody = "";
    private final AtomicBoolean syncInProgress = new AtomicBoolean(false);

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.my_ftw_manual, container, false);

        localStorage = new LocalStorage(view.getContext());
        baseUrl = ApiRouteManager.getPreferredApiBase(view.getContext());

        bindViews(view);
        setupConditionalReasonInputs();
        initEmployeeData();
        loadAutoSleepHours();
        loadHariKerjaFromSleepSummary();
        updateSyncStatusUi(false, false, getPendingQueue().length(), isTodayCheckpointDone(), 0, false);
        renderHistoryList();
        showHistoryMode();

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            if (getActivity() instanceof HomeActivity) {
                ((HomeActivity) getActivity()).changeViewPagerPostition(0);
            }
        });

        ImageButton btnReload = view.findViewById(R.id.btnReload);
        btnReload.setOnClickListener(v -> {
            loadAutoSleepHours();
            syncPendingRecords(true, false);
        });

        Button btnSyncPending = view.findViewById(R.id.btnSyncPending);
        btnSyncPending.setOnClickListener(v -> syncPendingRecords(true, true));

        Button btnOpenForm = view.findViewById(R.id.btnOpenForm);
        btnOpenForm.setOnClickListener(v -> showFormMode());

        Button btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submitManualFtw());

        Button btnCloseForm = view.findViewById(R.id.btnCloseForm);
        btnCloseForm.setOnClickListener(v -> showHistoryMode());

        syncPendingRecords(false, false);

        return view;
    }

    private void bindViews(View view) {
        etJumlahJamTidur = view.findViewById(R.id.etJumlahJamTidur);
        etNikUsername = view.findViewById(R.id.etNikUsername);
        etJabatan = view.findViewById(R.id.etJabatan);
        etMess = view.findViewById(R.id.etMess);
        etHariKerja = view.findViewById(R.id.etHariKerja);
        etQ1Reason = view.findViewById(R.id.etQ1Reason);
        etQ2Reason = view.findViewById(R.id.etQ2Reason);
        etQ3Reason = view.findViewById(R.id.etQ3Reason);
        etQ4Reason = view.findViewById(R.id.etQ4Reason);
        rgFitStatus = view.findViewById(R.id.rgFitStatus);
        rgQ1 = view.findViewById(R.id.rgQ1);
        rgQ2 = view.findViewById(R.id.rgQ2);
        rgQ3 = view.findViewById(R.id.rgQ3);
        rgQ4 = view.findViewById(R.id.rgQ4);
        rgQ5 = view.findViewById(R.id.rgQ5);
        cbAgreement = view.findViewById(R.id.cbAgreement);
        tvSyncStatus = view.findViewById(R.id.tvSyncStatus);
        tvHistoryEmpty = view.findViewById(R.id.tvHistoryEmpty);
        llHistoryList = view.findViewById(R.id.llHistoryList);
        llFtwFormContainer = view.findViewById(R.id.llFtwFormContainer);
        progress = view.findViewById(R.id.progress);
    }

    private void setupConditionalReasonInputs() {
        setupReasonToggle(rgQ1, R.id.rbQ1Ya, etQ1Reason);
        setupReasonToggle(rgQ2, R.id.rbQ2Ya, etQ2Reason);
        setupReasonToggle(rgQ3, R.id.rbQ3Ya, etQ3Reason);
        setupReasonToggle(rgQ4, R.id.rbQ4Ya, etQ4Reason);
    }

    private void setupReasonToggle(RadioGroup group, int yesId, EditText reasonField) {
        if (group == null || reasonField == null) {
            return;
        }
        group.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            if (checkedId == yesId) {
                reasonField.setVisibility(View.VISIBLE);
            } else {
                reasonField.setText("");
                reasonField.setVisibility(View.GONE);
            }
        });
    }

    private void initEmployeeData() {
        String fallbackUser = localStorage.getUser() == null ? "" : localStorage.getUser();
        etNikUsername.setText(fallbackUser);

        String employeeRaw = localStorage.getEmployee();
        if (TextUtils.isEmpty(employeeRaw)) {
            return;
        }

        try {
            JSONObject jsonEmployee = new JSONObject(employeeRaw);
            if (jsonEmployee.has("code") && !"null".equals(jsonEmployee.getString("code"))) {
                employeeCode = jsonEmployee.getString("code");
            }
            if (jsonEmployee.has("fullname") && !"null".equals(jsonEmployee.getString("fullname"))) {
                employeeName = jsonEmployee.getString("fullname");
            }
            if (jsonEmployee.has("id") && !"null".equals(jsonEmployee.getString("id"))) {
                employeeId = jsonEmployee.getInt("id");
            }
            if (jsonEmployee.has("company_id") && !"null".equals(jsonEmployee.getString("company_id"))) {
                companyId = jsonEmployee.getInt("company_id");
            }

            if (jsonEmployee.has("department_name") && !"null".equals(jsonEmployee.getString("department_name"))) {
                // kept for payload enrichment if needed in backend mapping
            }
            if (jsonEmployee.has("mess_name") && !"null".equals(jsonEmployee.getString("mess_name"))) {
                etMess.setText(jsonEmployee.getString("mess_name"));
            }
            if (jsonEmployee.has("job_name") && !"null".equals(jsonEmployee.getString("job_name"))) {
                etJabatan.setText(jsonEmployee.getString("job_name"));
            } else if (jsonEmployee.has("position_name") && !"null".equals(jsonEmployee.getString("position_name"))) {
                etJabatan.setText(jsonEmployee.getString("position_name"));
            }

            if (!TextUtils.isEmpty(employeeCode)) {
                etNikUsername.setText(employeeCode);
            }
        } catch (JSONException e) {
            LOG.warn("Failed to parse employee profile", e);
        }
    }

    private void loadAutoSleepHours() {
        GBDevice connectedDevice = getConnectedWearable();
        if (connectedDevice == null) {
            sleepMinutes = 0;
            etJumlahJamTidur.setEnabled(true);
            etJumlahJamTidur.setHint("Input manual jam tidur");
            etJumlahJamTidur.setText("");
            return;
        }

        sleepMinutes = getLatestSleepMinutes(connectedDevice);
        if (sleepMinutes > 0) {
            String hourText = String.format(Locale.ROOT, "%.2f", sleepMinutes / 60f);
            etJumlahJamTidur.setEnabled(false);
            etJumlahJamTidur.setText(hourText);
        } else {
            etJumlahJamTidur.setEnabled(true);
            etJumlahJamTidur.setHint("Data sleep kosong, input manual");
            etJumlahJamTidur.setText("");
        }
    }

    private GBDevice getConnectedWearable() {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        if (devices == null || devices.isEmpty()) {
            return null;
        }

        for (GBDevice device : devices) {
            if (device != null && device.isConnected() && device.getDeviceCoordinator().supportsActivityTracking()) {
                return device;
            }
        }

        return null;
    }

    private long getLatestSleepMinutes(GBDevice device) {
        Calendar today = GregorianCalendar.getInstance();
        long todaySleep = DailyTotals.getDailyTotalsForDevice(device, today).getSleep();
        if (todaySleep > 0) {
            return todaySleep;
        }

        Calendar yesterday = (Calendar) today.clone();
        yesterday.add(Calendar.DAY_OF_MONTH, -1);
        return DailyTotals.getDailyTotalsForDevice(device, yesterday).getSleep();
    }

    private void loadHariKerjaFromSleepSummary() {
        if (employeeId <= 0) {
            etHariKerja.setEnabled(true);
            return;
        }

        new Thread(() -> {
            String resolvedBaseUrl = getBaseUrl();
            if (TextUtils.isEmpty(resolvedBaseUrl)) {
                return;
            }
            String url = resolvedBaseUrl + "/ticket/" + employeeId;
            Activity activity = getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }

            Http http = new Http(activity, url);
            http.setMethod("get");
            http.setToken(true);
            http.send();

            String shiftValue = null;
            if (http.getStatusCode() == 200) {
                try {
                    JSONObject json = new JSONObject(http.getResponse());
                    if (json.has("shift") && !"null".equals(json.getString("shift"))) {
                        shiftValue = json.getString("shift");
                    }
                } catch (JSONException e) {
                    LOG.warn("Failed parse shift from sleep summary/ticket", e);
                }
            }

            final String finalShiftValue = shiftValue;
            Activity uiActivity = getActivity();
            if (uiActivity != null && !uiActivity.isFinishing() && !uiActivity.isDestroyed()) {
                uiActivity.runOnUiThread(() -> {
                    if (!TextUtils.isEmpty(finalShiftValue)) {
                        etHariKerja.setText(finalShiftValue);
                        etHariKerja.setEnabled(false);
                    } else {
                        etHariKerja.setEnabled(true);
                    }
                });
            }
        }).start();
    }

    private void submitManualFtw() {
        if (!validateForm()) {
            return;
        }

        progress.setVisibility(View.VISIBLE);

        JSONObject payload = buildPayload();
        if (payload == null) {
            progress.setVisibility(View.GONE);
            GB.toast(getActivity(), "Gagal menyiapkan data FTW", Toast.LENGTH_SHORT, GB.ERROR);
            return;
        }

        upsertPendingRecord(payload);
        upsertHistoryRecord(payload, false);
        renderHistoryList();
        markDailyCheckpoint();

        File reportFile = generatePdfReport(payload);
        if (reportFile != null) {
            sharePdf(reportFile);
        }

        syncPendingRecords(true, true);
        showHistoryMode();
    }

    private void showHistoryMode() {
        if (llFtwFormContainer != null) {
            llFtwFormContainer.setVisibility(View.GONE);
        }
    }

    private void showFormMode() {
        if (llFtwFormContainer != null) {
            llFtwFormContainer.setVisibility(View.VISIBLE);
        }
    }

    private boolean validateForm() {
        if (TextUtils.isEmpty(etJumlahJamTidur.getText())) {
            GB.toast(getActivity(), "Jumlah jam tidur belum tersedia", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (TextUtils.isEmpty(etNikUsername.getText())) {
            GB.toast(getActivity(), "NIK/username tidak boleh kosong", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (TextUtils.isEmpty(etJabatan.getText())) {
            GB.toast(getActivity(), "Jabatan/pekerjaan wajib diisi", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (TextUtils.isEmpty(etMess.getText())) {
            GB.toast(getActivity(), "Mess wajib diisi", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (TextUtils.isEmpty(etHariKerja.getText())) {
            GB.toast(getActivity(), "Hari kerja wajib diisi", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (!isRadioAnswered(rgFitStatus)) {
            GB.toast(getActivity(), "Status Fit/Unfit wajib dipilih", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (!isRadioAnswered(rgQ1) || !isRadioAnswered(rgQ2) || !isRadioAnswered(rgQ3)
                || !isRadioAnswered(rgQ4) || !isRadioAnswered(rgQ5)) {
            GB.toast(getActivity(), "Mohon jawab semua pertanyaan FTW", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (isRadioSelected(rgQ1, R.id.rbQ1Ya) && TextUtils.isEmpty(etQ1Reason.getText())) {
            GB.toast(getActivity(), "Alasan untuk pertanyaan 1 wajib diisi", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (isRadioSelected(rgQ2, R.id.rbQ2Ya) && TextUtils.isEmpty(etQ2Reason.getText())) {
            GB.toast(getActivity(), "Alasan untuk pertanyaan 2 wajib diisi", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (isRadioSelected(rgQ3, R.id.rbQ3Ya) && TextUtils.isEmpty(etQ3Reason.getText())) {
            GB.toast(getActivity(), "Alasan untuk pertanyaan 3 wajib diisi", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (isRadioSelected(rgQ4, R.id.rbQ4Ya) && TextUtils.isEmpty(etQ4Reason.getText())) {
            GB.toast(getActivity(), "Alasan untuk pertanyaan 4 wajib diisi", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }
        if (isRadioSelected(rgQ5, R.id.rbQ5Tidak)) {
            GB.toast(getActivity(), "Jawaban pertanyaan speak up tidak boleh 'Tidak'. Anda tidak dapat melanjutkan bekerja.", Toast.LENGTH_LONG, GB.ERROR);
            return false;
        }
        if (!cbAgreement.isChecked()) {
            GB.toast(getActivity(), "Checklist pernyataan wajib dicentang", Toast.LENGTH_SHORT, GB.ERROR);
            return false;
        }

        return true;
    }

    private boolean isRadioAnswered(RadioGroup radioGroup) {
        return radioGroup.getCheckedRadioButtonId() != -1;
    }

    private boolean isRadioSelected(RadioGroup radioGroup, int radioButtonId) {
        return radioGroup != null && radioGroup.getCheckedRadioButtonId() == radioButtonId;
    }

    private JSONObject buildPayload() {
        try {
            Calendar now = GregorianCalendar.getInstance();
            String dateOnly = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(now.getTime());
            String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(now.getTime());

            JSONObject payload = new JSONObject();
            payload.put("local_id", UUID.randomUUID().toString());
            payload.put("source", "ftw_manual_app");
            payload.put("record_date", dateOnly);
            payload.put("device_time", dateTime);
            double sleepHours = parseSleepHours(etJumlahJamTidur.getText().toString());
            long resolvedSleepMinutes = sleepMinutes > 0 ? sleepMinutes : Math.round(sleepHours * 60f);
            payload.put("sleep_hours", sleepHours);
            payload.put("sleep_minutes", resolvedSleepMinutes);
            payload.put("nik_or_username", etNikUsername.getText().toString().trim());
            payload.put("employee_code", employeeCode);
            payload.put("employee_name", employeeName);
            payload.put("employee_id", employeeId);
            payload.put("company_id", companyId);
            payload.put("jabatan_pekerjaan", etJabatan.getText().toString().trim());
            payload.put("mess", etMess.getText().toString().trim());
            payload.put("hari_kerja", etHariKerja.getText().toString().trim());
            payload.put("fit_status", getSelectedRadioText(rgFitStatus));

            payload.put("q1_keluhan_kesehatan", getSelectedRadioText(rgQ1));
            payload.put("q2_obat_mengantuk", getSelectedRadioText(rgQ2));
            payload.put("q3_masalah_konsentrasi", getSelectedRadioText(rgQ3));
            payload.put("q4_siap_bekerja_aman", getSelectedRadioText(rgQ4));
            payload.put("q5_berani_speakup_fatigue", getSelectedRadioText(rgQ5));
            payload.put("q1_alasan", getConditionalReason(rgQ1, R.id.rbQ1Ya, etQ1Reason));
            payload.put("q2_alasan", getConditionalReason(rgQ2, R.id.rbQ2Ya, etQ2Reason));
            payload.put("q3_alasan", getConditionalReason(rgQ3, R.id.rbQ3Ya, etQ3Reason));
            payload.put("q4_alasan", getConditionalReason(rgQ4, R.id.rbQ4Ya, etQ4Reason));
            payload.put("agreement_checked", cbAgreement.isChecked());

            payload.put("app_version", localStorage.getVersion());
            return payload;
        } catch (JSONException e) {
            LOG.error("Failed to build payload", e);
            return null;
        }
    }

    private double parseSleepHours(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0;
        }
    }

    private String getSelectedRadioText(RadioGroup radioGroup) {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            return "";
        }
        RadioButton selected = radioGroup.findViewById(selectedId);
        if (selected == null) {
            return "";
        }
        return selected.getText().toString().trim();
    }

    private String getConditionalReason(RadioGroup radioGroup, int yesId, EditText reasonField) {
        if (!isRadioSelected(radioGroup, yesId) || reasonField == null) {
            return "";
        }
        return reasonField.getText().toString().trim();
    }

    private void markDailyCheckpoint() {
        Calendar today = GregorianCalendar.getInstance();
        String markerDate = new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(today.getTime());
        String markerUser = !TextUtils.isEmpty(employeeCode) ? employeeCode : etNikUsername.getText().toString().trim();
        localStorage.setP5M(markerUser + "_" + markerDate);
    }

    private boolean isTodayCheckpointDone() {
        Calendar today = GregorianCalendar.getInstance();
        String markerDate = new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(today.getTime());
        String markerUser = !TextUtils.isEmpty(employeeCode) ? employeeCode : etNikUsername.getText().toString().trim();
        String expected = markerUser + "_" + markerDate;
        return expected.equals(localStorage.getP5M());
    }

    private JSONArray getPendingQueue() {
        try {
            return new JSONArray(localStorage.getFtwManualQueue());
        } catch (JSONException e) {
            LOG.warn("Invalid pending queue, reset to empty", e);
            return new JSONArray();
        }
    }

    private void savePendingQueue(JSONArray queue) {
        localStorage.setFtwManualQueue(queue.toString());
    }

    private JSONArray getHistoryRecords() {
        try {
            return new JSONArray(localStorage.getFtwManualHistory());
        } catch (JSONException e) {
            LOG.warn("Invalid history records, reset to empty", e);
            return new JSONArray();
        }
    }

    private void saveHistoryRecords(JSONArray history) {
        localStorage.setFtwManualHistory(history.toString());
    }

    private void upsertPendingRecord(JSONObject payload) {
        JSONArray queue = getPendingQueue();
        String date = payload.optString("record_date", "");
        String nik = payload.optString("nik_or_username", "");

        JSONArray updated = new JSONArray();
        for (int i = 0; i < queue.length(); i++) {
            JSONObject item = queue.optJSONObject(i);
            if (item == null) {
                continue;
            }
            JSONObject itemPayload = item.optJSONObject("payload");
            if (itemPayload == null) {
                continue;
            }
            boolean sameDate = date.equals(itemPayload.optString("record_date", ""));
            boolean sameUser = nik.equals(itemPayload.optString("nik_or_username", ""));
            if (!sameDate || !sameUser) {
                updated.put(item);
            }
        }

        try {
            JSONObject row = new JSONObject();
            row.put("created_at", System.currentTimeMillis());
            row.put("payload", payload);
            updated.put(row);
            savePendingQueue(updated);
        } catch (JSONException e) {
            LOG.error("Failed to enqueue payload", e);
        }
    }

    private void upsertHistoryRecord(JSONObject payload, boolean synced) {
        JSONArray history = getHistoryRecords();
        String localId = payload.optString("local_id", "");
        String date = payload.optString("record_date", "");
        String nik = payload.optString("nik_or_username", "");
        long nowMillis = System.currentTimeMillis();

        JSONArray updated = new JSONArray();
        boolean replaced = false;
        for (int i = 0; i < history.length(); i++) {
            JSONObject item = history.optJSONObject(i);
            if (item == null) {
                continue;
            }

            boolean sameLocalId = !TextUtils.isEmpty(localId)
                    && localId.equals(item.optString("local_id", ""));
            if (sameLocalId) {
                if (!replaced) {
                    updated.put(buildHistoryItem(payload, synced,
                            item.optLong("created_at", nowMillis), synced ? nowMillis : 0));
                    replaced = true;
                }
            } else {
                updated.put(item);
            }
        }

        if (!replaced) {
            updated.put(buildHistoryItem(payload, synced, nowMillis, synced ? nowMillis : 0));
        }

        JSONArray limited = new JSONArray();
        int start = Math.max(0, updated.length() - 50);
        for (int i = start; i < updated.length(); i++) {
            JSONObject item = updated.optJSONObject(i);
            if (item != null) {
                limited.put(item);
            }
        }
        saveHistoryRecords(limited);
    }

    private JSONObject buildHistoryItem(JSONObject payload, boolean synced, long createdAt, long syncedAt) {
        JSONObject item = new JSONObject();
        try {
            item.put("local_id", payload.optString("local_id", ""));
            item.put("record_date", payload.optString("record_date", ""));
            item.put("nik_or_username", payload.optString("nik_or_username", ""));
            item.put("sleep_hours", payload.optDouble("sleep_hours", 0));
            item.put("fit_status", payload.optString("fit_status", ""));
            item.put("created_at", createdAt);
            item.put("sync_status", synced ? "synced" : "pending");
            item.put("synced_at", syncedAt);
            item.put("payload", new JSONObject(payload.toString()));
        } catch (JSONException e) {
            LOG.warn("Failed creating history item", e);
        }
        return item;
    }

    private void markHistoryAsSynced(JSONObject payload) {
        JSONArray history = getHistoryRecords();
        String localId = payload.optString("local_id", "");
        String date = payload.optString("record_date", "");
        String nik = payload.optString("nik_or_username", "");
        long nowMillis = System.currentTimeMillis();
        boolean found = false;

        for (int i = 0; i < history.length(); i++) {
            JSONObject item = history.optJSONObject(i);
            if (item == null) {
                continue;
            }

            boolean sameLocalId = !TextUtils.isEmpty(localId)
                    && localId.equals(item.optString("local_id", ""));
            boolean sameDateAndUser = date.equals(item.optString("record_date", ""))
                    && nik.equals(item.optString("nik_or_username", ""));

            if (sameLocalId || (TextUtils.isEmpty(localId) && sameDateAndUser)) {
                try {
                    item.put("sync_status", "synced");
                    item.put("synced_at", nowMillis);
                    found = true;
                } catch (JSONException e) {
                    LOG.warn("Failed setting history as synced", e);
                }
            }
        }

        if (!found) {
            upsertHistoryRecord(payload, true);
            return;
        }
        saveHistoryRecords(history);
    }

    private void renderHistoryList() {
        if (llHistoryList == null || tvHistoryEmpty == null) {
            return;
        }
        Context context = getContext();
        if (context == null) {
            return;
        }

        llHistoryList.removeAllViews();
        JSONArray history = getHistoryRecords();
        if (history.length() == 0) {
            tvHistoryEmpty.setVisibility(View.VISIBLE);
            return;
        }
        tvHistoryEmpty.setVisibility(View.GONE);

        for (int i = history.length() - 1; i >= 0; i--) {
            JSONObject item = history.optJSONObject(i);
            if (item == null) {
                continue;
            }

            String syncStatus = item.optString("sync_status", "pending");
            String syncText = "synced".equalsIgnoreCase(syncStatus) ? "Sudah sinkron" : "Belum sinkron";
            String syncTime = "synced".equalsIgnoreCase(syncStatus)
                    ? formatHistoryTime(item.optLong("synced_at", 0))
                    : "-";

            TextView row = new TextView(context);
            row.setTextColor(Color.parseColor("#0F172A"));
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            row.setLineSpacing(0f, 1.18f);
            row.setPadding(28, 22, 28, 22);
            row.setBackgroundResource(R.drawable.ftw_card_bg);
            row.setText("Tanggal: " + item.optString("record_date", "-")
                    + "\nNIK/Username: " + item.optString("nik_or_username", "-")
                    + "\nJam tidur: " + String.format(Locale.ROOT, "%.2f jam", item.optDouble("sleep_hours", 0))
                    + "\nStatus FIT: " + item.optString("fit_status", "-")
                    + "\nSinkron: " + syncText
                    + "\nWaktu sync: " + syncTime);
            row.setOnClickListener(v -> showHistoryDetailDialog(item));

            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            layoutParams.bottomMargin = 12;
            llHistoryList.addView(row, layoutParams);
        }
    }

    private String formatHistoryTime(long millis) {
        if (millis <= 0) {
            return "-";
        }
        return new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(millis);
    }

    private void syncPendingRecords(boolean showToast, boolean keepProgressVisible) {
        if (keepProgressVisible) {
            progress.setVisibility(View.VISIBLE);
        }
        if (!syncInProgress.compareAndSet(false, true)) {
            if (keepProgressVisible) {
                progress.setVisibility(View.GONE);
            }
            return;
        }

        new Thread(() -> {
            try {
                if (!isAdded()) {
                    return;
                }
                boolean networkAvailable = isNetworkAvailable();
                boolean apiHealthy = false;
                int sentCount = 0;

                JSONArray queue = getPendingQueue();
                JSONArray remaining = new JSONArray();

                if (networkAvailable) {
                    apiHealthy = isApiHealthy();
                }

                if (networkAvailable && apiHealthy) {
                    int sentThisRun = 0;
                    for (int i = 0; i < queue.length(); i++) {
                        JSONObject item = queue.optJSONObject(i);
                        JSONObject payload = item == null ? null : item.optJSONObject("payload");
                        if (payload == null) {
                            continue;
                        }

                        if (sentThisRun >= MAX_RECORDS_PER_SYNC) {
                            remaining.put(item);
                            continue;
                        }

                        boolean sent = sendPayloadToApi(payload);
                        if (sent) {
                            sentCount++;
                            sentThisRun++;
                            localStorage.setFtwManualLastSyncDate(payload.optString("record_date", ""));
                            markHistoryAsSynced(payload);
                            if (SYNC_INTER_RECORD_DELAY_MS > 0) {
                                try {
                                    Thread.sleep(SYNC_INTER_RECORD_DELAY_MS);
                                } catch (InterruptedException ignored) {
                                    Thread.currentThread().interrupt();
                                }
                            }
                        } else {
                            remaining.put(item);
                        }
                    }
                } else {
                    remaining = queue;
                }

                savePendingQueue(remaining);
                int pendingCount = remaining.length();
                boolean doneToday = isTodayCheckpointDone();
                final boolean finalNetworkAvailable = networkAvailable;
                final boolean finalApiHealthy = apiHealthy;
                final int finalSentCount = sentCount;
                final int finalPendingCount = pendingCount;
                final boolean finalDoneToday = doneToday;

                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(() -> {
                        updateSyncStatusUi(finalNetworkAvailable, finalApiHealthy, finalPendingCount, finalDoneToday, finalSentCount, showToast);
                        renderHistoryList();
                        if (keepProgressVisible) {
                            progress.setVisibility(View.GONE);
                        }
                    });
                }
            } finally {
                syncInProgress.set(false);
            }
        }).start();
    }

    private boolean sendPayloadToApi(JSONObject payload) {
        final Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        lastSyncServerMessage = "";
        final JSONObject compactPayload = compactPayload(payload);
        String resolvedBaseUrl = getBaseUrl();
        if (TextUtils.isEmpty(resolvedBaseUrl)) {
            return false;
        }

        if (!TextUtils.isEmpty(cachedWorkingEndpoint)) {
            if (postPayload(activity, resolvedBaseUrl + cachedWorkingEndpoint, compactPayload)) {
                return true;
            }
        }

        for (String endpoint : FTW_ENDPOINTS) {
            if (!TextUtils.isEmpty(cachedWorkingEndpoint) && cachedWorkingEndpoint.equals(endpoint)) {
                continue;
            }
            String url = resolvedBaseUrl + endpoint;
            int code = postPayloadWithStatus(activity, url, compactPayload);
            if (code >= 200 && code < 300) {
                cachedWorkingEndpoint = endpoint;
                return true;
            }

            if (code == 404) {
                continue;
            }

            if (code == 401) {
                return false;
            }
            if (code == 403) {
                lastSyncServerMessage = extractServerMessage(lastApiResponseBody);
                return false;
            }

            if (code == 429 || code == 502 || code == 503) {
                return false;
            }
        }

        return false;
    }

    private JSONObject compactPayload(JSONObject payload) {
        JSONObject compact = new JSONObject();
        if (payload == null) {
            return compact;
        }
        String[] keys = new String[]{
                "local_id", "source", "record_date", "device_time",
                "sleep_hours", "sleep_minutes",
                "nik_or_username", "employee_code", "employee_name", "employee_id", "company_id",
                "jabatan_pekerjaan", "mess", "hari_kerja", "fit_status",
                "q1_keluhan_kesehatan", "q2_obat_mengantuk", "q3_masalah_konsentrasi", "q4_siap_bekerja_aman", "q5_berani_speakup_fatigue",
                "q1_alasan", "q2_alasan", "q3_alasan", "q4_alasan",
                "agreement_checked", "app_version"
        };
        for (String key : keys) {
            if (!payload.has(key)) {
                continue;
            }
            Object value = payload.opt(key);
            if (value == null || value == JSONObject.NULL) {
                continue;
            }
            if (value instanceof String && TextUtils.isEmpty(((String) value).trim())) {
                continue;
            }
            try {
                compact.put(key, value);
            } catch (JSONException ignored) {
                // Ignore malformed field and continue with the rest.
            }
        }
        return compact;
    }

    private boolean postPayload(Activity activity, String url, JSONObject payload) {
        int code = postPayloadWithStatus(activity, url, payload);
        return code >= 200 && code < 300;
    }

    private int postPayloadWithStatus(Activity activity, String url, JSONObject payload) {
        Http http = new Http(activity, url);
        http.setMethod("post");
        http.setToken(true);
        http.setData(payload.toString());
        http.send();
        lastApiResponseBody = http.getResponse();
        return http.getStatusCode();
    }

    private String extractServerMessage(String responseBody) {
        if (TextUtils.isEmpty(responseBody)) {
            return "Akses FTW Manual ditolak oleh server.";
        }
        try {
            JSONObject obj = new JSONObject(responseBody);
            String message = obj.optString("message", "");
            if (!TextUtils.isEmpty(message)) {
                return message;
            }
        } catch (Exception ignored) {
            // Keep fallback message.
        }
        return "Akses FTW Manual ditolak oleh server.";
    }

    private boolean isApiHealthy() {
        final Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (now - cachedApiHealthTimestamp < API_HEALTH_CACHE_MS) {
            return cachedApiHealthy;
        }
        String resolvedBaseUrl = getBaseUrl();
        if (TextUtils.isEmpty(resolvedBaseUrl)) {
            return false;
        }

        String url = resolvedBaseUrl + "/profile";
        Http http = new Http(activity, url);
        http.setMethod("head");
        http.setToken(true);
        http.send();
        int code = http.getStatusCode();
        if (code == 405 || code == 501) {
            http = new Http(activity, url);
            http.setMethod("get");
            http.setToken(true);
            http.send();
            code = http.getStatusCode();
        }
        cachedApiHealthy = code == 200;
        cachedApiHealthTimestamp = now;
        return cachedApiHealthy;
    }

    private boolean isNetworkAvailable() {
        Context context = getContext();
        if (context == null) {
            return false;
        }

        try {
            ConnectivityManager connectivityManager =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivityManager == null) {
                return false;
            }

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                android.net.NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
                return networkInfo != null && networkInfo.isConnected();
            }

            Network network = connectivityManager.getActiveNetwork();
            if (network == null) {
                return false;
            }

            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            if (capabilities == null) {
                return false;
            }

            return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                    || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
        } catch (SecurityException e) {
            LOG.warn("ACCESS_NETWORK_STATE not granted, treat as offline", e);
            return false;
        }
    }

    private void updateSyncStatusUi(boolean networkAvailable,
                                    boolean apiHealthy,
                                    int pendingCount,
                                    boolean doneToday,
                                    int sentCount,
                                    boolean showToast) {
        if (tvSyncStatus == null) {
            return;
        }
        if (!networkAvailable) {
            tvSyncStatus.setText("Status: Offline - data ditahan lokal (pending " + pendingCount + ")");
            tvSyncStatus.setTextColor(Color.parseColor("#D32F2F"));
            if (showToast) {
                GB.toast(getActivity(), "Offline: data FTW disimpan lokal", Toast.LENGTH_SHORT, GB.WARN);
            }
            return;
        }

        if (!apiHealthy) {
            tvSyncStatus.setText("Status: API tidak tersedia - pending " + pendingCount);
            tvSyncStatus.setTextColor(Color.parseColor("#EF6C00"));
            if (showToast) {
                GB.toast(getActivity(), "API belum tersedia, data tetap tersimpan", Toast.LENGTH_SHORT, GB.WARN);
            }
            return;
        }

        if (pendingCount > 0) {
            if (!TextUtils.isEmpty(lastSyncServerMessage)) {
                tvSyncStatus.setText("Status: " + lastSyncServerMessage + " (pending " + pendingCount + ")");
                tvSyncStatus.setTextColor(Color.parseColor("#C62828"));
                if (showToast) {
                    GB.toast(getActivity(), lastSyncServerMessage, Toast.LENGTH_LONG, GB.ERROR);
                }
                return;
            }
            tvSyncStatus.setText("Status: API hijau - menunggu sync " + pendingCount + " data");
            tvSyncStatus.setTextColor(Color.parseColor("#2E7D32"));
            if (showToast && sentCount > 0) {
                GB.toast(getActivity(), "Sebagian data FTW berhasil disinkronkan", Toast.LENGTH_SHORT, GB.INFO);
            }
            return;
        }

        if (doneToday) {
            tvSyncStatus.setText("Status: API hijau - FTW hari ini sudah dilakukan");
        } else {
            tvSyncStatus.setText("Status: API hijau - belum ada FTW hari ini");
        }
        tvSyncStatus.setTextColor(Color.parseColor("#1B5E20"));

        if (showToast) {
            if (sentCount > 0) {
                GB.toast(getActivity(), "FTW manual berhasil disinkronkan", Toast.LENGTH_SHORT, GB.INFO);
            } else {
                GB.toast(getActivity(), "FTW manual tersimpan", Toast.LENGTH_SHORT, GB.INFO);
            }
        }
    }

    private String getBaseUrl() {
        if (!TextUtils.isEmpty(baseUrl)) {
            return baseUrl;
        }
        Context context = getContext();
        if (context == null) {
            return "";
        }
        baseUrl = ApiRouteManager.getPreferredApiBase(context);
        return baseUrl;
    }

    private void showHistoryDetailDialog(JSONObject historyItem) {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        JSONObject payload = getPayloadFromHistory(historyItem);
        String detailText = buildHistoryDetailText(historyItem, payload);

        new AlertDialog.Builder(activity)
                .setTitle("Detail FTW Manual")
                .setMessage(detailText)
                .setCancelable(true)
                .setPositiveButton("Share PDF", (dialog, which) -> {
                    File file = generatePdfReport(payload);
                    if (file != null) {
                        sharePdf(file);
                    }
                })
                .setNegativeButton("Tutup", null)
                .show();
    }

    private JSONObject getPayloadFromHistory(JSONObject historyItem) {
        JSONObject payload = historyItem.optJSONObject("payload");
        if (payload != null) {
            return payload;
        }

        JSONObject fallback = new JSONObject();
        try {
            fallback.put("record_date", historyItem.optString("record_date", "-"));
            fallback.put("nik_or_username", historyItem.optString("nik_or_username", "-"));
            fallback.put("sleep_hours", historyItem.optDouble("sleep_hours", 0));
            fallback.put("fit_status", historyItem.optString("fit_status", "-"));
            fallback.put("employee_name", "-");
            fallback.put("jabatan_pekerjaan", "-");
            fallback.put("mess", "-");
            fallback.put("hari_kerja", "-");
            fallback.put("q1_keluhan_kesehatan", "-");
            fallback.put("q2_obat_mengantuk", "-");
            fallback.put("q3_masalah_konsentrasi", "-");
            fallback.put("q4_siap_bekerja_aman", "-");
            fallback.put("q5_berani_speakup_fatigue", "-");
            fallback.put("agreement_checked", false);
        } catch (JSONException e) {
            LOG.warn("Failed build fallback payload from history", e);
        }
        return fallback;
    }

    private String buildHistoryDetailText(JSONObject historyItem, JSONObject payload) {
        String syncStatus = historyItem.optString("sync_status", "pending");
        String syncText = "synced".equalsIgnoreCase(syncStatus) ? "Sudah sinkron" : "Belum sinkron";
        String syncTime = "synced".equalsIgnoreCase(syncStatus)
                ? formatHistoryTime(historyItem.optLong("synced_at", 0))
                : "-";

        return "Tanggal: " + payload.optString("record_date", "-")
                + "\nNIK/Username: " + payload.optString("nik_or_username", "-")
                + "\nNama: " + payload.optString("employee_name", "-")
                + "\nJabatan: " + payload.optString("jabatan_pekerjaan", "-")
                + "\nMess: " + payload.optString("mess", "-")
                + "\nHari kerja: " + payload.optString("hari_kerja", "-")
                + "\nJam tidur: " + String.format(Locale.ROOT, "%.2f jam", payload.optDouble("sleep_hours", 0))
                + "\nStatus FIT: " + payload.optString("fit_status", "-")
                + "\n\nQ1: " + payload.optString("q1_keluhan_kesehatan", "-")
                + "\nQ2: " + payload.optString("q2_obat_mengantuk", "-")
                + "\nQ3: " + payload.optString("q3_masalah_konsentrasi", "-")
                + "\nQ4: " + payload.optString("q4_siap_bekerja_aman", "-")
                + "\nQ5: " + payload.optString("q5_berani_speakup_fatigue", "-")
                + "\n\nSinkron: " + syncText
                + "\nWaktu sync: " + syncTime
                + "\n\nMode: View only (tidak bisa edit)";
    }

    private File generatePdfReport(JSONObject payload) {
        try {
            Context context = getContext();
            if (context == null) {
                return null;
            }
            File reportDir = new File(context.getExternalFilesDir(null), "ftw_reports");
            if (!reportDir.exists() && !reportDir.mkdirs()) {
                return null;
            }

            String code = payload.optString("employee_code", "user");
            String date = payload.optString("record_date", "date");
            File file = new File(reportDir, "FTW_Manual_" + code + "_" + date + ".pdf");

            PdfDocument pdfDocument = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = pdfDocument.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint titlePaint = new Paint();
            titlePaint.setColor(Color.BLACK);
            titlePaint.setTextSize(16f);
            titlePaint.setFakeBoldText(true);

            Paint textPaint = new Paint();
            textPaint.setColor(Color.BLACK);
            textPaint.setTextSize(10f);

            int x = 40;
            int y = 50;
            int maxWidth = 515;

            canvas.drawText("Fatigue Manual - Fit To Work", x, y, titlePaint);
            y += 24;

            y = drawLine(canvas, textPaint, x, y, "Tanggal", payload.optString("record_date", "-"));
            y = drawLine(canvas, textPaint, x, y, "NIK/Username", payload.optString("nik_or_username", "-"));
            y = drawLine(canvas, textPaint, x, y, "Nama", payload.optString("employee_name", "-"));
            y = drawLine(canvas, textPaint, x, y, "Jabatan/Pekerjaan", payload.optString("jabatan_pekerjaan", "-"));
            y = drawLine(canvas, textPaint, x, y, "Mess", payload.optString("mess", "-"));
            y = drawLine(canvas, textPaint, x, y, "Hari kerja", payload.optString("hari_kerja", "-"));
            y = drawLine(canvas, textPaint, x, y, "Jumlah jam tidur", String.valueOf(payload.optDouble("sleep_hours", 0)));
            y = drawLine(canvas, textPaint, x, y, "Status FIT", payload.optString("fit_status", "-"));

            y += 8;
            canvas.drawText("Pertanyaan FTW:", x, y, titlePaint);
            y += 18;

            y = drawWrapped(canvas, textPaint, x, y, maxWidth,
                    "1. Keluhan kesehatan: " + payload.optString("q1_keluhan_kesehatan", "-"));
            y = drawWrapped(canvas, textPaint, x, y, maxWidth,
                    "2. Konsumsi obat yang menyebabkan kantuk: " + payload.optString("q2_obat_mengantuk", "-"));
            y = drawWrapped(canvas, textPaint, x, y, maxWidth,
                    "3. Masalah yang mempengaruhi konsentrasi: " + payload.optString("q3_masalah_konsentrasi", "-"));
            y = drawWrapped(canvas, textPaint, x, y, maxWidth,
                    "4. Siap dan mampu bekerja aman hari ini: " + payload.optString("q4_siap_bekerja_aman", "-"));
            y = drawWrapped(canvas, textPaint, x, y, maxWidth,
                    "5. Siap speak up saat tanda fatigue: " + payload.optString("q5_berani_speakup_fatigue", "-"));

            y += 8;
            canvas.drawText("Pernyataan:", x, y, titlePaint);
            y += 16;

            String agreementText = "Saya yang bertanda tangan di bawah ini menyatakan bahwa seluruh informasi yang saya isi dalam formulir Fit To Work adalah benar, jujur, dan sesuai dengan kondisi kesehatan serta keadaan saya yang sebenarnya pada saat pengisian. "
                    + "Dengan ini saya menyatakan bahwa saya dalam kondisi sehat jasmani dan rohani, tidak berada di bawah pengaruh alkohol, obat-obatan terlarang, atau zat lain yang dapat memengaruhi kemampuan saya dalam bekerja, serta siap melaksanakan pekerjaan dengan aman dan penuh tanggung jawab. "
                    + "Demikian pernyataan ini saya buat dengan sebenar-benarnya tanpa paksaan dari pihak mana pun.";
            y = drawWrapped(canvas, textPaint, x, y, maxWidth, agreementText);

            y += 16;
            canvas.drawText("Checklist persetujuan: " + (payload.optBoolean("agreement_checked", false) ? "Ya" : "Tidak"), x, y, textPaint);

            pdfDocument.finishPage(page);

            FileOutputStream outputStream = new FileOutputStream(file);
            pdfDocument.writeTo(outputStream);
            pdfDocument.close();
            outputStream.close();

            return file;
        } catch (Exception e) {
            LOG.error("Failed to generate FTW PDF", e);
            GB.toast(getActivity(), "Gagal membuat PDF FTW", Toast.LENGTH_SHORT, GB.ERROR);
            return null;
        }
    }

    private int drawLine(Canvas canvas, Paint paint, int x, int y, String label, String value) {
        canvas.drawText(label + ": " + value, x, y, paint);
        return y + 16;
    }

    private int drawWrapped(Canvas canvas, Paint paint, int x, int y, int maxWidth, String text) {
        if (TextUtils.isEmpty(text)) {
            return y + 14;
        }

        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();

        for (String word : words) {
            String testLine = line.length() == 0 ? word : line + " " + word;
            float width = paint.measureText(testLine);
            if (width <= maxWidth) {
                line = new StringBuilder(testLine);
            } else {
                canvas.drawText(line.toString(), x, y, paint);
                y += 14;
                line = new StringBuilder(word);
            }
        }

        if (line.length() > 0) {
            canvas.drawText(line.toString(), x, y, paint);
            y += 14;
        }

        return y;
    }

    private void sharePdf(File file) {
        try {
            Context context = getContext();
            if (context == null) {
                return;
            }
            String authority = context.getPackageName() + ".screenshot_provider";
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_STREAM, FileProvider.getUriForFile(context, authority, file));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Laporan Fatigue Manual");
            intent.putExtra(Intent.EXTRA_TEXT, "Laporan Fatigue Manual - FTW");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Bagikan PDF FTW"));
        } catch (Exception e) {
            LOG.error("Failed to share FTW PDF", e);
            GB.toast(getActivity(), "PDF berhasil dibuat tapi gagal dibagikan", Toast.LENGTH_SHORT, GB.WARN);
        }
    }
}
