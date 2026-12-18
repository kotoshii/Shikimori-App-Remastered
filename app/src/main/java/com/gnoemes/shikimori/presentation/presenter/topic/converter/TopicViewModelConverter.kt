package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicViewModel

/** Both read HTML: not on the main thread. */
interface TopicViewModelConverter {

    /** The topic page's post, with the wall the api sends apart (`html_footer`). */
    fun convertTopic(it: Topic): TopicViewModel

    /** A list's cards. [withForum]: the list mixes forums, so a topic without a tag shows its forum. */
    fun convertCards(topics: List<Topic>, withForum: Boolean): List<TopicCardViewModel>
}
