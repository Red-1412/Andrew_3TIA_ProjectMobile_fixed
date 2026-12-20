package com.example.projectuas.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.MainActivity
import com.example.projectuas.R
import com.example.projectuas.core.session.SessionManager
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.databinding.FragmentTabPublicMaterialsBinding
import com.example.projectuas.ui.detail.MaterialDetailActivity
import com.example.projectuas.ui.explore.SearchResultActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.util.Locale

class PublicMaterialsTabFragment : Fragment() {

    private var _binding: FragmentTabPublicMaterialsBinding? = null
    private val binding get() = _binding!!

    private lateinit var materialRepository: MaterialRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var popularAdapter: PopularMaterialAdapter
    private lateinit var adapter: MaterialAdapter

    private var allMaterials: List<MaterialModel> = emptyList()
    private var selectedCourseFilter: String = "Semua"
    private var sortByRating: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabPublicMaterialsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        materialRepository = MaterialRepository(requireContext())
        sessionManager = SessionManager(requireContext())

        popularAdapter = PopularMaterialAdapter(
            onItemClick = { openDetail(it) },
            onBookmarkClick = { bookmarkMaterial(it) }
        )

        adapter = MaterialAdapter(
            onItemClick = { openDetail(it) },
            onActionClick = { bookmarkMaterial(it) }
        )

        binding.rvPopularMaterials.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvPopularMaterials.adapter = popularAdapter

        binding.rvPublicMaterials.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPublicMaterials.adapter = adapter

        binding.searchBarCard.setOnClickListener {
            startActivity(Intent(requireContext(), SearchResultActivity::class.java))
        }
        binding.btnSearchFilter.setOnClickListener {
            (activity as? MainActivity)?.switchToTab(R.id.nav_explore)
        }
        binding.tvSeeAllCourses.setOnClickListener {
            (activity as? MainActivity)?.switchToTab(R.id.nav_explore)
        }

        setupCourseChips()

        binding.btnSortLatest.setOnClickListener {
            sortByRating = !sortByRating
            binding.tvSortLabel.text = if (sortByRating) "Rating Tertinggi" else "Urutkan"
            applyFilterAndSort()
        }

        binding.swipeRefresh.setOnRefreshListener { loadMaterials() }
        binding.stateError.btnRetry.setOnClickListener { loadMaterials() }

        bindContinueLearning()
        loadMaterials()
    }

    private fun setupCourseChips() {
        val chipMap = listOf(
            binding.chipCourseAll to "Semua",
            binding.chipCourseProg to "Pemrograman",
            binding.chipCourseDb to "Basis Data",
            binding.chipCourseNet to "Jaringan",
            binding.chipCourseStat to "Statistika",
            binding.chipCourseMl to "Machine Learning"
        )

        chipMap.forEach { (chipView, filterKey) ->
            chipView.setOnClickListener {
                selectedCourseFilter = filterKey
                updateChipStyles(chipMap, chipView)
                applyFilterAndSort()
            }
        }
    }

    private fun updateChipStyles(
        chipMap: List<Pair<LinearLayout, String>>,
        selectedChip: LinearLayout
    ) {
        val ctx = requireContext()
        val white = ContextCompat.getColor(ctx, R.color.white)
        val slate700 = ContextCompat.getColor(ctx, R.color.slate_700)

        chipMap.forEach { (chip, _) ->
            val isSelected = chip == selectedChip
            chip.setBackgroundResource(
                if (isSelected) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive
            )
            for (i in 0 until chip.childCount) {
                when (val child = chip.getChildAt(i)) {
                    is ImageView -> child.setColorFilter(if (isSelected) white else slate700)
                    is TextView -> child.setTextColor(if (isSelected) white else slate700)
                }
            }
        }
    }

    private fun loadMaterials() {
        showState(loading = true)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = materialRepository.getPublicMaterials()
            if (_binding == null) return@launch
            binding.swipeRefresh.isRefreshing = false
            result.onSuccess { list ->
                allMaterials = list
                if (list.isEmpty()) {
                    binding.stateEmpty.tvEmptyTitle.text = "Belum Ada Materi Publik"
                    binding.stateEmpty.tvEmptyDescription.text =
                        "Jadilah yang pertama membagikan catatan kuliah di EduShare!"
                    showState(empty = true)
                } else {
                    bindContinueLearning()
                    val popularList = list.sortedByDescending { it.ratingAvg }.take(6)
                    popularAdapter.submitList(popularList)
                    applyFilterAndSort()
                    showState()
                }
            }.onFailure { err ->
                binding.stateError.tvErrorMessage.text =
                    err.message ?: "Gagal memuat materi publik."
                showState(error = true)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        bindContinueLearning()
    }

    private fun bindContinueLearning() {
        val lastProgress = com.example.projectuas.core.session.ReadingProgressManager(requireContext())
            .getLastProgress()

        binding.cardContinueLearning.visibility = View.VISIBLE
        binding.progressContinue.max = 100

        if (lastProgress != null) {
            val typeUpper = lastProgress.fileType.uppercase(Locale.ROOT)
            val percent = lastProgress.progressPercent.coerceIn(0, 100)
            binding.tvContinueBadge.text = if (lastProgress.totalPages > 1) {
                "$typeUpper • ${lastProgress.totalPages} Hal"
            } else {
                typeUpper
            }
            binding.tvContinueTitle.text = lastProgress.title
            binding.tvContinueSubtitle.text = if (lastProgress.totalPages > 1) {
                "Terakhir dibaca di Halaman ${lastProgress.currentPage} dari ${lastProgress.totalPages}"
            } else {
                "Terakhir dibaca • $percent% selesai"
            }
            binding.progressContinue.setProgress(percent, false)
            binding.tvContinuePercent.text = "$percent% selesai"
            binding.btnContinueLearning.text = "Lanjutkan"

            val openReader = {
                val intent = Intent(
                    requireContext(),
                    com.example.projectuas.ui.detail.DocumentReaderActivity::class.java
                ).apply {
                    putExtra(
                        com.example.projectuas.ui.detail.DocumentReaderActivity.EXTRA_MATERIAL_ID,
                        lastProgress.materialId
                    )
                    putExtra(
                        com.example.projectuas.ui.detail.DocumentReaderActivity.EXTRA_TITLE,
                        lastProgress.title
                    )
                    putExtra(
                        com.example.projectuas.ui.detail.DocumentReaderActivity.EXTRA_FILE_URL,
                        lastProgress.fileUrl
                    )
                    putExtra(
                        com.example.projectuas.ui.detail.DocumentReaderActivity.EXTRA_FILE_TYPE,
                        lastProgress.fileType
                    )
                    putExtra(
                        com.example.projectuas.ui.detail.DocumentReaderActivity.EXTRA_START_PAGE,
                        lastProgress.currentPage
                    )
                }
                startActivity(intent)
            }
            binding.cardContinueLearning.setOnClickListener { openReader() }
            binding.btnContinueLearning.setOnClickListener { openReader() }
            return
        }

        // Empty state: user hasn't opened any material to read yet
        binding.tvContinueBadge.text = "BELUM DIBACA"
        binding.tvContinueTitle.text = "Belum ada materi yang dibaca"
        binding.tvContinueSubtitle.text = "Pilih dan baca materi untuk mulai melacak progres belajarmu"
        binding.progressContinue.setProgress(0, false)
        binding.tvContinuePercent.text = "0% selesai"
        binding.btnContinueLearning.text = "Jelajahi"

        val goToExplore = {
            (activity as? MainActivity)?.switchToTab(R.id.nav_explore)
            Unit
        }
        binding.cardContinueLearning.setOnClickListener { goToExplore() }
        binding.btnContinueLearning.setOnClickListener { goToExplore() }
    }

    private fun applyFilterAndSort() {
        val filtered = if (selectedCourseFilter == "Semua") {
            allMaterials
        } else {
            val key = selectedCourseFilter.lowercase(Locale.ROOT)
            allMaterials.filter {
                it.courseName.lowercase(Locale.ROOT).contains(key) ||
                    it.category.lowercase(Locale.ROOT).contains(key) ||
                    it.title.lowercase(Locale.ROOT).contains(key)
            }
        }

        val sorted = if (sortByRating) {
            filtered.sortedByDescending { it.ratingAvg }
        } else {
            filtered
        }
        adapter.submitList(sorted)
    }

    private fun openDetail(material: MaterialModel) {
        val intent = Intent(requireContext(), MaterialDetailActivity::class.java).apply {
            putExtra(MaterialDetailActivity.EXTRA_MATERIAL_ID, material.id)
        }
        startActivity(intent)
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
