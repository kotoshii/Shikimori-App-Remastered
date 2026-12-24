r"""Check that the site's pages still say which topics their user ignores.

The api leaves the topics that a user ignores in its lists and says nowhere which they are. The site takes them out with a
script: every page has the signed-in user in `data-user` of its `<body>`, with the ids in `ignored_topics`. The app reads them
there, from one small page (IgnoredTopics.kt). None of it is an api: the site can change it at any time.

This asks for that page as a guest, who has the same `data-user` with no id and an empty list, and fails when the page, the
attribute or one of the two values is gone. (The ids of a signed-in user need a login: not checked.)

Usage:
    python tools/check_ignored_topics.py

Exit 1 when something is missing. Shikimori unreachable is a warning, not a failure, as in check_enums.py. An anonymous request
with OkHttp's own User-Agent, as the app's.
"""
import html
import json
import re
import sys

from check_tierlists import HOST, request_site
from refresh_graphql_schema import Unreachable

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

#SiteApi.kt, getSmallPage
PAGE = HOST + "/for_right_holders"


def check(status, page):
    if status == 404:
        return "the page is gone"
    body = re.search(r'<body\b[^>]*\bdata-user="([^"]*)"', page)
    if not body:
        return "its <body> has no data-user"
    try:
        user = json.loads(html.unescape(body.group(1)))
    except ValueError as e:
        return "data-user is no JSON: %s" % e
    if user.get("id", "none") is not None:
        return "a guest's id is not null but %r" % user.get("id", "none")
    if user.get("ignored_topics") != []:
        return "a guest's ignored_topics is not an empty list but %r" % user.get("ignored_topics")
    return None


def main():
    try:
        problem = check(*request_site(PAGE))
    except Unreachable as e:
        print("::warning::shikimori unreachable, the ignored topics were not checked: %s" % e)
        return

    if problem:
        print("::error::%s: %s" % (PAGE, problem))
        sys.exit(1)
    print("ignored topics: ok, a guest's list is in the page")


if __name__ == "__main__":
    main()
