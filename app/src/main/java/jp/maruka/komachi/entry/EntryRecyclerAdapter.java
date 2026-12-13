package jp.maruka.komachi.entry;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import jp.maruka.komachi.db.data.EntryInfo;

/**
 * 共通エントリー一覧用 RecyclerView アダプタ。
 */
public abstract class EntryRecyclerAdapter<VH extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<VH> {

    public interface OnEntryLongClickListener {
        void onEntryLongClick(EntryInfo entry);
    }

    protected final List<EntryInfo> items;
    private final OnEntryLongClickListener longClickListener;

    protected EntryRecyclerAdapter(List<EntryInfo> items, OnEntryLongClickListener longClickListener) {
        this.items = items;
        this.longClickListener = longClickListener;
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    protected EntryInfo getItem(int position) {
        return items.get(position);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        final EntryInfo item = getItem(position);
        bindItem(holder, item);
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null && item != null) {
                longClickListener.onEntryLongClick(item);
            }
            return true;
        });
    }

    protected abstract void bindItem(VH holder, EntryInfo item);
}
