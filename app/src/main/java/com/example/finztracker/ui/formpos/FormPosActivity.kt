package com.example.finztracker.ui.formpos

import android.os.Bundle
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
import com.example.finztracker.R
import com.example.finztracker.databinding.ActivityFormPosBinding
import com.example.finztracker.di.ViewModelFactory
import com.example.finztracker.ui.common.FormResult
import kotlinx.coroutines.launch

class FormPosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormPosBinding

    private val viewModel: FormPosViewModel by viewModels {
        ViewModelFactory((application as FinZApplication).repository)
    }

    private val idPos: Long by lazy { intent.getLongExtra(EXTRA_ID_POS, NO_ID) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityFormPosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()

        val isEdit = idPos > NO_ID
        binding.textTitle.setText(
            if (isEdit) R.string.form_pos_title_edit else R.string.form_pos_title_add
        )

        if (isEdit) {
            viewModel.loadPos(idPos)
            observePrefill()
        }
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
        val nama = binding.editNamaPos.text.toString()
        val budget = binding.editBudget.text.toString().toDoubleOrNull() ?: 0.0
        viewModel.simpanPos(idPos, nama, budget)
    }

    private fun observePrefill() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.prefill.collect { pos ->
                    pos ?: return@collect
                    binding.editNamaPos.setText(pos.namaPos)
                    binding.editBudget.setText(pos.budgetAwal.toLong().toString())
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
                            Toast.makeText(this@FormPosActivity, result.message, Toast.LENGTH_SHORT).show()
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
