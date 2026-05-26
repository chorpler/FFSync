// app/src/main/java/us/serif/ffsync/ui/DownloadAdapter.kt
package us.serif.ffsync.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import us.serif.ffsync.R
import us.serif.ffsync.data.DownloadedEpub
import kotlin.math.roundToInt

class DownloadAdapter(
    private val onItemClick: (DownloadedEpub) -> Unit
) : ListAdapter<DownloadedEpub, DownloadAdapter.VH>(DIFF) {

    // simple map url -> progress fraction [0..1) and/or total
    private val progressMap = mutableMapOf<String, Pair<Long, Long>>() // url -> (written, total)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_epub, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    fun updateProgress(url: String, written: Long, total: Long) {
        progressMap[url] = Pair(written, total)
        // find visible position(s) with this url and notify only them
        val pos = currentList.indexOfFirst { it.url == url }
        if (pos >= 0) notifyItemChanged(pos)
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.titleText)
        private val subText: TextView = itemView.findViewById(R.id.subText)
        private val cover: ImageView = itemView.findViewById(R.id.coverImage)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progressBar)

        fun bind(item: DownloadedEpub) {
            // You can replace with parsed title/author when you add fields to entity
            val filename = item.localPath?.split("/")?.last() ?: item.url
            titleText.text = filename
            subText.text = item.localPath ?: item.url

            val progress = progressMap[item.url]
            if (progress != null && progress.second > 0) {
                progressBar.visibility = View.VISIBLE
                val fraction = progress.first.toDouble() / progress.second.toDouble()
                progressBar.progress = (fraction * 100).roundToInt()
            } else {
                progressBar.visibility = View.GONE
            }

            // TODO: load cover via Coil/Glide if you add a coverUrl field
            cover.setImageResource(android.R.drawable.ic_menu_report_image)

            itemView.setOnClickListener { onItemClick(item) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<DownloadedEpub>() {
            override fun areItemsTheSame(oldItem: DownloadedEpub, newItem: DownloadedEpub): Boolean {
                return oldItem.url == newItem.url
            }
            override fun areContentsTheSame(oldItem: DownloadedEpub, newItem: DownloadedEpub): Boolean {
                return oldItem == newItem
            }
        }
    }
}