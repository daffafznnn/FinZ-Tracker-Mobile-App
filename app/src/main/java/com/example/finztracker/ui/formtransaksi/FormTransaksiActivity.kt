package com.example.finztracker.ui.formtransaksi

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.finztracker.FinZApplication
import com.example.finztracker.data.local.entity.PosKeuangan
import com.example.finztracker.databinding.ActivityFormTransaksiBinding
import com.example.finztracker.di.ViewModelFactory
import com.example.finztracker.ui.common.FormResult
import kotlinx.coroutines.launch

class FormTransaksiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormTransaksiBinding

    private val viewModel: FormTransaksiViewModel by viewModels {
        ViewModelFactory((application as FinZApplication).repository)
    }

    private val preselectId: Long by lazy { intent.getLongExtra(EXTRA_ID_POS, NO_ID) }

    private var posList: List<PosKeuangan> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityFormTransaksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        observePosList()
        observeSaveResult()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSimpan.setOnClickListener { submit() }
    }

    private fun applyWindowInsets() {
        val padBase = (24 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
            val insets = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(
                padBase + insets.left,
                padBase + insets.top,
                padBase + insets.right,
                padBase + insets.bottom
            )
            windowInsets
        }
    }

    private fun submit() {
        val selectedIndex = binding.spinnerPos.selectedItemPosition
        val idPos = posList.getOrNull(selectedIndex)?.idPos ?: NO_ID
        val nominal = binding.editNominal.text.toString().toDoubleOrNull() ?: 0.0
        val keterangan = binding.editKeterangan.text.toString()
        viewModel.catatTransaksi(idPos, nominal, keterangan)
    }

    private fun observePosList() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.posList.collect { list ->
                    posList = list
                    val adapter = ArrayAdapter(
                        this@FormTransaksiActivity,
                        android.R.layout.simple_spinner_item,
                        list.map { it.namaPos }
                    ).apply {
                        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    }
                    binding.spinnerPos.adapter = adapter

                    val index = list.indexOfFirst { it.idPos == preselectId }
                    if (index >= 0) binding.spinnerPos.setSelection(index)
                }
            }
        }
    }

    private fun observeSaveResult() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.saveResult.collect { result ->
                    when (result) {
                        is FormResult.Success -> finish()
                        is FormResult.Error ->
                            Toast.makeText(this@FormTransaksiActivity, result.message, Toast.LENGTH_SHORT).show()
                        FormResult.Idle -> Unit
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_ID_POS = "extra_id_pos"
        const val NO_ID = -1L
    }
}
