r"""Check that article and collection topics still carry their real names in `/api/topics`.

A topic's card shows the api's `topic_title` as it comes. On 2026-12-08 every article and collection topic had a
generic one, «Обсуждение статьи» / «Обсуждение коллекции», in place of its name; since 2026-12-14 the names are back.
The app has no other source for them, so this only says when they are lost again: it fails when a topic on the first
page of the `articles` or `collections` forum has a generic title.

Usage:
    python tools/check_topic_names.py

Exit 1 on a generic title, or on a forum that gives no topics (the check would see nothing). Shikimori unreachable is
a warning, not a failure, as in check_enums.py. Anonymous requests.
"""
import sys

from refresh_graphql_schema import Unreachable, request_json

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

URL = "https://shikimori.io/api/topics?forum=%s&page=1&limit=10"
#the forum, and the start of the title its topics had without their names
GENERIC = {
    "articles": "Обсуждение статьи",
    "collections": "Обсуждение коллекции",
}


def main():
    failed = False
    for forum, generic in GENERIC.items():
        try:
            topics = request_json(URL % forum)
        except Unreachable as e:
            print("::warning::shikimori unreachable, the names in %s were not checked: %s" % (forum, e))
            continue
        titles = [(topic.get("topic_title") or "").strip() for topic in topics]
        lost = [title for title in titles if not title or title.startswith(generic)]
        if not titles:
            print("::error::forum %s gives no topics" % forum)
            failed = True
        elif lost:
            print("::error::forum %s: %d of %d topics have no name of their own («%s»)" % (forum, len(lost), len(titles), lost[0]))
            failed = True
        else:
            print("forum %s: ok, %d topics, the first «%s»" % (forum, len(titles), titles[0]))

    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
