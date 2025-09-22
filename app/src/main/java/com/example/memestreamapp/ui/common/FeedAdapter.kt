package com.example.memestreamapp.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.memestreamapp.data.model.GifObject
import com.example.memestreamapp.databinding.ItemGifBinding

class FeedAdapter(
    private val onClick: (GifObject) -> Unit
) : RecyclerView.Adapter<FeedAdapter.VH>() {

    private val items = mutableListOf<GifObject>()

    fun submit(list: List<GifObject>) {
        items.clear(); items.addAll(list); notifyDataSetChanged()
    }

    inner class VH(val vb: ItemGifBinding) : RecyclerView.ViewHolder(vb.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val vb = ItemGifBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(vb)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.vb.title.text = item.title ?: "Untitled"
        val url = item.images.fixed_width?.url ?: item.images.original.url
        Glide.with(holder.itemView).load(url).into(holder.vb.image)
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size
}
