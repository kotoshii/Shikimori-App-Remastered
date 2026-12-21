r"""Check that the names and votes of tierlists can still be read from the site's forum «Тирлисты».

`/api/topics?forum=tierlists` lists the tierlists' topics without the tierlists' names and votes, so the app reads those from
the site's own answer for the same page, `/forum/tierlists/p-N.json` (`{"content": "<the cards' HTML>", …}`), and joins the
two by the topic's id (TierlistCardsConverter.kt). It is no api: the site can change it at any time. This check looks on
page 1 for what the app looks for, and fails when a card has no topic id, name or votes, or when the site's page and the
api's hold different topics.

Usage:
    python tools/check_tierlists.py

Exit 1 when something is missing. Shikimori unreachable is a warning, not a failure, as in check_enums.py. Anonymous
requests; the site's page is asked with OkHttp's own User-Agent, as the app asks for it, so a site that begins to refuse it
fails here too.
"""
import json
import re
import socket
import sys
import urllib.error
import urllib.request

from refresh_graphql_schema import Unreachable, request_json

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

HOST = "https://shikimori.io"
SITE_PAGE = HOST + "/forum/tierlists/p-1.json"
API_PAGE = HOST + "/api/topics?forum=tierlists&page=1&limit=8"
#OkHttp's version in dependencies.gradle
APP_USER_AGENT = "okhttp/3.10.0"

#what a card must have, in the part before its comments
VALUES = {
    "name": re.compile(r'<header>.*?<a class="name"[^>]*>\s*([^<]+?)\s*</a>', re.S),
    "votes for": re.compile(r'class="votes-for"[^>]*>\s*(\d+)\s*<'),
    "votes against": re.compile(r'class="votes-against"[^>]*>\s*(\d+)\s*<'),
}


def request_site(url):
    request = urllib.request.Request(url, headers={"User-Agent": APP_USER_AGENT})
    try:
        with urllib.request.urlopen(request, timeout=60) as response:
            return json.loads(response.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        #a 4xx means the request itself no longer works - that must fail, not pass as an outage
        if e.code >= 500:
            raise Unreachable("%s answered %d" % (url, e.code))
        raise SystemExit("::error::%s answered %d" % (url, e.code))
    except (urllib.error.URLError, socket.timeout) as e:
        raise Unreachable("%s: %s" % (url, e))


def read_cards(content):
    """The cards' values by the topic's id, and what is wrong with them."""
    cards, problems = {}, []
    for article in re.split(r'(?=<article[^>]*\bb-topic\b)', content)[1:]:
        topic_id = re.match(r'<article[^>]*\sid="(\d+)"', article)
        if not topic_id:
            problems.append("a card has no topic id")
            continue
        head = article.split('<div class="b-comments"')[0]
        values = {name: pattern.search(head) for name, pattern in VALUES.items()}
        problems += ["the card %s has no %s" % (topic_id.group(1), name) for name, found in values.items() if not found]
        cards[int(topic_id.group(1))] = {name: found.group(1) for name, found in values.items() if found}
    return cards, problems


def main():
    try:
        cards, problems = read_cards(request_site(SITE_PAGE).get("content") or "")
        topics = [topic["id"] for topic in request_json(API_PAGE)][:8]
    except Unreachable as e:
        print("::warning::shikimori unreachable, the tierlists were not checked: %s" % e)
        return

    if not cards:
        problems.append("the site's page has no cards")
    if not topics:
        problems.append("the api's page has no topics")
    #a new comment between the two requests moves a topic to the top, so one or two may differ
    unnamed = [topic for topic in topics if topic not in cards]
    if cards and len(unnamed) > 2:
        problems.append("%d of the api's %d topics are not on the site's page: %s" % (len(unnamed), len(topics), unnamed))

    for problem in problems:
        print("::error::%s: %s" % (SITE_PAGE, problem))
    if problems:
        sys.exit(1)
    print("tierlists: ok, %d cards, the first «%s»" % (len(cards), next(iter(cards.values()))["name"]))


if __name__ == "__main__":
    main()
