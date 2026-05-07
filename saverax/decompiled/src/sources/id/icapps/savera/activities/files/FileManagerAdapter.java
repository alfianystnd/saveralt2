package id.icapps.savera.activities.files;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.R;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.GB;
import j$.util.List;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class FileManagerAdapter extends RecyclerView.Adapter<FileManagerViewHolder> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) FileManagerAdapter.class);
    private static final DecimalFormat SIZE_FORMAT = new DecimalFormat("#,##0.#");
    private final FileFilter fileFilter;
    private final List<File> fileList;
    private final Context mContext;

    public FileManagerAdapter(Context context, File directory) {
        this.mContext = context;
        this.fileList = new ArrayList(Arrays.asList(directory.listFiles()));
        List.EL.sort(this.fileList, new Comparator() { // from class: id.icapps.savera.activities.files.FileManagerAdapter$$ExternalSyntheticLambda3
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return FileManagerAdapter.lambda$new$0((File) obj, (File) obj2);
            }
        });
        this.fileFilter = new FileFilter(this, this.fileList);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ int lambda$new$0(File f1, File f2) {
        if (f1.isDirectory() && f2.isFile()) {
            return -1;
        }
        if (f1.isFile() && f2.isDirectory()) {
            return 1;
        }
        return String.CASE_INSENSITIVE_ORDER.compare(f1.getName(), f2.getName());
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public FileManagerViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mContext).inflate(R.layout.item_file_manager, parent, false);
        return new FileManagerViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final FileManagerViewHolder holder, int position) {
        final File file = this.fileList.get(position);
        holder.name.setText(file.getName());
        if (file.isDirectory()) {
            holder.icon.setImageDrawable(AppCompatResources.getDrawable(this.mContext, R.drawable.ic_folder));
            holder.description.setVisibility(8);
            holder.menu.setVisibility(8);
        } else {
            holder.icon.setImageDrawable(AppCompatResources.getDrawable(this.mContext, R.drawable.ic_file_open));
            holder.description.setText(formatFileSize(file.length()));
            holder.description.setVisibility(0);
            holder.menu.setVisibility(0);
            holder.menu.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.files.FileManagerAdapter$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FileManagerAdapter.this.m624x92c85cae(holder, file, view);
                }
            });
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.files.FileManagerAdapter$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FileManagerAdapter.this.m625xace3db4d(file, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$2$id-icapps-savera-activities-files-FileManagerAdapter, reason: not valid java name */
    public /* synthetic */ void m624x92c85cae(FileManagerViewHolder holder, final File file, View view) {
        PopupMenu menu = new PopupMenu(this.mContext, holder.menu);
        menu.inflate(R.menu.file_manager_file);
        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: id.icapps.savera.activities.files.FileManagerAdapter$$ExternalSyntheticLambda0
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return FileManagerAdapter.this.m623x78acde0f(file, menuItem);
            }
        });
        menu.show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$1$id-icapps-savera-activities-files-FileManagerAdapter, reason: not valid java name */
    public /* synthetic */ boolean m623x78acde0f(File file, MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.file_manager_file_menu_share) {
            try {
                AndroidUtils.shareFile(this.mContext, file, "*/*");
            } catch (IOException e) {
                GB.toast("Failed to share file", 1, 3, e);
            }
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$3$id-icapps-savera-activities-files-FileManagerAdapter, reason: not valid java name */
    public /* synthetic */ void m625xace3db4d(File file, View v) {
        if (file.isDirectory()) {
            Intent fileManagerIntent = new Intent(this.mContext, (Class<?>) FileManagerActivity.class);
            fileManagerIntent.putExtra(FileManagerActivity.EXTRA_PATH, file.getPath());
            this.mContext.startActivity(fileManagerIntent);
        } else {
            try {
                AndroidUtils.viewFile(file.getAbsolutePath(), "*/*", this.mContext);
            } catch (IOException e) {
                GB.toast("Failed to open file", 1, 3, e);
            }
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.fileList.size();
    }

    public Filter getFilter() {
        return this.fileFilter;
    }

    /* loaded from: classes8.dex */
    public static class FileManagerViewHolder extends RecyclerView.ViewHolder {
        final TextView description;
        final ImageView icon;
        final ImageView menu;
        final TextView name;

        FileManagerViewHolder(View itemView) {
            super(itemView);
            this.icon = (ImageView) itemView.findViewById(R.id.file_icon);
            this.name = (TextView) itemView.findViewById(R.id.file_name);
            this.description = (TextView) itemView.findViewById(R.id.file_description);
            this.menu = (ImageView) itemView.findViewById(R.id.file_menu);
        }
    }

    public static String formatFileSize(long size) {
        if (size <= 0) {
            return "0";
        }
        String[] units = {"B", "kB", "MB", "GB", "TB", "PB", "EB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024.0d));
        return SIZE_FORMAT.format(size / Math.pow(1024.0d, digitGroups)) + StringUtils.SPACE + units[digitGroups];
    }

    /* loaded from: classes8.dex */
    private class FileFilter extends Filter {
        private final FileManagerAdapter adapter;
        private final java.util.List<File> filteredList;
        private final java.util.List<File> originalList;

        private FileFilter(FileManagerAdapter adapter, java.util.List<File> originalList) {
            this.originalList = new ArrayList(originalList);
            this.filteredList = new ArrayList();
            this.adapter = adapter;
        }

        @Override // android.widget.Filter
        protected Filter.FilterResults performFiltering(CharSequence filter) {
            this.filteredList.clear();
            Filter.FilterResults results = new Filter.FilterResults();
            if (filter == null || filter.length() == 0) {
                this.filteredList.addAll(this.originalList);
            } else {
                String filterPattern = filter.toString().toLowerCase().trim();
                for (File f : this.originalList) {
                    CharSequence name = f.getName();
                    if (name.toString().toLowerCase().contains(filterPattern)) {
                        this.filteredList.add(f);
                    }
                }
            }
            results.values = this.filteredList;
            results.count = this.filteredList.size();
            return results;
        }

        @Override // android.widget.Filter
        protected void publishResults(CharSequence constraint, Filter.FilterResults filterResults) {
            this.adapter.fileList.clear();
            this.adapter.fileList.addAll((java.util.List) filterResults.values);
            this.adapter.notifyDataSetChanged();
        }
    }
}
