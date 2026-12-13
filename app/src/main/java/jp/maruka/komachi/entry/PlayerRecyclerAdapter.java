package jp.maruka.komachi.entry;

import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.db.data.PlayerInfo;

/**
 * プレイヤー一覧用 RecyclerView アダプタ。
 */
public class PlayerRecyclerAdapter extends EntryRecyclerAdapter<PlayerRecyclerAdapter.ViewHolder> {

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView hiddenUid;
        final ImageView face;
        final TextView nameText;

        ViewHolder(View itemView) {
            super(itemView);
            hiddenUid = itemView.findViewById(R.id.hiddenUid);
            face = itemView.findViewById(R.id.face);
            nameText = itemView.findViewById(R.id.nameText);
        }
    }

    public PlayerRecyclerAdapter(List<EntryInfo> items, OnEntryLongClickListener longClickListener) {
        super(items, longClickListener);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.playerlist_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    protected void bindItem(ViewHolder holder, EntryInfo item) {
        if (item == null) {
            return;
        }
        holder.hiddenUid.setText(Long.toString(item.getId()));
        holder.face.setImageResource(FaceIcon.getFaceType(((PlayerInfo) item).getFaceType()).getMiniId());
        holder.nameText.setText(item.getName());
    }
}
