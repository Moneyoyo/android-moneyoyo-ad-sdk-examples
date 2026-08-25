package com.moneyoyo.demoapp;

import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.moneyoyo.ads.sdk.AdInteractionListener;
import com.moneyoyo.ads.sdk.AdSdk;
import com.moneyoyo.ads.sdk.AdSdkConfig;
import com.moneyoyo.ads.sdk.banner.BannerAdRequest;
import com.moneyoyo.ads.sdk.banner.BannerAdView;
import com.moneyoyo.ads.sdk.interstitial.InterstitialAdRequest;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        final var config = AdSdkConfig.builder("REPLACE_APP_KEY_HERE")
                .enableDebug()
                .enableTestMode()
                .build();
        AdSdk.init(this, config).
                thenCompose(ignored -> new BannerAdRequest(this)
                        .enableAutoRefresh()
                        .load("REPLACE_BANNER_ZONE_ID_HERE")
                        .thenApply((BannerAdView ad) -> {
                            if (!ad.hasAd()) {
                                if (ad.getLastLoadError() == null) {
                                    Log.e("MNYY", "No banner ads");
                                    return null;
                                }
                                Log.e("MNYY", "Failed to get banner ads", ad.getLastLoadError());
                                return null;
                            }
                            ad.setAdInteractionListener(new AdInteractionListener() {
                                @Override
                                public void onDisplay() {
                                    Log.i("MNYYDemo", "Banner ad displayed");
                                }
                                @Override
                                public void onImpression() {
                                    Log.i("MNYYDemo", "Banner ad impressed");
                                }
                            });

                            ad.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                            final var layout = (ViewGroup) findViewById(R.id.main);
                            layout.addView(ad);
                            return null;
                        })).
                thenCompose(ignored -> new InterstitialAdRequest(this)
                        .load("REPLACE_INTERSTITIAL_ZONE_ID_HERE")
                        .thenCompose(ad -> {
                            ad.setAdInteractionListener(new AdInteractionListener() {
                                @Override
                                public void onDisplay() {
                                    Log.i("MNYYDemo", "Interstitial ad displayed");
                                }
                                @Override
                                public void onImpression() {
                                    Log.i("MNYYDemo", "Interstitial ad impressed");
                                }
                            });
                            return ad.show(this);
                        })).
                exceptionally(throwable -> {
                    Log.e("MNYY", "Failed to get interstitial ad", throwable);
                    return null;
                });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}