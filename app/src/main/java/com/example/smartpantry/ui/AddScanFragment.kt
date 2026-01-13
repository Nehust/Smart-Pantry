package com.example.smartpantry.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.smartpantry.PantryApplication
import com.example.smartpantry.R
import com.example.smartpantry.databinding.FragmentAddScanBinding
import com.example.smartpantry.ui.viewmodel.AddScanViewModel
import com.example.smartpantry.ui.viewmodel.PantryViewModelFactory
import com.example.smartpantry.utils.UiState
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.transition.MaterialFadeThrough
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddScanFragment : Fragment() {

    private var _binding: FragmentAddScanBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddScanViewModel by viewModels {
        PantryViewModelFactory((requireActivity().application as PantryApplication).repository)
    }

    private var selectedExpiryDateMillis: Long? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) launchScanner() else showToast("Cần quyền Camera để quét mã vạch.")
        }

    private val scanLauncher =
        registerForActivityResult(ScanContract()) { result ->
            result.contents?.let { barcode ->
                binding.etBarcode.setText(barcode)
                viewModel.setBarcode(barcode)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialFadeThrough().apply { duration = 300L }
        exitTransition = MaterialFadeThrough().apply { duration = 300L }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddScanBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
        viewModel.resetState()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupClickListeners() {
        binding.tilBarcode.setEndIconOnClickListener {
            checkCameraPermissionAndScan()
        }

        binding.btnLookup.setOnClickListener {
            val barcode = binding.etBarcode.text.toString()
            if (barcode.isNotBlank()) viewModel.setBarcode(barcode)
        }

        binding.etExpiry.setOnClickListener {
            showDatePicker()
        }
        
        binding.btnSave.setOnClickListener {
            handleSave()
        }
    }

    private fun observeViewModel() {
        viewModel.lookupState.observe(viewLifecycleOwner) { state ->
            binding.loadingIndicator.isVisible = false
            binding.cardPreviewSuccess.isVisible = false
            binding.layoutLookupError.isVisible = false

            when (state) {
                is UiState.Idle -> { /* Do nothing */ }
                is UiState.Loading -> {
                    binding.loadingIndicator.isVisible = true
                }
                is UiState.Success -> {
                    val product = state.data
                    // *** THÊM LOG ĐỂ DEBUG ***
                    Log.d("AddScanFragment", "API Success. Product Info: $product")

                    binding.cardPreviewSuccess.isVisible = true
                    binding.etName.setText(product.name)
                    binding.tvPreviewName.text = product.name
                    binding.tvPreviewBrand.text = product.brand
                    Glide.with(this)
                        .load(product.imageUrl)
                        .placeholder(R.drawable.ic_inventory_24)
                        .into(binding.imgPreview)
                    showToast("Đã tìm thấy: ${product.name}")
                }
                is UiState.Error -> {
                    binding.layoutLookupError.isVisible = true
                    binding.tvErrorMessage.text = "Không tìm thấy sản phẩm.\nVui lòng nhập thủ công."
                    binding.etName.requestFocus()
                }
            }
        }
        
        viewModel.saveState.observe(viewLifecycleOwner) { state ->
             if (state is UiState.Success && state.data) {
                 findNavController().previousBackStackEntry?.savedStateHandle?.set("snackbar_message", "Đã lưu sản phẩm ✅")
                 findNavController().popBackStack()
             } else if (state is UiState.Error) {
                 showToast("Lỗi: ${state.message}")
             }
        }
    }

    private fun handleSave() {
        val isNameValid = binding.etName.text.toString().isNotBlank()
        val isQuantityValid = (binding.etQuantity.text.toString().toIntOrNull() ?: 0) > 0
        val isExpiryValid = selectedExpiryDateMillis != null

        binding.tilName.error = null
        binding.tilQuantity.error = null
        binding.tilExpiry.error = null

        if (!isNameValid) {
            binding.tilName.error = "Tên sản phẩm không được để trống."
            return
        }
        if (!isQuantityValid) {
            binding.tilQuantity.error = "Số lượng phải lớn hơn 0."
            return
        }
        if (!isExpiryValid) {
            binding.tilExpiry.error = "Vui lòng chọn hạn sử dụng."
            return
        }

        viewModel.saveItem(
            nameFromInput = binding.etName.text.toString(),
            quantity = binding.etQuantity.text.toString().toInt(),
            expiryDate = selectedExpiryDateMillis!!,
            note = null
        )
    }
    
    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Chọn hạn sử dụng")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()
        
        datePicker.addOnPositiveButtonClickListener { selection ->
            selectedExpiryDateMillis = selection
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.etExpiry.setText(sdf.format(Date(selection)))
            binding.tilExpiry.error = null
        }
        
        datePicker.show(parentFragmentManager, "DATE_PICKER")
    }

    private fun checkCameraPermissionAndScan() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchScanner()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchScanner() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
            setPrompt("Di chuyển camera tới mã vạch")
            setBeepEnabled(true)
            setOrientationLocked(true)
        }
        scanLauncher.launch(options)
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}