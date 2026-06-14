package com.example.gamestore

import android.app.Dialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

class ScreenshotsAdapter(
    private val images: List<Int>
) : RecyclerView.Adapter<ScreenshotsAdapter.ScreenshotViewHolder>() {

    class ScreenshotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.screenshotImage)

        fun bind(imageResId: Int, onImageClick: () -> Unit) {
            imageView.setImageResource(imageResId)
            imageView.setOnClickListener { onImageClick() }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScreenshotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_screenshot, parent, false)
        return ScreenshotViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScreenshotViewHolder, position: Int) {
        holder.bind(images[position]) {
            showFullscreenGallery(holder.itemView, images, position)
        }
    }

    private fun showFullscreenGallery(view: View, allImages: List<Int>, startPosition: Int) {
        val dialog = Dialog(view.context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_fullscreen_gallery)

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        val viewPager = dialog.findViewById<ViewPager2>(R.id.galleryViewPager)

        val adapter = FullscreenGalleryAdapter(allImages) {
            dialog.dismiss()
        }
        viewPager.adapter = adapter
        viewPager.setCurrentItem(startPosition, false)

        dialog.setCanceledOnTouchOutside(true)
        dialog.show()
    }

    override fun getItemCount(): Int = images.size
}