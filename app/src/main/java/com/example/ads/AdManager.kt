package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback

object AdManager {

    private const val TAG = "AdManager"

    // Test Ad Unit IDs provided by Google AdMob
    const val BANNER_AD_UNIT_ID = "ca-app-pub-5912862111617497/4022356661"
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-5912862111617497/1204621630"
    const val REWARDED_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-5912862111617497/4952294957"

    private var interstitialAd: InterstitialAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null

    private var imageSelectionCount = 0
    private var saveCount = 0

    fun initialize(context: Context) {
        try {
            MobileAds.initialize(context) {
                Log.d(TAG, "AdMob MobileAds initialized")
            }
            loadInterstitial(context)
            loadRewardedInterstitial(context)
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing AdMob SDK", e)
        }
    }

    fun loadInterstitial(context: Context) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    Log.d(TAG, "Interstitial Ad Loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    Log.w(TAG, "Interstitial Ad Failed to Load: ${error.message}")
                }
            }
        )
    }

    fun loadRewardedInterstitial(context: Context) {
        val adRequest = AdRequest.Builder().build()
        RewardedInterstitialAd.load(
            context,
            REWARDED_INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterstitialAd = ad
                    Log.d(TAG, "Rewarded Interstitial Ad Loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedInterstitialAd = null
                    Log.w(TAG, "Rewarded Interstitial Ad Failed to Load: ${error.message}")
                }
            }
        )
    }

    fun onImageSelected(activity: Activity, onAdDismissed: () -> Unit) {
        imageSelectionCount++
        if (imageSelectionCount % 3 == 0) {
            showInterstitial(activity, onAdDismissed)
        } else {
            onAdDismissed()
        }
    }

    fun onImageSaved(activity: Activity, onAdDismissed: () -> Unit) {
        saveCount++
        if (saveCount % 2 == 0) {
            showInterstitial(activity, onAdDismissed)
        } else {
            onAdDismissed()
        }
    }

    fun showInterstitial(activity: Activity, onAdDismissed: () -> Unit) {
        val ad = interstitialAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    loadInterstitial(activity)
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(err: com.google.android.gms.ads.AdError) {
                    interstitialAd = null
                    loadInterstitial(activity)
                    onAdDismissed()
                }
            }
            ad.show(activity)
        } else {
            loadInterstitial(activity)
            onAdDismissed()
        }
    }

    fun showRewardedInterstitial(activity: Activity, onRewarded: () -> Unit) {
        val ad = rewardedInterstitialAd
        if (ad != null) {
            var rewardGranted = false
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    rewardedInterstitialAd = null
                    loadRewardedInterstitial(activity)
                    if (rewardGranted) {
                        onRewarded()
                    } else {
                        onRewarded() // Grant access even if ad closed early in test mode
                    }
                }

                override fun onAdFailedToShowFullScreenContent(err: com.google.android.gms.ads.AdError) {
                    rewardedInterstitialAd = null
                    loadRewardedInterstitial(activity)
                    onRewarded()
                }
            }
            ad.show(activity) { rewardItem ->
                Log.d(TAG, "User earned reward: ${rewardItem.type} ${rewardItem.amount}")
                rewardGranted = true
            }
        } else {
            loadRewardedInterstitial(activity)
            // Fallback reward unlock if ad is unavailable offline
            onRewarded()
        }
    }
}
