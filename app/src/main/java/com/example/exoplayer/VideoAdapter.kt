package com.example.exoplayer

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.RecyclerView

class VideoAdapter(
    private val context: Context,
    private val videoUrls: List<String>
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    // Map to hold ExoPlayer instances for each video URL
    private val playersMap = mutableMapOf<String, ExoPlayer>()

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val playerView: PlayerView = itemView.findViewById(R.id.playerView)
        var videoUrl: String? = null

        fun bind(url: String) {
            videoUrl = url
            val player = playersMap[url] ?: ExoPlayer.Builder(context).build().also { exo ->
                val mediaItem = MediaItem.fromUri(Uri.parse(url))
                exo.setMediaItem(mediaItem)
                exo.prepare()
                exo.playWhenReady = false
                playersMap[url] = exo
            }
            playerView.player = player
        }
        fun playVideo() {
            videoUrl?.let {
                playersMap[it]?.playWhenReady = true
            }
        }

        fun pauseVideo() {
            videoUrl?.let {
                playersMap[it]?.playWhenReady = false
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view =
            LayoutInflater.from(context).inflate(R.layout.item_video, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(videoUrls[position])
    }

    override fun getItemCount(): Int = videoUrls.size


    override fun onViewRecycled(holder: VideoViewHolder) {
        super.onViewRecycled(holder)
        holder.playerView.player = null
    }

    fun releaseAllPlayers() {
        playersMap.values.forEach { it.release() }
        playersMap.clear()
    }

    fun playOnly(url: String) {
        playersMap.forEach { (key, player) ->
            player.playWhenReady = key == url
        }
    }



    fun pauseAll() {
        playersMap.values.forEach { player ->
            player.playWhenReady = false
        }
    }



}
