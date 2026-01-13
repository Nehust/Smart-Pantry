package com.example.smartpantry.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpantry.PantryApplication
import com.example.smartpantry.R
import com.example.smartpantry.databinding.FragmentPantryListBinding
import com.example.smartpantry.ui.viewmodel.PantryListViewModel
import com.example.smartpantry.ui.viewmodel.PantryViewModelFactory
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.transition.MaterialFadeThrough

class PantryListFragment : Fragment() {

    private var _binding: FragmentPantryListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PantryListViewModel by viewModels {
        PantryViewModelFactory((requireActivity().application as PantryApplication).repository)
    }

    private lateinit var pantryAdapter: PantryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialFadeThrough().apply { duration = 300L }
        exitTransition = MaterialFadeThrough().apply { duration = 300L }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPantryListBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMenu()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
        handleSnackbar()
    }

    private fun handleSnackbar() {
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<String>("snackbar_message")
            ?.observe(viewLifecycleOwner) { message ->
                if (message != null) {
                    Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
                        .setAnchorView(binding.fabAdd)
                        .show()
                    findNavController().currentBackStackEntry?.savedStateHandle?.remove<String>("snackbar_message")
                }
            }
    }

    private fun setupMenu() {
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.pantry_list_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_expiring_soon -> {
                        findNavController().navigate(PantryListFragmentDirections.actionListToExpiring())
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun setupRecyclerView() {
        pantryAdapter = PantryAdapter { item ->
            findNavController().navigate(PantryListFragmentDirections.actionListToDetail(item.barcode))
        }
        binding.rvPantry.adapter = pantryAdapter

        binding.rvPantry.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy > 0 && binding.fabAdd.isExtended) {
                    binding.fabAdd.shrink()
                } else if (dy < 0 && !binding.fabAdd.isExtended) {
                    binding.fabAdd.extend()
                }
            }
        })
    }

    private fun setupListeners() {
        binding.fabAdd.setOnClickListener {
            findNavController().navigate(PantryListFragmentDirections.actionListToAddScan())
        }

        binding.btnAddFirstItem.setOnClickListener {
             findNavController().navigate(PantryListFragmentDirections.actionListToAddScan())
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeViewModel() {
        viewModel.pantryItems.observe(viewLifecycleOwner) { items ->
            pantryAdapter.submitList(items)
            binding.layoutEmptyState.isVisible = items.isNullOrEmpty()
            binding.rvPantry.isVisible = !items.isNullOrEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}