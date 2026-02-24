package com.projectpilot.ai.ui.project

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.projectpilot.ai.data.model.KaggleDataset
import com.projectpilot.ai.databinding.ItemDatasetBinding

class DatasetAdapter(private val onItemClick: (KaggleDataset) -> Unit) : RecyclerView.Adapter<DatasetAdapter.DatasetViewHolder>() {

    private var datasets: List<KaggleDataset> = emptyList()

    fun submitList(list: List<KaggleDataset>) {
        datasets = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DatasetViewHolder {
        val binding = ItemDatasetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DatasetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DatasetViewHolder, position: Int) {
        holder.bind(datasets[position])
    }

    override fun getItemCount(): Int = datasets.size

    inner class DatasetViewHolder(private val binding: ItemDatasetBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(dataset: KaggleDataset) {
            binding.datasetName.text = dataset.title
            binding.datasetDescription.text = dataset.ref
            binding.root.setOnClickListener { onItemClick(dataset) }
        }
    }
}
