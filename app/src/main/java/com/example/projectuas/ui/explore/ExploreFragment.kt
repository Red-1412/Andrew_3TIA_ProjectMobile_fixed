package com.example.projectuas.ui.explore

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.MainActivity
import com.example.projectuas.R
import com.example.projectuas.core.session.SessionManager
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.databinding.FragmentExploreBinding
import com.example.projectuas.ui.detail.MaterialDetailActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ExploreFragment : Fragment() {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!

    private lateinit var materialRepository: MaterialRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: ExploreMaterialAdapter
    private var allMaterials: List<MaterialModel> = emptyList()
    private var selectedType: String = "Semua"
    private var currentSort: String = "Rating Tertinggi"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        materialRepository = MaterialRepository(requireContext())
        sessionManager = SessionManager(requireContext())

        binding.topNavbar.tvNavTitle.text = "Jelajahi Materi"
        binding.topNavbar.btnNavNotification.apply {
            visibility = View.VISIBLE
            setOnClickListener {
                startActivity(Intent(requireContext(), com.example.projectuas.ui.notification.NotificationActivity::class.java))
            }
        }
        com.example.projectuas.ui.common.TopNavbarHelper.bindUserAvatar(
            requireContext(),
            viewLifecycleOwner,
            binding.topNavbar
        ) {
            (activity as? MainActivity)?.switchToTab(R.id.nav_profile)
        }

        adapter = ExploreMaterialAdapter(
            onItemClick = { material ->
                val intent = Intent(requireContext(), MaterialDetailActivity::class.java).apply {
                    putExtra(MaterialDetailActivity.EXTRA_MATERIAL_ID, material.id)
                }
                startActivity(intent)
            },
            onActionClick = { material ->
                bookmarkMaterial(material)
            }
        )

        binding.rvExploreMaterials.layoutManager = LinearLayoutManager(requireContext())
        binding.rvExploreMaterials.adapter = adapter

        binding.btnSearchSubmit.setOnClickListener { openSearch() }
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                openSearch()
                true
            } else false
        }

        setupTypeChips()

        binding.btnSortExplore.setOnClickListener { anchor ->
            val popup = PopupMenu(requireContext(), anchor)
            popup.menu.add("Rating Tertinggi")
            popup.menu.add("Terbaru")
            popup.menu.add("Judul A-Z")
            popup.setOnMenuItemClickListener { item ->
                currentSort = item.title.toString()
                binding.tvSortLabel.text = currentSort
                applyFilter()
                true
            }
            popup.show()
        }

        binding.btnCtaUpload.setOnClickListener {
            (activity as? MainActivity)?.switchToTab(R.id.nav_upload)
        }

        binding.swipeRefresh.setOnRefreshListener { loadMaterials() }
        binding.stateError.btnRetry.setOnClickListener { loadMaterials() }

        loadMaterials()
    }

    private fun setupTypeChips() {
        val chipItems = listOf(
            Triple(binding.chipAll, binding.ivCheckAll, binding.tvChipAll) to "Semua",
            Triple(binding.chipPdf, binding.ivCheckPdf, binding.tvChipPdf) to "PDF",
            Triple(binding.chipDocx, binding.ivCheckDocx, binding.tvChipDocx) to "DOCX",
            Triple(binding.chipPpt, binding.ivCheckPpt, binding.tvChipPpt) to "PPT",
            Triple(binding.chipImage, binding.ivCheckImage, binding.tvChipImage) to "IMAGE"
        )

        fun updateChipStyles() {
            val activeColor = ContextCompat.getColor(requireContext(), R.color.white)
            val inactiveColor = ContextCompat.getColor(requireContext(), R.color.slate_700)
            chipItems.forEach { (views, type) ->
                val (container, checkIcon, label) = views
                val isSelected = selectedType == type
                container.setBackgroundResource(
                    if (isSelected) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive
                )
                checkIcon.visibility = if (isSelected) View.VISIBLE else View.GONE
                label.setTextColor(if (isSelected) activeColor else inactiveColor)
            }
        }

        chipItems.forEach { (views, type) ->
            views.first.setOnClickListener {
                selectedType = type
                updateChipStyles()
                applyFilter()
            }
        }
        updateChipStyles()
    }

    private fun openSearch() {
        val query = binding.etSearch.text?.toString()?.trim().orEmpty()
        val intent = Intent(requireContext(), SearchResultActivity::class.java).apply {
            putExtra(SearchResultActivity.EXTRA_QUERY, query)
        }
        startActivity(intent)
    }

    private fun loadMaterials() {
        showState(loading = true)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = materialRepository.getPublicMaterials()
            if (_binding == null) return@launch
            binding.swipeRefresh.isRefreshing = false
            result.onSuccess { list ->
                allMaterials = list
                applyFilter()
            }.onFailure { err ->
                binding.stateError.tvErrorMessage.text =
                    err.message ?: "Gagal memuat daftar materi."
                showState(error = true)
            }
        }
    }

    private fun applyFilter() {
        val filtered = if (selectedType == "Semua") {
            allMaterials
        } else {
            allMaterials.filter { it.fileType.equals(selectedType, ignoreCase = true) }
        }

        val sorted = when (currentSort) {
            "Rating Tertinggi" -> filtered.sortedByDescending { it.ratingAvg }
            "Judul A-Z" -> filtered.sortedBy { it.title.lowercase() }
            else -> filtered.sortedByDescending { it.createdAt.orEmpty() }
        }

        binding.tvResultCount.text = "${sorted.size} materi ditemukan"

        if (sorted.isEmpty()) {
            binding.stateEmpty.tvEmptyTitle.text = "Materi Tidak Ditemukan"
            binding.stateEmpty.tvEmptyDescription.text =
                "Belum ada materi dengan tipe $selectedType saat ini."
            showState(empty = true)
        } else {
            adapter.submitList(sorted)
            showState()
        }
    }

    private fun bookmarkMaterial(material: MaterialModel) {
        val userId = sessionManager.userId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val result = materialRepository.addBookmark(userId, material.id)
            if (_binding == null) return@launch
            result.onSuccess {
                Snackbar.make(binding.root, "Materi disimpan ke Tersimpan", Snackbar.LENGTH_SHORT).show()
            }.onFailure { err ->
                Snackbar.make(binding.root, err.message ?: "Gagal menyimpan bookmark", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun showState(loading: Boolean = false, empty: Boolean = false, error: Boolean = false) {
        binding.stateLoading.stateLoadingRoot.visibility = if (loading) View.VISIBLE else View.GONE
        binding.stateEmpty.stateEmptyRoot.visibility = if (empty) View.VISIBLE else View.GONE
        binding.stateError.stateErrorRoot.visibility = if (error) View.VISIBLE else View.GONE
        binding.swipeRefresh.visibility = if (!loading && !empty && !error) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
