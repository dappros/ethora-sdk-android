package com.ethora.chat.core.call

/** One participant as the group call grid sees it. */
data class GroupTileInput(
    val id: String,
    val name: String,
    val isLocal: Boolean,
    val speaking: Boolean,
    /** A live, unmuted camera track exists. */
    val hasVideo: Boolean,
    val micMuted: Boolean
)

/** Layout decisions of the group call grid (RN `groupLayout.ts`): everybody gets a tile, a few get video. */
object GroupCallTiles {
    /** Most camera surfaces drawn at once; the rest show avatars until they speak. */
    const val MAX_VIDEO_TILES = 9

    /** We are first, the others keep their join order. */
    fun ordered(all: List<GroupTileInput>): List<GroupTileInput> = all.filter { it.isLocal } + all.filter { !it.isLocal }

    /** Who gets a live video surface: speakers first, then us, then the others in grid order. */
    fun pickVideoTiles(all: List<GroupTileInput>, max: Int = MAX_VIDEO_TILES): Set<String> {
        val withVideo = all.filter { it.hasVideo }
        val ranked = withVideo.filter { it.speaking } +
            withVideo.filter { !it.speaking && it.isLocal } +
            withVideo.filter { !it.speaking && !it.isLocal }
        return ranked.take(max.coerceAtLeast(0)).map { it.id }.toSet()
    }

    fun columns(count: Int, landscape: Boolean = false): Int = when {
        count <= 1 -> 1
        count <= 4 -> if (landscape) count else 2
        else -> if (landscape) 4 else 3
    }

    /** Tile height over its width. */
    fun heightRatio(columns: Int, isVideo: Boolean): Float = when {
        columns == 1 -> 0.75f
        isVideo -> 1.15f
        else -> 0.85f
    }

    /** Names for the "Speaking: ..." line. */
    fun speakingNames(all: List<GroupTileInput>, you: String): List<String> =
        all.filter { it.speaking }.map { if (it.isLocal) you else it.name }
}
