r"""Check that the own title of a topic with a link can still be read from the site.

The api calls a user's topic that is linked to a title, a character or a person by the name of what it is linked to, and gives
the author's own title nowhere. To change such a topic the app reads its title from the site's own answer for one topic,
`/topics/chosen/<id>` (`{"content": "<the card's HTML>", …}`), where it is in `<meta itemprop="headline">` (OwnTopicTitles.kt). It
is no api: the site can change it at any time.

This takes topics with a link from the api and opens their cards. It fails when a card is not the topic's or has no title, when
every title is only the linked one's name, or when a topic that is not there does not answer with an empty card. It also says when
the api gives the own titles again: then the app does not need the site for them.

Usage:
    python tools/check_own_titles.py

Exit 1 when something is missing. Shikimori unreachable is a warning, not a failure, as in check_enums.py. Anonymous requests; the
site is asked with OkHttp's own User-Agent, as the app asks.
"""
import html
import json
import re
import sys

from check_tierlists import HOST, request_site
from refresh_graphql_schema import Unreachable, request_json

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

TOPICS = HOST + "/api/topics?forum=%s&page=%d&limit=30"
CARD = HOST + "/topics/chosen/%d"
#where most of the topics with a link are
FORUMS = ("animanga", "vn", "games")
PAGES = 3
CARDS = 4
NO_TOPIC = 999999999

META = re.compile(r"<meta\b[^>]*>")
HEADLINE = re.compile(r'\bitemprop="headline"')
CONTENT = re.compile(r'\bcontent="([^"]*)"')


def find_topics():
    """Users' own topics that have a link, the first ones of the lists."""
    found = {}
    for page in range(1, PAGES + 1):
        for forum in FORUMS:
            for topic in request_json(TOPICS % (forum, page)):
                if topic["type"] == "Topic" and topic.get("linked"):
                    found[topic["id"]] = topic
            if len(found) >= CARDS:
                return list(found.values())[:CARDS]
    return list(found.values())


def read_card(topic_id):
    """The card's HTML; None for an empty one."""
    status, text = request_site(CARD % topic_id)
    if status == 404:
        raise SystemExit("::error::%s answered 404" % (CARD % topic_id))
    return json.loads(text)["content"]


def read_title(card):
    for meta in META.findall(card):
        if HEADLINE.search(meta):
            content = CONTENT.search(meta)
            return html.unescape(content.group(1)).strip() if content else None
    return None


def check():
    topics = find_topics()
    if not topics:
        return ["the lists have no topic with a link"], 0, False

    problems, own, is_in_api = [], 0, False
    for topic in topics:
        names = (topic["linked"].get("name"), topic["linked"].get("russian"))
        is_in_api = is_in_api or topic["topic_title"] not in names
        card = read_card(topic["id"])
        if not card or not re.search(r'<article\b[^>]*\bid="%d"' % topic["id"], card):
            problems.append("the topic %d has no card" % topic["id"])
            continue
        title = read_title(card)
        if not title:
            problems.append("the card of the topic %d has no title" % topic["id"])
        elif title not in names:
            own += 1
    if not problems and not own:
        problems.append("every title is only the name of what the topic is linked to")
    if read_card(NO_TOPIC):
        problems.append("a topic that is not there has a card")
    return problems, own, is_in_api


def main():
    try:
        problems, own, is_in_api = check()
    except Unreachable as e:
        print("::warning::shikimori unreachable, the own titles were not checked: %s" % e)
        return

    if is_in_api:
        print("::notice::the api gives own titles of topics with a link again")
    for problem in problems:
        print("::error::%s" % problem)
    if problems:
        sys.exit(1)
    print("own titles: ok, %d read" % own)


if __name__ == "__main__":
    main()
