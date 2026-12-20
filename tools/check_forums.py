r"""Check that every forum the app opens still opens: `/api/topics?forum=…` answers 200 with a list.

The forum screen lists the forums of `/api/forums` (less UNLISTABLE in ForumConverterImpl.kt), and the app opens
a few forums of its own: «Всё подряд» (`all`) and «Главная»'s «Новости» (`news`). Shikimori drops and changes forums
without notice: `cosplay` left `/api/forums` in December 2026 and `my_clubs` began to answer 422; `tierlists` and
`reviews` answered 422 from October to December 2026, then opened again. check_enums.py only compares the forum names;
this check opens each one.

The forums come from the app's code, so the check follows it: the live list less the `ForumType` constants in the
`UNLISTABLE` set, plus every other `ForumType` constant named in FIXED_FILES, mapped to its value through
ForumType.kt. A forum that does not answer 200 with a list fails, unless KNOWN names it with the reason. The KNOWN ones
are opened even when the app has hidden them, and one that opens again is printed as a notice, so it can leave KNOWN.
The UNLISTABLE ones are opened too and only printed: they are left out on purpose (moderation forums), not because they
fail.

Usage:
    python tools/check_forums.py

Exit 1 on a forum that does not open, or when the app's files give no forums (their format changed, so the check
would see nothing). Shikimori unreachable is a warning, not a failure, as in check_enums.py. Anonymous requests: a
forum only a signed-in user can open would fail here (none today).
"""
import json, os, re, sys, time, urllib.error

from refresh_graphql_schema import Unreachable, request_json

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
JAVA = "app/src/main/java/com/gnoemes/shikimori/"
FORUM_TYPE = JAVA + "entity/forum/domain/ForumType.kt"
CONVERTER = JAVA + "presentation/presenter/forum/converter/ForumConverterImpl.kt"
#files that open a forum by its constant: «Всё подряд», and «Главная»'s «Новости»
FIXED_FILES = [CONVERTER, JAVA + "presentation/view/shikimorimain/ShikimoriMainFragment.kt"]
HOST = "https://shikimori.io"

#forums that do not open today, and why that is accepted for now
KNOWN = {
    "my_clubs": "«Моя лента»: 422 for guests and signed-in users since December 2026 (checked 2026-12-17); the app hides"
                " it until it opens (ShikimoriMainFragment.kt)",
}

CONSTANT = re.compile(r'SerializedName\(\s*"([^"]+)"[^)]*\)\s*([A-Z_]+)\s*\(')


def read(path):
    return open(os.path.join(ROOT, path), encoding="utf-8").read()


def app_forums():
    values = dict((name, value) for value, name in CONSTANT.findall(read(FORUM_TYPE)))
    block = re.search(r"UNLISTABLE\s*=\s*setOf\(([^)]*)\)", read(CONVERTER))
    if not values or not block:
        raise SystemExit("::error::no ForumType values or no UNLISTABLE set read: the files' format changed")
    unlistable = set(re.findall(r"ForumType\.([A-Z_]+)", block.group(1)))
    fixed = set()
    for path in FIXED_FILES:
        fixed |= set(re.findall(r"ForumType\.([A-Z_]+)", read(path)))
    unknown = (unlistable | fixed) - set(values)
    if unknown:
        raise SystemExit("::error::ForumType has no value for %s" % ", ".join(sorted(unknown)))
    return {values[c] for c in unlistable}, {values[c] for c in fixed - unlistable}


def opens(forum):
    """None when the forum opens, else what it answered."""
    try:
        topics = request_json("%s/api/topics?forum=%s&page=1&limit=1" % (HOST, forum))
    except urllib.error.HTTPError as e:
        return "%d %s" % (e.code, e.read()[:120].decode("utf-8", "replace"))
    except json.JSONDecodeError:
        return "200, not JSON"
    return None if isinstance(topics, list) else "200, not a list: %s" % str(topics)[:120]


def main():
    unlistable, fixed = app_forums()
    try:
        live = {forum["permalink"] for forum in request_json(HOST + "/api/forums")}
        listed = (live - unlistable) | fixed | set(KNOWN)
        answers = {}
        for forum in sorted(listed | (unlistable & live)):
            time.sleep(0.4)  # shikimori allows 5 requests a second
            answers[forum] = opens(forum)
    except Unreachable as e:
        print("::warning::shikimori unreachable, the forums were not checked: %s" % e)
        return

    failed = False
    for forum in sorted(listed):
        answer = answers[forum]
        if forum in KNOWN:
            if answer:
                print("::warning file=tools/check_forums.py::forum %s does not open (%s), accepted: %s"
                      % (forum, answer, KNOWN[forum]))
            else:
                print("::notice file=tools/check_forums.py::forum %s opens again: show it in the app and remove it from KNOWN" % forum)
        elif answer:
            print("::error file=%s::the app opens forum %s, and /api/topics answers %s" % (CONVERTER, forum, answer))
            failed = True
        else:
            print("forum %s: ok" % forum)
    for forum in sorted(unlistable & live):
        print("forum %s: left out of the list on purpose, %s" % (forum, answers[forum] or "opens"))
    for forum in sorted(fixed - live):
        print("forum %s: the app's own, not in /api/forums" % forum)

    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
