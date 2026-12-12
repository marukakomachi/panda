package jp.maruka.komachi;

import jp.maruka.komachi.db.SqlHelper;
import jp.maruka.komachi.db.data.GameInfo;
import jp.maruka.komachi.db.data.HistoryInfo;
import jp.maruka.komachi.entry.HistoryListActivity;
import jp.maruka.komachi.game.data.MatchInfo;
import jp.maruka.komachi.view.ColorDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.LinearLayout;
import android.widget.TextView;

public class GameMenuActivity extends PandaActivity implements OnClickListener {

    /** 各フィールド */
    LinearLayout btnNewGame;
    LinearLayout btnResumeGame;
    LinearLayout btnHistory;

    /** Resume Data */
    HistoryInfo latestHistory;

    /** 確認ダイアログ */
    ColorDialog confirmDialog;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.game_menu);

        // 各ボタン設定
        prepareFields();
    }

    /**
     * 各フィールドの設定
     */
    private void prepareFields() {

        btnNewGame = (LinearLayout) findViewById(R.id.new_game);
        btnNewGame.setOnClickListener(this);

        btnResumeGame = (LinearLayout) findViewById(R.id.resume_game);
        btnResumeGame.setOnClickListener(this);

        btnHistory = (LinearLayout) findViewById(R.id.history);
        btnHistory.setOnClickListener(this);
    }

    /**
     * ボタンの活性非活性切り替え
     */
    private void switchAbleDisableButton() {

        // Resume Dataの確認
        if (!resumeDataExists()) {
            btnResumeGame.setVisibility(View.GONE);
        } else {
            btnResumeGame.setVisibility(View.VISIBLE);
        }
    }

    private boolean resumeDataExists() {
        latestHistory = historyDao.loadLatest();
        return latestHistory != null && latestHistory.getResult().equals(HistoryInfo.RESULT_NOT_YET);
    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {

        se_click01.start();

        if (v.equals(btnNewGame)) {
            if (resumeDataExists()) {
                // 確認ダイアログ生成
                confirmDialog = new ColorDialog(this, themeColor);
                confirmDialog.setTitle(getString(R.string.msg_delete_resume_game));
                confirmDialog.setOkButtonListner(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        se_click01.start();
                        historyDao.delete(latestHistory);
                        confirmDialog.dismiss();
                        goGameSelect();
                    }
                }, null);
                confirmDialog.setCancelButtonListner(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        se_click02.start();
                        confirmDialog.cancel();
                    }
                }, null);
                confirmDialog.show();
            } else {
                goGameSelect();
            }
        } else if (v.equals(btnResumeGame)) {
            resumeGame();
        } else if (v.equals(btnHistory)) {
            goHistory();
        }
    }

    private void goGameSelect() {
        Intent nextIntent = new Intent(this, GameSelectActivity.class);
        startActivity(nextIntent);
    }

    private void goHistory() {
        Intent nextIntent = new Intent(this, HistoryListActivity.class);
        startActivity(nextIntent);
    }

    /**
     * ゲームを再開する
     */
    private void resumeGame() {
        MatchInfo matchInfo = (MatchInfo) SqlHelper.deserializeObject(latestHistory.getState());

        if (matchInfo == null || matchInfo.getGameKind() == null) {
            ColorDialog dialog = new ColorDialog(this, themeColor);
            dialog.setTitle(getString(R.string.error));
            TextView content = new TextView(this);
            content.setText(getString(R.string.alert_history_resume_error));
            dialog.setContent(content);
            dialog.setOkButtonListner(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    historyDao.delete(latestHistory);
                    GameMenuActivity.this.finish();
                }
            }, getString(R.string.ok));
            dialog.show();
            return;
        }

        GameInfo resumeTarget = null;
        for (GameInfo game : gameDao.getGameInfoArray()) {
            if (matchInfo.getGameKind().equals(game.getName())) {
                resumeTarget = game;
                break;
            }
        }

        if (resumeTarget != null) {
            Intent nextIntent = new Intent(this, resumeTarget.getGameActivity());
            nextIntent.putExtra(getString(R.string.key_from_main), "true");
            startActivity(nextIntent);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        switchAbleDisableButton();
    }
}