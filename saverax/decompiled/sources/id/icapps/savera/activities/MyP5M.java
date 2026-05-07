package id.icapps.savera.activities;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spanned;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.core.text.HtmlCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.util.C2505GB;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class MyP5M extends Fragment {
    private Button btnSubmit;
    private Button btnTabActive;
    private Button btnTabHistory;
    private LinearLayout cardQuiz;
    private LinearLayout cardScores;
    private int companyId;
    private int employeeId;
    private LocalStorage localStorage;
    private NestedScrollView p5mScroll;
    private ProgressBar progress;
    private LinearLayout questionContainer;
    private LinearLayout scoreContainer;
    private TextView textQuizContent;
    private TextView textQuizEmpty;
    private TextView textQuizSource;
    private TextView textQuizTitle;
    private TextView textScoreEmpty;
    private TextView textStatus;
    private final AtomicBoolean requestRunning = new AtomicBoolean(false);
    private final Map<Integer, RadioGroup> answerGroups = new LinkedHashMap();
    private String employeeCode = "";
    private int currentQuizId = 0;
    private boolean alreadySubmitted = false;
    private boolean showingActiveSection = true;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(C1661R.layout.my_p5m, container, false);
        this.progress = (ProgressBar) view.findViewById(C1661R.id.progress);
        this.p5mScroll = (NestedScrollView) view.findViewById(C1661R.id.p5mScroll);
        this.textStatus = (TextView) view.findViewById(C1661R.id.textStatus);
        this.textQuizSource = (TextView) view.findViewById(C1661R.id.textQuizSource);
        this.textQuizTitle = (TextView) view.findViewById(C1661R.id.textQuizTitle);
        this.textQuizContent = (TextView) view.findViewById(C1661R.id.textQuizContent);
        this.textQuizEmpty = (TextView) view.findViewById(C1661R.id.textQuizEmpty);
        this.textScoreEmpty = (TextView) view.findViewById(C1661R.id.textScoreEmpty);
        this.btnTabActive = (Button) view.findViewById(C1661R.id.btnTabActive);
        this.btnTabHistory = (Button) view.findViewById(C1661R.id.btnTabHistory);
        this.cardQuiz = (LinearLayout) view.findViewById(C1661R.id.cardQuiz);
        this.cardScores = (LinearLayout) view.findViewById(C1661R.id.cardScores);
        this.questionContainer = (LinearLayout) view.findViewById(C1661R.id.questionContainer);
        this.scoreContainer = (LinearLayout) view.findViewById(C1661R.id.scoreContainer);
        this.btnSubmit = (Button) view.findViewById(C1661R.id.btnSubmit);
        this.localStorage = new LocalStorage(view.getContext());
        restoreEmployeeContext();
        ImageButton btnBack = (ImageButton) view.findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyP5M.this.m1151lambda$onCreateView$0$idicappssaveraactivitiesMyP5M(view2);
            }
        });
        ImageButton btnReload = (ImageButton) view.findViewById(C1661R.id.btnReload);
        btnReload.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyP5M.this.m1152lambda$onCreateView$1$idicappssaveraactivitiesMyP5M(view2);
            }
        });
        this.btnTabActive.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyP5M.this.m1153lambda$onCreateView$2$idicappssaveraactivitiesMyP5M(view2);
            }
        });
        this.btnTabHistory.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyP5M.this.m1154lambda$onCreateView$3$idicappssaveraactivitiesMyP5M(view2);
            }
        });
        this.btnSubmit.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyP5M.this.m1155lambda$onCreateView$4$idicappssaveraactivitiesMyP5M(view2);
            }
        });
        configureScrollBehavior();
        switchSection(true);
        bindLoadingState(true);
        fetchP5m();
        return view;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1151lambda$onCreateView$0$idicappssaveraactivitiesMyP5M(View v) {
        if (getActivity() != null) {
            ((HomeActivity) getActivity()).changeViewPagerPostition(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$1$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1152lambda$onCreateView$1$idicappssaveraactivitiesMyP5M(View v) {
        fetchP5m();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$2$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1153lambda$onCreateView$2$idicappssaveraactivitiesMyP5M(View v) {
        switchSection(true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$3$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1154lambda$onCreateView$3$idicappssaveraactivitiesMyP5M(View v) {
        switchSection(false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$4$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1155lambda$onCreateView$4$idicappssaveraactivitiesMyP5M(View v) {
        submitP5m();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        fetchP5m();
    }

    private void restoreEmployeeContext() {
        String storedEmployee = this.localStorage.getEmployee();
        if (storedEmployee != null && !IzinActivity$$ExternalSyntheticBackport0.m445m(storedEmployee)) {
            try {
                JSONObject jsonEmployee = new JSONObject(storedEmployee);
                this.employeeCode = jsonEmployee.optString("code", "");
                this.companyId = jsonEmployee.optInt("company_id", 0);
                this.employeeId = jsonEmployee.optInt(PackageConfigHelper.DB_ID, 0);
            } catch (JSONException e) {
                this.employeeCode = "";
                this.companyId = 0;
                this.employeeId = 0;
            }
        }
    }

    private void bindMissingContext() {
        bindLoadingState(false);
        this.currentQuizId = 0;
        this.alreadySubmitted = false;
        this.answerGroups.clear();
        this.questionContainer.removeAllViews();
        this.scoreContainer.removeAllViews();
        this.textQuizSource.setVisibility(8);
        this.textQuizTitle.setText(getString(C1661R.string.p5m_title));
        this.textQuizContent.setText(getString(C1661R.string.p5m_context_missing));
        this.textQuizEmpty.setVisibility(0);
        this.textQuizEmpty.setText(getString(C1661R.string.p5m_context_missing));
        this.textScoreEmpty.setVisibility(0);
        this.textStatus.setText(getString(C1661R.string.p5m_context_missing));
        this.textStatus.setTextColor(Color.parseColor("#FFFFFF"));
        this.btnSubmit.setEnabled(false);
        this.btnSubmit.setVisibility(0);
    }

    private void fetchP5m() {
        if (!isAdded() || !this.requestRunning.compareAndSet(false, true)) {
            return;
        }
        bindLoadingState(true);
        final String url = getString(C1661R.string.base_url) + "/p5m";
        final Context context = getContext();
        if (context == null) {
            this.requestRunning.set(false);
            bindLoadingState(false);
        } else {
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    MyP5M.this.m1150lambda$fetchP5m$6$idicappssaveraactivitiesMyP5M(context, url);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$fetchP5m$6$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1150lambda$fetchP5m$6$idicappssaveraactivitiesMyP5M(Context context, String url) {
        final Http http = new Http(context, url);
        http.setMethod("get");
        http.setToken(true);
        http.setBypassCache(true);
        http.send();
        Activity activity = getActivity();
        if (activity == null) {
            this.requestRunning.set(false);
        } else {
            activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    MyP5M.this.m1149lambda$fetchP5m$5$idicappssaveraactivitiesMyP5M(http);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$fetchP5m$5$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1149lambda$fetchP5m$5$idicappssaveraactivitiesMyP5M(Http http) {
        this.requestRunning.set(false);
        bindLoadingState(false);
        handleFetchResponse(http);
    }

    private void handleFetchResponse(Http http) {
        int statusCode = http.getStatusCode() == null ? 0 : http.getStatusCode().intValue();
        if (statusCode == 200) {
            try {
                JSONObject response = new JSONObject((String) Objects.requireNonNullElse(http.getResponse(), "{}"));
                JSONObject data = response.optJSONObject("data");
                if (data == null) {
                    bindError(getString(C1661R.string.p5m_error_invalid_response));
                    return;
                } else {
                    bindState(data);
                    return;
                }
            } catch (JSONException e) {
                bindError(getString(C1661R.string.p5m_error_invalid_response));
                return;
            }
        }
        bindHttpError(http, C1661R.string.p5m_error_load);
    }

    private void bindState(JSONObject data) throws JSONException {
        this.answerGroups.clear();
        this.questionContainer.removeAllViews();
        this.scoreContainer.removeAllViews();
        this.currentQuizId = 0;
        this.alreadySubmitted = data.optBoolean("already_submitted", false);
        JSONObject todayScore = data.optJSONObject("today_score");
        if (this.alreadySubmitted || todayScore != null) {
            syncTodayMarker();
        }
        bindStatus(this.alreadySubmitted, todayScore);
        bindQuiz(data.optJSONObject("quiz"), data.optJSONArray("items"));
        bindScores(data.optJSONArray("scores"));
        applySectionVisibility();
    }

    private void bindStatus(boolean submittedToday, JSONObject todayScore) {
        if (submittedToday && todayScore != null) {
            this.textStatus.setText(getString(C1661R.string.p5m_status_submitted_hidden_active));
            this.textStatus.setTextColor(Color.parseColor("#FFFFFF"));
        } else if (submittedToday) {
            this.textStatus.setText(getString(C1661R.string.p5m_status_submitted_hidden_active));
            this.textStatus.setTextColor(Color.parseColor("#FFFFFF"));
        } else {
            this.textStatus.setText(getString(C1661R.string.p5m_status_pending));
            this.textStatus.setTextColor(Color.parseColor("#FFFFFF"));
        }
    }

    private void bindQuiz(JSONObject quiz, JSONArray items) throws JSONException {
        String string;
        this.btnSubmit.setVisibility(0);
        if (quiz == null) {
            this.textQuizSource.setVisibility(8);
            this.textQuizTitle.setText(getString(C1661R.string.p5m_no_quiz_title));
            this.textQuizContent.setText("");
            this.textQuizEmpty.setText(getString(C1661R.string.p5m_no_quiz));
            this.textQuizEmpty.setVisibility(0);
            this.btnSubmit.setEnabled(false);
            return;
        }
        this.currentQuizId = quiz.optInt(PackageConfigHelper.DB_ID, 0);
        this.textQuizTitle.setText(quiz.optString(ThemesContract.ThemesColumns.TITLE, getString(C1661R.string.p5m_title)));
        String content = quiz.optString("content", "");
        this.textQuizContent.setText(renderHtmlContent(content));
        this.textQuizContent.setVisibility(TextUtils.isEmpty(content) ? 8 : 0);
        this.textQuizSource.setVisibility(0);
        this.textQuizSource.setText(resolveQuizSourceText(quiz));
        if (items == null || items.length() == 0) {
            TextView textView = this.textQuizEmpty;
            if (this.alreadySubmitted) {
                string = getString(C1661R.string.p5m_quiz_completed_hint);
            } else {
                string = getString(C1661R.string.p5m_no_question);
            }
            textView.setText(string);
            this.textQuizEmpty.setVisibility(0);
            this.btnSubmit.setEnabled(false);
            this.btnSubmit.setVisibility(this.alreadySubmitted ? 8 : 0);
            return;
        }
        this.textQuizEmpty.setVisibility(8);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            addQuestionView(i + 1, item);
        }
        this.btnSubmit.setEnabled(!this.alreadySubmitted && this.currentQuizId > 0);
        this.btnSubmit.setVisibility(this.alreadySubmitted ? 8 : 0);
        this.btnSubmit.setText(getString(this.alreadySubmitted ? C1661R.string.p5m_submit_done : C1661R.string.p5m_submit));
    }

    private void bindScores(JSONArray scores) {
        this.scoreContainer.removeAllViews();
        if (scores == null || scores.length() == 0) {
            this.textScoreEmpty.setVisibility(0);
            return;
        }
        this.textScoreEmpty.setVisibility(8);
        int i = 0;
        while (i < scores.length()) {
            JSONObject row = scores.optJSONObject(i);
            if (row != null) {
                this.scoreContainer.addView(createScoreView(row, i == 0));
            }
            i++;
        }
    }

    private void addQuestionView(int number, JSONObject item) throws JSONException {
        int itemId = item.optInt(PackageConfigHelper.DB_ID, 0);
        String question = item.optString("question", "");
        JSONArray options = item.optJSONArray("options");
        LinearLayout linearLayout = new LinearLayout(requireContext());
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundResource(C1661R.drawable.bg_box);
        linearLayout.setPadding(m452dp(12), m452dp(12), m452dp(12), m452dp(12));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.topMargin = m452dp(10);
        linearLayout.setLayoutParams(cardParams);
        TextView textQuestion = new TextView(requireContext());
        textQuestion.setText(getString(C1661R.string.p5m_question_format, Integer.valueOf(number), question));
        textQuestion.setTextColor(Color.parseColor("#111111"));
        textQuestion.setTextSize(14.0f);
        textQuestion.setTypeface(textQuestion.getTypeface(), 1);
        linearLayout.addView(textQuestion);
        RadioGroup group = new RadioGroup(requireContext());
        group.setOrientation(1);
        LinearLayout.LayoutParams groupParams = new LinearLayout.LayoutParams(-1, -2);
        groupParams.topMargin = m452dp(8);
        group.setLayoutParams(groupParams);
        if (options != null) {
            for (int i = 0; i < options.length(); i++) {
                JSONObject option = options.optJSONObject(i);
                if (option != null) {
                    RadioButton radioButton = new RadioButton(requireContext());
                    radioButton.setId(View.generateViewId());
                    radioButton.setTag(option.optString("key", ""));
                    radioButton.setText(option.optString("key", "") + ". " + option.optString("label", ""));
                    radioButton.setTextColor(Color.parseColor("#333333"));
                    radioButton.setTextSize(12.0f);
                    radioButton.setEnabled(!this.alreadySubmitted);
                    group.addView(radioButton);
                }
            }
        }
        this.answerGroups.put(Integer.valueOf(itemId), group);
        linearLayout.addView(group);
        this.questionContainer.addView(linearLayout);
    }

    private View createScoreView(JSONObject row, boolean first) {
        LinearLayout linearLayout = new LinearLayout(requireContext());
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundResource(C1661R.drawable.bg_box);
        linearLayout.setPadding(m452dp(12), m452dp(12), m452dp(12), m452dp(12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        if (!first) {
            params.topMargin = m452dp(10);
        }
        linearLayout.setLayoutParams(params);
        TextView title = new TextView(requireContext());
        title.setText(row.optString("quiz_title", getString(C1661R.string.p5m_score_unknown_title)));
        title.setTextColor(Color.parseColor("#111111"));
        title.setTextSize(13.0f);
        title.setTypeface(title.getTypeface(), 1);
        linearLayout.addView(title);
        TextView userMeta = new TextView(requireContext());
        userMeta.setText(getString(C1661R.string.p5m_score_user_meta, row.optString("fullname", "-"), row.optString("code", "-")));
        userMeta.setTextColor(Color.parseColor("#4B5563"));
        userMeta.setTextSize(11.0f);
        LinearLayout.LayoutParams userMetaParams = new LinearLayout.LayoutParams(-1, -2);
        userMetaParams.topMargin = m452dp(4);
        userMeta.setLayoutParams(userMetaParams);
        linearLayout.addView(userMeta);
        TextView meta = new TextView(requireContext());
        meta.setText(getString(C1661R.string.p5m_score_item_meta, row.optString("date", "-"), String.valueOf(row.optInt("score", 0))));
        meta.setTextColor(Color.parseColor("#4B5563"));
        meta.setTextSize(11.0f);
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(-1, -2);
        metaParams.topMargin = m452dp(4);
        meta.setLayoutParams(metaParams);
        linearLayout.addView(meta);
        return linearLayout;
    }

    private void submitP5m() {
        if (!isAdded() || this.requestRunning.get()) {
            return;
        }
        if (this.alreadySubmitted) {
            toastMessage(getString(C1661R.string.p5m_status_already_submitted));
            return;
        }
        if (this.currentQuizId <= 0) {
            toastMessage(getString(C1661R.string.p5m_no_quiz));
            return;
        }
        JSONArray answers = new JSONArray();
        for (Map.Entry<Integer, RadioGroup> entry : this.answerGroups.entrySet()) {
            int checkedId = entry.getValue().getCheckedRadioButtonId();
            if (checkedId == -1) {
                toastMessage(getString(C1661R.string.p5m_error_answer_all));
                return;
            }
            RadioButton selected = (RadioButton) entry.getValue().findViewById(checkedId);
            JSONObject answer = new JSONObject();
            try {
                answer.put(PackageConfigHelper.DB_ID, entry.getKey());
                answer.put("value", String.valueOf(selected.getTag()));
                answers.put(answer);
            } catch (JSONException e) {
                toastMessage(getString(C1661R.string.p5m_error_invalid_response));
                return;
            }
        }
        final JSONObject payload = new JSONObject();
        try {
            payload.put("quiz_id", this.currentQuizId);
            payload.put("answer", answers);
            if (!this.requestRunning.compareAndSet(false, true)) {
                return;
            }
            bindLoadingState(true);
            final String url = getString(C1661R.string.base_url) + "/p5m";
            final Context context = getContext();
            if (context == null) {
                this.requestRunning.set(false);
                bindLoadingState(false);
            } else {
                new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        MyP5M.this.m1157lambda$submitP5m$8$idicappssaveraactivitiesMyP5M(context, url, payload);
                    }
                }).start();
            }
        } catch (JSONException e2) {
            toastMessage(getString(C1661R.string.p5m_error_invalid_response));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$submitP5m$8$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1157lambda$submitP5m$8$idicappssaveraactivitiesMyP5M(Context context, String url, JSONObject payload) {
        final Http http = new Http(context, url);
        http.setMethod("post");
        http.setData(payload.toString());
        http.setToken(true);
        http.send();
        Activity activity = getActivity();
        if (activity == null) {
            this.requestRunning.set(false);
        } else {
            activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    MyP5M.this.m1156lambda$submitP5m$7$idicappssaveraactivitiesMyP5M(http);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$submitP5m$7$id-icapps-savera-activities-MyP5M, reason: not valid java name */
    public /* synthetic */ void m1156lambda$submitP5m$7$idicappssaveraactivitiesMyP5M(Http http) {
        this.requestRunning.set(false);
        bindLoadingState(false);
        handleSubmitResponse(http);
    }

    private void handleSubmitResponse(Http http) {
        String string;
        int statusCode = http.getStatusCode() == null ? 0 : http.getStatusCode().intValue();
        if (statusCode == 200) {
            try {
                JSONObject response = new JSONObject((String) Objects.requireNonNullElse(http.getResponse(), "{}"));
                String message = response.optString(C2505GB.DISPLAY_MESSAGE_MESSAGE, getString(C1661R.string.p5m_submit_success));
                if (!"Successfully created".equalsIgnoreCase(message) && !"Already submitted".equalsIgnoreCase(message)) {
                    toastMessage(message);
                    return;
                }
                syncTodayMarker();
                this.alreadySubmitted = true;
                if ("Already submitted".equalsIgnoreCase(message)) {
                    string = getString(C1661R.string.p5m_status_already_submitted);
                } else {
                    string = getString(C1661R.string.p5m_submit_success);
                }
                toastMessage(string);
                navigateToHome();
                return;
            } catch (JSONException e) {
                bindError(getString(C1661R.string.p5m_error_invalid_response));
                return;
            }
        }
        bindHttpError(http, C1661R.string.p5m_error_submit);
    }

    private void bindHttpError(Http http, int fallbackResId) {
        try {
            JSONObject response = new JSONObject((String) Objects.requireNonNullElse(http.getResponse(), "{}"));
            String message = normalizeBackendMessage(response, fallbackResId);
            bindError(message);
        } catch (JSONException e) {
            bindError(getString(fallbackResId));
        }
    }

    private String normalizeBackendMessage(JSONObject response, int fallbackResId) {
        JSONObject errors = response.optJSONObject("errors");
        if (errors != null && errors.has("answer")) {
            return getString(C1661R.string.p5m_error_answer_all);
        }
        String message = response.optString(C2505GB.DISPLAY_MESSAGE_MESSAGE, "");
        if (message.toLowerCase(Locale.ROOT).contains("answer field must have at least 2 items")) {
            return getString(C1661R.string.p5m_error_answer_all);
        }
        if (!IzinActivity$$ExternalSyntheticBackport0.m445m(message)) {
            return message;
        }
        return getString(fallbackResId);
    }

    private Spanned renderHtmlContent(String rawHtml) {
        return HtmlCompat.fromHtml(rawHtml == null ? "" : rawHtml, 0);
    }

    private void bindError(String message) {
        this.textStatus.setText(message);
        this.textStatus.setTextColor(Color.parseColor("#FFFFFF"));
        toastMessage(message);
    }

    private void bindLoadingState(boolean loading) {
        boolean z = false;
        this.progress.setVisibility(loading ? 0 : 8);
        this.p5mScroll.setAlpha(loading ? 0.55f : 1.0f);
        Button button = this.btnSubmit;
        if (!loading && !this.alreadySubmitted && this.currentQuizId > 0) {
            z = true;
        }
        button.setEnabled(z);
    }

    private void configureScrollBehavior() {
        this.p5mScroll.setOnTouchListener(new View.OnTouchListener() { // from class: id.icapps.savera.activities.MyP5M$$ExternalSyntheticLambda3
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return MyP5M.lambda$configureScrollBehavior$9(view, motionEvent);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$configureScrollBehavior$9(View v, MotionEvent event) {
        ViewParent parent;
        if ((event.getActionMasked() == 0 || event.getActionMasked() == 2) && (parent = v.getParent()) != null) {
            parent.requestDisallowInterceptTouchEvent(true);
            return false;
        }
        return false;
    }

    private void switchSection(boolean showActive) {
        this.showingActiveSection = showActive;
        applySectionVisibility();
        this.btnTabActive.setEnabled(!showActive);
        this.btnTabHistory.setEnabled(showActive);
        this.btnTabActive.setBackgroundResource(showActive ? C1661R.drawable.bg_premium_panel : C1661R.drawable.bg_box);
        this.btnTabHistory.setBackgroundResource(showActive ? C1661R.drawable.bg_box : C1661R.drawable.bg_premium_panel);
        this.btnTabActive.setTextColor(showActive ? Color.parseColor("#FFFFFF") : Color.parseColor("#111111"));
        this.btnTabHistory.setTextColor(showActive ? Color.parseColor("#111111") : Color.parseColor("#FFFFFF"));
    }

    private void applySectionVisibility() {
        this.textStatus.setVisibility(this.showingActiveSection ? 0 : 8);
        this.cardQuiz.setVisibility((!this.showingActiveSection || this.alreadySubmitted) ? 8 : 0);
        this.cardScores.setVisibility(this.showingActiveSection ? 8 : 0);
    }

    private String resolveQuizSourceText(JSONObject quiz) {
        String source = quiz.optString("source", "today");
        String sourceDate = quiz.optString("source_date", "");
        return "yesterday".equalsIgnoreCase(source) ? getString(C1661R.string.p5m_source_yesterday, sourceDate) : "latest_active".equalsIgnoreCase(source) ? getString(C1661R.string.p5m_source_latest, sourceDate) : getString(C1661R.string.p5m_source_today, sourceDate);
    }

    private void syncTodayMarker() {
        if (this.employeeCode == null || IzinActivity$$ExternalSyntheticBackport0.m445m(this.employeeCode)) {
            return;
        }
        String today = new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(Long.valueOf(System.currentTimeMillis()));
        this.localStorage.setP5M(this.employeeCode + "_" + today);
    }

    private void toastMessage(String message) {
        if (!isAdded()) {
            return;
        }
        C2505GB.toast(requireContext(), message, 0, 1);
    }

    private void navigateToHome() {
        Activity activity = getActivity();
        if (activity instanceof HomeActivity) {
            ((HomeActivity) activity).changeViewPagerPostition(0);
        }
    }

    /* renamed from: dp */
    private int m452dp(int value) {
        return Math.round(value * requireContext().getResources().getDisplayMetrics().density);
    }
}
