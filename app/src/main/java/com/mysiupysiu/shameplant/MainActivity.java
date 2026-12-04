package com.mysiupysiu.shameplant;

import android.app.Activity;
import android.os.Bundle;

import com.mysiupysiu.shameplant.layouts.MainLayout;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new MainLayout(this));
    }
}
