package com.example.finztracker.ui.dashboard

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
import com.example.finztracker.data.local.model.PosWithBalance
import com.example.finztracker.databinding.ActivityDashboardBinding
import com.example.finztracker.di.ViewModelFactory
import com.example.finztracker.ui.detailpos.DetailPosActivity
import com.example.finztracker.ui.formpos.FormPosActivity
import com.example.finztracker.util.CurrencyFormatter
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var adapter: PosAdapter

    private val viewModel: DashboardViewModel by viewModels {
        ViewModelFactory((application as FinZApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        initAdapter()
        setupRecyclerView()
        observeState()

        binding.fabTambahPos.setOnClickListener { openFormPos(FormPosActivity.NO_ID) }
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

    private fun initAdapter() {
        adapter = PosAdapter(
            onItemClick = { pos -> openDetailPos(pos.idPos) },
            onEditClick = { pos -> openFormPos(pos.idPos) },
            onDeleteClick = { pos -> confirmDelete(pos) }
        )
    }

    private fun setupRecyclerView() {
        binding.recyclerViewPos.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewPos.adapter = adapter
        attachSwipeActions()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.textTotalSaldo.text = CurrencyFormatter.format(state.totalSaldo)
                    adapter.submitList(state.posList)
                    binding.emptyView.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun attachSwipeActions() {
        val density = resources.displayMetrics.density
        val actionTotalPx = 144 * density  // 72dp edit + 72dp delete

        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false

            override fun getSwipeThreshold(viewHolder: RecyclerView.ViewHolder) = 0.4f

            override fun getSwipeEscapeVelocity(defaultValue: Float) = defaultValue * 8f

            override fun onChildDraw(
                c: Canvas, rv: RecyclerView, vh: RecyclerView.ViewHolder,
                dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
            ) {
                val holder = vh as PosAdapter.PosViewHolder
                // Translate only cardFront, clamped to action button area
                holder.binding.cardFront.translationX = dX.coerceIn(-actionTotalPx, 0f)
                // Don't call super — avoid default itemView translation (no dismiss animation)
            }

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val pos = vh.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                val item = adapter.currentList[pos]
                adapter.openItem(item.idPos, pos)
                // notifyItemChanged interrupts ItemTouchHelper's default dismiss animation
                adapter.notifyItemChanged(pos)
            }

            override fun clearView(rv: RecyclerView, vh: RecyclerView.ViewHolder) {
                val holder = vh as PosAdapter.PosViewHolder
                val pos = holder.bindingAdapterPosition
                // Snap cardFront to correct position (open or closed)
                val targetX = if (pos != RecyclerView.NO_POSITION) {
                    val item = adapter.currentList.getOrNull(pos)
                    if (item != null && adapter.isOpen(item.idPos)) -actionTotalPx else 0f
                } else 0f
                holder.binding.cardFront.animate()
                    .translationX(targetX)
                    .setDuration(150)
                    .withLayer()
                    .start()
                super.clearView(rv, vh)
            }

            override fun onSelectedChanged(vh: RecyclerView.ViewHolder?, actionState: Int) {
                super.onSelectedChanged(vh, actionState)
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && vh != null) {
                    // Close previously open item when a different item starts swiping
                    val pos = vh.bindingAdapterPosition
                    val item = if (pos != RecyclerView.NO_POSITION)
                        adapter.currentList.getOrNull(pos) else null
                    if (item == null || !adapter.isOpen(item.idPos)) {
                        adapter.closeItemAndNotify()
                    }
                }
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.recyclerViewPos)
    }

    private fun confirmDelete(pos: PosWithBalance) {
        val position = adapter.currentList.indexOfFirst { it.idPos == pos.idPos }
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, pos.namaPos))
            .setPositiveButton(R.string.delete_confirm) { _, _ ->
                viewModel.hapusPos(pos.idPos)
            }
            .setNegativeButton(R.string.delete_cancel) { dialog, _ ->
                if (position != RecyclerView.NO_POSITION) adapter.notifyItemChanged(position)
                dialog.dismiss()
            }
            .setOnCancelListener {
                if (position != RecyclerView.NO_POSITION) adapter.notifyItemChanged(position)
            }
            .show()
    }

    private fun openDetailPos(idPos: Long) {
        startActivity(
            Intent(this, DetailPosActivity::class.java)
                .putExtra(DetailPosActivity.EXTRA_ID_POS, idPos)
        )
    }

    private fun openFormPos(idPos: Long) {
        startActivity(
            Intent(this, FormPosActivity::class.java)
                .putExtra(FormPosActivity.EXTRA_ID_POS, idPos)
        )
    }
}
