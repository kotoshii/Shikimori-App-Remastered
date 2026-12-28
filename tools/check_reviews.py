r"""Check that reviews can still be read from the site's lists of them: an author's and a title's.

The api gives a review as a topic, with neither. The app reads both from the site's own answer for the author's list,
`/<nickname>/reviews/page/N.json` (`{"content": "<5 cards' HTML>", "postloader": "<the next page>", …}`). The list goes from the
newest review to the oldest, so the app finds the review's page by its date, by halves (ReviewCardsConverter.kt,
ReviewRepositoryImpl.kt). It is no api: the site can change it at any time.

This takes the newest reviews from the api and opens their authors' lists. It fails when a card has no id, opinion, votes or date,
when a review is not in the list of its author, when no list has a second page, when a list is not sorted by the date, when a page
past the end is not an empty one, or when a list that is closed to guests (18+) does not say so as the app expects.

The api cannot list a title's reviews either, so the page of them is read from the site too: `/animes/<id>/reviews/page/N.json`, 8
cards a page, and `/reviews/positive/page/N.json` for one opinion. This opens three titles' lists. It fails when a card lacks
anything that the app shows, when the first page has no next one, when the list of one opinion has another, when a page past the end
has a next one (only that tells the last page), or when an empty list or the list of an 18+ title does not say so.

Usage:
    python tools/check_reviews.py

Exit 1 when something is missing. Shikimori unreachable is a warning, not a failure, as in check_enums.py. Anonymous requests; the
site is asked with OkHttp's own User-Agent, as the app asks.
"""
import json
import re
import sys
import urllib.parse
from datetime import datetime

from check_tierlists import HOST, VALUES, request_site
from refresh_graphql_schema import Unreachable, request_json

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

NEWEST = HOST + "/api/topics?type=Topics::EntryTopics::ReviewTopic&page=1&limit=30"
PAGE = HOST + "/%s/reviews/page/%d.json"
AUTHORS = 5
#further than any list goes
PAST_THE_END = 4000
FORBIDDEN = 403
#SiteResponses.kt
CENSORED_PAGE = "b-age_restricted"

#what a card must have, in the part before the review's text
CARD_VALUES = {
    "opinion": re.compile(r'<header>.*?class="b-anime_status_tag review-(positive|neutral|negative)"', re.S),
    "votes for": VALUES["votes for"],
    "votes against": VALUES["votes against"],
    "date": re.compile(r'class="[^"]*\bcreated_at\b[^"]*"[^>]*>\s*<time[^>]*\bdatetime="(\d{4}-[^"]+)"'),
}

API = HOST + "/api"
TITLE_PAGE = HOST + "%s/reviews%s/page/%d.json"
#an anime, a manga and a ranobe with several pages of reviews. The anime's address has a letter before the id, /animes/z5114-…, and
#the site does not find its reviews without it: so the app takes a title's address from the api, and so does this
TITLES = ("animes/5114", "mangas/2", "ranobe/55215")
CENSORED_TITLE = "/animes/32833"
NOTHING_HERE = "b-nothing_here"

#what a card in a title's list must have, in the part before the review's text
TITLE_VALUES = {
    "topic id": re.compile(r'^<article[^>]*\sdata-track_topic="(\d+)"'),
    "review id": re.compile(r'^<article[^>]*\sdata-url="[^"]*/reviews/(\d+)"'),
    "author's id": re.compile(r'^<article[^>]*\sdata-user_id="(\d+)"'),
    "author's name": re.compile(r'^<article[^>]*\sdata-user_nickname="([^"]+)"'),
    "author's picture": re.compile(r'class="author-link"[^>]*>\s*<img[^>]*\ssrc="([^"]+)"'),
    "opinion": re.compile(r'class="opinion (positive|neutral|negative)"'),
    "list entry": re.compile(r'class="stars score score-(\d+)".*?class="b-add_to_list (?:planned|watching|rewatching|completed|on_hold|dropped)"'
                             r'|class="user-rate-label"[^>]*>[^<]*<b class="(missing)"', re.S),
    "votes for": VALUES["votes for"],
    "votes against": VALUES["votes against"],
    "comments": re.compile(r'class="comments"[^>]*>\s*(\d+)\s*<'),
    "date": CARD_VALUES["date"],
}


def read_page(nickname, number):
    """The dates of the reviews in a page of an author's list, by their ids and in its order, whether there is a next page, and what is
    wrong; None for a closed list."""
    #a name's spaces are pluses in the site's addresses
    url = PAGE % (urllib.parse.quote(nickname.replace(" ", "+"), safe="+"), number)
    status, text = request_site(url, refusals=(FORBIDDEN,))
    if status == FORBIDDEN:
        return None, False, [] if CENSORED_PAGE in text else ["%s answered 403 without the page about 18+" % url]

    answer = json.loads(text)
    dates, problems = {}, []
    for article in re.split(r'(?=<article[^>]*\bb-review-topic\b)', answer["content"] or "")[1:]:
        review_id = re.match(r'<article[^>]*\sdata-url="[^"]*/reviews/(\d+)"', article)
        if not review_id:
            problems.append("%s: a card has no review id" % url)
            continue
        head = article.split('itemprop="articleBody"')[0]
        values = {name: pattern.search(head) for name, pattern in CARD_VALUES.items()}
        problems += ["%s: the review %s has no %s" % (url, review_id.group(1), name) for name, found in values.items() if not found]
        if values["date"]:
            dates[int(review_id.group(1))] = datetime.fromisoformat(values["date"].group(1))
    return dates, bool((answer.get("postloader") or "").strip()), problems


def check():
    newest = {}
    for topic in sorted(request_json(NEWEST), key=lambda it: it["linked_id"], reverse=True):
        newest.setdefault(topic["user"]["nickname"], topic["linked_id"])
    if not newest:
        return ["the api gives no reviews"], 0

    problems, opened, has_next_page = [], 0, False
    for nickname, review_id in newest.items():
        dates, is_more, found = read_page(nickname, 1)
        problems += found
        if dates is None:
            continue
        opened += 1
        #the newest review of an author is the first one in the list
        if review_id not in dates:
            problems.append("the review %d is not in the first page of its author's list" % review_id)
        if is_more and not has_next_page:
            has_next_page = True
            next_dates, _, found = read_page(nickname, 2)
            problems += found
            if not next_dates or set(next_dates) <= set(dates):
                problems.append("the second page of a list has no other reviews")
            shown = list(dates.values()) + list((next_dates or {}).values())
            if shown != sorted(shown, reverse=True):
                problems.append("a list does not go from the newest review to the oldest")
            past, is_more, found = read_page(nickname, PAST_THE_END)
            problems += found
            if past or is_more:
                problems.append("a page past the end of a list is not empty")
        if problems or (opened >= AUTHORS and has_next_page):
            break

    if not opened:
        problems.append("every list is closed to guests")
    elif not has_next_page:
        problems.append("no list has a second page")
    return problems, opened


def read_title_page(title, opinion, number):
    """The opinions in a page of a title's list, by the reviews' ids, whether there is a next page, and what is wrong."""
    url = TITLE_PAGE % (title, "/" + opinion if opinion else "", number)
    _, text = request_site(url)
    answer = json.loads(text)
    opinions, problems = {}, []
    for article in re.split(r'(?=<article[^>]*\bb-review-topic\b)', answer["content"] or "")[1:]:
        head, *body = article.split('<div class="body"')
        values = {name: pattern.search(head) for name, pattern in TITLE_VALUES.items()}
        problems += ["%s: a review has no %s" % (url, name) for name, found in values.items() if not found]
        if not body:
            problems.append("%s: a review has no text" % url)
        if values["review id"] and values["opinion"]:
            opinions[int(values["review id"].group(1))] = values["opinion"].group(1)
    return opinions, bool((answer.get("postloader") or "").strip()), problems


def check_titles():
    problems = []
    titles = [request_json(API + "/" + title)["url"] for title in TITLES]
    for title in titles:
        first, is_more, found = read_title_page(title, None, 1)
        problems += found
        if not first or not is_more:
            problems.append("the reviews of %s: no cards, or no next page" % title)
            continue
        second, _, found = read_title_page(title, None, 2)
        problems += found
        if not second or set(second) <= set(first):
            problems.append("the second page of the reviews of %s has no other ones" % title)
        _, is_more, found = read_title_page(title, None, PAST_THE_END)
        problems += found
        if is_more:
            problems.append("a page past the end of the reviews of %s has a next one" % title)

    for opinion in ("positive", "neutral", "negative"):
        opinions, _, found = read_title_page(titles[0], opinion, 1)
        problems += found
        if set(opinions.values()) != {opinion}:
            problems.append("the %s reviews of %s are: %s" % (opinion, titles[0], sorted(set(opinions.values()))))

    #nobody can review a title that is only announced
    announced = request_json(API + "/animes?status=anons&limit=1")
    if announced:
        _, text = request_site(TITLE_PAGE % (announced[0]["url"], "", 1))
        if NOTHING_HERE not in (json.loads(text)["content"] or ""):
            problems.append("the reviews of the announced anime %d do not say that there are none" % announced[0]["id"])

    status, text = request_site(TITLE_PAGE % (CENSORED_TITLE, "", 1), refusals=(FORBIDDEN,))
    if status != FORBIDDEN or CENSORED_PAGE not in text:
        problems.append("the reviews of the 18+ %s answer a guest with %d, without the page about 18+" % (CENSORED_TITLE, status))
    return problems


def main():
    try:
        problems, opened = check()
        problems += check_titles()
    except Unreachable as e:
        print("::warning::shikimori unreachable, the reviews were not checked: %s" % e)
        return

    for problem in problems:
        print("::error::%s" % problem)
    if problems:
        sys.exit(1)
    print("reviews: ok, %d authors' lists and %d titles' lists" % (opened, len(TITLES)))


if __name__ == "__main__":
    main()
