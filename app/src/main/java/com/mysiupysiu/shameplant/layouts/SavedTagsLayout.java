package com.mysiupysiu.shameplant.layouts;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.mysiupysiu.shameplant.store.SavedTagStore;

public class SavedTagsLayout extends LinearLayout {

    private final Context context;

    public SavedTagsLayout(Context context) {
        super(context);
        this.context = context;
        setUp();
    }

    private void setUp() {
        setOrientation(LinearLayout.VERTICAL);
        setPadding(dp(24), dp(40), dp(24), dp(24));

        TextView title = new TextView(context);
        title.setText("Saved tags");
        title.setTextSize(30);
        title.setTextColor(Color.BLACK);
        addView(title, params(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 8));

        TextView subtitle = new TextView(context);
        subtitle.setText("Stored on this device");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.GRAY);
        addView(subtitle, params(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 20));

        ScrollView scrollView = new ScrollView(context);
        LinearLayout items = new LinearLayout(context);
        items.setOrientation(LinearLayout.VERTICAL);

        for (SavedTagStore.SavedTag tag : SavedTagStore.getAll(context)) {
            items.addView(createTagCard(tag, items), params(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));
        }
        showEmptyMessageIfNeeded(items);

        scrollView.addView(items);
        addView(scrollView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button backButton = new Button(context);
        backButton.setText("Back");
        backButton.setTextColor(Color.WHITE);
        backButton.setPadding(dp(20), dp(14), dp(20), dp(14));
        GradientDrawable buttonBackground = new GradientDrawable();
        buttonBackground.setColor(Color.DKGRAY);
        buttonBackground.setCornerRadius(dp(32));
        backButton.setBackground(buttonBackground);
        backButton.setOnClickListener(view -> {
            if (context instanceof Activity) {
                ((Activity) context).finish();
            }
        });
        addView(backButton, params(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 16, 0, 0));
    }

    private View createTagCard(SavedTagStore.SavedTag tag, LinearLayout items) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dp(16));
        cardBackground.setStroke(dp(1), Color.LTGRAY);
        card.setBackground(cardBackground);

        TextView id = new TextView(context);
        id.setText("ID: " + tag.id);
        id.setTextSize(16);
        id.setTextColor(Color.DKGRAY);
        id.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        card.addView(id, params(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 8));

        TextView data = new TextView(context);
        data.setText(tag.data);
        data.setTextSize(15);
        data.setTextColor(Color.GRAY);
        card.addView(data, params(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 0));

        Button deleteButton = new Button(context);
        deleteButton.setText("Delete");
        deleteButton.setTextColor(Color.WHITE);
        GradientDrawable deleteButtonBackground = new GradientDrawable();
        deleteButtonBackground.setColor(Color.RED);
        deleteButtonBackground.setCornerRadius(dp(32));
        deleteButton.setBackground(deleteButtonBackground);
        deleteButton.setOnClickListener(view -> {
            SavedTagStore.delete(context, tag.id);
            items.removeView(card);
            showEmptyMessageIfNeeded(items);
        });
        card.addView(deleteButton, params(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 8, 0, 0));
        return card;
    }

    private void showEmptyMessageIfNeeded(LinearLayout items) {
        if (items.getChildCount() != 0) {
            return;
        }
        TextView empty = new TextView(context);
        empty.setText("No tags saved yet.");
        empty.setTextSize(16);
        empty.setTextColor(Color.GRAY);
        items.addView(empty, params(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 8, 0, 0));
    }

    private LinearLayout.LayoutParams params(int width, int height, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return params;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
