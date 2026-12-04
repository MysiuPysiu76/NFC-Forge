package com.mysiupysiu.shameplant.layouts;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NFCErrorLayout extends LinearLayout {

    public NFCErrorLayout(Context context, String error) {
        super(context);
        setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(context);
        title.setTextSize(30);
        title.setTextColor(Color.rgb(35, 40, 50));
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setText("NFC Forge");

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(context, 24), dp(context, 24), dp(context, 24), dp(context, 24));
        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dp(context, 20));
        cardBackground.setStroke(dp(context, 1), Color.rgb(238, 220, 220));
        card.setBackground(cardBackground);

        TextView info = new TextView(context);
        info.setTextSize(20);
        info.setTextColor(Color.rgb(45, 50, 60));
        info.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        info.setText("NFC is unavailable");
        info.setGravity(Gravity.CENTER);

        TextView err = new TextView(context);
        err.setTextColor(Color.rgb(100, 105, 115));
        err.setTextSize(16);
        err.setText(error);
        err.setGravity(Gravity.CENTER);
        err.setLineSpacing(dp(context, 2), 1f);

        addView(wrap(title, 85, 170, 85, 50));
        card.addView(info, wrap(context, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 10, 0, 8));
        card.addView(err, wrap(context, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 0));
        addView(wrap(card, 100, 80, 100, 100));
    }

    private static LinearLayout.LayoutParams wrap(Context context, int width, int height, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.setMargins(dp(context, left), dp(context, top), dp(context, right), dp(context, bottom));
        return params;
    }

    private View wrap(View view, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(left, top, right, bottom);
        view.setLayoutParams(params);
        return view;
    }

    private static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
