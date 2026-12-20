package com.example.projectuas.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.projectuas.MainActivity
import com.example.projectuas.R
import com.example.projectuas.core.session.SessionManager
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.data.repository.ProfileRepository
import com.example.projectuas.databinding.FragmentProfileBinding
import com.example.projectuas.ui.detail.MaterialDetailActivity
import com.example.projectuas.ui.notification.NotificationActivity
import com.example.projectuas.ui.settings.SettingsActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.util.Locale

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var profileRepository: ProfileRepository
    private lateinit var materialRepository: MaterialRepository
    private lateinit var adapter: ProfileMaterialAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        profileRepository = ProfileRepository(requireContext())
        materialRepository = MaterialRepository(requireContext())

        adapter = ProfileMaterialAdapter(
            onItemClick = { material ->
                openMaterialDetail(material)
            },
            onEditClick = { material ->
                openMaterialDetail(material)
            },
            onDeleteClick = { material ->
                confirmDeleteMaterial(material)
            }
        )

        binding.rvMyMaterials.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyMaterials.adapter = adapter

        binding.topNavbar.tvNavTitle.text = "Profil Mahasiswa"
        binding.topNavbar.btnNavNotification.apply {
            visibility = View.VISIBLE
            setOnClickListener {
                startActivity(Intent(requireContext(), NotificationActivity::class.java))
            }
        }
        binding.topNavbar.btnNavAction2.apply {
            visibility = View.VISIBLE
            setImageResource(R.drawable.ic_settings)
            contentDescription = "Pengaturan"
            setOnClickListener {
                startActivity(Intent(requireContext(), SettingsActivity::class.java))
            }
        }
        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }
        binding.btnUploadNewNote.setOnClickListener {
            (activity as? MainActivity)?.switchToTab(R.id.nav_upload)
        }
        binding.btnRedeemPoints.setOnClickListener {
            Snackbar.make(
                binding.root,
                "Poin kontributor dapat ditukar dengan lencana eksklusif EduShare.",
                Snackbar.LENGTH_SHORT
            ).show()
        }

        setupProfileTabs()
    }

    private fun setupProfileTabs() {
        fun selectTab(showMaterials: Boolean) {
            val activeColor = ContextCompat.getColor(requireContext(), R.color.brand_600)
            val inactiveText = ContextCompat.getColor(requireContext(), R.color.slate_500)
            val inactiveLine = ContextCompat.getColor(requireContext(), R.color.slate_200)

            binding.tvTabMyMaterials.setTextColor(if (showMaterials) activeColor else inactiveText)
            binding.indicatorMyMaterials.setBackgroundColor(if (showMaterials) activeColor else inactiveLine)

            binding.tvTabAboutActivity.setTextColor(if (!showMaterials) activeColor else inactiveText)
            binding.indicatorAboutActivity.setBackgroundColor(if (!showMaterials) activeColor else inactiveLine)

            binding.layoutMyMaterialsSection.visibility = if (showMaterials) View.VISIBLE else View.GONE
            binding.layoutAboutSection.visibility = if (!showMaterials) View.VISIBLE else View.GONE
        }

        binding.tabMyMaterials.setOnClickListener { selectTab(showMaterials = true) }
        binding.tabAboutActivity.setOnClickListener { selectTab(showMaterials = false) }
        selectTab(showMaterials = true)
    }

    override fun onResume() {
        super.onResume()
        loadProfileData()
    }

    private fun loadProfileData() {
        val userId = sessionManager.userId ?: return
        val fallbackName = sessionManager.userFullName ?: "Mahasiswa EduShare"
        val fallbackMajor = sessionManager.userMajor ?: "Program Studi"
        val fallbackEmail = sessionManager.userEmail ?: "-"

        binding.tvFullName.text = fallbackName
        binding.tvMajor.text = fallbackMajor
        binding.tvAboutMajor.text = fallbackMajor
        binding.tvAboutEmail.text = fallbackEmail

        binding.stateLoading.stateLoadingRoot.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            val profileRes = profileRepository.getProfile(userId)
            val materialsRes = materialRepository.getMaterialsByUser(userId)
            if (_binding == null) return@launch
            binding.stateLoading.stateLoadingRoot.visibility = View.GONE

            profileRes.onSuccess { p ->
                val fullName = p.fullName.ifBlank { "Mahasiswa EduShare" }
                val major = p.major?.ifBlank { "Program Studi" } ?: "Program Studi"
                val bio = p.bio?.ifBlank { "Mahasiswa aktif di EduShare." }
                    ?: "Mahasiswa aktif di EduShare."

                binding.tvFullName.text = fullName
                binding.tvMajor.text = major
                binding.tvBio.text = bio
                binding.tvAboutMajor.text = major
                binding.tvAboutBio.text = bio

                sessionManager.userFullName = p.fullName
                sessionManager.userMajor = p.major

                if (!p.avatarUrl.isNullOrBlank()) {
                    Glide.with(this@ProfileFragment)
                        .load(p.avatarUrl)
                        .placeholder(R.drawable.img_avatar_default)
                        .circleCrop()
                        .into(binding.ivAvatar)
                }
            }

            materialsRes.onSuccess { list ->
                val count = list.size
                val avgRating = if (list.isEmpty()) 0.0 else list.map { it.ratingAvg }.average()
                val totalInteractions = list.sumOf { it.ratingCount }
                val rewardPoints = count * 40

                binding.tvStatMaterialsCount.text = count.toString()
                binding.tvStatAvgRating.text = String.format(Locale.US, "%.1f", avgRating)
                binding.tvStatTotalDownloads.text = totalInteractions.toString()
                binding.tvRewardPoints.text = "$rewardPoints Poin EduShare"
                binding.tvMyMaterialsBadge.text = count.toString()

                adapter.submitList(list)
                binding.tvEmptyUploads.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun openMaterialDetail(material: MaterialModel) {
        val intent = Intent(requireContext(), MaterialDetailActivity::class.java).apply {
            putExtra(MaterialDetailActivity.EXTRA_MATERIAL_ID, material.id)
        }
        startActivity(intent)
    }

    private fun confirmDeleteMaterial(material: MaterialModel) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Materi")
            .setMessage("Yakin ingin menghapus \"${material.title}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val res = materialRepository.deleteMaterial(material.id)
                    if (_binding == null) return@launch
                    res.onSuccess {
                        Snackbar.make(binding.root, "Materi dihapus", Snackbar.LENGTH_SHORT).show()
                        loadProfileData()
                    }.onFailure { err ->
                        Snackbar.make(binding.root, err.message ?: "Gagal menghapus materi", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
