package com.example.projectuas.ui.detail

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.util.Log
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.core.session.ReadingProgressManager
import com.example.projectuas.databinding.ActivityDocumentReaderBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class DocumentReaderActivity : BaseActivity() {

    private lateinit var binding: ActivityDocumentReaderBinding
    private var pdfRenderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var currentPageIndex = 0
    private var materialId: String = ""
    private var docTitle: String = "Document Reader"
    private var fileUrl: String = ""
    private var fileType: String = "PDF"
    private var startPage: Int = 1
    private var maxWebProgress: Int = 0
    private var isWebViewerActive: Boolean = false
    private lateinit var progressManager: ReadingProgressManager
    private val webProgressHandler = Handler(Looper.getMainLooper())
    private val httpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }
    private val webProgressRunnable = object : Runnable {
        override fun run() {
            if (!isWebViewerActive || isFinishing || isDestroyed) return
            pollWebScrollProgress()
            webProgressHandler.postDelayed(this, 800L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDocumentReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.readerRoot)

        progressManager = ReadingProgressManager(this)
        materialId = intent.getStringExtra(EXTRA_MATERIAL_ID).orEmpty()
        docTitle = intent.getStringExtra(EXTRA_TITLE) ?: "Document Reader"
        fileUrl = intent.getStringExtra(EXTRA_FILE_URL).orEmpty().trim()
        fileType = intent.getStringExtra(EXTRA_FILE_TYPE)?.trim()?.uppercase(Locale.ROOT) ?: "PDF"
        startPage = intent.getIntExtra(EXTRA_START_PAGE, 1).coerceAtLeast(1)

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = docTitle
        binding.topNavbar.btnNavAction1.apply {
            visibility = View.VISIBLE
            setImageResource(com.example.projectuas.R.drawable.ic_download)
            contentDescription = "Buka Eksternal"
            setOnClickListener { openExternally() }
        }
        binding.stateError.btnRetry.setOnClickListener { loadDocument() }

        binding.btnPrevPage.setOnClickListener {
            if (currentPageIndex > 0) {
                renderPdfPage(currentPageIndex - 1)
            }
        }
        binding.btnNextPage.setOnClickListener {
            val total = pdfRenderer?.pageCount ?: 0
            if (currentPageIndex < total - 1) {
                renderPdfPage(currentPageIndex + 1)
            }
        }

        if (fileUrl.isBlank()) {
            binding.stateError.tvErrorMessage.text = "URL dokumen tidak tersedia."
            showState(error = true)
        } else {
            loadDocument()
        }
    }

    private fun loadDocument() {
        val lowerPath = fileUrl.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        when {
            fileType == "IMAGE" -> loadImage()
            fileType == "PDF" || lowerPath.endsWith(".pdf") -> loadPdf()
            else -> loadViaGoogleDocsViewer()
        }
    }

    private fun loadImage() {
        showState()
        binding.ivDocumentImage.visibility = View.VISIBLE
        binding.webViewDocument.visibility = View.GONE
        binding.pdfControlsBar.visibility = View.GONE
        Glide.with(this)
            .load(fileUrl)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>,
                    isFirstResource: Boolean
                ): Boolean = false

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    progressManager.saveProgress(
                        materialId = materialId,
                        title = docTitle,
                        fileType = fileType,
                        fileUrl = fileUrl,
                        currentPage = 1,
                        totalPages = 1,
                        progressPercent = 100
                    )
                    return false
                }
            })
            .into(binding.ivDocumentImage)
    }

    private fun loadPdf() {
        showState(loading = true)
        lifecycleScope.launch {
            var cachedFile: File? = null
            try {
                cachedFile = withContext(Dispatchers.IO) {
                    val file = File(cacheDir, "preview_${fileUrl.hashCode()}.pdf")
                    if (file.exists() && !isValidPdfFile(file)) {
                        file.delete()
                    }
                    if (!file.exists()) {
                        val tempFile = File(cacheDir, "preview_${fileUrl.hashCode()}.pdf.tmp")
                        val request = Request.Builder()
                            .url(fileUrl)
                            .get()
                            .build()
                        httpClient.newCall(request).execute().use { response ->
                            if (!response.isSuccessful) {
                                throw IllegalStateException("HTTP ${response.code} saat mengunduh PDF")
                            }
                            val body = response.body
                                ?: throw IllegalStateException("Body respons PDF kosong")
                            body.byteStream().use { input ->
                                tempFile.outputStream().use { output ->
                                    input.copyTo(output)
                                }
                            }
                        }
                        if (!isValidPdfFile(tempFile)) {
                            tempFile.delete()
                            throw IllegalStateException("File yang diunduh bukan PDF valid")
                        }
                        if (file.exists()) file.delete()
                        if (!tempFile.renameTo(file)) {
                            tempFile.copyTo(file, overwrite = true)
                            tempFile.delete()
                        }
                    }
                    file
                }
                fileDescriptor = ParcelFileDescriptor.open(cachedFile, ParcelFileDescriptor.MODE_READ_ONLY)
                pdfRenderer = PdfRenderer(fileDescriptor!!)
                val count = pdfRenderer?.pageCount ?: 0
                if (count > 0) {
                    showState()
                    binding.ivDocumentImage.visibility = View.VISIBLE
                    binding.pdfControlsBar.visibility = View.VISIBLE
                    binding.webViewDocument.visibility = View.GONE
                    val initialIndex = (startPage - 1).coerceIn(0, count - 1)
                    renderPdfPage(initialIndex)
                } else {
                    closePdfResources()
                    loadViaGoogleDocsViewer()
                }
            } catch (e: Exception) {
                Log.e("DocumentReader", "PDF load failed, falling back to Google Docs Viewer", e)
                closePdfResources()
                cachedFile?.let {
                    if (it.exists()) it.delete()
                }
                loadViaGoogleDocsViewer()
            }
        }
    }

    private fun isValidPdfFile(file: File): Boolean {
        if (!file.exists() || file.length() < 5L) return false
        return try {
            val header = ByteArray(5)
            file.inputStream().use { it.read(header) }
            String(header, Charsets.US_ASCII) == "%PDF-"
        } catch (_: Exception) {
            false
        }
    }

    private fun closePdfResources() {
        try {
            pdfRenderer?.close()
            fileDescriptor?.close()
        } catch (_: Exception) {
        }
        pdfRenderer = null
        fileDescriptor = null
    }

    private fun renderPdfPage(index: Int) {
        val renderer = pdfRenderer ?: return
        currentPageIndex = index
        val page = renderer.openPage(index)
        val bitmap = Bitmap.createBitmap(
            (page.width * 2).coerceAtLeast(1),
            (page.height * 2).coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()

        val totalPages = renderer.pageCount.coerceAtLeast(1)
        val currentPage = index + 1
        val percent = ((currentPage * 100f) / totalPages).roundToInt().coerceIn(1, 100)
        progressManager.saveProgress(
            materialId = materialId,
            title = docTitle,
            fileType = fileType,
            fileUrl = fileUrl,
            currentPage = currentPage,
            totalPages = totalPages,
            progressPercent = percent
        )

        binding.ivDocumentImage.setImageBitmap(bitmap)
        binding.tvPageIndicator.text = "$currentPage / $totalPages"
        binding.btnPrevPage.isEnabled = index > 0
        binding.btnNextPage.isEnabled = index < totalPages - 1
    }

    @SuppressLint("SetJavaScriptEnabled", "AddJavascriptInterface")
    private fun loadViaGoogleDocsViewer() {
        showState()
        binding.ivDocumentImage.visibility = View.GONE
        binding.pdfControlsBar.visibility = View.GONE
        binding.webViewDocument.visibility = View.VISIBLE
        isWebViewerActive = true

        maxWebProgress = progressManager.getProgressPercentForMaterial(materialId, fileUrl)
        progressManager.saveProgress(
            materialId = materialId,
            title = docTitle,
            fileType = fileType,
            fileUrl = fileUrl,
            currentPage = 1,
            totalPages = 1,
            progressPercent = maxWebProgress
        )

        val encoded = URLEncoder.encode(fileUrl, "UTF-8")
        val viewerUrl = "https://docs.google.com/gview?embedded=true&url=$encoded"

        binding.webViewDocument.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        binding.webViewDocument.removeJavascriptInterface("EduShareProgress")
        binding.webViewDocument.addJavascriptInterface(WebProgressBridge(), "EduShareProgress")
        binding.webViewDocument.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                injectWebScrollTracker()
                webProgressHandler.removeCallbacks(webProgressRunnable)
                webProgressHandler.postDelayed(webProgressRunnable, 800L)
            }
        }
        binding.webViewDocument.setOnScrollChangeListener { v, _, scrollY, _, _ ->
            val webView = v as? WebView ?: return@setOnScrollChangeListener
            @Suppress("DEPRECATION")
            val scale = if (webView.scale > 0f) webView.scale else resources.displayMetrics.density
            val contentPx = (webView.contentHeight * scale).toInt()
            if (contentPx > webView.height + 40) {
                val computed = (((scrollY + webView.height) * 100f) / contentPx)
                    .roundToInt()
                    .coerceIn(1, 100)
                updateWebProgress(computed)
            }
        }
        binding.webViewDocument.loadUrl(viewerUrl)
    }

    private fun updateWebProgress(percent: Int) {
        val clamped = percent.coerceIn(1, 100)
        if (clamped == maxWebProgress) return
        maxWebProgress = clamped
        progressManager.saveProgress(
            materialId = materialId,
            title = docTitle,
            fileType = fileType,
            fileUrl = fileUrl,
            currentPage = 1,
            totalPages = 1,
            progressPercent = clamped
        )
    }

    private fun injectWebScrollTracker() {
        val js = """
            (function() {
                if (window.__edushareScrollBound) return;
                window.__edushareScrollBound = true;
                function reportFrom(el) {
                    try {
                        var scrollTop = 0, clientHeight = 0, scrollHeight = 0;
                        if (el && el !== document && el !== window && el.scrollHeight > el.clientHeight + 40) {
                            scrollTop = el.scrollTop || 0;
                            clientHeight = el.clientHeight || 0;
                            scrollHeight = el.scrollHeight || 0;
                        } else {
                            var se = document.scrollingElement || document.documentElement || document.body;
                            if (se && se.scrollHeight > se.clientHeight + 40) {
                                scrollTop = se.scrollTop || window.scrollY || 0;
                                clientHeight = se.clientHeight || window.innerHeight || 0;
                                scrollHeight = se.scrollHeight || 0;
                            }
                        }
                        if (scrollHeight > 0 && clientHeight > 0 && window.EduShareProgress) {
                            var pct = Math.round(((scrollTop + clientHeight) * 100) / scrollHeight);
                            pct = Math.max(1, Math.min(100, pct));
                            window.EduShareProgress.onScrollProgress(pct);
                        }
                    } catch (e) {}
                }
                document.addEventListener('scroll', function(ev) {
                    reportFrom(ev.target);
                }, true);
            })();
        """.trimIndent()
        binding.webViewDocument.evaluateJavascript(js, null)
    }

    private fun pollWebScrollProgress() {
        val js = """
            (function() {
                try {
                    var best = null;
                    var bestDiff = 40;
                    var candidates = document.querySelectorAll('div, main, section, article, [role="document"]');
                    for (var i = 0; i < candidates.length; i++) {
                        var el = candidates[i];
                        var diff = el.scrollHeight - el.clientHeight;
                        if (diff > bestDiff && el.clientHeight > 120) {
                            bestDiff = diff;
                            best = el;
                        }
                    }
                    if (!best) {
                        var se = document.scrollingElement || document.documentElement || document.body;
                        if (se && (se.scrollHeight - se.clientHeight) > 40) {
                            best = se;
                        }
                    }
                    if (best && window.EduShareProgress) {
                        var scrollTop = best.scrollTop || window.scrollY || 0;
                        var clientHeight = best.clientHeight || window.innerHeight || 0;
                        var scrollHeight = best.scrollHeight || 0;
                        if (scrollHeight > 0 && clientHeight > 0) {
                            var pct = Math.round(((scrollTop + clientHeight) * 100) / scrollHeight);
                            pct = Math.max(1, Math.min(100, pct));
                            window.EduShareProgress.onScrollProgress(pct);
                        }
                    }
                } catch (e) {}
            })();
        """.trimIndent()
        binding.webViewDocument.evaluateJavascript(js, null)
    }

    private inner class WebProgressBridge {
        @JavascriptInterface
        fun onScrollProgress(percent: Int) {
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    updateWebProgress(percent)
                }
            }
        }
    }

    private fun openExternally() {
        if (fileUrl.isBlank()) return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fileUrl)))
        } catch (_: Exception) {
            showToast("Tidak ada aplikasi untuk membuka dokumen ini")
        }
    }

    private fun showState(loading: Boolean = false, error: Boolean = false) {
        binding.stateLoading.stateLoadingRoot.visibility = if (loading) View.VISIBLE else View.GONE
        binding.stateError.stateErrorRoot.visibility = if (error) View.VISIBLE else View.GONE
    }

    override fun onPause() {
        super.onPause()
        webProgressHandler.removeCallbacks(webProgressRunnable)
    }

    override fun onResume() {
        super.onResume()
        if (isWebViewerActive) {
            webProgressHandler.removeCallbacks(webProgressRunnable)
            webProgressHandler.postDelayed(webProgressRunnable, 800L)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isWebViewerActive = false
        webProgressHandler.removeCallbacks(webProgressRunnable)
        try {
            binding.webViewDocument.removeJavascriptInterface("EduShareProgress")
        } catch (_: Exception) {
        }
        closePdfResources()
    }

    companion object {
        const val EXTRA_MATERIAL_ID = "extra_material_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_FILE_URL = "extra_file_url"
        const val EXTRA_FILE_TYPE = "extra_file_type"
        const val EXTRA_START_PAGE = "extra_start_page"
    }
}
