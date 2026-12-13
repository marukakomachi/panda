package jp.maruka.komachi.entry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.SingleLineTransformationMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import jp.maruka.komachi.R;
import jp.maruka.komachi.db.SqlHelper;
import jp.maruka.komachi.db.access.EntryInfoDao;
import jp.maruka.komachi.db.access.GameInfoDao;
import jp.maruka.komachi.db.access.HistoryInfoDao;
import jp.maruka.komachi.db.access.LocationInfoDao;
import jp.maruka.komachi.db.access.PlayerInfoDao;
import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.GameInfo;
import jp.maruka.komachi.db.data.HistoryInfo;
import jp.maruka.komachi.db.data.PlayerInfo;
import jp.maruka.komachi.game.data.JapanInfo;
import jp.maruka.komachi.game.data.MatchInfo;
import jp.maruka.komachi.view.ColorDialog;
import jp.maruka.komachi.view.util.ViewSetting;

public class HistoryListActivity extends EntryListActivity implements OnItemClickListener {

    private GameInfoDao gameDao;
    private PlayerInfoDao playerDao;
    private HistoryInfoDao historyDao;

    private static final String TARGET_GAME = "game";
    private static final String TARGET_NAME = "name";

    private ColorDialog filterDialog;
    private String targetText;
    private Long playerIdFilter;
    private String gameNameFilter;

    private LinearLayout btnNameFilter;
    private TextView textNameFilter;
    private LinearLayout btnGameFilter;
    private TextView textGameFilter;

    private static final int PLAYER_MAX = 6;
    private static final int INDEX_A = 0;
    private static final int INDEX_B = 1;

    /** Viewのサイズ */
    private int dataHeight;
    private int dataMargin;

    /** テーブルのプレイヤーリストにあるID */
    private List<Long> playerIdListOnTable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // フィルターのリスト用Daoの準備
        gameDao = GameInfoDao.getInstance(getResources());
        playerDao = new PlayerInfoDao(this);
        historyDao = new HistoryInfoDao(HistoryListActivity.this);

        // 不要データのチェック・削除
        checkInvalidData();

        // サイズの取得
        dataHeight = ViewSetting.getPixcelFromDip(this, 20);
        dataMargin = ViewSetting.getPixcelFromDip(this, 5);

        super.onCreate(savedInstanceState);
    }

    @Override
    void prepareButtons() {

        btnNameFilter = findViewById(R.id.nameFilter);
        btnNameFilter.setOnClickListener(this);
        textNameFilter = findViewById(R.id.nameFilterText);
        playerIdFilter = -1L;

        btnGameFilter = findViewById(R.id.gameFilter);
        btnGameFilter.setOnClickListener(this);
        textGameFilter = findViewById(R.id.gameFilterText);
        gameNameFilter = getString(R.string.nofilter);
    }

    @Override
    protected void onDestroy() {
        if (filterDialog != null && filterDialog.isShowing()) {
            filterDialog.dismiss();
        }
        super.onDestroy();
    }

    @Override
    public void onClick(View v) {

        se_click01.start();

        if (v.equals(btnNameFilter)) {
            // プレイヤー選択
            targetText = TARGET_NAME;
            openFilterDialog();
        } else if (v.equals(btnGameFilter)) {
            // ゲーム種別選択
            targetText = TARGET_GAME;
            openFilterDialog();
        } else if (v.equals(btnMod)) {
            // 修正
            entryModDelDialog.dismiss();
            openEntryModDialog();
        } else if (v.equals(btnDel)) {
            // 削除
            entryModDelDialog.dismiss();
            openEntryDelDialog();
        }
    }

    @Override
    EntryInfoDao getEntryInfoDao() {
        return historyDao;
    }

    @Override
    Integer getContentLayoutId() {
        return R.layout.historylist;
    }

    /**
     * 履歴データに含まれるプレイヤーＩＤをチェック<BR>
     * プレイヤーが一人も存在しない履歴データは消去する
     */
    private void checkInvalidData() {
        // テーブル情報の取得
        playerIdListOnTable = new ArrayList<Long>();
        for (EntryInfo player : playerDao.list()) {
            playerIdListOnTable.add(player.getId());
        }

        for (EntryInfo history : historyDao.list()) {
            if (playerExistsInHistory((HistoryInfo) history)) {
                continue;
            }
            // プレイヤーが存在しないデータは消す
            historyDao.delete(history);
        }
    }

    /**
     * プレイヤーの存在チェック
     */
    private boolean playerExistsInHistory(HistoryInfo history) {
        boolean ret = false;
        if (history.getGame().equals(getString(R.string.game_japan))) {
            JapanInfo japanInfo = (JapanInfo) SqlHelper.deserializeObject(history.getState());
            for (int i = 0; i < japanInfo.getPlayerCount(); i++) {
                if (playerIdListOnTable.contains(japanInfo.getPlayerInfo(i).getId())) {
                    ret = true;
                    break;
                }
            }
        } else {
            ret = playerIdListOnTable.contains(((HistoryInfo) history).getPlayerId_A())
                    || playerIdListOnTable.contains(((HistoryInfo) history).getPlayerId_B());
        }
        return ret;
    }

    private List<EntryInfo> getAllEntryList() {

        List<EntryInfo> retList = new ArrayList<EntryInfo>();
        List<EntryInfo> tmpList = super.getEntryList();

        HistoryInfo latestHistory = ((HistoryInfoDao) infoDao).loadLatest();
        if (tmpList != null && tmpList.size() > 0) {
            for (EntryInfo entry : tmpList) {
                if (!((HistoryInfo) entry).getResult().equals(HistoryInfo.RESULT_NOT_YET)) {
                    retList.add(entry);
                } else {
                    // ゴミは消す
                    if (!entry.getId().equals(latestHistory.getId())) {
                        infoDao.delete(entry);
                    }
                }
            }
        }
        return retList;
    }

    @Override
    protected List<EntryInfo> getEntryList() {

        List<EntryInfo> retList = new ArrayList<EntryInfo>();
        for (EntryInfo entry : getAllEntryList()) {
            if (playerFilter(entry) && gameFilter(entry)) {
                retList.add(entry);
            }
        }

        return retList;
    }

    @Override
    protected EntryRecyclerAdapter<?> createRecyclerAdapter(
            List<EntryInfo> items,
            EntryRecyclerAdapter.OnEntryLongClickListener longClickListener) {
        return new HistoryRecyclerAdapter(this, items, longClickListener);
    }

    @Override
    LinearLayout createModDialogContents() {
        // 履歴情報は編集不可
        return null;
    }

    @Override
    protected void onEntryLongClick(EntryInfo entry) {
        super.onEntryLongClick(entry);
        btnMod.setText(getString(R.string.alert_item_detail));
    }

    @Override
    void openEntryModDialog() {
        // ヒストリーではMODではなく詳細を出す
        showGameDetail();
    }

    /**
     * ゲーム詳細の表示
     */
    private void showGameDetail() {

        GameInfo selectedGame = gameDao.getGameInfo(((HistoryInfo) selectedEntry).getGame());
        MatchInfo selectedMatchInfo = (MatchInfo) SqlHelper.deserializeObject(((HistoryInfo) selectedEntry).getState());

        // 遷移
        Intent nextIntent = new Intent(HistoryListActivity.this, selectedGame.getGameActivity());
        nextIntent.putExtra(getString(R.string.key_game_condition), selectedMatchInfo);
        nextIntent.putExtra(getString(R.string.key_from_history), true);
        startActivity(nextIntent);
    }

    @Override
    EntryInfo collectEntryInfo() {
        // 履歴情報は編集不可
        return null;
    }

    /**
     * フィルターダイアログ
     */
    void openFilterDialog() {
        filterDialog = new ColorDialog(this, themeColor);
        filterDialog.setTitle(targetText.equals(TARGET_NAME) ? getString(R.string.filterName)
                : targetText.equals(TARGET_GAME) ? getString(R.string.filterGame) : "");
        filterDialog.setCancelButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                filterDialog.dismiss();
            }
        }, getString(R.string.cancel));

        ListView filterListView = getFilterListView();

        filterListView.setOnItemClickListener(this);
        filterListView.setLayoutParams(new LayoutParams(ViewSetting.getPixcelFromDip(this, 250), ViewSetting.getPixcelFromDip(this, 140)));
        filterListView.setCacheColorHint(0x00000000);

        filterDialog.setContent(filterListView);
        filterDialog.show();
    }

    private ListView getFilterListView() {
        ListView ret = new ListView(this);

        List<EntryInfo> filterList = new ArrayList<EntryInfo>();
        ArrayAdapter<EntryInfo> filterListAdapter = null;

        if (targetText.equals(TARGET_NAME)) {
            // 表示中の履歴からプレイヤーIDユニークを作って
            Set<Long> playerIdSet = new HashSet<Long>();
            for (EntryInfo entry : entryList) {
                if (((HistoryInfo) entry).getGame().equals(getString(R.string.game_japan))) {
                    JapanInfo japanInfo = (JapanInfo) SqlHelper.deserializeObject(((HistoryInfo) entry).getState());
                    for (int i = 0; i < japanInfo.getPlayerCount(); i++) {
                        playerIdSet.add(japanInfo.getPlayerInfo(i).getId());
                    }
                } else {
                    playerIdSet.add(((HistoryInfo) entry).getPlayerId_A());
                    playerIdSet.add(((HistoryInfo) entry).getPlayerId_B());
                }
            }

            // 全体から一致するものをEntryListAdapterに渡す
            EntryInfo noFilter = new PlayerInfo(); // Filterなしはid=-1Lとする
            noFilter.setName(getString(R.string.nofilter));
            filterList.add(noFilter);
            for (EntryInfo entry : playerDao.list()) {
                if (playerIdSet.contains(entry.getId())) {
                    filterList.add(entry);
                }
            }

        } else if (targetText.equals(TARGET_GAME)) {
            // 表示中の履歴からゲーム名ユニークを作って
            Set<String> gameNameSet = new HashSet<String>();
            for (EntryInfo entry : entryList) {
                gameNameSet.add(((HistoryInfo) entry).getGame());
            }

            // 全体から一致するものをEntryListAdapterに渡す
            EntryInfo noFilter = new GameInfo();
            noFilter.setName(getString(R.string.nofilter));
            filterList.add(noFilter);
            for (EntryInfo entry : gameDao.getGameInfoArray()) {
                if (gameNameSet.contains(entry.getName())) {
                    filterList.add(entry);
                }
            }
        }

        filterListAdapter = new EntryListAdapter(this, filterList);
        ret.setAdapter(filterListAdapter);

        return ret;
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        ListView listView = (ListView) parent;
        EntryInfo info = (EntryInfo) listView.getItemAtPosition(position);

        se_select.start();

        if (targetText.equals(TARGET_NAME)) {
            playerIdFilter = info.getId();
            textNameFilter.setText(info.getName());
        } else if (targetText.equals(TARGET_GAME)) {
            gameNameFilter = info.getName();
            textGameFilter.setText(info.getName());
        }
        prepareMainList();
        filterDialog.dismiss();
    }

    /**
     * プレイヤー条件での表示有無<BR>
     * フィルターに当てはまるものを表示する。
     *
     * @param entry
     * @return
     */
    private boolean playerFilter(EntryInfo entry) {
        boolean ret = false;

        if (playerIdFilter.equals(-1L)) {
            ret = true;
        } else if (((HistoryInfo) entry).getGame().equals(getString(R.string.game_japan))) {
            JapanInfo japanInfo = (JapanInfo) SqlHelper.deserializeObject(((HistoryInfo) entry).getState());
            for (int i = 0; i < japanInfo.getPlayerCount(); i++) {
                if (playerIdFilter.equals(japanInfo.getPlayerInfo(i).getId())) {
                    ret = true;
                    break;
                }
            }
        } else {
            ret = ((HistoryInfo) entry).getPlayerId_A().equals(playerIdFilter)
                    || ((HistoryInfo) entry).getPlayerId_B().equals(playerIdFilter);
        }
        return ret;
    }

    /**
     * ゲーム種別条件での表示有無<BR>
     * フィルターに当てはまるものを表示する。
     *
     * @param entry
     * @return
     */
    private boolean gameFilter(EntryInfo entry) {
        return gameNameFilter.equals(getString(R.string.nofilter)) ? true
                : ((HistoryInfo) entry).getGame().equals(gameNameFilter);
    }

    /**
     * 履歴リスト用 RecyclerView アダプタ
     */
    public class HistoryRecyclerAdapter extends EntryRecyclerAdapter<HistoryRecyclerAdapter.HistoryViewHolder> {

        private final Context context;
        private final GameInfoDao gidao;
        private final PlayerInfoDao pidao;
        private final LocationInfoDao lidao;

        class HistoryViewHolder extends RecyclerView.ViewHolder {
            final TextView id;
            final ImageView gameIcon;
            final TextView textKind;
            final TextView textEndTime;
            final TextView textLocation;
            final LinearLayout resultField;

            HistoryViewHolder(View itemView) {
                super(itemView);
                id = itemView.findViewById(R.id.hiddenId);
                gameIcon = itemView.findViewById(R.id.gameIcon);
                textKind = itemView.findViewById(R.id.kindText);
                textEndTime = itemView.findViewById(R.id.endText);
                textLocation = itemView.findViewById(R.id.locationText);
                resultField = itemView.findViewById(R.id.resultField);
            }
        }

        public HistoryRecyclerAdapter(
                Context context,
                List<EntryInfo> objects,
                OnEntryLongClickListener longClickListener) {
            super(objects, longClickListener);
            this.context = context.getApplicationContext();
            gidao = GameInfoDao.getInstance(this.context.getResources());
            pidao = new PlayerInfoDao(this.context);
            lidao = new LocationInfoDao(this.context);
        }

        @NonNull
        @Override
        public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.historylist_row_multi, parent, false);
            return new HistoryViewHolder(view);
        }

        @Override
        protected void bindItem(HistoryViewHolder holder, EntryInfo item) {
            if (item == null) {
                return;
            }
            // ID
            holder.id.setText(Long.toString(item.getId()));
            // アイコン
            holder.gameIcon.setImageResource(gidao.getGameInfo(((HistoryInfo) item).getGame()).getGameIconId());
            // 種別
            holder.textKind.setText(((HistoryInfo) item).getGame());
            // 終了時刻
            holder.textEndTime.setText(((HistoryInfo) item).getEnd());
            // 場所
            String locationName;
            if (((HistoryInfo) item).getLocationId().equals(-1L)) {
                locationName = "-";
            } else {
                locationName = lidao.load(((HistoryInfo) item).getLocationId()).getName();
            }
            holder.textLocation.setText(locationName);

            // ゲーム結果
            holder.resultField.removeAllViews();
            if (((HistoryInfo) item).getGame().equals(getString(R.string.game_japan))) {

                // 5-9様のために特別
                JapanInfo japanInfo = (JapanInfo) SqlHelper.deserializeObject(((HistoryInfo) item).getState());

                LinearLayout[] scoreLines = new LinearLayout[2];
                for (int i = 0; i < scoreLines.length; i++) {
                    scoreLines[i] = new LinearLayout(context);
                    scoreLines[i].setOrientation(LinearLayout.HORIZONTAL);
                    scoreLines[i].setLayoutParams(new LayoutParams(FP, dataHeight * 2));
                }

                for (int i = 0; i < PLAYER_MAX; i++) {

                    LinearLayout personScore = new LinearLayout(context);
                    personScore.setOrientation(LinearLayout.VERTICAL);
                    personScore.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

                    if (i < japanInfo.getPlayerCount()) {
                        TextView name = new TextView(context);
                        name.setText(pidao.load(japanInfo.getPlayerInfo(i).getId()).getName());
                        name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                        name.setTextColor(Color.BLACK);
                        name.setGravity(Gravity.CENTER);
                        name.setEllipsize(TextUtils.TruncateAt.END);
                        name.setHorizontallyScrolling(true);
                        name.setTransformationMethod(SingleLineTransformationMethod.getInstance());
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(FP, dataHeight);
                        lp.setMargins(0, 0, dataMargin, 0);
                        name.setLayoutParams(lp);

                        TextView score = new TextView(context);
                        score.setText(japanInfo.getTotalScoreString(i, japanInfo.getRackIndex()));
                        score.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                        score.setTextColor(Color.BLACK);
                        score.setGravity(Gravity.CENTER);
                        score.setEllipsize(TextUtils.TruncateAt.END);
                        score.setHorizontallyScrolling(true);
                        score.setTransformationMethod(SingleLineTransformationMethod.getInstance());
                        score.setLayoutParams(new LinearLayout.LayoutParams(FP, dataHeight));

                        personScore.addView(name);
                        personScore.addView(score);
                    }

                    scoreLines[i < 3 ? 0 : 1].addView(personScore);
                }

                holder.resultField.addView(scoreLines[0]);
                if (japanInfo.getPlayerCount() > 3) { // 3人以上は２行
                    holder.resultField.addView(scoreLines[1]);
                }

            } else {
                // 5-9以外

                LinearLayout scoreLine = new LinearLayout(context);
                scoreLine.setOrientation(LinearLayout.HORIZONTAL);
                scoreLine.setLayoutParams(new LayoutParams(FP, dataHeight));

                TextView[] names = new TextView[2];
                TextView[] scores = new TextView[2];

                for (int i = 0; i < 2; i++) {

                    names[i] = new TextView(context);
                    names[i].setText(pidao.load(i == INDEX_A ? ((HistoryInfo) item).getPlayerId_A() : ((HistoryInfo) item).getPlayerId_B()).getName());
                    names[i].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                    names[i].setTextColor(Color.BLACK);
                    names[i].setGravity(i == INDEX_A ? Gravity.RIGHT | Gravity.CENTER_VERTICAL : Gravity.LEFT | Gravity.CENTER_VERTICAL);
                    names[i].setEllipsize(TextUtils.TruncateAt.END);
                    names[i].setHorizontallyScrolling(true);
                    names[i].setTransformationMethod(SingleLineTransformationMethod.getInstance());
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, FP, 4);
                    lp.setMargins(0, 0, 0, 0);
                    names[i].setLayoutParams(lp);

                    scores[i] = new TextView(context);
                    scores[i].setText(i == INDEX_A ? String.valueOf(((HistoryInfo) item).getPoint_A()) : String.valueOf(((HistoryInfo) item).getPoint_B()));
                    scores[i].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                    scores[i].setTextColor(
                            ((HistoryInfo) item).getResult().equals(HistoryInfo.RESULT_A_WON) && i == INDEX_A ? Color.RED
                                    : ((HistoryInfo) item).getResult().equals(HistoryInfo.RESULT_B_WON) && i == INDEX_B ? Color.RED
                                            : Color.BLACK);
                    scores[i].setGravity(Gravity.CENTER | Gravity.CENTER_VERTICAL);
                    scores[i].setLayoutParams(new LinearLayout.LayoutParams(0, FP, 2));
                }

                TextView hyphen = new TextView(context);
                hyphen.setText(context.getString(R.string.minus));
                hyphen.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                hyphen.setGravity(Gravity.CENTER | Gravity.CENTER_VERTICAL);
                hyphen.setTextColor(Color.BLACK);
                hyphen.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

                scoreLine.addView(names[INDEX_A]);
                scoreLine.addView(scores[INDEX_A]);

                scoreLine.addView(hyphen);
                scoreLine.addView(scores[INDEX_B]);
                scoreLine.addView(names[INDEX_B]);

                if (((HistoryInfo) item).getGame().equals(getString(R.string.game_bowlliard))) {
                    hyphen.setVisibility(View.GONE);
                    names[INDEX_B].setVisibility(View.GONE);
                    scores[INDEX_B].setVisibility(View.INVISIBLE);
                }

                holder.resultField.addView(scoreLine);
            }
        }
    }
}
