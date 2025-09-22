package com.example.memestreamapp.ui.profile

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.memestreamapp.data.model.GifObject
import com.example.memestreamapp.databinding.ItemGifBinding

class ProfileAdapter : RecyclerView.Adapter<ProfileAdapter.VH>() {
    private val items = mutableListOf<GifObject>()

    fun submit(list: List<GifObject>) {
        items.clear(); items.addAll(list); notifyDataSetChanged()
    }

    class VH(val vb: ItemGifBinding) : RecyclerView.ViewHolder(vb.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val vb = ItemGifBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(vb)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.vb.title.text = item.title ?: "Untitled"
        val url = item.images.fixed_width?.url ?: item.images.original.url
        Glide.with(holder.itemView).load(url).into(holder.vb.image)

        // quick share of caption + imageUrl
        holder.vb.image.setOnLongClickListener {
            val ctx = holder.itemView.context
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "${item.title ?: ""}\n$url")
            }
            ctx.startActivity(Intent.createChooser(share, "Share meme"))
            true
        }
    }

    override fun getItemCount() = items.size
}
