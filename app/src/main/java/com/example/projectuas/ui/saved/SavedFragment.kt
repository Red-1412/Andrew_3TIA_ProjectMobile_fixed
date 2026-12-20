package com.example.projectuas.ui.saved

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.MainActivity
import com.example.projectuas.R
import com.example.projectuas.core.session.SessionManager
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.databinding.FragmentSavedBinding
import com.example.projectuas.ui.detail.MaterialDetailActivity
import com.example.projectuas.ui.notification.NotificationActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class SavedFragment : Fragment() {

    private var _binding: FragmentSavedBinding? = null
    private val binding get() = _binding!!

    private lateinit var materialRepository: MaterialRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: SavedMaterialAdapter
    private var savedMaterials: List<MaterialModel> = emptyList()
    private var selectedSort: String = "Terbaru Disimpan"
    private var selectedCategory: String = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        materialRepository = MaterialRepository(requireContext())
        sessionManager = SessionManager(requireContext())

        adapter = SavedMaterialAdapter(
            onItemClick = { material ->
                val intent = Intent(requireContext(), MaterialDetailActivity::class.java).apply {
                    putExtra(MaterialDetailActivity.EXTRA_MATERIAL_ID, material.id)
                }
                startActivity(intent)
            },
            onRemoveClick = { material ->
                removeBookmark(material)
            }
        )

        binding.rvSavedMaterials.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSavedMaterials.adapter = adapter

        binding.topNavbar.tvNavTitle.text = "Materi Tersimpan"
        binding.topNavbar.btnNavNotification.apply {
            visibility = View.VISIBLE
            setOnClickListener {
                startActivity(Intent(requireContext(), NotificationActivity::class.java))
            }
        }
        com.example.projectuas.ui.common.TopNavbarHelper.bindUserAvatar(
            requireContext(),
            viewLifecycleOwner,
            binding.topNavbar
        ) {
            (activity as? MainActivity)?.switchToTab(R.id.nav_profile)
        }
        binding.btnExploreFromSaved.setOnClickListener {
            (activity as? MainActivity)?.switchToTab(R.id.nav_explore)
        }

        setupSortChips()
        setupCategoryChips()

        binding.etFilterSaved.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                applyFilter(s?.toString().orEmpty())
            }
        })

        binding.swipeRefresh.setOnRefreshListener { loadBookmarks() }
        binding.stateError.btnRetry.setOnClickListener { loadBookmarks() }

        loadBookmarks()
    }

    private fun setupSortChips() {
        val sortItems = listOf(
            Triple(binding.chipSortRecent, binding.ivSortCheckRecent, binding.tvSortRecent) to "Terbaru Disimpan",
            Triple(binding.chipSortRating, binding.ivSortCheckRating, binding.tvSortRating) to "Rating",
            Triple(binding.chipSortName, binding.ivSortCheckName, binding.tvSortName) to "Nama A-Z"
        )

        fun updateSortUi() {
            val activeColor = ContextCompat.getColor(requireContext(), R.color.white)
            val inactiveColor = ContextCompat.getColor(requireContext(), R.color.slate_700)
            sortItems.forEach { (views, key) ->
                val (container, checkIcon, label) = views
                val isSelected = selectedSort == key
                container.setBackgroundResource(
                    if (isSelected) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive
                )
                checkIcon.visibility = if (isSelected) View.VISIBLE else View.GONE
                label.setTextColor(if (isSelected) activeColor else inactiveColor)
            }
        }

        sortItems.forEach { (views, key) ->
            views.first.setOnClickListener {
                selectedSort = key
                updateSortUi()
                applyFilter(binding.etFilterSaved.text?.toString().orEmpty())
            }
        }
        updateSortUi()
    }

    private fun setupCategoryChips() {
        val catChips = listOf(
            binding.chipCatAll to "Semua",
            binding.chipCatSummary to "Rangkuman",
            binding.chipCatSlide to "Slide Presentasi",
            binding.chipCatExercise to "Latihan Soal"
        )

        fun updateCatUi() {
            val activeColor = ContextCompat.getColor(requireContext(), R.color.white)
            val inactiveColor = ContextCompat.getColor(requireContext(), R.color.slate_700)
            catChips.forEach { (chip, key) ->
                val isSelected = selectedCategory == key
                chip.setBackgroundResource(
                    if (isSelected) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive
                )
                chip.setTextColor(if (isSelected) activeColor else inactiveColor)
            }
        }

        catChips.forEach { (chip, key) ->
            chip.setOnClickListener {
                selectedCategory = key
                updateCatUi()
                applyFilter(binding.etFilterSaved.text?.toString().orEmpty())
            }
        }
        updateCatUi()
    }

    private fun loadBookmarks() {
        val userId = sessionManager.userId ?: return
        showState(loading = true)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = materialRepository.getBookmarks(userId)
            if (_binding == null) return@launch
            binding.swipeRefresh.isRefreshing = false
            result.onSuccess { bookmarks ->
                savedMaterials = bookmarks.mapNotNull { it.materials }
                binding.tvSavedCountBadge.text = "${savedMaterials.size} Berkas"
                applyFilter(binding.etFilterSaved.text?.toString().orEmpty())
            }.onFailure { err ->
                binding.stateError.tvErrorMessage.text =
                    err.message ?: "Gagal memuat materi tersimpan."
                showState(error = true)
            }
        }
    }

    private fun applyFilter(query: String) {
        val q = query.trim().lowercase()
        val byQuery = if (q.isEmpty()) {
            savedMaterials
        } else {
            savedMaterials.filter {
                it.title.lowercase().contains(q) || it.courseName.lowercase().contains(q)
            }
        }

        val byCategory = if (selectedCategory == "Semua") {
            byQuery
        } else {
            byQuery.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }

        val sorted = when (selectedSort) {
            "Rating" -> byCategory.sortedByDescending { it.ratingAvg }
            "Nama A-Z" -> byCategory.sortedBy { it.title.lowercase() }
            else -> byCategory
        }

        if (sorted.isEmpty()) {
            binding.stateEmpty.tvEmptyTitle.text = "Simpan Catatan Favoritmu"
            binding.stateEmpty.tvEmptyDescription.text =
                "Belum ada materi tersimpan. Tandai catatan saat menjelajah agar cepat dibuka kembali."
            showState(empty = true)
        } else {
            adapter.submitList(sorted)
            showState()
        }
    }

    private fun removeBookmark(material: MaterialModel) {
        val userId = sessionManager.userId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val result = materialRepository.removeBookmark(userId, material.id)
            if (_binding == null) return@launch
            result.onSuccess {
                savedMaterials = savedMaterials.filterNot { it.id == material.id }
                binding.tvSavedCountBadge.text = "${savedMaterials.size} Berkas"
                applyFilter(binding.etFilterSaved.text?.toString().orEmpty())
                Snackbar.make(binding.root, "Materi dihapus dari tersimpan", Snackbar.LENGTH_SHORT).show()
            }.onFailure { err ->
                Snackbar.make(binding.root, err.message ?: "Gagal menghapus bookmark", Snackbar.LENGTH_SHORT).show()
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
