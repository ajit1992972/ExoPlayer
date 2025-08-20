package com.example.exoplayer

import android.app.PictureInPictureParams
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private var isInPipMode = false
    private lateinit var adapter: VideoAdapter
    private lateinit var snapHelper: PagerSnapHelper

    private val videoList = listOf(
        "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        adapter = VideoAdapter(this, videoList)
        recyclerView.adapter = adapter

        // SnapHelper for 1 video per scroll
        snapHelper = PagerSnapHelper()
        snapHelper.attachToRecyclerView(recyclerView)

        // Scroll listener to play snapped video
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    playSnappedVideo()
                }
            }
        })


        recyclerView.post { playSnappedVideo() }
    }

    private fun playSnappedVideo() {
        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
        val snapView = snapHelper.findSnapView(layoutManager) ?: return
        val pos = layoutManager.getPosition(snapView)
        val currentUrl = videoList[pos]
        adapter.playOnly(currentUrl)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        enterPipMode()
    }

    private fun enterPipMode() {
        pauseSnappedVideo()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val aspectRatio = Rational(9, 16)
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(aspectRatio)
                .build()
            enterPictureInPictureMode(params)
        }
    }

    private fun pauseSnappedVideo() {
        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
        val snapView = snapHelper.findSnapView(layoutManager) ?: return
        val pos = layoutManager.getPosition(snapView)

        val holder = recyclerView.findViewHolderForAdapterPosition(pos) as? VideoAdapter.VideoViewHolder
        holder?.pauseVideo()
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode

        if (!isInPictureInPictureMode) {
            playSnappedVideo()
        } else {
            adapter.pauseAll()
        }
    }




    override fun onStop() {
        super.onStop()
        if (!isInPipMode) {
            adapter.releaseAllPlayers()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        adapter.releaseAllPlayers()
    }
}
