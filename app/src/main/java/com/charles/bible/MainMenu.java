package com.charles.bible;

import android.content.Intent;
import android.os.Bundle;

import com.google.firebase.analytics.FirebaseAnalytics;

public class MainMenu extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);
        setupChrome(false);

        FirebaseAnalytics.getInstance(this);

        // Ask for ad consent (where required) before any ad is requested.
        AdsConsent.gather(this, null);

        findViewById(R.id.button_scripture_search).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));
        findViewById(R.id.button_about).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }
}
