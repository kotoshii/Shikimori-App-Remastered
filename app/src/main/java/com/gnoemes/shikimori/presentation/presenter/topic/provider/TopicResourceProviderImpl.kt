package com.gnoemes.shikimori.presentation.presenter.topic.provider

import android.content.Context
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.presentation.DeleteTarget
import com.gnoemes.shikimori.utils.grouped
import com.gnoemes.shikimori.utils.nameRes
import javax.inject.Inject

class TopicResourceProviderImpl @Inject constructor(
        private val context: Context
) : TopicResourceProvider {

    override val tierlistNamesFailed: String
        get() = context.getString(R.string.tierlist_names_failed)

    override val ignoredTopicsFailed: String
        get() = context.getString(R.string.topic_ignored_failed)

    override val reviewFailed: String
        get() = context.getString(R.string.review_failed)

    override val reportSent: String
        get() = context.getString(R.string.report_sent)

    override val reportFailed: String
        get() = context.getString(R.string.report_failed)

    override fun getIgnored(isIgnored: Boolean): String =
            context.getString(if (isIgnored) R.string.topic_ignored else R.string.topic_unignored)

    override fun getDeleted(target: DeleteTarget): String = context.getString(target.done)

    override fun getNotDeleted(target: DeleteTarget): String = context.getString(target.failed)

    override fun getListName(type: TopicListType): String = context.getString(type.nameRes)

    override fun getCommentsMoreText(limit: Int, left: Int): String =
            if (left > limit) context.resources.getQuantityString(R.plurals.comments_more_of, left, limit.grouped(), left.grouped())
            else context.resources.getQuantityString(R.plurals.comments_more, left, left.grouped())
}