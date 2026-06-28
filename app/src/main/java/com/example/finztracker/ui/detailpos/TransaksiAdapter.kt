package com.example.finztracker.ui.detailpos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.finztracker.data.local.entity.Transaksi
import com.example.finztracker.databinding.ItemTransaksiBinding
import com.example.finztracker.util.CurrencyFormatter

class TransaksiAdapter : ListAdapter<Transaksi, TransaksiAdapter.TransaksiViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransaksiViewHolder {
        val binding = ItemTransaksiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TransaksiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransaksiViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransaksiViewHolder(
        private val binding: ItemTransaksiBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Transaksi) {
            binding.textNominalTransaksi.text = "- ${CurrencyFormatter.format(item.nominalKeluar)}"
            binding.textKeteranganTransaksi.text =
                if (item.keterangan.isBlank()) "-" else item.keterangan
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Transaksi>() {
            override fun areItemsTheSame(old: Transaksi, new: Transaksi) =
                old.idTransaksi == new.idTransaksi

            override fun areContentsTheSame(old: Transaksi, new: Transaksi) =
                old == new
        }
    }
}
