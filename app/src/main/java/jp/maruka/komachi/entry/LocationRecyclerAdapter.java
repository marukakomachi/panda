package jp.maruka.komachi.entry;

import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.EntryInfo;

/**
 * 場所一覧用 RecyclerView アダプタ。
 */
public class LocationRecyclerAdapter extends EntryRecyclerAdapter<LocationRecyclerAdapter.ViewHolder> {

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView hiddenId;
        final TextView nameText;

        ViewHolder(View itemView) {
            super(itemView);
            hiddenId = itemView.findViewById(R.id.hiddenId);
            nameText = itemView.findViewById(R.id.nameText);
        }
    }

    public LocationRecyclerAdapter(List<EntryInfo> items, OnEntryLongClickListener longClickListener) {
        super(items, longClickListener);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.locationlist_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    protected void bindItem(ViewHolder holder, EntryInfo item) {
        if (item == null) {
            return;
        }
        holder.hiddenId.setText(Long.toString(item.getId()));
        holder.nameText.setText(item.getName());
    }
}
