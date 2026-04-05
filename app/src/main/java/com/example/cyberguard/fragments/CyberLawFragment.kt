package com.example.cyberguard.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cyberguard.R
import com.example.cyberguard.databinding.FragmentCyberLawBinding
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.divider.MaterialDividerItemDecoration

class CyberLawFragment : Fragment() {

    private var _binding: FragmentCyberLawBinding? = null
    private val binding get() = _binding!!

    private val sectionsList = mutableListOf<SectionItem>()
    private lateinit var sectionsAdapter: SectionsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCyberLawBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSearchBar()
        setupSectionsRecyclerView()
        loadAllSections()
        setupCategoryChips()
        setupQuickActions()
        applyWindowInsets()
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupSearchBar() {
        binding.etSearchSection.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterSections(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearchSection.text?.clear()
        }
    }

    private fun setupSectionsRecyclerView() {
        sectionsAdapter = SectionsAdapter { section ->
            showSectionDetailDialog(section)
        }

        binding.rvSections.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = sectionsAdapter
            setHasFixedSize(true)

            // Add divider between items
            val divider = MaterialDividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL)
            divider.dividerInsetStart = 72
            divider.dividerInsetEnd = 16
            addItemDecoration(divider)
        }
    }

    private fun loadAllSections() {
        sectionsList.clear()
        sectionsList.addAll(getAllSections())
        sectionsAdapter.submitList(sectionsList)
        updateResultCount(sectionsList.size)
    }

    private fun filterSections(query: String) {
        if (query.isEmpty()) {
            sectionsAdapter.submitList(sectionsList)
            updateResultCount(sectionsList.size)
            return
        }

        val filtered = sectionsList.filter { section ->
            section.sectionNumber.contains(query, ignoreCase = true) ||
                    section.title.contains(query, ignoreCase = true) ||
                    section.description.contains(query, ignoreCase = true)
        }
        sectionsAdapter.submitList(filtered)
        updateResultCount(filtered.size)
    }

    private fun updateResultCount(count: Int) {
        binding.tvResultCount.text = "$count sections found"

        if (count == 0) {
            binding.tvNoResults.visibility = View.VISIBLE
            binding.rvSections.visibility = View.GONE
        } else {
            binding.tvNoResults.visibility = View.GONE
            binding.rvSections.visibility = View.VISIBLE
        }
    }

    private fun setupCategoryChips() {
        val categories = listOf("All", "Cyber Crimes", "Identity Theft", "Privacy", "Terrorism", "Obscenity")

        categories.forEach { category ->
            val chip = Chip(requireContext()).apply {
                text = category
                isClickable = true
                isCheckable = true
                setChipIconResource(if (category == "All") R.drawable.ic_all else R.drawable.ic_risk)
                chipIconTint = ContextCompat.getColorStateList(requireContext(), R.color.primary_light)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        filterByCategory(category)
                    }
                }
            }
            binding.chipGroup.addView(chip)
        }

        // Set "All" as default selected
        if (binding.chipGroup.childCount > 0) {
            (binding.chipGroup.getChildAt(0) as Chip).isChecked = true
        }
    }

    private fun filterByCategory(category: String) {
        val filtered = when (category) {
            "All" -> getAllSections()
            "Cyber Crimes" -> getAllSections().filter { it.category == "Cyber Crimes" }
            "Identity Theft" -> getAllSections().filter { it.category == "Identity Theft" }
            "Privacy" -> getAllSections().filter { it.category == "Privacy" }
            "Terrorism" -> getAllSections().filter { it.category == "Terrorism" }
            "Obscenity" -> getAllSections().filter { it.category == "Obscenity" }
            else -> getAllSections()
        }
        sectionsAdapter.submitList(filtered)
        updateResultCount(filtered.size)

        // Clear search when filtering by category
        binding.etSearchSection.text?.clear()
    }

    private fun setupQuickActions() {
        binding.btnPopularSections.setOnClickListener {
            showPopularSectionsDialog()
        }

        binding.btnPenaltyCalculator.setOnClickListener {
            showPenaltyCalculatorDialog()
        }
    }

    private fun showSectionDetailDialog(section: SectionItem) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_section_detail, null)

        dialogView.findViewById<TextView>(R.id.tvSectionNumber).text = section.sectionNumber
        dialogView.findViewById<TextView>(R.id.tvSectionTitle).text = section.title
        dialogView.findViewById<TextView>(R.id.tvSectionDescription).text = section.description

        val penaltyText = "Penalty: ${section.penalty}"
        val imprisonmentText = "Imprisonment: ${section.imprisonment}"

        dialogView.findViewById<TextView>(R.id.tvPenalty).text = penaltyText
        dialogView.findViewById<TextView>(R.id.tvImprisonment).text = imprisonmentText
        dialogView.findViewById<TextView>(R.id.tvCategory).text = section.category

        // Set category color
        val categoryChip = dialogView.findViewById<com.google.android.material.chip.Chip>(R.id.chipCategory)
        categoryChip.text = section.category
        when (section.category) {
            "Cyber Crimes" -> categoryChip.chipBackgroundColor = ContextCompat.getColorStateList(requireContext(), R.color.danger)
            "Identity Theft" -> categoryChip.chipBackgroundColor = ContextCompat.getColorStateList(requireContext(), R.color.warning)
            "Privacy" -> categoryChip.chipBackgroundColor = ContextCompat.getColorStateList(requireContext(), R.color.secondary)
            "Terrorism" -> categoryChip.chipBackgroundColor = ContextCompat.getColorStateList(requireContext(), R.color.danger)
            "Obscenity" -> categoryChip.chipBackgroundColor = ContextCompat.getColorStateList(requireContext(), R.color.warning)
            else -> categoryChip.chipBackgroundColor = ContextCompat.getColorStateList(requireContext(), R.color.primary)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Close") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showPopularSectionsDialog() {
        val sections = listOf(
            "Section 43 - Damage to computer",
            "Section 65 - Tampering with source code",
            "Section 66 - Computer related offences",
            "Section 66C - Identity theft",
            "Section 66D - Cheating by personation",
            "Section 66E - Violation of privacy",
            "Section 66F - Cyber terrorism",
            "Section 67 - Publishing obscene material"
        )

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, sections)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("📜 Popular IT Act Sections")
            .setAdapter(adapter) { dialog, which ->
                val section = sections[which].substringBefore(" - ")
                binding.etSearchSection.setText(section)
                dialog.dismiss()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showPenaltyCalculatorDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_penalty_calculator, null)

        val spinnerOffense = dialogView.findViewById<Spinner>(R.id.spinnerOffense)
        val tvPenaltyResult = dialogView.findViewById<TextView>(R.id.tvPenaltyResult)
        val btnCalculate = dialogView.findViewById<Button>(R.id.btnCalculate)

        val offenses = listOf(
            "Section 43 - Unauthorized access",
            "Section 65 - Tampering with source code",
            "Section 66 - Computer related offences",
            "Section 66C - Identity theft",
            "Section 66D - Cheating by personation",
            "Section 66E - Violation of privacy",
            "Section 66F - Cyber terrorism",
            "Section 67 - Obscene material"
        )

        val penalties = mapOf(
            "Section 43 - Unauthorized access" to "Compensation up to ₹1 crore",
            "Section 65 - Tampering with source code" to "Fine up to ₹2 lakh",
            "Section 66 - Computer related offences" to "Fine up to ₹5 lakh, imprisonment up to 3 years",
            "Section 66C - Identity theft" to "Fine up to ₹1 lakh, imprisonment up to 3 years",
            "Section 66D - Cheating by personation" to "Fine up to ₹1 lakh, imprisonment up to 3 years",
            "Section 66E - Violation of privacy" to "Fine up to ₹1 lakh, imprisonment up to 3 years",
            "Section 66F - Cyber terrorism" to "Life imprisonment",
            "Section 67 - Obscene material" to "Fine up to ₹5 lakh, imprisonment up to 3 years"
        )

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, offenses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerOffense.adapter = adapter

        btnCalculate.setOnClickListener {
            val selected = spinnerOffense.selectedItem.toString()
            val penalty = penalties[selected] ?: "No information available"
            tvPenaltyResult.text = penalty
            tvPenaltyResult.visibility = View.VISIBLE
            tvPenaltyResult.animate().alpha(1f).setDuration(300).start()
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("⚖️ Penalty Calculator")
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun getAllSections(): List<SectionItem> {
        return listOf(
            SectionItem("Section 43", "Penalty for damage to computer", "If any person without permission accesses or damages computer system, they shall be liable to pay damages.", "Compensation up to ₹1 crore", "N/A", "Cyber Crimes"),
            SectionItem("Section 65", "Tampering with computer source documents", "Whoever knowingly conceals, destroys or alters computer source code shall be punished.", "Up to ₹2 lakh", "Up to 3 years", "Cyber Crimes"),
            SectionItem("Section 66", "Computer related offences", "If any person dishonestly or fraudulently does any act referred to in section 43, he shall be punishable.", "Up to ₹5 lakh", "Up to 3 years", "Cyber Crimes"),
            SectionItem("Section 66C", "Identity theft", "Whoever fraudulently uses electronic signature, password or any other unique identification feature shall be punished.", "Up to ₹1 lakh", "Up to 3 years", "Identity Theft"),
            SectionItem("Section 66D", "Cheating by personation", "Whoever cheats by personating using computer resource shall be punished.", "Up to ₹1 lakh", "Up to 3 years", "Identity Theft"),
            SectionItem("Section 66E", "Violation of privacy", "Whoever captures, publishes or transmits images of private area without consent shall be punished.", "Up to ₹1 lakh", "Up to 3 years", "Privacy"),
            SectionItem("Section 66F", "Cyber terrorism", "Whoever threatens unity, integrity, security of India through cyber means commits cyber terrorism.", "N/A", "Life imprisonment", "Terrorism"),
            SectionItem("Section 67", "Publishing obscene material", "Whoever publishes or transmits obscene material in electronic form shall be punished.", "Up to ₹5 lakh", "Up to 3 years (first conviction)", "Obscenity")
        )
    }

    data class SectionItem(
        val sectionNumber: String,
        val title: String,
        val description: String,
        val penalty: String,
        val imprisonment: String,
        val category: String
    )

    class SectionsAdapter(private val onItemClick: (SectionItem) -> Unit) :
        RecyclerView.Adapter<SectionsAdapter.SectionViewHolder>() {

        private var sections = listOf<SectionItem>()

        fun submitList(list: List<SectionItem>) {
            sections = list
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SectionViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_section_card, parent, false)
            return SectionViewHolder(view)
        }

        override fun onBindViewHolder(holder: SectionViewHolder, position: Int) {
            holder.bind(sections[position], onItemClick)
        }

        override fun getItemCount() = sections.size

        class SectionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val card = itemView.findViewById<MaterialCardView>(R.id.cardSection)
            private val tvSectionNumber = itemView.findViewById<TextView>(R.id.tvSectionNumber)
            private val tvTitle = itemView.findViewById<TextView>(R.id.tvTitle)
            private val tvDescription = itemView.findViewById<TextView>(R.id.tvDescription)
            private val chipCategory = itemView.findViewById<com.google.android.material.chip.Chip>(R.id.chipCategory)

            fun bind(section: SectionItem, onItemClick: (SectionItem) -> Unit) {
                tvSectionNumber.text = section.sectionNumber
                tvTitle.text = section.title
                tvDescription.text = section.description
                chipCategory.text = section.category

                // Set category color
                when (section.category) {
                    "Cyber Crimes" -> chipCategory.chipBackgroundColor = ContextCompat.getColorStateList(itemView.context, R.color.danger)
                    "Identity Theft" -> chipCategory.chipBackgroundColor = ContextCompat.getColorStateList(itemView.context, R.color.warning)
                    "Privacy" -> chipCategory.chipBackgroundColor = ContextCompat.getColorStateList(itemView.context, R.color.secondary)
                    "Terrorism" -> chipCategory.chipBackgroundColor = ContextCompat.getColorStateList(itemView.context, R.color.danger)
                    "Obscenity" -> chipCategory.chipBackgroundColor = ContextCompat.getColorStateList(itemView.context, R.color.warning)
                    else -> chipCategory.chipBackgroundColor = ContextCompat.getColorStateList(itemView.context, R.color.primary)
                }

                // Animate card on click
                card.setOnClickListener {
                    card.animate().scaleX(0.98f).scaleY(0.98f).setDuration(100).withEndAction {
                        card.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                        onItemClick(section)
                    }.start()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}