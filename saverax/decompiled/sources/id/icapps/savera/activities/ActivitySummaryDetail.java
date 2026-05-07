package id.icapps.savera.activities;

import android.R;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ScrollView;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.gridlayout.widget.GridLayout;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.workouts.WorkoutValueFormatter;
import id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry;
import id.icapps.savera.activities.workouts.entries.ActivitySummarySimpleEntry;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivitySummaryItems;
import id.icapps.savera.model.ActivitySummaryJsonSummary;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.util.ActivitySummaryUtils;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.SwipeEvents;
import java.io.File;
import java.io.FileFilter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.function.Predicate$CC;

/* loaded from: classes5.dex */
public class ActivitySummaryDetail extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySummaryDetail.class);
    private ActivitySummariesChartFragment activitySummariesChartFragment;
    private ActivitySummariesGpsFragment activitySummariesGpsFragment;
    private GBDevice gbDevice;
    private Menu mOptionsMenu;
    String selectedGpxFile;
    int selectedGpxIndex;
    BaseActivitySummary currentItem = null;
    List<String> filesGpxList = new ArrayList();
    File export_path = null;
    private final WorkoutValueFormatter workoutValueFormatter = new WorkoutValueFormatter();

    public static int getAlternateColor(Context context) {
        TypedValue typedValue = new TypedValue();
        Resources.Theme theme = context.getTheme();
        theme.resolveAttribute(C1661R.attr.alternate_row_background, typedValue, true);
        return typedValue.data;
    }

    public static Bitmap getScreenShot(View view, int height, int width, Context context) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(GBApplication.getWindowBackgroundColor(context));
        view.draw(canvas);
        return bitmap;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context appContext = getApplicationContext();
        if (appContext instanceof GBApplication) {
            setContentView(C1661R.layout.activity_summary_details);
        }
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        this.gbDevice = (GBDevice) bundle.getParcelable(GBDevice.EXTRA_DEVICE);
        int position = bundle.getInt("position", 0);
        int activityFilter = bundle.getInt("activityFilter", 0);
        long dateFromFilter = bundle.getLong("dateFromFilter", 0L);
        long dateToFilter = bundle.getLong("dateToFilter", 0L);
        long deviceFilter = bundle.getLong("deviceFilter", 0L);
        String nameContainsFilter = bundle.getString("nameContainsFilter");
        List<Long> itemsFilter = (List) bundle.getSerializable("itemsFilter");
        final ActivitySummaryItems items = new ActivitySummaryItems(this, this.gbDevice, activityFilter, dateFromFilter, dateToFilter, nameContainsFilter, deviceFilter, itemsFilter);
        final ScrollView layout = (ScrollView) findViewById(C1661R.id.activity_summary_detail_scroll_layout);
        final Animation animFadeRight = AnimationUtils.loadAnimation(this, C1661R.anim.flyright);
        final Animation animFadeLeft = AnimationUtils.loadAnimation(this, C1661R.anim.flyleft);
        final Animation animBounceLeft = AnimationUtils.loadAnimation(this, C1661R.anim.bounceleft);
        final Animation animBounceRight = AnimationUtils.loadAnimation(this, C1661R.anim.bounceright);
        this.activitySummariesChartFragment = new ActivitySummariesChartFragment();
        this.activitySummariesGpsFragment = new ActivitySummariesGpsFragment();
        getSupportFragmentManager().beginTransaction().replace(C1661R.id.chartsFragmentHolder, this.activitySummariesChartFragment).replace(C1661R.id.gpsFragmentHolder, this.activitySummariesGpsFragment).commit();
        layout.setOnTouchListener(new SwipeEvents(this) { // from class: id.icapps.savera.activities.ActivitySummaryDetail.1
            @Override // id.icapps.savera.util.SwipeEvents
            public void onSwipeRight() {
                BaseActivitySummary newItem = items.getNextItem();
                if (newItem != null) {
                    ActivitySummaryDetail.this.currentItem = newItem;
                    ActivitySummaryDetail.this.refreshFromCurrentItem();
                    layout.startAnimation(animFadeRight);
                    return;
                }
                layout.startAnimation(animBounceRight);
            }

            @Override // id.icapps.savera.util.SwipeEvents
            public void onSwipeLeft() {
                BaseActivitySummary newItem = items.getPrevItem();
                if (newItem != null) {
                    ActivitySummaryDetail.this.currentItem = newItem;
                    ActivitySummaryDetail.this.refreshFromCurrentItem();
                    layout.startAnimation(animFadeLeft);
                    return;
                }
                layout.startAnimation(animBounceLeft);
            }
        });
        this.currentItem = items.getItem(position);
        if (this.currentItem != null) {
            refreshFromCurrentItem();
        }
        ImageView activity_icon = (ImageView) findViewById(C1661R.id.item_image);
        activity_icon.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.activities.ActivitySummaryDetail.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                ActivitySummaryDetail.this.workoutValueFormatter.toggleRawData();
                if (ActivitySummaryDetail.this.currentItem != null) {
                    ActivitySummaryDetail.this.makeSummaryHeader(ActivitySummaryDetail.this.currentItem);
                    ActivitySummaryDetail.this.makeSummaryContent(ActivitySummaryDetail.this.currentItem);
                    return false;
                }
                return false;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeSummaryHeader(BaseActivitySummary item) {
        String timeString;
        String activitykindname = ActivityKind.fromCode(item.getActivityKind()).getLabel(getApplicationContext());
        String activityname = item.getName();
        Date starttime = item.getStartTime();
        Date endtime = item.getEndTime();
        String durationhms = DateTimeUtils.formatDurationHoursMinutes(endtime.getTime() - starttime.getTime(), TimeUnit.MILLISECONDS);
        ImageView activity_icon = (ImageView) findViewById(C1661R.id.item_image);
        activity_icon.setImageResource(ActivityKind.fromCode(item.getActivityKind()).getIcon());
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(activitykindname);
        }
        TextView activity_name = (TextView) findViewById(C1661R.id.activityname);
        activity_name.setText(activityname);
        if (StringUtils.isBlank(activityname)) {
            activity_name.setVisibility(8);
        } else {
            activity_name.setVisibility(0);
        }
        TextView activityDateTextView = (TextView) findViewById(C1661R.id.activitydate);
        Context context = activityDateTextView.getContext();
        if (DateTimeUtils.isSameDay(starttime, endtime)) {
            timeString = context.getString(C1661R.string.date_placeholders__start_time__end_time, DateTimeUtils.formatDateTimeRelative(context, starttime), DateTimeUtils.formatTime(endtime.getHours(), endtime.getMinutes()));
        } else {
            timeString = context.getString(C1661R.string.date_placeholders__start_time__end_time, DateTimeUtils.formatDateTimeRelative(context, starttime), DateTimeUtils.formatDateTimeRelative(context, endtime));
        }
        activityDateTextView.setText(timeString);
        TextView activityTimeTextView = (TextView) findViewById(C1661R.id.activityduration);
        activityTimeTextView.setText(durationhms);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshFromCurrentItem() {
        makeSummaryHeader(this.currentItem);
        makeSummaryContent(this.currentItem);
        this.activitySummariesChartFragment.setDateAndGetData(getTrackFile(), getGBDevice(this.currentItem.getDevice()), this.currentItem.getStartTime().getTime() / 1000, this.currentItem.getEndTime().getTime() / 1000);
        if (itemHasGps()) {
            showGpsCanvas();
            this.activitySummariesGpsFragment.set_data(getTrackFile());
        } else {
            hideGpsCanvas();
        }
        updateMenuItems();
    }

    private File get_path() {
        try {
            File path = FileUtils.getExternalFilesDir();
            return path;
        } catch (IOException e) {
            LOG.error("Error getting path", (Throwable) e);
            return null;
        }
    }

    private List<String> get_gpx_file_list() {
        List<String> list = new ArrayList<>();
        File[] fileListing = this.export_path.listFiles(new FileFilter() { // from class: id.icapps.savera.activities.ActivitySummaryDetail.3
            @Override // java.io.FileFilter
            public boolean accept(File file) {
                return file.getPath().toLowerCase().endsWith(".gpx");
            }
        });
        if (fileListing != null && fileListing.length > 1) {
            Arrays.sort(fileListing, new Comparator<File>() { // from class: id.icapps.savera.activities.ActivitySummaryDetail.4
                @Override // java.util.Comparator
                public int compare(File fileA, File fileB) {
                    if (fileA.lastModified() < fileB.lastModified()) {
                        return 1;
                    }
                    if (fileA.lastModified() > fileB.lastModified()) {
                        return -1;
                    }
                    return 0;
                }
            });
        }
        list.add(getString(C1661R.string.activity_summary_detail_clear_gpx_track));
        for (File file : fileListing) {
            list.add(file.getName());
        }
        return list;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeSummaryContent(BaseActivitySummary item) {
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        ActivitySummaryParser summaryParser = coordinator.getActivitySummaryParser(this.gbDevice, this);
        LinearLayout linearLayout = (LinearLayout) findViewById(C1661R.id.summaryDetails);
        linearLayout.removeAllViews();
        ActivitySummaryJsonSummary activitySummaryJsonSummary = new ActivitySummaryJsonSummary(summaryParser, item);
        Map<String, List<Pair<String, ActivitySummaryEntry>>> data = activitySummaryJsonSummary.getSummaryGroupedList();
        if (data == null) {
            return;
        }
        for (Map.Entry<String, List<Pair<String, ActivitySummaryEntry>>> group : data.entrySet()) {
            String groupKey = group.getKey();
            List<Pair<String, ActivitySummaryEntry>> entries = group.getValue();
            TableRow label_row = new TableRow(this);
            TextView label_field = new TextView(this);
            label_field.setId(View.generateViewId());
            label_field.setTextSize(18.0f);
            DeviceCoordinator coordinator2 = coordinator;
            label_field.setPaddingRelative(dpToPx(16), dpToPx(16), 0, dpToPx(16));
            label_field.setTypeface(null, 1);
            label_field.setText(this.workoutValueFormatter.getStringResourceByName(groupKey));
            label_row.addView(label_field);
            linearLayout.addView(label_row);
            GridLayout gridLayout = new GridLayout(this);
            gridLayout.setBackgroundColor(getResources().getColor(C1661R.color.gauge_line_color));
            gridLayout.setColumnCount(2);
            gridLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
            int totalCells = Collection.EL.stream(entries).mapToInt(new ToIntFunction() { // from class: id.icapps.savera.activities.ActivitySummaryDetail$$ExternalSyntheticLambda6
                @Override // java.util.function.ToIntFunction
                public final int applyAsInt(Object obj) {
                    int columnSpan;
                    columnSpan = ((ActivitySummaryEntry) ((Pair) obj).getRight()).getColumnSpan();
                    return columnSpan;
                }
            }).sum();
            int totalCells2 = totalCells + (totalCells & 1);
            int cellNumber = 0;
            for (Pair<String, ActivitySummaryEntry> entry : entries) {
                ActivitySummaryParser summaryParser2 = summaryParser;
                int columnSpan = entry.getRight().getColumnSpan();
                ActivitySummaryJsonSummary activitySummaryJsonSummary2 = activitySummaryJsonSummary;
                if (columnSpan == 2 && cellNumber % 2 != 0) {
                    cellNumber++;
                }
                LinearLayout linearLayout2 = generateLinearLayout(cellNumber, cellNumber + 2 >= totalCells2, columnSpan);
                entry.getRight().populate(entry.getLeft(), linearLayout2, this.workoutValueFormatter);
                gridLayout.addView(linearLayout2);
                cellNumber += columnSpan;
                activitySummaryJsonSummary = activitySummaryJsonSummary2;
                summaryParser = summaryParser2;
                data = data;
                totalCells2 = totalCells2;
            }
            ActivitySummaryParser summaryParser3 = summaryParser;
            ActivitySummaryJsonSummary activitySummaryJsonSummary3 = activitySummaryJsonSummary;
            Map<String, List<Pair<String, ActivitySummaryEntry>>> data2 = data;
            if (gridLayout.getChildCount() > 0) {
                if (cellNumber % 2 != 0) {
                    LinearLayout emptyLayout = generateLinearLayout(cellNumber, true, 1);
                    new ActivitySummarySimpleEntry(null, "", "string").populate("", emptyLayout, this.workoutValueFormatter);
                    gridLayout.addView(emptyLayout);
                }
                linearLayout.addView(gridLayout);
            }
            coordinator = coordinator2;
            activitySummaryJsonSummary = activitySummaryJsonSummary3;
            summaryParser = summaryParser3;
            data = data2;
        }
    }

    public LinearLayout generateLinearLayout(int i, boolean lastRow, int columnSize) {
        LinearLayout linearLayout = new LinearLayout(this);
        GridLayout.LayoutParams columnParams = new GridLayout.LayoutParams();
        columnParams.columnSpec = GridLayout.spec(i % 2 == 0 ? 0 : 1, 1);
        GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams(GridLayout.spec(Integer.MIN_VALUE, GridLayout.FILL, 1.0f), GridLayout.spec(Integer.MIN_VALUE, columnSize, GridLayout.FILL, 1.0f));
        layoutParams.width = 0;
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dpToPx(15), dpToPx(15), dpToPx(15), dpToPx(15));
        linearLayout.setBackgroundColor(GBApplication.getWindowBackgroundColor(this));
        int marginLeft = 0;
        int marginTop = 0;
        int marginBottom = 0;
        int marginRight = 0;
        if (i % 2 == 0) {
            marginTop = 2;
            marginRight = 1;
        }
        if (i % 2 == 1) {
            marginTop = 2;
            marginLeft = 1;
        }
        if (lastRow) {
            marginBottom = 2;
        }
        layoutParams.setMargins(dpToPx(marginLeft), dpToPx(marginTop), dpToPx(marginRight), dpToPx(marginBottom));
        return linearLayout;
    }

    public int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            finish();
            return true;
        }
        if (itemId == C1661R.id.activity_action_take_screenshot) {
            take_share_screenshot(this);
            return true;
        }
        if (itemId == C1661R.id.activity_action_show_gpx) {
            viewGpxTrack(this);
            return true;
        }
        if (itemId == C1661R.id.activity_action_share_gpx) {
            shareGpxTrack(this);
            return true;
        }
        if (itemId == C1661R.id.activity_action_dev_share_raw_summary) {
            shareRawSummary(this, this.currentItem);
            return true;
        }
        if (itemId == C1661R.id.activity_action_dev_share_raw_details) {
            shareRawDetails(this, this.currentItem);
            return true;
        }
        if (itemId == C1661R.id.activity_action_dev_share_json_details) {
            shareJsonDetails(this, this.currentItem);
            return true;
        }
        if (itemId == C1661R.id.activity_summary_detail_action_edit_name) {
            editLabel();
            return true;
        }
        if (itemId == C1661R.id.activity_summary_detail_action_edit_gps) {
            editGps();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void editLabel() {
        final EditText input = new EditText(this);
        input.setInputType(1);
        String name = this.currentItem.getName();
        input.setText(name != null ? name : "");
        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2);
        params.leftMargin = getResources().getDimensionPixelSize(C1661R.dimen.dialog_margin);
        params.rightMargin = getResources().getDimensionPixelSize(C1661R.dimen.dialog_margin);
        input.setLayoutParams(params);
        container.addView(input);
        new MaterialAlertDialogBuilder(this).setView((View) container).setCancelable(true).setTitle((CharSequence) getString(C1661R.string.activity_summary_edit_name_title)).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummaryDetail$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ActivitySummaryDetail.this.m428xd5a07650(input, dialogInterface, i);
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummaryDetail$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ActivitySummaryDetail.lambda$editLabel$2(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$editLabel$1$id-icapps-savera-activities-ActivitySummaryDetail */
    public /* synthetic */ void m428xd5a07650(EditText input, DialogInterface dialog, int which) {
        String name1 = input.getText().toString();
        if (name1.isEmpty()) {
            name1 = null;
        }
        this.currentItem.setName(name1);
        this.currentItem.update();
        makeSummaryHeader(this.currentItem);
        makeSummaryContent(this.currentItem);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$editLabel$2(DialogInterface dialog, int which) {
    }

    private void editGps() {
        this.export_path = get_path();
        this.filesGpxList = get_gpx_file_list();
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle(C1661R.string.activity_summary_detail_select_gpx_track);
        ArrayAdapter<String> directory_listing = new ArrayAdapter<>(this, R.layout.simple_list_item_1, this.filesGpxList);
        builder.setSingleChoiceItems((ListAdapter) directory_listing, 0, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummaryDetail$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ActivitySummaryDetail.this.m427xd9fb9a4a(dialogInterface, i);
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$editGps$5$id-icapps-savera-activities-ActivitySummaryDetail */
    public /* synthetic */ void m427xd9fb9a4a(DialogInterface dialog, int which) {
        this.selectedGpxIndex = which;
        this.selectedGpxFile = this.export_path + "/" + this.filesGpxList.get(this.selectedGpxIndex);
        String message = String.format("%s %s?", getString(C1661R.string.set), this.filesGpxList.get(this.selectedGpxIndex));
        if (this.selectedGpxIndex == 0) {
            this.selectedGpxFile = null;
            message = String.format("%s?", getString(C1661R.string.activity_summary_detail_clear_gpx_track));
        }
        new MaterialAlertDialogBuilder(this).setCancelable(true).setIcon(C1661R.drawable.ic_warning).setTitle(C1661R.string.activity_summary_detail_editing_gpx_track).setMessage((CharSequence) message).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummaryDetail$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ActivitySummaryDetail.this.m426x52e55ec8(dialogInterface, i);
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummaryDetail$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ActivitySummaryDetail.lambda$editGps$4(dialogInterface, i);
            }
        }).show();
        dialog.dismiss();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$editGps$3$id-icapps-savera-activities-ActivitySummaryDetail */
    public /* synthetic */ void m426x52e55ec8(DialogInterface dialog1, int which1) {
        this.currentItem.setGpxTrack(this.selectedGpxFile);
        this.currentItem.update();
        if (itemHasGps()) {
            showGpsCanvas();
            this.activitySummariesGpsFragment.set_data(getTrackFile());
        } else {
            hideGpsCanvas();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$editGps$4(DialogInterface dialog2, int which2) {
    }

    private void take_share_screenshot(Context context) {
        ScrollView layout = (ScrollView) findViewById(C1661R.id.activity_summary_detail_scroll_layout);
        int width = layout.getChildAt(0).getWidth();
        int height = layout.getChildAt(0).getHeight();
        Bitmap screenShot = getScreenShot(layout, height, width, context);
        String fileName = FileUtils.makeValidFileName("Screenshot-" + ActivityKind.fromCode(this.currentItem.getActivityKind()).getLabel(context).toLowerCase() + "-" + DateTimeUtils.formatIso8601(this.currentItem.getStartTime()) + ".png");
        try {
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            FileOutputStream fOut = new FileOutputStream(targetFile);
            screenShot.compress(Bitmap.CompressFormat.PNG, 85, fOut);
            fOut.flush();
            fOut.close();
            shareScreenshot(targetFile, context);
            C2505GB.toast(getApplicationContext(), "Screenshot saved", 1, 1);
        } catch (IOException e) {
            LOG.error("Error getting screenshot", (Throwable) e);
        }
    }

    private void shareScreenshot(File targetFile, Context context) {
        Uri contentUri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".screenshot_provider", targetFile);
        Intent sharingIntent = new Intent("android.intent.action.SEND");
        sharingIntent.setType("image/*");
        sharingIntent.putExtra("android.intent.extra.SUBJECT", "Sports Activity");
        sharingIntent.putExtra("android.intent.extra.TEXT", "Sports Activity");
        sharingIntent.putExtra("android.intent.extra.STREAM", contentUri);
        try {
            startActivity(Intent.createChooser(sharingIntent, "Share via"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, C1661R.string.activity_error_no_app_for_png, 1).show();
        }
    }

    private void viewGpxTrack(Context context) {
        File gpxFile = ActivitySummaryUtils.getGpxFile(this.currentItem);
        if (gpxFile == null) {
            C2505GB.toast(getApplicationContext(), "No GPX track in this activity", 1, 1);
            return;
        }
        try {
            AndroidUtils.viewFile(gpxFile.getPath(), "application/gpx+xml", context);
        } catch (Exception e) {
            C2505GB.toast(getApplicationContext(), "Unable to display GPX track: " + e.getMessage(), 1, 3, e);
        }
    }

    private void shareGpxTrack(Context context) {
        File gpxFile = ActivitySummaryUtils.getGpxFile(this.currentItem);
        if (gpxFile == null) {
            C2505GB.toast(getApplicationContext(), "No GPX track in this activity", 1, 1);
            return;
        }
        try {
            AndroidUtils.shareFile(context, gpxFile);
        } catch (Exception e) {
            C2505GB.toast(context, "Unable to share GPX track: " + e.getMessage(), 1, 3, e);
        }
    }

    private static void shareRawSummary(Context context, BaseActivitySummary summary) {
        if (summary.getRawSummaryData() == null) {
            C2505GB.toast(context, "No raw summary in this activity", 1, 2);
            return;
        }
        String rawSummaryFilename = FileUtils.makeValidFileName(String.format("%s_summary.bin", DateTimeUtils.formatIso8601(summary.getStartTime())));
        try {
            AndroidUtils.shareBytesAsFile(context, rawSummaryFilename, summary.getRawSummaryData());
        } catch (Exception e) {
            C2505GB.toast(context, "Unable to share GPX track: " + e.getMessage(), 1, 3, e);
        }
    }

    private static void shareRawDetails(Context context, BaseActivitySummary summary) {
        if (summary.getRawDetailsPath() == null) {
            C2505GB.toast(context, "No raw details in this activity", 1, 2);
            return;
        }
        try {
            AndroidUtils.shareFile(context, new File(summary.getRawDetailsPath()));
        } catch (Exception e) {
            C2505GB.toast(context, "Unable to share raw details: " + e.getMessage(), 1, 3, e);
        }
    }

    private static void shareJsonDetails(Context context, BaseActivitySummary summary) {
        if (summary.getSummaryData() == null) {
            C2505GB.toast(context, "No json details in this activity", 1, 2);
            return;
        }
        String jsonSummaryFilename = FileUtils.makeValidFileName(String.format("%s.json", DateTimeUtils.formatIso8601(summary.getStartTime())));
        try {
            AndroidUtils.shareBytesAsFile(context, jsonSummaryFilename, summary.getSummaryData().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            C2505GB.toast(context, "Unable to share json details: " + e.getMessage(), 1, 3, e);
        }
    }

    private void updateMenuItems() {
        SubMenu overflowMenu;
        boolean hasGpx = false;
        boolean hasRawSummary = false;
        boolean hasRawDetails = false;
        if (this.currentItem != null) {
            hasGpx = itemHasGps();
            hasRawSummary = this.currentItem.getRawSummaryData() != null;
            String rawDetailsPath = this.currentItem.getRawDetailsPath();
            if (rawDetailsPath != null) {
                hasRawDetails = new File(rawDetailsPath).exists();
            }
        }
        if (this.mOptionsMenu != null && (overflowMenu = this.mOptionsMenu.findItem(C1661R.id.activity_detail_overflowMenu).getSubMenu()) != null) {
            overflowMenu.findItem(C1661R.id.activity_action_show_gpx).setVisible(hasGpx);
            overflowMenu.findItem(C1661R.id.activity_action_share_gpx).setVisible(hasGpx);
            overflowMenu.findItem(C1661R.id.activity_action_dev_share_raw_summary).setVisible(hasRawSummary);
            overflowMenu.findItem(C1661R.id.activity_action_dev_share_raw_details).setVisible(hasRawDetails);
            MenuItem devToolsMenu = overflowMenu.findItem(C1661R.id.activity_action_dev_tools);
            SubMenu devToolsSubMenu = devToolsMenu.getSubMenu();
            devToolsMenu.setVisible(devToolsSubMenu != null && devToolsSubMenu.hasVisibleItems());
        }
    }

    private void showGpsCanvas() {
        View gpsView = findViewById(C1661R.id.gpsFragmentHolder);
        ViewGroup.LayoutParams params = gpsView.getLayoutParams();
        params.height = (int) (getApplicationContext().getResources().getDisplayMetrics().density * 300.0f);
        gpsView.setLayoutParams(params);
    }

    private void hideGpsCanvas() {
        View gpsView = findViewById(C1661R.id.gpsFragmentHolder);
        ViewGroup.LayoutParams params = gpsView.getLayoutParams();
        params.height = 0;
        gpsView.setLayoutParams(params);
    }

    private boolean itemHasGps() {
        ActivitySummaryData summaryData;
        File existing;
        if (this.currentItem.getGpxTrack() != null && (existing = FileUtils.tryFixPath(new File(this.currentItem.getGpxTrack()))) != null && existing.canRead()) {
            return true;
        }
        String summaryDataJson = this.currentItem.getSummaryData();
        return summaryDataJson != null && summaryDataJson.contains(ActivitySummaryEntries.INTERNAL_HAS_GPS) && (summaryData = ActivitySummaryData.fromJson(summaryDataJson)) != null && summaryData.getBoolean(ActivitySummaryEntries.INTERNAL_HAS_GPS, false);
    }

    private File getTrackFile() {
        return ActivitySummaryUtils.getTrackFile(this.currentItem);
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        this.mOptionsMenu = menu;
        getMenuInflater().inflate(C1661R.menu.activity_take_screenshot_menu, menu);
        updateMenuItems();
        return true;
    }

    private static GBDevice getGBDevice(final Device findDevice) {
        return (GBDevice) Collection.EL.stream(GBApplication.app().getDeviceManager().getDevices()).filter(new Predicate() { // from class: id.icapps.savera.activities.ActivitySummaryDetail$$ExternalSyntheticLambda4
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean equalsIgnoreCase;
                equalsIgnoreCase = ((GBDevice) obj).getAddress().equalsIgnoreCase(Device.this.getIdentifier());
                return equalsIgnoreCase;
            }
        }).findFirst().orElse(null);
    }
}
