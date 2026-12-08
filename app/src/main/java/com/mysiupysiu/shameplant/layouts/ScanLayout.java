package com.mysiupysiu.shameplant.layouts;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class ScanLayout extends LinearLayout {

    private final Context context;
    private TextView statusView;
    private TextView resultView;
    private OnScanAgainListener onScanAgainListener;
    private OnSaveTagListener onSaveTagListener;
    private Button saveButton;

    public interface OnScanAgainListener {
        void onScanAgain();
    }

    public interface OnSaveTagListener {
        void onSaveTag(String id, String data);
    }

    public ScanLayout(Context context) {
        super(context);
        this.context = context;
        setUp();
    }

    private void setUp() {
        setOrientation(LinearLayout.VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setPadding(dp(24), dp(48), dp(24), dp(24));

        TextView title = new TextView(context);
        title.setText("Scan NFC");
        title.setTextSize(30);
        title.setTextColor(Color.BLACK);
        addView(title, wrap(title, 0, 0, 0, 24));

        statusView = new TextView(context);
        statusView.setTextSize(20);
        statusView.setTextColor(Color.DKGRAY);
        addView(statusView, wrap(statusView, 0, 0, 0, 12));

        TextView instruction = new TextView(context);
        instruction.setText("Hold an NFC tag near the back of your phone and wait for it to be scanned.");
        instruction.setTextSize(16);
        instruction.setTextColor(Color.GRAY);
        addView(instruction, wrap(instruction, 0, 0, 0, 24));

        resultView = new TextView(context);
        resultView.setTextSize(16);
        resultView.setTextColor(Color.DKGRAY);
        ScrollView resultScroll = new ScrollView(context);
        resultScroll.addView(resultView);
        LinearLayout.LayoutParams resultParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        resultParams.setMargins(0, 0, 0, dp(16));
        addView(resultScroll, resultParams);

        saveButton = new Button(context);
        saveButton.setText("Save tag");
        styleButton(saveButton);
        saveButton.setEnabled(false);
        saveButton.setOnClickListener(view -> {
            if (onSaveTagListener != null && currentId != null) {
                onSaveTagListener.onSaveTag(currentId, currentData);
            }
        });
        addView(saveButton, wrap(saveButton, 0, 0, 0, 12));

        Button scanAgainButton = new Button(context);
        scanAgainButton.setText("Scan next");
        styleButton(scanAgainButton);
        scanAgainButton.setOnClickListener(view -> {
            if (onScanAgainListener != null) {
                onScanAgainListener.onScanAgain();
            }
        });
        addView(scanAgainButton, wrap(scanAgainButton, 0, 0, 0, 12));

        Button backButton = new Button(context);
        backButton.setText("Back");
        styleButton(backButton);
        backButton.setOnClickListener(view -> {
            if (context instanceof Activity) {
                ((Activity) context).finish();
            }
        });
        addView(backButton, wrap(backButton, 0, 0, 0, 0));

        showWaitingState();
    }

    public void setOnScanAgainListener(OnScanAgainListener listener) {
        onScanAgainListener = listener;
    }

    public void setOnSaveTagListener(OnSaveTagListener listener) {
        onSaveTagListener = listener;
    }

    public void showWaitingState() {
        statusView.setText("Waiting for an NFC tag…");
        resultView.setText("");
        currentId = null;
        currentData = null;
        saveButton.setEnabled(false);
        saveButton.setText("Save tag");
    }

    public void showNoTagDetected() {
        statusView.setText("No NFC tag detected yet");
        resultView.setText("This tag may use a frequency or technology the phone does not support. Keep it close to the back of the phone and try again.");
    }

    private String currentId;
    private String currentData;

    public void showTagResult(String id, String data) {
        statusView.setText("NFC tag read");
        currentId = id;
        currentData = data;
        resultView.setText("ID: " + id + "\n\n" + data);
        saveButton.setEnabled(true);
    }

    public void showSavedState() {
        statusView.setText("Tag saved");
        saveButton.setText("Saved");
        saveButton.setEnabled(false);
    }

    private void styleButton(Button button) {
        button.setTextColor(Color.WHITE);
        button.setPadding(dp(20), dp(14), dp(20), dp(14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.DKGRAY);
        background.setCornerRadius(dp(32));
        button.setBackground(background);
    }

    private LinearLayout.LayoutParams wrap(TextView view, int left, int top, int right, int bottom) {
        return wrap((android.view.View) view, left, top, right, bottom);
    }

    private LinearLayout.LayoutParams wrap(Button view, int left, int top, int right, int bottom) {
        return wrap((android.view.View) view, left, top, right, bottom);
    }

    private LinearLayout.LayoutParams wrap(android.view.View view, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        view.setLayoutParams(params);
        return params;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
