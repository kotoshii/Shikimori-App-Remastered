r"""Check that what the app reads from the site's tierlist pages can still be read there.

None of it is an api: the site can change it at any time.

1. The forum «Тирлисты». `/api/topics?forum=tierlists` lists the tierlists' topics without the tierlists' names and votes, so
   the app reads those from the site's own answer for the same page, `/forum/tierlists/p-N.json` (`{"content": "<the cards'
   HTML>", …}`), and joins the two by the topic's id (TierlistCardsConverter.kt). This fails when a card has no topic id, name
   or votes, or when the site's page and the api's hold different topics.
2. The page of a tierlist, `/tierlists/<id>`, the same page with a user's board, `/tierlists/<id>/<user id>`, and the list of
   those who have filled it, `/tierlists/<id>/fillers` (TierlistPageConverter.kt). This looks at two tierlists, one of anime and
   one of characters, for every value that the app needs, and checks that a tierlist that does not exist still answers 404.
3. The list of all tierlists, `/tierlists/catalog_page` (TierlistCardsConverter.kt, `convertList`): every value of the cards of
   its first page, that a tierlist with «спойлеры» on its card has the tag on its own page too, and that the search, the sorts and the types still work, each seen by what it finds, because the site ignores
   a parameter that it does not know. (`filled` needs a login: not checked.)
4. `/api/users/whoami` with no login still answers `null`: by that the app tells that the site no longer knows the user's login
   (UserRepositoryImpl.kt, `isSignedInOnSite`).

Usage:
    python tools/check_tierlists.py

Exit 1 when something is missing. Shikimori unreachable is a warning, not a failure, as in check_enums.py. Anonymous
requests; the site's pages are asked with OkHttp's own User-Agent, as the app asks for them, so a site that begins to refuse it
fails here too.
"""
import html
import json
import re
import socket
import sys
import urllib.error
import urllib.parse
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

#tierlists with hundreds of users, both edited: «Самое ужасное аниме», «Самый бесячий персонаж»
TIERLISTS = {2266: "anime", 552: "character"}
NO_TIERLIST = 999999
USERS_ON_PAGE = 18
USERS_ON_LIST = 60

#what a tierlist's page must have, once
PAGE_VALUES = {
    "votes for": VALUES["votes for"],
    "votes against": VALUES["votes against"],
    "number of entries": re.compile(r'class="collection-size"[^>]*>\s*(\d+)\s*<'),
    "date of the edit": re.compile(r'class="[^"]*\bchanged_at\b[^"]*"[^>]*>\s*<time[^>]*\bdatetime="(\d{4}-[^"]+)"'),
    "topic": re.compile(r"""data-faye=(?:'|")[^>]*?/topic-(\d+)"""),
    "kind": re.compile(r'var CONTENT_TYPE = "(\w+)"'),
    "entries": re.compile(r"var ITEM_IDS = \[([\d,\s]+)\]"),
    "board": re.compile(r'<script[^>]*\bid="tl-saved-data"[^>]*>(.*?)</script>', re.S),
    "board's user": re.compile(r'<header>.*?<a class="name"[^>]*\btitle="([^"]+)"', re.S),
    "number of users": re.compile(r'class="[^"]*\btl-fillers\b.*?class="count"[^>]*>\s*(\d+)\s*<', re.S),
}
TIER = re.compile(r'<\w+ class="tl-row"[^>]*\bdata-tier="([^"]+)".*?class="tl-label\b[^"]*"[^>]*>\s*([^<]+?)\s*<', re.S)
RESULT = re.compile(r'<a class="tl-topitem" href="/[a-z]+/[a-z]?(\d+)[^"]*"(.*?)</a>', re.S)
COUNT = re.compile(r'class="tl-badge"[^>]*\bdata-tier="([^"]+)"[^>]*>\s*(\d+)\s*<')
#on a tierlist's page and in the list of its users: the address ends with the user's id, the nickname, the picture
USER = re.compile(r'<a class="avatar" href="/tierlists/[^/"]+/(\d+)" title="([^"]+)">\s*<img[^>]*?\bsrc="[^"]*/x\d+[/.][^"]*"', re.S)


LIST = HOST + "/tierlists/catalog_page"
CARDS_ON_PAGE = 20
#what a card of the list must have
LIST_VALUES = {
    "name": VALUES["name"],
    "votes for": VALUES["votes for"],
    "votes against": VALUES["votes against"],
    "author": re.compile(r'itemprop="author".*?<meta itemprop="name" content="([^"]+)"', re.S),
    "author's picture": re.compile(r'<header>\s*<a class="poster"[^>]*>\s*<img[^>]*?\bsrc="([^"]+)"', re.S),
    "comments": re.compile(r'class="comments"[^>]*>\s*(\d+)\s*<'),
    "date": re.compile(r'class="[^"]*\bcreated_at\b[^"]*"[^>]*>\s*<time[^>]*\bdatetime="(\d{4}-[^"]+)"'),
    "posters": re.compile(r'class="collection-row\b[^"]*"(.*)', re.S),
}
#«тирлист», «спойлеры» and «18+», by their classes: in a card and on the tierlist's own page
TAG = re.compile(r'class="b-anime_status_tag ([\w-]+)"')
AUTHOR_ID = re.compile(r"/users/x\d+/\d+\.")
POSTER = re.compile(r'<a class="cover\b[^>]*?\bhref="/([a-z]+)/')
NOTHING = "щщъъщщ"


def request_site(url, refusals=(404,)):
    """The text of a page of the site, with its status; every answer that is not a page or one of the refusals stops the check."""
    request = urllib.request.Request(url, headers={"User-Agent": APP_USER_AGENT})
    try:
        with urllib.request.urlopen(request, timeout=60) as response:
            return response.status, response.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        if e.code in refusals:
            return e.code, "" if e.code == 404 else e.read().decode("utf-8")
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


def check_forum():
    """What is wrong with the forum, and what was found."""
    status, text = request_site(SITE_PAGE)
    if status == 404:
        return ["answered 404"], ""
    cards, problems = read_cards(json.loads(text).get("content") or "")
    topics = [topic["id"] for topic in request_json(API_PAGE)][:8]
    if not cards:
        problems.append("the site's page has no cards")
    if not topics:
        problems.append("the api's page has no topics")
    #a new comment between the two requests moves a topic to the top, so one or two may differ
    unnamed = [topic for topic in topics if topic not in cards]
    if cards and len(unnamed) > 2:
        problems.append("%d of the api's %d topics are not on the site's page: %s" % (len(unnamed), len(topics), unnamed))
    return problems, "%d cards" % len(cards)


def check_page(text, kind, has_board):
    """What is wrong with a tierlist's page; [has_board]: it is the page of a user who has filled the tierlist."""
    found = {name: pattern.search(text) for name, pattern in PAGE_VALUES.items()}
    problems = ["no %s" % name for name, match in found.items() if not match]
    if problems:
        return problems

    if found["kind"].group(1) != kind:
        problems.append("the kind is %s, not %s" % (found["kind"].group(1), kind))
    entries = {int(entry) for entry in found["entries"].group(1).split(",") if entry.strip()}

    tiers = [key for key, _ in TIER.findall(text)]
    if not tiers:
        problems.append("no tiers")
    try:
        board = json.loads(found["board"].group(1))
        placed = {entry for key in tiers for entry in board.get(key, [])}
        if has_board and not (placed & entries):
            problems.append("a filled board has no entries in its tiers")
    except (ValueError, AttributeError, TypeError):
        problems.append("the board is not an object of lists: %s" % found["board"].group(1)[:80])

    results = RESULT.findall(text)
    if not results or len(results) != text.count('class="tl-topitem"'):
        problems.append("%d results can be read, of %d" % (len(results), text.count('class="tl-topitem"')))
    counts = {int(entry): COUNT.findall(rest) for entry, rest in results}
    odd = [entry for entry, found in counts.items() if entry not in entries or not found or any(tier not in tiers for tier, _ in found)]
    if odd:
        problems.append("results with no counts of the tiers, or not in the tierlist: %s" % odd)

    users = USER.findall(text)
    if len(users) != USERS_ON_PAGE:
        problems.append("%d users can be read, not %d" % (len(users), USERS_ON_PAGE))
    return problems


def check_users(text):
    """What is wrong with the first page of the list of those who have filled a tierlist."""
    problems = []
    if not re.search(r'class="[^"]*\btl-fillers-page\b.*?class="[^"]*\bcount\b[^"]*"[^>]*>\s*\d+\s*<', text, re.S):
        problems.append("no number of users")
    users = USER.findall(text)
    if len(users) != USERS_ON_LIST:
        problems.append("%d users can be read, not %d" % (len(users), USERS_ON_LIST))
    if not re.search(r'class="pagination".*?<a[^>]*href="\?page=2"[^>]*\brel="next"', text, re.S):
        problems.append("no link to the next page")
    return problems


def check_tierlist(tierlist, kind):
    """What is wrong with a tierlist's pages, by their addresses."""
    own = "%s/tierlists/%d" % (HOST, tierlist)
    status, text = request_site(own)
    if status == 404:
        return {own: ["this tierlist is gone: choose another one for this check"]}
    problems = {own: check_page(text, kind, has_board=False)}

    user = USER.search(text)
    if user:
        board = "%s/%s" % (own, user.group(1))
        problems[board] = check_page(request_site(board)[1], kind, has_board=True)
    users = own + "/fillers?page=1"
    problems[users] = check_users(request_site(users)[1])
    return problems


def read_list(**query):
    """The cards of the first page of the list by their ids, in its order, what is wrong with them, and what loads page 2."""
    page = json.loads(request_site(LIST + "?" + urllib.parse.urlencode(dict(query, page=1)))[1] or "{}")
    cards, problems = {}, []
    for article in re.split(r'(?=<article[^>]*\bb-collection-topic\b)', page.get("content") or "")[1:]:
        tierlist = re.match(r'<article[^>]*\sid="(\d+)"', article)
        if not tierlist:
            problems.append("a card has no id")
            continue
        values = {name: pattern.search(article) for name, pattern in LIST_VALUES.items()}
        problems += ["the card %s has no %s" % (tierlist.group(1), name) for name, found in values.items() if not found]
        cards[int(tierlist.group(1))] = {name: found.group(1) for name, found in values.items() if found}
        cards[int(tierlist.group(1))]["tags"] = TAG.findall(article.split("</header>")[0])
    return cards, problems, page.get("postloader") or ""


def check_tags(cards):
    """What is wrong with the tags on the own page of a tierlist whose card has «спойлеры»."""
    marked = [tierlist for tierlist, card in cards.items() if "spoilers" in card["tags"]]
    if not marked:
        return ["no card of the first page has the tag «спойлеры»"]
    text = request_site("%s/tierlists/%d" % (HOST, marked[0]))[1]
    article = re.search(r'<article[^>]*\bb-collection-topic\b.*?</header>', text, re.S)
    tags = TAG.findall(article.group(0)) if article else []
    return [] if "spoilers" in tags else ["the tierlist %d has «спойлеры» on its card, and only %s on its page" % (marked[0], tags)]


def poster_kinds(cards):
    """What the posters of the cards lead to: «animes», «characters»…"""
    return {kind for card in cards.values() for kind in POSTER.findall(card.get("posters", ""))}


def check_list():
    """What is wrong with the list of all tierlists."""
    cards, problems, postloader = read_list()
    if len(cards) != CARDS_ON_PAGE:
        problems.append("%d cards on the first page, not %d" % (len(cards), CARDS_ON_PAGE))
    if "page=2" not in postloader:
        problems.append("nothing loads the second page")
    if problems:
        return problems

    problems += check_tags(cards)
    if not poster_kinds(cards):
        problems.append("no posters")
    if not any(AUTHOR_ID.search(card["author's picture"]) for card in cards.values()):
        problems.append("no author's picture has an id in its address")

    filled = read_list(order="filled")[0]
    if not filled or list(filled) == list(cards):
        problems.append("order=filled gives the same list as no order")
    #not strictly by the date on the card: four of twenty stood a day off (2026-12-21)
    new = read_list(order="new")[0]
    if not new or min(card["date"] for card in new.values()) <= sorted(card["date"] for card in filled.values())[len(filled) // 2]:
        problems.append("order=new does not give the newest")

    kinds = poster_kinds(read_list(type="character")[0])
    if kinds != {"characters"}:
        problems.append("type=character gives tierlists of %s" % sorted(kinds))
    kinds = poster_kinds(read_list(type="!character")[0])
    if not kinds or "characters" in kinds:
        problems.append("type=!character gives tierlists of %s" % sorted(kinds))

    tierlist, card = next(iter(cards.items()))
    name = html.unescape(card["name"])
    if tierlist not in read_list(search=name)[0]:
        problems.append("the search does not find «%s»" % name)
    found, _, postloader = read_list(search=NOTHING)
    if found or postloader.strip():
        problems.append("a search for nonsense finds %d tierlists, or has a next page" % len(found))
    return problems


def main():
    try:
        problems, forum = check_forum()
        problems = {SITE_PAGE: problems}
        for tierlist, kind in TIERLISTS.items():
            problems.update(check_tierlist(tierlist, kind))
        pages = len(problems) - 1
        problems[LIST] = check_list()
        whoami = HOST + "/api/users/whoami"
        answer = request_site(whoami)[1].strip()
        problems[whoami] = [] if answer == "null" else ["nobody is not null but %s" % answer[:80]]
        gone = "%s/tierlists/%d" % (HOST, NO_TIERLIST)
        problems[gone] = [] if request_site(gone)[0] == 404 else ["a tierlist that does not exist does not answer 404"]
    except Unreachable as e:
        print("::warning::shikimori unreachable, the tierlists were not checked: %s" % e)
        return

    for url, found in problems.items():
        for problem in found:
            print("::error::%s: %s" % (url, problem))
    if any(problems.values()):
        sys.exit(1)
    print("tierlists: ok, %s in the forum, %d pages of %d tierlists, the list of all" % (forum, pages, len(TIERLISTS)))


if __name__ == "__main__":
    main()
