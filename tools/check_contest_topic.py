r"""Check that the topic «Голосование по темам для турниров», which the app opens from «Турниры», is still the one the site uses.

The app has the topic's id and its name in its code (ContestsPresenter.kt, `PROPOSALS_TOPIC`; strings.xml,
`contest_proposals_topic`), because no api gives them. The site can start a new topic in its place, as it did with its rules
(topic 79042 became 588641). This fails when

1. the site's page `/contests` links to another topic, or to none;
2. the topic is gone, or the site has given it another name.

Usage:
    python tools/check_contest_topic.py

Exit 1 when something has changed: put the new id, or the new name, into the app. Shikimori unreachable is a warning, not a
failure, as in check_enums.py.
"""
import html
import json
import os
import re
import sys
import urllib.error

from check_tierlists import HOST, request_site
from refresh_graphql_schema import Unreachable, request_json

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
PRESENTER = "app/src/main/java/com/gnoemes/shikimori/presentation/presenter/contest/ContestsPresenter.kt"
STRINGS = "app/src/main/res/values/strings.xml"

ID_IN_APP = re.compile(r"\bPROPOSALS_TOPIC = (\d+)L")
NAME_IN_APP = re.compile(r'<string name="contest_proposals_topic">([^<]+)</string>')
#the links to topics in the page's own part, after the site's menu
CONTENT = 'class="contests"'
TOPIC_LINK = re.compile(r'<a\b[^>]*\bhref="(?:https?://[^/"]+)?/forum/[\w-]+/(\d+)[^"]*"[^>]*>\s*([^<]+?)\s*</a>')


def in_app(path, pattern):
    found = pattern.search(open(os.path.join(ROOT, path), encoding="utf-8").read())
    if not found:
        raise SystemExit("::error file=%s::%s is not there: this check reads it" % (path, pattern.pattern))
    return html.unescape(found.group(1))


def site_problem(page, topic, name):
    """What is wrong with the link on the site's page of contests, with the file to change."""
    links = [(int(number), html.unescape(text)) for number, text in TOPIC_LINK.findall(page.partition(CONTENT)[2])]
    if topic in [number for number, _ in links]:
        return None
    if not links:
        return PRESENTER, "the site's page /contests links to no topic: see where «%s» is now" % name
    return PRESENTER, "the site's page /contests links to %s, and the app opens %d" % (
        ", ".join("%d «%s»" % link for link in links), topic)


def topic_problem(topic, name):
    """What is wrong with the topic itself, with the file to change."""
    try:
        title = request_json("%s/api/topics/%d" % (HOST, topic)).get("topic_title")
    except urllib.error.HTTPError as e:
        return PRESENTER, "the topic %d answers %d" % (topic, e.code)
    except (json.JSONDecodeError, AttributeError):
        return PRESENTER, "the topic %d does not answer as a topic" % topic
    return None if title == name else (STRINGS, "the topic %d is «%s» now, and «%s» in the app" % (topic, title, name))


def main():
    topic, name = int(in_app(PRESENTER, ID_IN_APP)), in_app(STRINGS, NAME_IN_APP)
    try:
        status, page = request_site(HOST + "/contests")
        problems = [(PRESENTER, "the site's page /contests answers 404")] if status == 404 else [site_problem(page, topic, name)]
        problems.append(topic_problem(topic, name))
    except Unreachable as e:
        print("::warning::shikimori unreachable, the contests' topic was not checked: %s" % e)
        return

    problems = [problem for problem in problems if problem]
    for path, problem in problems:
        print("::error file=%s::%s" % (path, problem))
    if problems:
        sys.exit(1)
    print("the contests' topic: ok, %d «%s»" % (topic, name))


if __name__ == "__main__":
    main()
