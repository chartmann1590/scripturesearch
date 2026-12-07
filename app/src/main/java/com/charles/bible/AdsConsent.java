package com.charles.bible;

import android.app.Activity;
import android.content.Context;

import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Gathers ad consent with Google's User Messaging Platform before any ad is
 * requested, and exposes the privacy options form required in some regions.
 */
public final class AdsConsent {

    public interface Callback {
        void onReady(boolean canRequestAds);
    }

    private static final AtomicBoolean adsInitialized = new AtomicBoolean(false);

    private AdsConsent() {
    }

    public static void gather(Activity activity, Callback callback) {
        ConsentInformation info = UserMessagingPlatform.getConsentInformation(activity);
        ConsentRequestParameters params = new ConsentRequestParameters.Builder().build();
        info.requestConsentInfoUpdate(activity, params,
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity, formError -> {
                    initAdsIfAllowed(activity);
                    if (callback != null) callback.onReady(info.canRequestAds());
                }),
                requestError -> {
                    initAdsIfAllowed(activity);
                    if (callback != null) callback.onReady(info.canRequestAds());
                });
        // Consent from a previous session can be used right away.
        initAdsIfAllowed(activity);
    }

    public static boolean canRequestAds(Context context) {
        return UserMessagingPlatform.getConsentInformation(context).canRequestAds();
    }

    public static boolean isPrivacyOptionsRequired(Context context) {
        return UserMessagingPlatform.getConsentInformation(context).getPrivacyOptionsRequirementStatus()
                == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;
    }

    public static void showPrivacyOptions(Activity activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity, formError -> initAdsIfAllowed(activity));
    }

    private static void initAdsIfAllowed(Context context) {
        if (!canRequestAds(context) || adsInitialized.getAndSet(true)) {
            return;
        }
        final Context app = context.getApplicationContext();
        new Thread(() -> MobileAds.initialize(app, status -> { })).start();
    }
}
