package id.icapps.savera.activities;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

import id.icapps.savera.ApiUploadQueueManager;
import id.icapps.savera.ApiRouteManager;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.R;
import id.icapps.savera.adapter.P5MHistoryAdapter;
import id.icapps.savera.adapter.P5MAdapter;
import id.icapps.savera.model.P5MHistoryItem;
import id.icapps.savera.model.P5MQuestion;
import id.icapps.savera.util.GB;

public class MyP5M extends Fragment {
    private RecyclerView recyclerView;
    private RecyclerView recyclerHistory;
    private ProgressBar progress;
    private TextView tvMaterial;
    private TextView tvScorePreview;
    private TextView tvHistoryEmpty;
    private View quizContainer;
    private LocalStorage localStorage;
    private String employeeCode;
    private String employeeName;
    private int employeeId;
    private int companyId;
    private List<P5MQuestion> questions;
    private List<P5MHistoryItem> historyItems;
    private P5MAdapter adapter;
    private P5MHistoryAdapter historyAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.my_p5m, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerHistory = view.findViewById(R.id.recyclerHistory);
        progress = view.findViewById(R.id.progress);
        tvMaterial = view.findViewById(R.id.tvMaterial);
        tvScorePreview = view.findViewById(R.id.tvScorePreview);
        tvHistoryEmpty = view.findViewById(R.id.tvHistoryEmpty);
        quizContainer = view.findViewById(R.id.quizContainer);

        localStorage = new LocalStorage(view.getContext());
        if (!localStorage.getEmployee().isEmpty() && !localStorage.getEmployee().isBlank()) {
            try {
                JSONObject jsonEmployee = new JSONObject(localStorage.getEmployee());
                if (jsonEmployee.has("code") && !jsonEmployee.getString("code").equals("null")) {
                    employeeCode = jsonEmployee.getString("code");
                }
                if (jsonEmployee.has("name") && !jsonEmployee.getString("name").equals("null")) {
                    employeeName = jsonEmployee.getString("name");
                } else if (jsonEmployee.has("fullname") && !jsonEmployee.getString("fullname").equals("null")) {
                    employeeName = jsonEmployee.getString("fullname");
                }
                if (jsonEmployee.has("id") && !jsonEmployee.getString("id").equals("null")) {
                    employeeId = jsonEmployee.getInt("id");
                }
                if (jsonEmployee.has("company_id") && !jsonEmployee.getString("company_id").equals("null")) {
                    companyId = jsonEmployee.getInt("company_id");
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            if (getActivity() instanceof HomeActivity) {
                ((HomeActivity) getActivity()).changeViewPagerPostition(0);
            }
        });

        ImageButton btnReload = view.findViewById(R.id.btnReload);
        btnReload.setOnClickListener(v -> {
            loadQuestions();
            loadHistoryRecords();
            GB.toast(getActivity(), "P5M dimuat ulang", Toast.LENGTH_SHORT, GB.INFO);
        });

        Button btnStartQuiz = view.findViewById(R.id.btnStartQuiz);
        btnStartQuiz.setOnClickListener(v -> quizContainer.setVisibility(View.VISIBLE));

        Button btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submitAnswers());

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerHistory.setLayoutManager(new LinearLayoutManager(getContext()));

        questions = new ArrayList<>();
        historyItems = new ArrayList<>();
        adapter = new P5MAdapter(questions);
        historyAdapter = new P5MHistoryAdapter(historyItems);
        recyclerView.setAdapter(adapter);
        recyclerHistory.setAdapter(historyAdapter);

        progress.setVisibility(View.GONE);
        quizContainer.setVisibility(View.GONE);
        loadMaterialPlaceholder();
        loadQuestions();
        loadHistoryRecords();

        return view;
    }

    private void loadMaterialPlaceholder() {
        JSONObject latestMaterial = getLatestMaterialFromCache();
        if (latestMaterial != null) {
            String title = latestMaterial.optString("title", "Materi P5M");
            String description = latestMaterial.optString("description", "");
            String content = latestMaterial.optString("content", "");
            String createdAt = latestMaterial.optString("created_at", "");
            String updatedAt = localStorage.getZonaPintarUpdatedAt();

            StringBuilder builder = new StringBuilder();
            builder.append("Materi Terakhir: ").append(title);
            if (!TextUtils.isEmpty(description)) {
                builder.append("\n").append(description.trim());
            }
            if (!TextUtils.isEmpty(content)) {
                builder.append("\n\n").append(content.trim());
            }
            if (!TextUtils.isEmpty(createdAt)) {
                builder.append("\n\nTanggal materi: ").append(createdAt);
            }
            if (!TextUtils.isEmpty(updatedAt)) {
                builder.append("\nUpdate cache: ").append(updatedAt);
            }
            tvMaterial.setText(builder.toString());
            return;
        }

        tvMaterial.setText("Materi safety briefing belum tersedia dari admin. " +
                "Jika materi hari ini belum diupload, sistem akan menampilkan materi terakhir yang tersimpan. " +
                "Pastikan kondisi kesehatan, fokus kerja, dan kesiapan kerja aman sudah dicek.");
    }

    private void loadQuestions() {
        progress.setVisibility(View.VISIBLE);
        final Context context = getContext();
        if (context == null) {
            loadDefaultQuestions();
            return;
        }

        final String url = ApiRouteManager.getPreferredApiBase(context) + "/p5m/questions";
        new Thread(() -> {
            boolean loadedFromServer = false;
            try {
                Http http = new Http(context, url);
                http.setMethod("GET");
                http.setToken(true);
                http.enableResilientRetries();
                http.send();

                int code = http.getStatusCode();
                String body = http.getResponse();
                if (code >= 200 && code < 300 && !TextUtils.isEmpty(body)) {
                    JSONObject root = new JSONObject(body);
                    JSONObject data = root.optJSONObject("data");
                    JSONArray items = data == null ? null : data.optJSONArray("items");
                    if (items != null && items.length() > 0) {
                        loadedFromServer = applyQuestionsFromServer(items);
                    }
                }
            } catch (Exception ignored) {
            }

            final boolean finalLoadedFromServer = loadedFromServer;
            Activity activity = getActivity();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.runOnUiThread(() -> {
                    if (!finalLoadedFromServer) {
                        loadDefaultQuestions();
                        GB.toast(getActivity(), "Soal P5M dari server belum tersedia, pakai default.", Toast.LENGTH_SHORT, GB.WARN);
                        return;
                    }
                    adapter.notifyDataSetChanged();
                    updateScorePreview();
                    progress.setVisibility(View.GONE);
                });
            }
        }).start();
    }

    private boolean applyQuestionsFromServer(JSONArray items) {
        List<P5MQuestion> serverQuestions = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) {
                continue;
            }

            int id = item.optInt("id", i + 1);
            String questionText = item.optString("question", "").trim();
            if (questionText.isEmpty()) {
                continue;
            }

            String type = item.optString("question_type", "radio").trim().toLowerCase(Locale.ROOT);
            if (!type.equals("radio") && !type.equals("text") && !type.equals("checkbox")) {
                type = "radio";
            }

            int weight = item.optInt("weight", 0);
            String[] options = new String[]{};
            JSONArray optionArray = item.optJSONArray("options");
            if (optionArray != null) {
                List<String> opts = new ArrayList<>();
                for (int j = 0; j < optionArray.length(); j++) {
                    String opt = optionArray.optString(j, "").trim();
                    if (!opt.isEmpty()) {
                        opts.add(opt);
                    }
                }
                options = opts.toArray(new String[0]);
            }

            P5MQuestion question = new P5MQuestion(id, questionText, type, options, weight);
            JSONObject optionScores = item.optJSONObject("option_scores");
            if (optionScores != null) {
                for (int j = 0; j < options.length; j++) {
                    String option = options[j];
                    int score = optionScores.optInt(option, Integer.MIN_VALUE);
                    if (score != Integer.MIN_VALUE) {
                        question.setOptionScore(option, score);
                    }
                }
            } else {
                applyDefaultOptionScore(question, options, weight);
            }
            if ("text".equals(type) && weight > 0) {
                question.setTextScore(weight);
            }

            serverQuestions.add(question);
        }

        if (serverQuestions.isEmpty()) {
            return false;
        }
        questions.clear();
        questions.addAll(serverQuestions);
        return true;
    }

    private void applyDefaultOptionScore(P5MQuestion question, String[] options, int weight) {
        if (options == null || options.length < 3) {
            return;
        }
        int second = weight == 15 ? 5 : 10;
        question.setOptionScore(options[0], weight);
        question.setOptionScore(options[1], second);
        question.setOptionScore(options[2], 0);
    }

    private void loadDefaultQuestions() {
        questions.clear();

        P5MQuestion q1 = new P5MQuestion(1, "Apakah Anda fit to work (tidur cukup, tidak mengantuk, dan siap operasi unit)?", "radio",
                new String[]{"Ya, fit", "Ragu-ragu", "Tidak fit"}, 25);
        q1.setOptionScore("Ya, fit", 25);
        q1.setOptionScore("Ragu-ragu", 10);
        q1.setOptionScore("Tidak fit", 0);

        P5MQuestion q2 = new P5MQuestion(2, "Apakah Anda sudah melakukan pre-start check unit sesuai SOP sebelum kerja?", "radio",
                new String[]{"Sudah lengkap", "Sebagian", "Belum"}, 25);
        q2.setOptionScore("Sudah lengkap", 25);
        q2.setOptionScore("Sebagian", 10);
        q2.setOptionScore("Belum", 0);

        P5MQuestion q3 = new P5MQuestion(3, "Apakah area kerja aman dari hazard kritis (blind spot, jalan licin, longsoran, atau alat berat lain)?", "radio",
                new String[]{"Aman", "Ada potensi hazard", "Tidak aman"}, 25);
        q3.setOptionScore("Aman", 25);
        q3.setOptionScore("Ada potensi hazard", 10);
        q3.setOptionScore("Tidak aman", 0);

        P5MQuestion q4 = new P5MQuestion(4, "Apakah APD wajib (helm, sepatu safety, rompi, kacamata, sarung tangan) digunakan lengkap?", "radio",
                new String[]{"Lengkap", "Kurang 1 item", "Tidak lengkap"}, 15);
        q4.setOptionScore("Lengkap", 15);
        q4.setOptionScore("Kurang 1 item", 5);
        q4.setOptionScore("Tidak lengkap", 0);

        P5MQuestion q5 = new P5MQuestion(5, "Catatan P5M: sebutkan bahaya utama shift ini dan tindakan pengendaliannya.", "text",
                new String[]{}, 10);
        q5.setTextScore(10);

        questions.add(q1);
        questions.add(q2);
        questions.add(q3);
        questions.add(q4);
        questions.add(q5);

        adapter.notifyDataSetChanged();
        updateScorePreview();
        progress.setVisibility(View.GONE);
    }

    private void updateScorePreview() {
        int maxScore = 0;
        for (P5MQuestion question : questions) {
            maxScore += question.getMaxScore();
        }
        tvScorePreview.setText("Skor maksimal saat ini: " + maxScore +
                ". Fokus penilaian: kesiapan operator, keamanan area, dan kepatuhan SOP/APD.");
    }

    private void submitAnswers() {
        for (P5MQuestion question : questions) {
            if (question.getAnswer().isEmpty()) {
                GB.toast(getActivity(), "Mohon jawab semua pertanyaan P5M", Toast.LENGTH_SHORT, GB.ERROR);
                return;
            }
        }

        progress.setVisibility(View.VISIBLE);

        int totalScore = 0;
        int maxScore = 0;
        JSONArray answers = new JSONArray();
        for (P5MQuestion question : questions) {
            totalScore += question.getEarnedScore();
            maxScore += question.getMaxScore();
            JSONObject answerItem = new JSONObject();
            try {
                answerItem.put("question_id", question.getId());
                answerItem.put("question", question.getQuestion());
                answerItem.put("answer", question.getAnswer());
                answerItem.put("score", question.getEarnedScore());
                answerItem.put("max_score", question.getMaxScore());
                answers.put(answerItem);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        int percentage = maxScore > 0 ? Math.round((totalScore * 100f) / maxScore) : 0;

        Calendar today = GregorianCalendar.getInstance();
        localStorage.setP5M(employeeCode + "_" + new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(today.getTime()));
        saveHistoryRecord(totalScore, maxScore, percentage, answers, today);
        sendP5MCheckpointAsync(totalScore, maxScore, percentage, answers, today);
        loadHistoryRecords();

        GB.toast(getActivity(), "P5M tersimpan. Skor: " + totalScore + "/" + maxScore, Toast.LENGTH_SHORT, GB.INFO);
        if (getActivity() instanceof HomeActivity) {
            ((HomeActivity) getActivity()).setScrollDown(true);
            ((HomeActivity) getActivity()).changeViewPagerPostition(0);
        }
        progress.setVisibility(View.GONE);
    }

    private void saveHistoryRecord(int totalScore, int maxScore, int percentage, JSONArray answers, Calendar timestamp) {
        JSONArray history = getHistoryArray();
        JSONObject item = new JSONObject();
        try {
            item.put("employee_code", employeeCode);
            item.put("employee_name", employeeName);
            item.put("submitted_at", timestamp.getTimeInMillis());
            item.put("submitted_at_label", new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(timestamp.getTime()));
            item.put("score", totalScore);
            item.put("max_score", maxScore);
            item.put("percentage", percentage);
            item.put("status", percentage >= 80 ? "Excellent" : percentage >= 60 ? "Good" : "Needs Attention");
            item.put("answers", answers);
            history.put(item);
            localStorage.setP5MHistory(history.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private JSONArray getHistoryArray() {
        String raw = localStorage.getP5MHistory();
        if (TextUtils.isEmpty(raw)) {
            return new JSONArray();
        }
        try {
            return new JSONArray(raw);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private void loadHistoryRecords() {
        historyItems.clear();
        JSONArray history = getHistoryArray();
        JSONObject latestForEmployee = null;
        for (int i = history.length() - 1; i >= 0; i--) {
            JSONObject item = history.optJSONObject(i);
            if (item == null) {
                continue;
            }
            String itemEmployee = item.optString("employee_code", "");
            if (!TextUtils.isEmpty(employeeCode) && !TextUtils.equals(employeeCode, itemEmployee)) {
                continue;
            }
            if (latestForEmployee == null) {
                latestForEmployee = item;
            }
            int score = item.optInt("score", 0);
            int max = item.optInt("max_score", 0);
            int percentage = item.optInt("percentage", 0);
            String dateLabel = item.optString("submitted_at_label", "-");
            String scoreLabel = "Skor " + score + "/" + max + " (" + percentage + "%)";
            String status = item.optString("status", "Submitted");
            historyItems.add(new P5MHistoryItem(dateLabel, scoreLabel, status));
        }
        historyAdapter.notifyDataSetChanged();
        tvHistoryEmpty.setVisibility(historyItems.isEmpty() ? View.VISIBLE : View.GONE);
        updateLatestP5MInfo(latestForEmployee);
    }

    private void updateLatestP5MInfo(JSONObject latestForEmployee) {
        if (tvScorePreview == null) {
            return;
        }
        if (isTodayP5MCompleted()) {
            return;
        }
        if (latestForEmployee == null) {
            tvScorePreview.setText("P5M hari ini belum diisi. Belum ada riwayat sebelumnya, tetapi upload jam tidur tetap diizinkan.");
            return;
        }

        String label = latestForEmployee.optString("submitted_at_label", "-");
        int score = latestForEmployee.optInt("score", 0);
        int maxScore = latestForEmployee.optInt("max_score", 0);
        tvScorePreview.setText("P5M hari ini belum diisi. Menampilkan hasil terakhir: " +
                label + " (Skor " + score + "/" + maxScore + ").");
    }

    private boolean isTodayP5MCompleted() {
        if (TextUtils.isEmpty(employeeCode)) {
            return false;
        }
        Calendar today = GregorianCalendar.getInstance();
        String expected = employeeCode + "_" +
                new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(today.getTime());
        return expected.equals(localStorage.getP5M());
    }

    private JSONObject getLatestMaterialFromCache() {
        String raw = localStorage.getZonaPintarArticles();
        if (TextUtils.isEmpty(raw)) {
            return null;
        }
        try {
            JSONArray items = new JSONArray(raw);
            if (items.length() <= 0) {
                return null;
            }
            return items.optJSONObject(0);
        } catch (JSONException e) {
            return null;
        }
    }

    private void sendP5MCheckpointAsync(int score, int maxScore, int percentage, JSONArray answers, Calendar today) {
        Context context = getContext();
        if (context == null) {
            return;
        }

        final String recordDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(today.getTime());
        final String usernameValue = !TextUtils.isEmpty(employeeCode) ? employeeCode : localStorage.getUser();
        final String uniqueKey = usernameValue + "|" + recordDate + "|p5m_checkpoint";
        final String url = ApiRouteManager.getPreferredApiBase(context) + "/p5m/checkpoint";

        JSONObject payload = new JSONObject();
        try {
            if (employeeId > 0) {
                payload.put("employee_id", employeeId);
            }
            payload.put("nik_or_username", usernameValue);
            payload.put("record_date", recordDate);
            payload.put("score", score);
            payload.put("max_score", maxScore);
            payload.put("percentage", percentage);
            payload.put("source", "mobile_quiz");

            JSONObject detailPayload = new JSONObject();
            detailPayload.put("answers", answers);
            detailPayload.put("company_id", companyId);
            payload.put("payload", detailPayload);
        } catch (JSONException e) {
            return;
        }
        final String data = payload.toString();

        new Thread(() -> {
            Http http = new Http(context, url);
            http.setMethod("post");
            http.setToken(true);
            http.setData(data);
            http.enableResilientRetries();
            http.send();

            int code = http.getStatusCode();
            if (code >= 200 && code < 300) {
                return;
            }

            boolean queued = shouldQueueUploadRetry(code) && ApiUploadQueueManager.enqueue(
                    context,
                    "/p5m/checkpoint",
                    data,
                    uniqueKey,
                    "",
                    "auto_retry_p5m_checkpoint",
                    0,
                    true
            );

            Activity activity = getActivity();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.runOnUiThread(() -> {
                    if (queued) {
                        GB.toast(activity, "Checkpoint P5M masuk antrian retry otomatis.", Toast.LENGTH_LONG, GB.WARN);
                    } else {
                        GB.toast(activity, "P5M lokal tersimpan, sinkron server gagal sementara.", Toast.LENGTH_LONG, GB.WARN);
                    }
                });
            }
        }).start();
    }

    private boolean shouldQueueUploadRetry(int statusCode) {
        return statusCode == 0
                || statusCode == 401
                || statusCode == 404
                || statusCode == 408
                || statusCode == 429
                || statusCode == 502
                || statusCode == 503
                || statusCode == 504
                || statusCode >= 520;
    }
}
