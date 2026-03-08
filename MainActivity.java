// ============================================================
// ফাইল: app/src/main/java/com/adquest/app/MainActivity.java
//
// ⭐ এটাই সবচেয়ে গুরুত্বপূর্ণ ফাইল ⭐
// এখানে Unity Ads বসানো হয়েছে।
// REWARDED ADS এবং INTERSTITIAL ADS দুটোই এই ফাইলে আছে।
// ============================================================

package com.adquest.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// ✅ Unity Ads Import করা হচ্ছে
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsShowOptions;

public class MainActivity extends AppCompatActivity {

    // ============================================================
    // ⬇️ এখানে তোমার Unity Game ID বসানো হয়েছে
    // ============================================================
    private static final String UNITY_GAME_ID = "6044821";

    // ============================================================
    // ⬇️ এখানে Placement ID বসানো হয়েছে (Unity Dashboard থেকে)
    // Rewarded Ad এর জন্য: "Rewarded_Android"
    // Interstitial Ad এর জন্য: "Interstitial_Android"
    // ============================================================
    private static final String REWARDED_AD_UNIT_ID = "Rewarded_Android";
    private static final String INTERSTITIAL_AD_UNIT_ID = "Interstitial_Android";

    // কয়েন সেভ করার জন্য
    private static final String PREFS_NAME = "AdQuestPrefs";
    private static final String COIN_KEY = "coins";

    private TextView tvCoins;
    private Button btnRewardedAd, btnInterstitialAd, btnChat;
    private int currentCoins = 0;
    private SharedPreferences prefs;

    // বিজ্ঞাপন লোড হয়েছে কিনা
    private boolean isRewardedAdLoaded = false;
    private boolean isInterstitialAdLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // View গুলো খুঁজে বের করা
        tvCoins = findViewById(R.id.tv_coins);
        btnRewardedAd = findViewById(R.id.btn_rewarded_ad);
        btnInterstitialAd = findViewById(R.id.btn_interstitial_ad);
        btnChat = findViewById(R.id.btn_chat);

        // SharedPreferences থেকে কয়েন লোড করা
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        currentCoins = prefs.getInt(COIN_KEY, 0);
        updateCoinDisplay();

        // ============================================================
        // ✅ UNITY ADS INITIALIZE করা হচ্ছে
        // এটা অ্যাপ চালু হলেই Unity SDK শুরু করে
        // ============================================================
        initializeUnityAds();

        // Rewarded Ad বাটনে ক্লিক করলে
        btnRewardedAd.setOnClickListener(v -> showRewardedAd());

        // Interstitial Ad বাটনে ক্লিক করলে
        btnInterstitialAd.setOnClickListener(v -> showInterstitialAd());

        // Chat বাটনে ক্লিক করলে
        btnChat.setOnClickListener(v -> openChat());
    }

    // ============================================================
    // ✅ Unity Ads Initialize করার ফাংশন
    // এখানে UNITY_GAME_ID ব্যবহার হচ্ছে
    // ============================================================
    private void initializeUnityAds() {
        UnityAds.initialize(this, UNITY_GAME_ID, false, new IUnityAdsInitializationListener() {
            @Override
            public void onInitializationComplete() {
                // Unity Ads শুরু হয়ে গেছে, এখন বিজ্ঞাপন লোড করো
                runOnUiThread(() -> {
                    loadRewardedAd();       // Rewarded Ad লোড করো
                    loadInterstitialAd();   // Interstitial Ad লোড করো
                });
            }

            @Override
            public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
                runOnUiThread(() ->
                    Toast.makeText(MainActivity.this, "Ads Init Failed: " + message, Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    // ============================================================
    // ✅ REWARDED AD লোড করার ফাংশন
    // 📍 এখানে REWARDED ADS বসানো হয়েছে
    // Placement ID: "Rewarded_Android"
    // ============================================================
    private void loadRewardedAd() {
        UnityAds.load(REWARDED_AD_UNIT_ID, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String placementId) {
                isRewardedAdLoaded = true;
                runOnUiThread(() -> btnRewardedAd.setEnabled(true));
            }

            @Override
            public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                isRewardedAdLoaded = false;
            }
        });
    }

    // ============================================================
    // ✅ INTERSTITIAL AD লোড করার ফাংশন
    // 📍 এখানে INTERSTITIAL ADS বসানো হয়েছে
    // Placement ID: "Interstitial_Android"
    // ============================================================
    private void loadInterstitialAd() {
        UnityAds.load(INTERSTITIAL_AD_UNIT_ID, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String placementId) {
                isInterstitialAdLoaded = true;
                runOnUiThread(() -> btnInterstitialAd.setEnabled(true));
            }

            @Override
            public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                isInterstitialAdLoaded = false;
            }
        });
    }

    // ============================================================
    // ✅ REWARDED AD দেখানোর ফাংশন
    // বিজ্ঞাপন শেষ হলে 1 কয়েন দেওয়া হবে
    // ============================================================
    private void showRewardedAd() {
        if (!isRewardedAdLoaded) {
            Toast.makeText(this, "বিজ্ঞাপন লোড হচ্ছে... একটু অপেক্ষা করুন", Toast.LENGTH_SHORT).show();
            loadRewardedAd();
            return;
        }

        btnRewardedAd.setEnabled(false);

        UnityAds.show(this, REWARDED_AD_UNIT_ID, new UnityAdsShowOptions(), new IUnityAdsShowListener() {
            @Override
            public void onUnityAdsShowStart(String placementId) {
                // বিজ্ঞাপন শুরু হলো
            }

            @Override
            public void onUnityAdsShowClick(String placementId) {
                // ব্যবহারকারী বিজ্ঞাপনে ক্লিক করলো
            }

            @Override
            public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {
                // ============================================================
                // ✅ বিজ্ঞাপন সম্পূর্ণ দেখলে কয়েন দেওয়া হচ্ছে
                // ============================================================
                if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                    runOnUiThread(() -> {
                        addCoin(1); // ১ কয়েন যোগ করো
                        Toast.makeText(MainActivity.this, "🎉 +1 কয়েন পেয়েছ!", Toast.LENGTH_SHORT).show();
                        isRewardedAdLoaded = false;
                        loadRewardedAd(); // পরের বিজ্ঞাপন লোড করো
                    });
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "পুরো বিজ্ঞাপন দেখলে কয়েন পাবে", Toast.LENGTH_SHORT).show();
                        isRewardedAdLoaded = false;
                        loadRewardedAd();
                    });
                }
            }

            @Override
            public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "বিজ্ঞাপন দেখাতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show();
                    btnRewardedAd.setEnabled(true);
                    loadRewardedAd();
                });
            }
        });
    }

    // ============================================================
    // ✅ INTERSTITIAL AD দেখানোর ফাংশন
    // বিজ্ঞাপন শেষ হলে 1 কয়েন দেওয়া হবে
    // ============================================================
    private void showInterstitialAd() {
        if (!isInterstitialAdLoaded) {
            Toast.makeText(this, "বিজ্ঞাপন লোড হচ্ছে... একটু অপেক্ষা করুন", Toast.LENGTH_SHORT).show();
            loadInterstitialAd();
            return;
        }

        btnInterstitialAd.setEnabled(false);

        UnityAds.show(this, INTERSTITIAL_AD_UNIT_ID, new UnityAdsShowOptions(), new IUnityAdsShowListener() {
            @Override
            public void onUnityAdsShowStart(String placementId) {}

            @Override
            public void onUnityAdsShowClick(String placementId) {}

            @Override
            public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {
                // ============================================================
                // ✅ Interstitial শেষ হলে কয়েন দেওয়া হচ্ছে
                // ============================================================
                runOnUiThread(() -> {
                    addCoin(1); // ১ কয়েন যোগ করো
                    Toast.makeText(MainActivity.this, "🎉 +1 কয়েন পেয়েছ!", Toast.LENGTH_SHORT).show();
                    isInterstitialAdLoaded = false;
                    loadInterstitialAd(); // পরের বিজ্ঞাপন লোড করো
                });
            }

            @Override
            public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "বিজ্ঞাপন দেখাতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show();
                    btnInterstitialAd.setEnabled(true);
                    loadInterstitialAd();
                });
            }
        });
    }

    // কয়েন যোগ করার ফাংশন
    private void addCoin(int amount) {
        currentCoins += amount;
        prefs.edit().putInt(COIN_KEY, currentCoins).apply();
        updateCoinDisplay();
        updateChatButton();
    }

    // কয়েন দেখানোর ফাংশন
    private void updateCoinDisplay() {
        tvCoins.setText("💰 কয়েন: " + currentCoins);
        updateChatButton();
    }

    // চ্যাট বাটন আপডেট করা
    private void updateChatButton() {
        if (currentCoins >= 1000) {
            btnChat.setEnabled(true);
            btnChat.setText("💬 চ্যাট করো (1000 কয়েন)");
        } else {
            btnChat.setEnabled(false);
            btnChat.setText("💬 চ্যাট (দরকার: 1000 কয়েন, আছে: " + currentCoins + ")");
        }
    }

    // চ্যাট খোলার ফাংশন
    private void openChat() {
        if (currentCoins >= 1000) {
            // 1000 কয়েন কেটে নাও
            currentCoins -= 1000;
            prefs.edit().putInt(COIN_KEY, currentCoins).apply();
            updateCoinDisplay();

            // চ্যাট স্ক্রিনে যাও
            Intent intent = new Intent(this, ChatActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(this, "চ্যাট করতে 1000 কয়েন দরকার!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // ফিরে আসলে কয়েন রিফ্রেশ করো
        currentCoins = prefs.getInt(COIN_KEY, 0);
        updateCoinDisplay();
    }
}
