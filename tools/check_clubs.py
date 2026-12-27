r"""Check that the numbers in «Клубы» can still be read from the site's own list of clubs.

The site's list is no api: it can change at any time. `/api/clubs` has no members, comments or owner of a club, so the app
reads them from the site's answer for the same list, `/clubs/p-N.json` (`{"content": "<the clubs' HTML>", …}`), and joins the
two by the club's id (ClubNumbersConverter.kt, ClubNumbersReader.kt). This fails when

1. a club on the first two pages has no id, members, place for the comments, or owner; an empty number of comments is fine;
2. the first page has no «Избранные» above its list, or a page does not say that there is a next one;
3. a search does not find a club that is there, or a page past the last one has clubs;
4. the two lists are no longer in the same order: the app reads the site's pages only as far as the api's clubs go.

Usage:
    python tools/check_clubs.py

Exit 1 when something is missing. Shikimori unreachable is a warning, not a failure, as in check_enums.py. Anonymous
requests; the site's pages are asked with OkHttp's own User-Agent, as the app asks for them.
"""
import difflib
import json
import re
import sys
import urllib.parse

from check_tierlists import HOST, request_site
from refresh_graphql_schema import Unreachable, request_json

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

API_PAGE = HOST + "/api/clubs?page=1&limit=30"
CLUBS_ON_PAGE = 24
#«Danganronpa», a club of 2013
SEARCH, FOUND = "Danganronpa", 561
PAST_THE_END = 100000
#clubs that may stand in another place: a new comment between the two requests moves a club to the top
MOVED = 3

CLUB = re.compile(r'(?=<div class="b-club )')
CLUB_ID = re.compile(r'<div class="b-club [^>]*\bid="(\d+)"')
NUMBER = re.compile(r'<span class="grouped"><span class="number">([^<]*)</span>')
OWNER = re.compile(r'<div class="info author"><div class="b-user16"><a [^>]*\btitle="[^"]+"[^>]*><img [^>]*\bsrc="[^"]+"')


def read_page(number, **query):
    """The content of a page of the site's list, and what loads the next one."""
    address = "%s/clubs/p-%d.json%s" % (HOST, number, "?" + urllib.parse.urlencode(query) if query else "")
    status, text = request_site(address)
    if status == 404:
        raise SystemExit("::error::%s answered 404" % address)
    page = json.loads(text)
    return page.get("content") or "", page.get("postloader") or ""


def read_clubs(content):
    """The ids of the clubs in their order, and what is wrong with them."""
    ids, problems = [], []
    for club in CLUB.split(content)[1:]:
        club_id = CLUB_ID.match(club)
        if not club_id:
            problems.append("a club has no id")
            continue
        ids.append(int(club_id.group(1)))
        numbers = [re.sub(r"\s", "", number) for number in NUMBER.findall(club)]
        if len(numbers) != 2 or not numbers[0].isdigit() or not (numbers[1].isdigit() or not numbers[1]):
            problems.append("the club %s has the numbers %s, not its members and comments" % (club_id.group(1), numbers))
        if not OWNER.search(club):
            problems.append("the club %s has no owner" % club_id.group(1))
    return ids, problems


def check():
    """What is wrong, and how many clubs were read."""
    first, _ = read_page(1)
    second, second_next = read_page(2)
    featured_part, _, list_part = first.partition("Все клубы")

    featured, problems = read_clubs(featured_part)
    listed, more = read_clubs(list_part)
    problems += more
    later, more = read_clubs(second)
    problems += more

    if first.count('class="subheadline"') != 2 or "Избранные" not in featured_part or not featured:
        problems.append("the first page has no «Избранные» above «Все клубы»")
    for name, ids in (("the first", listed), ("the second", later)):
        if len(ids) != CLUBS_ON_PAGE:
            problems.append("%s page lists %d clubs, not %d" % (name, len(ids), CLUBS_ON_PAGE))
    if 'data-remote="/clubs/p-2.json"' not in first:
        problems.append("the first page does not say that there is a second one")
    if 'data-remote="/clubs/p-3.json"' not in second_next:
        problems.append("the second page does not say that there is a third one")

    if FOUND not in read_clubs(read_page(1, search=SEARCH)[0])[0]:
        problems.append("the search for %s does not find the club %d" % (SEARCH, FOUND))
    if read_clubs(read_page(PAST_THE_END)[0])[0]:
        problems.append("a page past the last one has clubs")

    #the api puts one club more on a page that has a next one
    api = [club["id"] for club in request_json(API_PAGE)][:30]
    unread = [club for club in api if club not in featured + listed + later]
    if len(unread) > MOVED:
        problems.append("%d of the api's first 30 clubs are not on the site's first two pages: %s" % (len(unread), unread))
    in_api = [club for club in api if club in listed]
    in_site = [club for club in listed if club in in_api]
    in_order = sum(block.size for block in difflib.SequenceMatcher(None, in_api, in_site, autojunk=False).get_matching_blocks())
    if in_order < len(in_api) - MOVED:
        problems.append("the two lists are in another order: %s in the api, %s on the site" % (in_api, in_site))
    return problems, len(featured) + len(listed) + len(later)


def main():
    try:
        problems, clubs = check()
    except Unreachable as e:
        print("::warning::shikimori unreachable, the clubs were not checked: %s" % e)
        return
    for problem in problems:
        print("::error::%s" % problem)
    if problems:
        sys.exit(1)
    print("clubs: ok, %d read" % clubs)


if __name__ == "__main__":
    main()
