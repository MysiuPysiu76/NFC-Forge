package com.mysiupysiu.shameplant.activities;

import android.app.Activity;
import android.nfc.NfcAdapter;
import android.os.Bundle;

import com.mysiupysiu.shameplant.layouts.MainLayout;
import com.mysiupysiu.shameplant.layouts.NFCErrorLayout;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();

        NfcAdapter adapter = NfcAdapter.getDefaultAdapter(this);
        if (adapter == null) {
            setContentView(new NFCErrorLayout(this, "NFC is not available on this device"));
        } else if (!adapter.isEnabled()) {
            setContentView(new NFCErrorLayout(this, "NFC is turned off"));
        } else {
            setContentView(new MainLayout(this));
        }
            setContentView(new MainLayout(this));
    }
}
