package com.example.myapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.PetEntryItemBinding

class PetEntryAdapter(
    private val onItemClick: (PetEntry) -> Unit
) : ListAdapter<PetEntry, PetEntryAdapter.PetViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<PetEntry>() {
            override fun areItemsTheSame(oldItem: PetEntry, newItem: PetEntry): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: PetEntry, newItem: PetEntry): Boolean =
                oldItem == newItem
        }
    }

    class PetViewHolder(val binding: PetEntryItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val binding =
            PetEntryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        val petEntry = getItem(position)
        holder.binding.titleText.text = petEntry.title
        holder.binding.dateText.text = petEntry.date
        holder.binding.addressText.text = petEntry.address
        holder.itemView.setOnClickListener { onItemClick(petEntry) }
    }
}