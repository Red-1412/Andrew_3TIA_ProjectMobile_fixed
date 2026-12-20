package com.example.projectuas.ui.explore

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.databinding.ActivitySearchResultBinding
import com.example.projectuas.ui.detail.MaterialDetailActivity
import com.example.projectuas.ui.home.MaterialAdapter
import kotlinx.coroutines.launch

class SearchResultActivity : BaseActivity() {

    private lateinit var binding: ActivitySearchResultBinding
    private lateinit var materialRepository: MaterialRepository
    private lateinit var adapter: MaterialAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.searchResultRoot)

        materialRepository = MaterialRepository(this)

        adapter = MaterialAdapter(
            onItemClick = { material ->
                val intent = Intent(this, MaterialDetailActivity::class.java).apply {
                    putExtra(MaterialDetailActivity.EXTRA_MATERIAL_ID, material.id)
                }
                startActivity(intent)
            },
            onActionClick = { material ->
                val userId = sessionManager.userId ?: return@MaterialAdapter
                lifecycleScope.launch {
                    materialRepository.addBookmark(userId, material.id)
                    showSnackbar(binding.root, "Materi disimpan ke Tersimpan")
                }
            }
        )

        binding.rvSearchResults.layoutManager = LinearLayoutManager(this)
        binding.rvSearchResults.adapter = adapter

        val initialQuery = intent.getStringExtra(EXTRA_QUERY).orEmpty()
        binding.etSearchQuery.setText(initialQuery)

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Hasil Pencarian"
        com.example.projectuas.ui.common.TopNavbarHelper.bindUserAvatar(this, this, binding.topNavbar)
        binding.tilSearchQuery.setEndIconOnClickListener {
            performSearch(binding.etSearchQuery.text?.toString().orEmpty())
        }
        binding.etSearchQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(binding.etSearchQuery.text?.toString().orEmpty())
                true
            } else false
        }
        binding.stateError.btnRetry.setOnClickListener {
            performSearch(binding.etSearchQuery.text?.toString().orEmpty())
        }

        performSearch(initialQuery)
    }

    private fun performSearch(query: String) {
        showState(loading = true)
        lifecycleScope.launch {
            val result = materialRepository.searchMaterials(query)
            result.onSuccess { list ->
                binding.tvResultCount.text = if (query.isBlank()) {
                    "Menampilkan ${list.size} materi"
                } else {
                    "Ditemukan ${list.size} hasil untuk \"$query\""
                }
                if (list.isEmpty()) {
                    binding.stateEmpty.tvEmptyTitle.text = "Hasil Tidak Ditemukan"
                    binding.stateEmpty.tvEmptyDescription.text =
                        "Coba gunakan kata kunci mata kuliah atau topik lain."
                    showState(empty = true)
                } else {
                    adapter.submitList(list)
                    showState()
                }
            }.onFailure { err ->
                binding.stateError.tvErrorMessage.text = err.message ?: "Pencarian gagal."
                showState(error = true)
            }
        }
    }

    private fun showState(loading: Boolean = false, empty: Boolean = false, error: Boolean = false) {
        binding.stateLoading.stateLoadingRoot.visibility = if (loading) View.VISIBLE else View.GONE
        binding.stateEmpty.stateEmptyRoot.visibility = if (empty) View.VISIBLE else View.GONE
        binding.stateError.stateErrorRoot.visibility = if (error) View.VISIBLE else View.GONE
        binding.rvSearchResults.visibility = if (!loading && !empty && !error) View.VISIBLE else View.GONE
    }

    companion object {
        const val EXTRA_QUERY = "extra_query"
    }
}
