package com.example.mall_navigation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mall_navigation.databinding.ItemHistoryChipBinding

class HistoryAdapter(
    private val onChipClick: (String) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    private var items = listOf<String>()

    fun submitList(newList: List<String>) {
        items = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistoryChipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val query = items[position]
        holder.binding.root.text = query
        holder.binding.root.setOnClickListener { onChipClick(query) }
    }

    override fun getItemCount() = items.size

    class ViewHolder(val binding: ItemHistoryChipBinding) : RecyclerView.ViewHolder(binding.root)
}