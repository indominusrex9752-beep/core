package com.maxrave.domain.data.player

/**
 * Generic player error wrapper
 */
data class PlayerError(
    val errorCode: Int,
    val errorCodeName: String,
    val message: String?,
    /** Stream extraction tier that produced the failed playback source, when known. */
    val source: String? = null,
)