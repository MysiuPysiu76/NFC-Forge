package com.mysiupysiu.shameplant.layouts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mysiupysiu.shameplant.activities.SavedTagsActivity;
import com.mysiupysiu.shameplant.activities.ScanActivity;

public class MainLayout extends LinearLayout {

    private final Context context;

    public MainLayout(Context context) {
        super(context);
        this.context = context;
        this.setUp();
    }

    private void setUp() {
        this.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this.context);
        title.setTextSize(30);
        title.setText("NFC Forge");

        Button scanButton = new Button(this.context);
        scanButton.setText("Scan NFC");
        scanButton.setTextColor(Color.WHITE);
        scanButton.setPadding(dp(20), dp(20), dp(20), dp(20));
        scanButton.setOnClickListener(view -> context.startActivity(new Intent(context, ScanActivity.class)));

        Button savedButton = new Button(this.context);
        savedButton.setText("Saved tags");
        savedButton.setTextColor(Color.WHITE);
        savedButton.setPadding(dp(20), dp(20), dp(20), dp(20));
        savedButton.setOnClickListener(view -> context.startActivity(new Intent(context, SavedTagsActivity.class)));

        addColorTransition(scanButton);
        addColorTransition(savedButton);

        this.addView(wrap(title, 100, 200, 100, 10));
        this.addView(wrap(scanButton, 100, 100, 100, 60));
        this.addView(wrap(savedButton, 100, 0, 100, 400));
    }

    private View wrap(View view, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(left, top, right, bottom);
        view.setLayoutParams(params);
        return view;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void addColorTransition(Button button) {
        int normalColor = Color.DKGRAY;
        int pressedColor = Color.rgb(85, 85, 85);

        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(40));
        background.setColor(normalColor);
        button.setBackground(background);

        button.setOnTouchListener((view, event) -> {
            int targetColor;
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                targetColor = pressedColor;
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                targetColor = normalColor;
            } else {
                return false;
            }

            ValueAnimator animator = ValueAnimator.ofArgb(background.getColor().getDefaultColor(), targetColor);
            animator.setDuration(350);
            animator.addUpdateListener(valueAnimator -> background.setColor((int) valueAnimator.getAnimatedValue()));
            animator.start();
            return false;
        });
    }
}
