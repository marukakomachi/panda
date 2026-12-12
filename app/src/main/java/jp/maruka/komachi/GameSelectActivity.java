package jp.maruka.komachi;

import jp.maruka.komachi.db.data.GameInfo;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.ImageView;

public class GameSelectActivity extends PandaActivity implements OnItemClickListener {

    /** グリッドビューのデータ */
    private GameInfo[] mDatas;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.game_select);

        // グリッドビュー設定
        prepareGridView();
    }

    /**
     * グリッドビュー準備
     */
    private void prepareGridView() {
        mDatas = gameDao.getGameInfoArray();
        GridView gridview = (GridView) findViewById(R.id.gameListGrid);
        gridview.setAdapter(new GameGridAdapter(this, R.layout.game_list_grid, mDatas));
        gridview.setOnItemClickListener(this);
    }

    /**
     * グリッドビューのクリック
     */
    public void onItemClick(AdapterView<?> adapterview, View view, int position, long id) {

        se_click01.start();

        GameInfo data = (GameInfo) adapterview.getItemAtPosition(position);

        // 遷移
        Intent nextIntent = new Intent(GameSelectActivity.this, data.getConditionAcitivity());
        nextIntent.putExtra(getString(R.string.key_game_kind), data.getName());
        startActivity(nextIntent);
        GameSelectActivity.this.finish();
    }

    /**
     * グリッドビュー用のフォルダ
     *
     */
    static class ViewHolder {
        ImageView gameImage;
        ImageView logoImage;
    }

    /**
     * グリッドビュー用のアダプタ
     *
     */
    public class GameGridAdapter extends ArrayAdapter<GameInfo> {
        private LayoutInflater inflater;
        private int layoutId;

        public GameGridAdapter(Context context, int layoutId, GameInfo[] objects) {
            super(context, 0, objects);
            this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            this.layoutId = layoutId;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;

            if (convertView == null) {
                convertView = inflater.inflate(layoutId, parent, false);
                holder = new ViewHolder();
                holder.gameImage = (ImageView) convertView.findViewById(R.id.gameImage);
                holder.logoImage = (ImageView) convertView.findViewById(R.id.logoImage);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }
            GameInfo data = getItem(position);
            holder.gameImage.setImageResource(data.getGameIconId());
            holder.logoImage.setImageResource(data.getLogoMiniId());
            return convertView;
        }
    }
}