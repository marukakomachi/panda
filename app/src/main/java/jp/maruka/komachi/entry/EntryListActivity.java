package jp.maruka.komachi.entry;

import java.util.List;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.EntryInfoDao;
import jp.maruka.komachi.db.access.GameInfoDao;
import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.sound.SoundEffect;
import jp.maruka.komachi.sound.SoundEffectManager;
import jp.maruka.komachi.view.ColorDialog;
import jp.maruka.komachi.view.util.WindowInsetsHelper;

public abstract class EntryListActivity extends AppCompatActivity implements OnClickListener {

    protected EntryInfoDao infoDao;
    protected GameInfoDao gameDao;
    protected String themeColor;
    protected SharedPreferences sharedPreferences;

    /** 各ボタン */
    protected LinearLayout btnAdd;
    protected TextView btnMod;
    protected TextView btnDel;

    /** 一覧用 */
    protected EntryRecyclerAdapter<?> entryListAdapter;
    protected RecyclerView entryRecyclerView;
    protected TextView emptyView;
    protected List<EntryInfo> entryList;

    /** ダイアログ */
    protected ColorDialog entryModDelDialog;
    protected ColorDialog modDialog;
    protected ColorDialog delDialog;
    protected LinearLayout dialogContent;
    protected Long selectedId = -1L;
    protected EditText nameText;

    /** 音 */
    SoundEffect se_click01;
    SoundEffect se_click02;
    SoundEffect se_select;
    SoundEffect se_error;

    /** レイアウト用 */
    protected final int FP = ViewGroup.LayoutParams.MATCH_PARENT;
    protected final int WC = ViewGroup.LayoutParams.WRAP_CONTENT;

    EntryInfo selectedEntry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // ボリュームボタン制御
        setVolumeControlStream(AudioManager.STREAM_MUSIC);

        // 設定読み込み
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        themeColor = sharedPreferences.getString(getString(R.string.config_theme_color), getString(R.string.color6));
        // 日本語、英語で落ちる暫定対処
        if (themeColor.equals("１番")) {
            themeColor = getString(R.string.color1);
        } else if (themeColor.equals("２番")) {
            themeColor = getString(R.string.color2);
        } else if (themeColor.equals("３番")) {
            themeColor = getString(R.string.color3);
        } else if (themeColor.equals("４番")) {
            themeColor = getString(R.string.color4);
        } else if (themeColor.equals("５番")) {
            themeColor = getString(R.string.color5);
        } else if (themeColor.equals("６番")) {
            themeColor = getString(R.string.color6);
        } else if (themeColor.equals("７番")) {
            themeColor = getString(R.string.color7);
        } else if (themeColor.equals("８番")) {
            themeColor = getString(R.string.color8);
        }

        super.onCreate(savedInstanceState);

        infoDao = getEntryInfoDao();
        gameDao = GameInfoDao.getInstance(getResources());

        // レイアウト読み込み
        setContentView(getContentLayoutId());
        WindowInsetsHelper.applyWindowInsets(this, true, false);

        entryRecyclerView = findViewById(R.id.entryRecyclerView);
        emptyView = findViewById(R.id.emptyView);
        if (entryRecyclerView != null) {
            entryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            entryRecyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        }

        // イメージボタン編集
        prepareButtons();

        // 音
        SoundEffectManager soundManager = SoundEffectManager.getInstance(this);
        se_select = soundManager.get(SoundEffectManager.Sound.SELECT01);
        se_click01 = soundManager.get(SoundEffectManager.Sound.CLICK01);
        se_click02 = soundManager.get(SoundEffectManager.Sound.CLICK02);
        se_error = soundManager.get(SoundEffectManager.Sound.ERROR);
    }

    EntryInfoDao getEntryInfoDao() {
        return null;
    }

    Integer getContentLayoutId() {
        return null;
    }

    /**
     * 各ボタンの設定
     */
    void prepareButtons() {

        btnAdd = findViewById(R.id.add);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(this);
        }
    }

    /**
     * アクティビティが前面に来るたびにデータを更新
     */
    @Override
    protected void onResume() {
        super.onResume();

        // リストビュー設定
        prepareMainList();
    }

    @Override
    protected void onDestroy() {
        if (entryModDelDialog != null && entryModDelDialog.isShowing()) {
            entryModDelDialog.dismiss();
        }
        if (modDialog != null && modDialog.isShowing()) {
            modDialog.dismiss();
        }
        if (delDialog != null && delDialog.isShowing()) {
            delDialog.dismiss();
        }
        super.onDestroy();
    }

    /**
     * 一覧の設定
     */
    protected void prepareMainList() {
        entryList = getEntryList();
        registerMainList();
    }

    protected void registerMainList() {
        boolean isEmpty = entryList == null || entryList.isEmpty();
        if (emptyView != null) {
            emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }
        if (entryRecyclerView != null) {
            entryRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            entryListAdapter = createRecyclerAdapter(entryList, this::onEntryLongClick);
            entryRecyclerView.setAdapter(entryListAdapter);
        }
    }

    protected List<EntryInfo> getEntryList() {
        return infoDao.list();
    }

    protected abstract EntryRecyclerAdapter<?> createRecyclerAdapter(
            List<EntryInfo> items,
            EntryRecyclerAdapter.OnEntryLongClickListener longClickListener);

    protected void onEntryLongClick(EntryInfo entry) {
        selectedEntry = entry;
        selectedId = selectedEntry.getId();

        if (entryModDelDialog != null && entryModDelDialog.isShowing()) {
            entryModDelDialog.dismiss();
        }
        // ダイアログ生成
        entryModDelDialog = new ColorDialog(EntryListActivity.this, themeColor);
        // タイトル
        entryModDelDialog.setTitle(selectedEntry.getName());
        // メニュー
        LinearLayout content = (LinearLayout) this.getLayoutInflater().inflate(R.layout.mod_del_dialog, null);

        btnMod = content.findViewById(R.id.mod);
        btnMod.setOnClickListener(this);
        btnDel = content.findViewById(R.id.del);
        btnDel.setOnClickListener(this);

        entryModDelDialog.setContent(content);
        entryModDelDialog.show();
    }

    /**
     * クリックリスナ
     */
    @Override
    public void onClick(View v) {

        se_click01.start();

        if (v.equals(btnAdd)) {
            // 追加
            selectedId = -1L;
            openEntryModDialog();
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

    /**
     * 編集ダイアログ
     */
    void openEntryModDialog() {
        // ダイアログ生成
        modDialog = new ColorDialog(this, themeColor);
        dialogContent = createModDialogContents();
        modDialog.setContent(dialogContent);
        modDialog.setTitle(getString(selectedId >= 0 ? R.string.alert_item_modify : R.string.alert_title_add));
        modDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                commitEntry();
                modDialog.dismiss();
            }
        }, null);
        modDialog.setCancelButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                modDialog.cancel();
            }
        }, null);
        modDialog.show();
    }

    LinearLayout createModDialogContents() {
        LinearLayout ret = (LinearLayout) this.getLayoutInflater().inflate(R.layout.entrylist_dialog, null);
        // 名前
        nameText = ret.findViewById(R.id.name);
        if (selectedId >= 0) {
            EntryInfo info = infoDao.load(selectedId);
            nameText.setText(info.getName());
        }
        return ret;
    }

    /**
     * エントリのコミット(追加、更新)
     */
    void commitEntry() {

        // 入力情報を収集
        EntryInfo entryInfo = collectEntryInfo();

        // 名前が入力されているか確認
        if (inputCheckOk(entryInfo)) {
            // DBに登録
            EntryInfo result = infoDao.save(entryInfo);
            if (result != null && result.getName().equals(entryInfo.getName())) {
                // リスト更新
                se_select.start();
                prepareMainList();
                // トーストの表示
                String message = selectedId >= 0 ? getString(R.string.toast_modify_complete)
                        : getString(R.string.toast_add_complete);
                Toast toast = Toast.makeText(getApplicationContext(), result.getName() + message, Toast.LENGTH_SHORT);
                toast.show();

            } else {
                se_error.start();
                // アラート表示
                new AlertDialog.Builder(this).setTitle(R.string.alert_commit_error)
                        .setMessage(R.string.alert_db_error)
                        .setNeutralButton("OK", null)
                        .show();
            }

        } else {
            se_error.start();
            // アラート表示
            new AlertDialog.Builder(this).setTitle(R.string.alert_title_input_error)
                    .setMessage(R.string.alert_check_error)
                    .setNeutralButton("OK", null)
                    .show();
        }
    }

    /**
     * 入力チェック
     *
     * @return
     */
    private boolean inputCheckOk(EntryInfo entryInfo) {
        return entryInfo.getName() != null && !entryInfo.getName().equals("");
    }

    /**
     * 入力情報を収集
     *
     * @return
     */
    abstract EntryInfo collectEntryInfo();

    /**
     * 削除ダイアログの表示
     */
    protected void openEntryDelDialog() {
        // ダイアログ生成
        delDialog = new ColorDialog(this, themeColor);

        delDialog.setTitle(getString(R.string.alert_title_delete_confirm));
        delDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click01.start();
                delEntry();
                delDialog.dismiss();
            }
        }, null);
        delDialog.setCancelButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                delDialog.cancel();
            }
        }, null);
        delDialog.show();
    }

    /**
     * データ削除 確定
     */
    protected void delEntry() {

        // 対象を削除
        EntryInfo target = infoDao.load(selectedId);
        if (target != null && target.getId() != -1) {
            // DBから削除
            infoDao.delete(target);
            // リストの更新
            prepareMainList();
            // メッセージ表示
            Toast toast = Toast.makeText(getApplicationContext()
                    , target.getName() + getString(R.string.toast_delete_complete)
                    , Toast.LENGTH_SHORT);
            toast.show();
        }
        setResult(RESULT_OK);
    }
}
