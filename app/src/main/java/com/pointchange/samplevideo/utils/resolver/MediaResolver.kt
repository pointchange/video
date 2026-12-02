package com.pointchange.samplevideo.utils.resolver

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.util.Log
import androidx.compose.ui.util.fastCoerceAtLeast
import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.player.Core
import com.pointchange.samplevideo.player.PlayerCore
import com.pointchange.samplevideo.utils.util.AppData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.videolan.libvlc.Media
import org.videolan.libvlc.interfaces.IMedia
import org.videolan.libvlc.util.VLCUtil
import java.io.File
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.absolutePathString
import kotlin.io.path.exists
import kotlin.io.path.fileSize
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.name
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.toString

class MediaResolver {
    val fields = linkedMapOf(
        "title" to IMedia.Meta.Title,
        "artist" to IMedia.Meta.Artist,
        "genre" to IMedia.Meta.Genre,
        "copyright" to IMedia.Meta.Copyright,
        "album" to IMedia.Meta.Album,
        "trackNumber" to IMedia.Meta.TrackNumber,
        "description" to IMedia.Meta.Description,
        "rating" to IMedia.Meta.Rating,
        "date" to IMedia.Meta.Date,
        "setting" to IMedia.Meta.Setting,
        "url" to IMedia.Meta.URL,
        "language" to IMedia.Meta.Language,
        "nowPlaying" to IMedia.Meta.NowPlaying,
        "publisher" to IMedia.Meta.Publisher,
        "encodedBy" to IMedia.Meta.EncodedBy,
        "artworkUrl" to IMedia.Meta.ArtworkURL,
        "trackId" to IMedia.Meta.TrackID,
        "trackTotal" to IMedia.Meta.TrackTotal,
        "director" to IMedia.Meta.Director,
        "season" to IMedia.Meta.Season,
        "episode" to IMedia.Meta.Episode,
        "showName" to IMedia.Meta.ShowName,
        "actors" to IMedia.Meta.Actors,
        "albumArtist" to IMedia.Meta.AlbumArtist,
        "discNumber" to IMedia.Meta.DiscNumber
    )

    suspend fun parseVideo(paths: List<String>): List<VideoEntity> = withContext(Dispatchers.IO) {
        paths.mapNotNull {
            val file = Paths.get(it)
            if (!file.exists()) return@mapNotNull null
            val media = Media(Core.libVLC, it)

            try {
                val result = media.parse(IMedia.Parse.ParseLocal or IMedia.Parse.FetchLocal)
                if (!result) {
                    return@mapNotNull null
                }
                val trackCount = media.trackCount
                var isVideo = false
                var audioTrackId = 0
                var subTitleId = 0
                for (i in 0 until trackCount) {
                    val track = media.getTrack(i)
                    when (track) {
                        is IMedia.VideoTrack -> {
                            isVideo = true
                        }

                        is IMedia.AudioTrack -> {
                            if (audioTrackId == 0) {
                                audioTrackId = track.id
                            }
                        }

                        is IMedia.SubtitleTrack -> {
                            if (subTitleId == 0) {
                                subTitleId = track.id
                            }
                        }
                    }
//                    isVideo = track is IMedia.VideoTrack
//                    if (isVideo) break
                }
                if (!isVideo) return@mapNotNull null

                val videoEntity = VideoEntity(
                    path = file.absolutePathString(),
                    name = file.name,
                    parentPath = file.parent.toString(),
                    folderName = file.parent.fileName.toString(),
                    size = file.fileSize(),
                    dateModified = file.getLastModifiedTime().toMillis(),
                    duration = media.duration,
                    coverUri = null,
                    audioTrackId = audioTrackId,
                    subTitleId = subTitleId
                )
                videoEntity
            } finally {
                media.release()
            }
        }
    }

    suspend fun parseVideo2(paths: List<String>, executor: (file: Path, media: Media) -> Unit) {
        withContext(Dispatchers.IO) {
            paths.mapNotNull {
                ensureActive()
                val file = Paths.get(it)
                if (!file.exists()) return@mapNotNull null
                val libVLC = Core.libVLC
                val media = Media(libVLC, it)

                try {
                    val result = media.parse(IMedia.Parse.ParseLocal or IMedia.Parse.FetchLocal)
                    if (!result) {
                        return@mapNotNull null
                    }
                    val trackCount = media.trackCount
                    var isVideo = false
                    for (i in 0 until trackCount) {
                        val track = media.getTrack(i)
                        isVideo = track is IMedia.VideoTrack
                        if (isVideo) break
                    }
                    if (!isVideo) return@mapNotNull null
                    executor(file, media)
//                    val videoEntity = VideoEntity(
//                        path = file.absolutePathString(),
//                        name = file.name,
//                        parentPath = file.parent.toString(),
//                        folderName = file.parent.fileName.toString(),
//                        size = file.fileSize(),
//                        dateModified = file.getLastModifiedTime().toMillis(),
//                        duration = media.duration,
//                        coverUri = null
//                    )
//                    videoEntity
                } finally {
                    media.release()
                }
            }
        }
    }

    suspend fun handleCover(path: String, duration: Long = 10_000L): String? {
        return withContext(Dispatchers.IO) {
            extractFrame(path, (1_000L..duration).random())?.let { bitmap ->
                CoverResolver().save(bitmap, AppData.filesDirPath, path)
            }
        }
    }

    private suspend fun extractFrame(path: String, timeMS: Long = 1000L): Bitmap? {
        return withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(path)
                retriever.getFrameAtTime(
                    timeMS.fastCoerceAtLeast(0L) * 1000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                )
            } catch (e: Exception) {
                null
            } finally {
                retriever.release()
            }
        }
    }

    suspend fun getInfo(path: String): MediaInfo? {
        return withContext(Dispatchers.IO) {
            val media = Media(Core.libVLC, path)
            try {
                media.parse(IMedia.Parse.ParseLocal or IMedia.Parse.FetchLocal)

                val allTracks = mutableListOf<TrackInfo>()
                val videos = mutableListOf<VideoTrackInfo>()
                val audios = mutableListOf<AudioTrackInfo>()
                val subtitles = mutableListOf<SubtitleTrackInfo>()
                val unknown = mutableListOf<TrackInfo>()

                val trackCount = media.trackCount

                for (i in 0 until trackCount) {
                    val track = media.getTrack(i)
                    val base = TrackInfo(
                        type = track.type,
                        codec = track.codec,
                        originalCodec = track.originalCodec,
                        id = track.id,
                        profile = track.profile,
                        level = track.level,
                        bitrate = track.bitrate,
                        language = track.language,
                        description = track.description
                    )
                    allTracks += base
                    when (track) {
                        is IMedia.VideoTrack -> {
                            videos += VideoTrackInfo(
                                base = base,
                                width = track.width,
                                height = track.height,
                                sarNum = track.sarNum,
                                sarDen = track.sarDen,
                                frameRateNum = track.frameRateNum,
                                frameRateDen = track.frameRateDen,
                                orientation = track.orientation,
                                projection = track.projection
                            )
                        }

                        is IMedia.AudioTrack -> {
                            audios.add(
                                AudioTrackInfo(
                                    base = base,
                                    channels = track.channels,
                                    sampleRate = track.rate
                                )
                            )
                        }

                        is IMedia.SubtitleTrack -> {
                            subtitles.add(
                                SubtitleTrackInfo(
                                    base = base,
                                    encoding = track.encoding
                                )
                            )
                        }

                        else -> {
                            unknown.add(base)
                        }
                    }
                }
                val metadata = fields.mapValues { (_, metaId) ->
                    media.getMeta(metaId)
                }
                MediaInfo(
                    mediaType = media.type,
                    durationMs = media.duration,
                    metadata = metadata,
                    tracks = allTracks,
                    videoTracks = videos,
                    audioTracks = audios,
                    subtitleTracks = subtitles,
                    unknownTracks = unknown,
                    trackCount = trackCount
                )
            } catch (e: Exception) {
                null
            } finally {
                media.release()
            }
        }
    }
}