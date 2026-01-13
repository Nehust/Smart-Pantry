package com.example.smartpantry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.smartpantry.PantryApplication
import com.example.smartpantry.databinding.FragmentItemDetailBinding
import com.example.smartpantry.ui.viewmodel.ItemDetailViewModel
import com.example.smartpantry.ui.viewmodel.PantryViewModelFactory
import com.google.android.material.transition.MaterialFadeThrough
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ItemDetailFragment : Fragment() {

    private var _binding: FragmentItemDetailBinding? = null
    private val binding get() = _binding!!
    
    private val args: ItemDetailFragmentArgs by navArgs()

    private val viewModel: ItemDetailViewModel by viewModels {
        PantryViewModelFactory((requireActivity().application as PantryApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialFadeThrough().apply { duration = 300L }
        exitTransition = MaterialFadeThrough().apply { duration = 300L }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentItemDetailBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.item = null
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val barcode = args.barcode
        if (barcode != null) {
            viewModel.loadItemByBarcode(barcode)
        } else {
             Toast.makeText(context, "Lỗi: Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show()
             findNavController().popBackStack()
        }

        observeViewModel()
        setupListeners()
    }

    private fun observeViewModel() {
        viewModel.item.observe(viewLifecycleOwner) { item ->
            if (item != null) {
                binding.item = item
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.tvDetailExpiry.text = "Hạn dùng: " + sdf.format(Date(item.expiryDate))
            } else {
                // Item might have been deleted
            }
        }
    }

    private fun setupListeners() {
        binding.btnPlus.setOnClickListener {
            val currentItem = viewModel.item.value ?: return@setOnClickListener
            viewModel.updateQuantity(currentItem, currentItem.quantity + 1)
        }

        binding.btnMinus.setOnClickListener {
            val currentItem = viewModel.item.value ?: return@setOnClickListener
            if (currentItem.quantity > 1) {
                viewModel.updateQuantity(currentItem, currentItem.quantity - 1)
            } else {
                Toast.makeText(context, "Số lượng tối thiểu là 1. Dùng nút Delete để xóa.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnDelete.setOnClickListener {
            val currentItem = viewModel.item.value ?: return@setOnClickListener
            viewModel.deleteItem(currentItem)
            findNavController().previousBackStackEntry?.savedStateHandle?.set("snackbar_message", "Đã xóa sản phẩm")
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}