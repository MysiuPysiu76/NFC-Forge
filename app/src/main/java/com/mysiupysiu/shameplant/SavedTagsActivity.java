package com.mysiupysiu.shameplant;

import android.app.Activity;
import android.os.Bundle;

import com.mysiupysiu.shameplant.layouts.SavedTagsLayout;

public class SavedTagsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new SavedTagsLayout(this));
    }
}
