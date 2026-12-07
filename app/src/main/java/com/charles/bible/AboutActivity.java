package com.charles.bible;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public class AboutActivity extends BaseActivity {

    private View privacyOptionsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setupChrome(true);

        ((TextView) findViewById(R.id.text_version))
                .setText(getString(R.string.about_version, BuildConfig.VERSION_NAME));

        findViewById(R.id.button_privacy_policy).setOnClickListener(v ->
                openUrl(getString(R.string.privacy_policy_url)));
        findViewById(R.id.button_credits).setOnClickListener(v ->
                openUrl(getString(R.string.bible_api_url)));

        privacyOptionsButton = findViewById(R.id.button_privacy_options);
        privacyOptionsButton.setOnClickListener(v -> AdsConsent.showPrivacyOptions(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        privacyOptionsButton.setVisibility(
                AdsConsent.isPrivacyOptionsRequired(this) ? View.VISIBLE : View.GONE);
    }
}
