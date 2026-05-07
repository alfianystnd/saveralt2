package id.icapps.savera.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.R;
import id.icapps.savera.activities.ConfigureContacts;
import id.icapps.savera.entities.Contact;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes17.dex */
public class GBContactListAdapter extends RecyclerView.Adapter<ViewHolder> {
    private ArrayList<Contact> contactList;
    private final Context mContext;

    public GBContactListAdapter(Context context) {
        this.mContext = context;
    }

    public void setContactList(List<Contact> contacts) {
        this.contactList = new ArrayList<>(contacts);
    }

    public ArrayList<Contact> getContactList() {
        return this.contactList;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        final Contact contact = this.contactList.get(position);
        holder.container.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBContactListAdapter$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GBContactListAdapter.this.m648xfbf1fd2e(contact, view);
            }
        });
        holder.container.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.GBContactListAdapter$$ExternalSyntheticLambda2
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return GBContactListAdapter.this.m650xe6e649b0(contact, view);
            }
        });
        holder.contactName.setText(contact.getName());
        holder.contactNumber.setText(contact.getNumber());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$0$id-icapps-savera-adapter-GBContactListAdapter, reason: not valid java name */
    public /* synthetic */ void m648xfbf1fd2e(Contact contact, View v) {
        ((ConfigureContacts) this.mContext).configureContact(contact);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$2$id-icapps-savera-adapter-GBContactListAdapter, reason: not valid java name */
    public /* synthetic */ boolean m650xe6e649b0(final Contact contact, View v) {
        new MaterialAlertDialogBuilder(v.getContext()).setTitle(R.string.contact_delete_confirm_title).setMessage((CharSequence) this.mContext.getString(R.string.contact_delete_confirm_description, contact.getName())).setIcon(R.drawable.ic_warning).setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBContactListAdapter$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GBContactListAdapter.this.m649x716c236f(contact, dialogInterface, i);
            }
        }).setNegativeButton(android.R.string.no, (DialogInterface.OnClickListener) null).show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$1$id-icapps-savera-adapter-GBContactListAdapter, reason: not valid java name */
    public /* synthetic */ void m649x716c236f(Contact contact, DialogInterface dialog, int whichButton) {
        ((ConfigureContacts) this.mContext).deleteContact(contact);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.contactList.size();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes17.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView contactName;
        final TextView contactNumber;
        final MaterialCardView container;

        ViewHolder(View view) {
            super(view);
            this.container = (MaterialCardView) view.findViewById(R.id.card_contact);
            this.contactName = (TextView) view.findViewById(R.id.contact_item_name);
            this.contactNumber = (TextView) view.findViewById(R.id.contact_item_phone_number);
        }
    }
}
