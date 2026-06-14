package com.example.gamestore

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class ReviewsAdapter(
    private val reviews: List<Review>
) : RecyclerView.Adapter<ReviewsAdapter.ReviewViewHolder>() {

    inner class ReviewViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val authorText: TextView = itemView.findViewById(R.id.reviewAuthor)
        val dateText: TextView = itemView.findViewById(R.id.reviewDate)
        val ratingBar: RatingBar = itemView.findViewById(R.id.reviewRating)
        val reviewText: TextView = itemView.findViewById(R.id.reviewText)
        // reviewLikes - УДАЛЁН
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviews[position]
        holder.authorText.text = review.author
        holder.dateText.text = review.date
        holder.ratingBar.rating = review.rating
        holder.reviewText.text = review.text
    }

    override fun getItemCount(): Int = reviews.size
}