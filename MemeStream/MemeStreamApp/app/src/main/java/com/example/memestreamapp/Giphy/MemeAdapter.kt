package com.example.memestreamapp.Giphy

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.memestreamapp.databinding.ListItemMemeBinding

// 1. Change the constructor to accept a List of Strings
class MemeAdapter(private var memes: List<String>) : RecyclerView.Adapter<MemeAdapter.MemeViewHolder>() {

    class MemeViewHolder(val binding: ListItemMemeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemeViewHolder {
        val binding = ListItemMemeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MemeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemeViewHolder, position: Int) {
        val memeUrl = memes[position] // Get the URL string

        // Use the URL directly with Glide
        Glide.with(holder.binding.memeImageView.context)
            .load(memeUrl)
            .into(holder.binding.memeImageView)
    }

    override fun getItemCount(): Int = memes.size

    // Public method to update the data and notify the adapter of changes
    fun updateMemes(newMemes: List<String>) {
        memes = newMemes
        notifyDataSetChanged()
    }
}
