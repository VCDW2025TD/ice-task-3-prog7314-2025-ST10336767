package com.example.memestreamapp.Adapters



import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.memestreamapp.Data.model.Meme
import com.example.memestreamapp.R

class UserMemeAdapter(
    private val memes: List<Meme>,
    private val onShareClick: (Meme) -> Unit
) : RecyclerView.Adapter<UserMemeAdapter.MemeViewHolder>() {

    inner class MemeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgThumbnail: ImageView = view.findViewById(R.id.imgMemeThumbnail)
        val txtCaption: TextView = view.findViewById(R.id.txtMemeCaption)
        val btnShare: Button = view.findViewById(R.id.btnShareMeme)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meme, parent, false)
        return MemeViewHolder(view)
    }

    override fun getItemCount() = memes.size

    override fun onBindViewHolder(holder: MemeViewHolder, position: Int) {
        val meme = memes[position]
        Glide.with(holder.itemView)
            .load(meme.fullImageUrl)  // 👈 helper to fix /uploads paths
            .centerCrop()
            .into(holder.imgThumbnail)

        holder.txtCaption.text = meme.caption

        holder.btnShare.setOnClickListener {
            onShareClick(meme)
        }
    }

}
