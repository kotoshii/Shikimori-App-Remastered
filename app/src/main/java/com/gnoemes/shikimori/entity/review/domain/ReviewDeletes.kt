package com.gnoemes.shikimori.entity.review.domain

/** The ids of the user's reviews that were deleted since the app was opened ([gone]), and of those the server was asked to delete and has not answered yet ([running]). */
data class ReviewDeletes(val running: Set<Long> = emptySet(), val gone: Set<Long> = emptySet())
