package com.example.smartpantry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.smartpantry.PantryApplication
import com.example.smartpantry.R
import com.example.smartpantry.databinding.FragmentExpiringSoonBinding
import com.example.smartpantry.ui.viewmodel.PantryListViewModel
import com.example.smartpantry.ui.viewmodel.PantryViewModelFactory
import com.google.android.material.transition.MaterialFadeThrough

class ExpiringSoonFragment : Fragment() {

    private var _binding: FragmentExpiringSoonBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PantryListViewModel by viewModels {
        PantryViewModelFactory((requireActivity().application as PantryApplication).repository)
    }

    private lateinit var pantryAdapter: PantryAdapter
    private var currentFilterDays = 7

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialFadeThrough().apply { duration = 300L }
        exitTransition = MaterialFadeThrough().apply { duration = 300L }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpiringSoonBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilterChips()
        observeViewModel()

        viewModel.loadExpiringItemsByDays(currentFilterDays)
    }

    private fun setupRecyclerView() {
        pantryAdapter = PantryAdapter { item ->
            val action = ExpiringSoonFragmentDirections.actionExpiringToDetail(barcode = item.barcode)
            findNavController().navigate(action)
        }
        binding.rvExpiring.adapter = pantryAdapter
    }

    private fun setupFilterChips() {
        binding.chipGroupDays.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            
            currentFilterDays = when (selectedChipId) {
                R.id.chip_3_days -> 3
                R.id.chip_7_days -> 7
                R.id.chip_14_days -> 14
                else -> 7
            }
            viewModel.loadExpiringItemsByDays(currentFilterDays)
        }
    }

    private fun observeViewModel() {
        viewModel.expiringItems.observe(viewLifecycleOwner) { items ->
            pantryAdapter.submitList(items)

            val itemCount = items.size
            binding.layoutEmptyState.isVisible = itemCount == 0
            binding.rvExpiring.isVisible = itemCount > 0

            if (itemCount > 0) {
                binding.tvSummaryTitle.text = "Bạn có $itemCount món sắp hết hạn"
            } else {
                binding.tvSummaryTitle.text = "Không có sản phẩm nào"
            }
            binding.tvSummarySubtitle.text = "Trong vòng $currentFilterDays ngày tới"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}