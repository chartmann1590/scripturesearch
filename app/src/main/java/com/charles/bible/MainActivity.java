package com.charles.bible;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.analytics.FirebaseAnalytics;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends BaseActivity {

    private TextInputEditText bibleInput;
    private TextInputLayout bibleInputLayout;
    private Button submitButton;
    private Button copyButton;
    private View progress;
    private TextView referenceView;
    private TextView verseView;
    private TextView translationView;
    private View adSection;
    private AdView adView;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupChrome(true);

        FirebaseAnalytics.getInstance(this);

        bibleInput = findViewById(R.id.Bible_Input);
        bibleInputLayout = findViewById(R.id.Bible_Input_Layout);
        submitButton = findViewById(R.id.Submit_Button);
        copyButton = findViewById(R.id.Copy_Button);
        progress = findViewById(R.id.progress);
        referenceView = findViewById(R.id.text_reference);
        verseView = findViewById(R.id.text_view);
        translationView = findViewById(R.id.text_translation);
        adSection = findViewById(R.id.ad_section);
        adView = findViewById(R.id.adView);

        submitButton.setOnClickListener(v -> search());
        copyButton.setOnClickListener(v -> copyVerse());
        bibleInput.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                search();
                return true;
            }
            return false;
        });

        loadBannerWhenAllowed();
    }

    /** One banner per screen, only after consent allows ad requests. No interstitials. */
    private void loadBannerWhenAllowed() {
        if (AdsConsent.canRequestAds(this)) {
            loadBanner();
        } else {
            AdsConsent.gather(this, canRequest -> {
                if (canRequest && !isFinishing()) loadBanner();
            });
        }
    }

    private void loadBanner() {
        adView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                adSection.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError error) {
                adSection.setVisibility(View.GONE);
            }
        });
        adView.loadAd(new AdRequest.Builder().build());
    }

    private void search() {
        String reference = bibleInput.getText() == null ? "" : bibleInput.getText().toString();
        String url = VerseRequest.buildUrl(reference);
        if (url == null) {
            bibleInputLayout.setError(getString(R.string.error_empty));
            return;
        }
        bibleInputLayout.setError(null);
        hideKeyboard();
        setLoading(true);

        executor.execute(() -> {
            Result result = fetch(url);
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                showResult(result);
            });
        });
    }

    private void showResult(Result result) {
        if (result.errorRes != 0) {
            referenceView.setText("");
            verseView.setText(result.errorRes);
            translationView.setText("");
            copyButton.setEnabled(false);
            return;
        }
        referenceView.setText(result.reference);
        verseView.setText(result.text);
        translationView.setText(result.translation.isEmpty()
                ? "" : getString(R.string.translation_label, result.translation));
        copyButton.setEnabled(true);
        View scroll = findViewById(R.id.result_scroll);
        scroll.scrollTo(0, 0);
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        submitButton.setEnabled(!loading);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(bibleInput.getWindowToken(), 0);
    }

    private void copyVerse() {
        String text = (referenceView.getText() + "\n" + verseView.getText()).trim();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("verse", text));
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
        }
    }

    private static Result fetch(String urlString) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(urlString).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            int code = connection.getResponseCode();
            if (code == 404) return Result.error(R.string.error_not_found);
            if (code < 200 || code >= 300) return Result.error(R.string.error_generic);

            String body = readAll(connection.getInputStream());
            JSONObject json = new JSONObject(body);
            if (json.has("error")) return Result.error(R.string.error_not_found);
            String text = json.optString("text", "").trim();
            if (text.isEmpty()) return Result.error(R.string.error_not_found);
            return Result.ok(json.optString("reference", ""), text,
                    json.optString("translation_name", ""));
        } catch (IOException e) {
            return Result.error(R.string.error_network);
        } catch (Exception e) {
            return Result.error(R.string.error_generic);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String readAll(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }

    @Override
    protected void onPause() {
        adView.pause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        adView.resume();
    }

    @Override
    protected void onDestroy() {
        adView.destroy();
        executor.shutdownNow();
        super.onDestroy();
    }

    private static final class Result {
        final String reference;
        final String text;
        final String translation;
        final int errorRes;

        private Result(String reference, String text, String translation, int errorRes) {
            this.reference = reference;
            this.text = text;
            this.translation = translation;
            this.errorRes = errorRes;
        }

        static Result ok(String reference, String text, String translation) {
            return new Result(reference, text, translation, 0);
        }

        static Result error(int res) {
            return new Result("", "", "", res);
        }
    }
}
