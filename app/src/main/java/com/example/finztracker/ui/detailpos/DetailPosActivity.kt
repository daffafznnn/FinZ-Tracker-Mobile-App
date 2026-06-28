package com.example.finztracker.ui.detailpos

import android.content.Intent
import android.graphics.Canvas
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.finztracker.FinZApplication
import com.example.finztracker.R
import com.example.finztracker.data.local.entity.Transaksi
import com.example.finztracker.databinding.ActivityDetailPosBinding
import com.example.finztracker.ui.formtransaksi.FormTransaksiActivity
import com.example.finztracker.util.CurrencyFormatter
import kotlinx.coroutines.launch

class DetailPosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailPosBinding

    private val idPos: Long by lazy { intent.getLongExtra(EXTRA_ID_POS, -1L) }

    private val viewModel: DetailPosViewModel by viewModels {
        DetailPosViewModelFactory((application as FinZApplication).repository, idPos)
    }

    private val transaksiAdapter = TransaksiAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        setupRecyclerView()
        observeState()

        binding.btnBack.setOnClickListener { finish() }
        binding.fabTambahTransaksi.setOnClickListener {
            startActivity(
                Intent(this, FormTransaksiActivity::class.java)
                    .putExtra(FormTransaksiActivity.EXTRA_ID_POS, idPos)
            )
        }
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

    private fun setupRecyclerView() {
        binding.recyclerTransaksi.layoutManager = LinearLayoutManager(this)
        binding.recyclerTransaksi.adapter = transaksiAdapter
        attachSwipeToDelete()
    }

    private fun attachSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false

            override fun onChildDraw(c: Canvas, rv: RecyclerView, vh: RecyclerView.ViewHolder, dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
                super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive)
            }

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val pos = vh.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                val transaksi = transaksiAdapter.currentList[pos]
                transaksiAdapter.notifyItemChanged(pos)
                confirmDeleteTransaksi(transaksi)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.recyclerTransaksi)
    }

    private fun confirmDeleteTransaksi(transaksi: Transaksi) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_transaksi_title)
            .setMessage(R.string.delete_transaksi_message)
            .setPositiveButton(R.string.delete_confirm) { _, _ ->
                viewModel.hapusTransaksi(transaksi.idTransaksi)
            }
            .setNegativeButton(R.string.delete_cancel, null)
            .show()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val pos = state.pos
                    if (pos != null) {
                        binding.textPosName.text = pos.namaPos
                        binding.textSisaSaldo.text = CurrencyFormatter.format(pos.sisaSaldo)
                        binding.textBudgetInfo.text =
                            getString(R.string.budget_prefix, CurrencyFormatter.format(pos.budgetAwal))
                        binding.textSisaSaldo.setTextColor(
                            if (pos.sisaSaldo < 0) getColor(R.color.saldo_negative)
                            else getColor(android.R.color.white)
                        )
                    }

                    transaksiAdapter.submitList(state.transaksiList)
                    binding.emptyTransaksi.visibility =
                        if (!state.isLoading && state.transaksiList.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    companion object {
        const val EXTRA_ID_POS = "extra_id_pos"
    }
}
