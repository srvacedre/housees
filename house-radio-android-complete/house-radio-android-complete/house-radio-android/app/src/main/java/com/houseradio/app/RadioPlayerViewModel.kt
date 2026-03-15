package com.houseradio.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RadioPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val streamUrl = "https://house.urbanrevolution.es:446/public/house_radio_spain"
    private val repository = ScheduleRepository()

    val player: ExoPlayer = ExoPlayer.Builder(application).build().apply {
        setMediaItem(MediaItem.fromUri(streamUrl))
        prepare()
    }

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _schedule = MutableStateFlow<List<ScheduleItem>>(emptyList())
    val schedule: StateFlow<List<ScheduleItem>> = _schedule

    fun togglePlay() {
        if (player.isPlaying) {
            player.pause()
            _isPlaying.value = false
        } else {
            player.play()
            _isPlaying.value = true
        }
    }

    fun setVolume(volume: Float) {
        player.volume = volume
    }

    fun loadSchedule() {
        viewModelScope.launch {
            _schedule.value = repository.loadSchedule()
        }
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}
