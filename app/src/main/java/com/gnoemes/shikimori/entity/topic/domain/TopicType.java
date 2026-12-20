package com.gnoemes.shikimori.entity.topic.domain;

public enum TopicType {
    NEWS("Topics::NewsTopic"),
    NEWS_LINK_ONLY("Topics::NewsTopic"),
    ANIME("Topics::EntryTopics::AnimeTopic"),
    MANGA("Topics::EntryTopics::MangaTopic"),
    RANOBE("Topics::EntryTopics::RanobeTopic"),
    PERSON("Topics::EntryTopics::PersonTopic"),
    CHARACTER("Topics::EntryTopics::CharacterTopic"),
    CRITIQUE("Topics::EntryTopics::CritiqueTopic"),
    REVIEW("Topics::EntryTopics::ReviewTopic"),
    ARTICLE("Topics::EntryTopics::ArticleTopic"),
    TIERLIST("Topics::EntryTopics::TierlistTopic"),
    COSPLAY("Topics::EntryTopics::CosplayGalleryTopic"),
    CONTEST("Topics::EntryTopics::ContestTopic"),
    CONTEST_STATUS("Topics::NewsTopics::ContestStatusTopic"),
    COLLECTION("Topics::EntryTopics::CollectionTopic"),
    CLUB("Topics::EntryTopics::ClubTopic"),
    CLUB_PAGE("Topics::EntryTopics::ClubPageTopic"),
    CLUB_USER("Topics::ClubUserTopic"),
    DEFAULT("Topic");

    private final String type;

    TopicType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public boolean isEqualType(String otherType) {
        return type.equals(otherType);
    }
}
