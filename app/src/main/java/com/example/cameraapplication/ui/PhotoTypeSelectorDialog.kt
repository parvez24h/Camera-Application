package com.example.cameraapplication.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cameraapplication.databinding.DialogPhotoTypeSelectorBinding
import com.example.cameraapplication.databinding.ItemPhotoTypeBinding
import com.example.cameraapplication.models.PhotoType
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PhotoTypeSelectorDialog(
    private val currentPhotoType: PhotoType,
    private val onPhotoTypeSelected: (PhotoType) -> Unit
) : DialogFragment() {
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogPhotoTypeSelectorBinding.inflate(layoutInflater)
        
        val adapter = PhotoTypeAdapter(currentPhotoType) { selectedType ->
            onPhotoTypeSelected(selectedType)
            dismiss()
        }
        
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
        }
        
        adapter.submitList(PhotoType.values().toList())
        
        return MaterialAlertDialogBuilder(requireContext())
            .setTitle("Select Photo Type")
            .setView(binding.root)
            .setNegativeButton("Cancel") { _, _ -> dismiss() }
            .create()
    }
    
    private class PhotoTypeAdapter(
        private val currentPhotoType: PhotoType,
        private val onItemClick: (PhotoType) -> Unit
    ) : RecyclerView.Adapter<PhotoTypeAdapter.ViewHolder>() {
        
        private var items: List<PhotoType> = emptyList()
        
        fun submitList(list: List<PhotoType>) {
            items = list
            notifyDataSetChanged()
        }
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemPhotoTypeBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ViewHolder(binding)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }
        
        override fun getItemCount() = items.size
        
        inner class ViewHolder(
            private val binding: ItemPhotoTypeBinding
        ) : RecyclerView.ViewHolder(binding.root) {
            
            init {
                binding.root.setOnClickListener {
                    val position = adapterPosition
                    if (position != RecyclerView.NO_POSITION) {
                        onItemClick(items[position])
                    }
                }
            }
            
            fun bind(photoType: PhotoType) {
                binding.apply {
                    icon.setImageResource(photoType.iconRes)
                    title.text = photoType.displayName
                    description.text = photoType.description
                    aspectRatio.text = photoType.aspectRatio.displayText()
                    radioButton.isChecked = photoType == currentPhotoType
                }
            }
        }
    }
}