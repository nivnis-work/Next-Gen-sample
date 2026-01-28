package com.example.nextgendemo

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.nextgendemo.databinding.ActivityMainBinding
import com.example.nextgendemo.model.Post
import com.example.nextgendemo.network.ApiClient
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
        // Test Ad Unit ID - Replace with your real Ad Unit ID for production
        private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    }

    private lateinit var binding: ActivityMainBinding
    private var bannerAd: BannerAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRefreshButton()
        loadBannerAd()
        fetchPosts()
    }

    private fun setupRefreshButton() {
        binding.refreshButton.setOnClickListener {
            fetchPosts()
        }
    }

    private fun loadBannerAd() {
        val adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
            this,
            resources.displayMetrics.widthPixels / resources.displayMetrics.density.toInt()
        )

        val adRequest = BannerAdRequest.Builder(AD_UNIT_ID, adSize).build()

        binding.adView.loadAd(
            adRequest,
            object : AdLoadCallback<BannerAd> {
                override fun onAdLoaded(ad: BannerAd) {
                    Log.d(TAG, "Banner ad loaded successfully")
                    bannerAd = ad
                    ad.adEventCallback = object : BannerAdEventCallback {
                        override fun onAdImpression() {
                            Log.d(TAG, "Ad impression recorded")
                        }

                        override fun onAdClicked() {
                            Log.d(TAG, "Ad clicked")
                        }

                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "Ad showed full screen content")
                        }

                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Ad dismissed full screen content")
                        }

                        override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                            Log.e(TAG, "Ad failed to show full screen content: ${fullScreenContentError.message}")
                        }
                    }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.e(TAG, "Banner ad failed to load: ${adError.message}")
                    bannerAd = null
                }
            }
        )
    }

    private fun fetchPosts() {
        binding.progressBar.visibility = View.VISIBLE
        binding.postsTextView.text = ""
        binding.errorTextView.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val posts = ApiClient.getPosts(limit = 5)
                displayPosts(posts)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching posts", e)
                showError("Failed to fetch posts: ${e.message}")
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun displayPosts(posts: List<Post>) {
        val postsText = posts.mapIndexed { index, post ->
            "${index + 1}. ${post.title}\n${post.body}\n"
        }.joinToString("\n")

        binding.postsTextView.text = postsText
    }

    private fun showError(message: String) {
        binding.errorTextView.text = message
        binding.errorTextView.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        ApiClient.close()
    }
}
