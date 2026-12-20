package com.example.projectuas.ui.webview

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.databinding.ActivityWebviewBinding
import java.net.URLEncoder

class WebViewActivity : BaseActivity() {

    private lateinit var binding: ActivityWebviewBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.webViewRoot)

        val query = intent.getStringExtra(EXTRA_QUERY)?.trim().orEmpty()
        val targetUrl = if (query.isNotEmpty()) {
            val encoded = URLEncoder.encode(query, "UTF-8")
            "https://id.wikipedia.org/wiki/Special:Search?search=$encoded"
        } else {
            "https://id.wikipedia.org/wiki/Halaman_Utama"
        }

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener {
                if (binding.webView.canGoBack()) {
                    binding.webView.goBack()
                } else {
                    finish()
                }
            }
        }
        binding.topNavbar.tvNavTitle.text = "Referensi Wikipedia"
        binding.topNavbar.btnNavAction1.apply {
            visibility = View.VISIBLE
            setImageResource(com.example.projectuas.R.drawable.ic_refresh)
            contentDescription = "Muat ulang"
            setOnClickListener { binding.webView.reload() }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.webView.canGoBack()) {
                    binding.webView.goBack()
                } else {
                    finish()
                }
            }
        })

        binding.webView.settings.javaScriptEnabled = true
        binding.webView.settings.domStorageEnabled = true

        binding.webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val pageTitle = view?.title
                if (!pageTitle.isNullOrBlank()) {
                    binding.topNavbar.tvNavTitle.text = pageTitle
                }
            }
        }

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                binding.progressWeb.progress = newProgress
                binding.progressWeb.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
            }
        }

        binding.webView.loadUrl(targetUrl)
    }

    companion object {
        const val EXTRA_QUERY = "extra_query"
    }
}
