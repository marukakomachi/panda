package jp.maruka.komachi.view;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.view.util.ViewSetting;
import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ColorDialog extends Dialog {

    /** コンテキスト */
    Context context;

    /** ダイアログ全体 */
    private LinearLayout iWhole;
    /** タイトルビュー */
    private TextView iTitle;
    /** 本文 */
    private LinearLayout content;
    /** ボタンビュー */
    private Button okButton;
    private Button cancelButton;

    private boolean backPressEnable = true;

    /**
     * コンストラクタ
     *
     * @param context
     */
    public ColorDialog(Context context, String themeColor) {
        super(context, R.style.Theme_NotitleDialog);

        this.context = context;

        // レイアウトを決定
        setContentView(R.layout.dialog_color);

        // 全体を取得
        iWhole = (LinearLayout) findViewById(R.id.custom_dialog_whole);
        ViewSetting.setBackground(iWhole, ThemeColorDao.getInstance(context.getResources()).getSoftDrawableId(themeColor));

        // タイトルビューを取得
        iTitle = (TextView) findViewById(R.id.custom_dialog_title);
        ViewSetting.setBackground(iTitle, ThemeColorDao.getInstance(context.getResources()).getBackDrawableId(themeColor));
        iTitle.setVisibility(View.GONE);

        // 本文を取得
        content = (LinearLayout) findViewById(R.id.custom_dialog_content);

        // ボタンビューを取得
        okButton = (Button) findViewById(R.id.custom_dialog_ok);
        ViewSetting.setBackground(okButton, ThemeColorDao.getInstance(context.getResources()).getButtonDrawableId(themeColor));
        okButton.setVisibility(View.GONE);
        cancelButton = (Button) findViewById(R.id.custom_dialog_cancel);
        ViewSetting.setBackground(cancelButton, ThemeColorDao.getInstance(context.getResources()).getButtonDrawableId(themeColor));
        cancelButton.setVisibility(View.GONE);

        // ボタンビューにOnClickListenerを登録(デフォルト)
        okButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {

                dismiss();
            }
        });
    }

    public void setTitle(String title) {
        iTitle.setText(title);
        iTitle.setVisibility(View.VISIBLE);
    }

    public void setContent(View v) {
        content.addView(v);
    }

    public void clearContent() {
        content.removeAllViewsInLayout();
    }

    public void setOkButton(String text) {
        if (text != null) {
            okButton.setText(text);
        }
        okButton.setVisibility(View.VISIBLE);
    }

    public void setCancelButton(String text) {
        if (text != null) {
            cancelButton.setText(text);
        }
        cancelButton.setVisibility(View.VISIBLE);
    }

    public void setOkButtonListner(View.OnClickListener listner, String text) {
        setOkButton(text);
        okButton.setOnClickListener(listner);
    }

    public void setCancelButtonListner(View.OnClickListener listner, String text) {
        setCancelButton(text);
        cancelButton.setOnClickListener(listner);
    }

    public void setBackPressEnable(boolean enable) {
        backPressEnable = enable;
        setCancelable(enable);
        setCanceledOnTouchOutside(enable);
    }

    @Override
    public void onBackPressed() {
        if (backPressEnable) {
            super.onBackPressed();
        }
    }
}