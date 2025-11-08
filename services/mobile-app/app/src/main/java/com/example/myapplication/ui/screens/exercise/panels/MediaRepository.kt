package com.example.myapplication.ui.screens.exercise.panels


import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.camera.video.FileOutputOptions
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MediaRepository {

    private const val SUB_DIR = "pose_repo"

    /** 레포지터리 기본 디렉터리 (앱 전용) */
    @JvmStatic
    fun getVideoRepoDir(
        context: Context,
        preferExternal: Boolean = true
    ): File {
        val base = if (preferExternal) {
            context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
        } else {
            File(context.filesDir, "videos")
        }

        val repo = File(base, SUB_DIR)
        if (!repo.exists()) repo.mkdirs()

        File(repo, ".nomedia").apply { if (!exists()) createNewFile() }
        return repo
    }

    @JvmStatic
    fun createNewVideoFile(
        fileName: String,
        baseDir: File
    ): File = File(baseDir, fileName)

    @JvmStatic
    fun prepareCameraXFileOutput(
        context: Context,
        exerciseName: String,
        extension: String = ".mp4",
        preferExternal: Boolean = true
    ): Pair<File, FileOutputOptions> {
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val repoDir = getVideoRepoDir(context, preferExternal)
        val fileName = "${exerciseName.lowercase()}_${ts}${extension}"
        val file = createNewVideoFile(fileName, repoDir)
        val opts = FileOutputOptions.Builder(file).build()
        return file to opts
    }


    /** File → 앱 내부 재생/처리를 위한 file:// Uri */
    @JvmStatic
    fun fileUri(file: File): Uri = Uri.fromFile(file)

    /**
     * FileProvider를 통한 content:// 공유 URI (외부앱 전달용)
     * - Manifest의 provider/paths 설정 필요
     * - 인텐트 공유 시 FLAG_GRANT_READ_URI_PERMISSION 꼭 부여
     */
    @JvmStatic
    fun shareUri(context: Context, file: File): Uri {
        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, file)
    }

    /** 레포지터리 내 비디오 목록 (최신순) */
    @JvmStatic
    fun listVideos(
        context: Context,
        preferExternal: Boolean = true,
        subDir: String = "pose_repo"
    ): List<File> {
        val dir = getVideoRepoDir(context, preferExternal, subDir)
        return dir.listFiles { f -> f.isFile && f.extension.lowercase() in setOf("mp4", "m4v", "mov") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    /** 비디오 삭제 */
    @JvmStatic
    fun deleteVideo(file: File): Boolean = file.delete()

    /** (옵션) 사이드카 JSON 저장: 분석 결과(키포인트/메시지/스코어) 등을 영상 옆에 보관 */
    @JvmStatic
    fun writeSidecarJsonFor(videoFile: File, json: String): File {
        val jsonFile = File(videoFile.parentFile, videoFile.nameWithoutExtension + ".json")
        FileWriter(jsonFile, false).use { it.write(json) }
        return jsonFile
    }

    /** (옵션) ExoPlayer로 바로 재생 준비 (호출 측에서 release 필수) */
    @JvmStatic
    fun buildExoPlayer(context: Context, uri: Uri): ExoPlayer {
        return ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
        }
    }
}
