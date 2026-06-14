package com.example.gamestore

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.github.chrisbanes.photoview.PhotoView

class FullscreenGalleryAdapter(
    private val images: List<Int>,
    private val onImageClick: () -> Unit
) : RecyclerView.Adapter<FullscreenGalleryAdapter.GalleryViewHolder>() {

    class GalleryViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        val photoView: PhotoView = itemView.findViewById(R.id.fullscreenImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fullscreen_image, parent, false)
        return GalleryViewHolder(view)
    }

    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
        holder.photoView.setImageResource(images[position])
        // Клик по картинке — закрываем галерею
        holder.photoView.setOnClickListener { onImageClick() }
    }

    override fun getItemCount(): Int = images.size
}