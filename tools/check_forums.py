r"""Check that every forum the app opens still opens: `/api/topics?forum=…` answers 200 with a list.

The forum list and the old homepage's tabs name the forums they open in the app's code. Shikimori drops and changes
forums without notice: `cosplay` left `/api/forums` in December 2026 and `my_clubs` began to answer 422; `tierlists` and
`reviews` answered 422 from October to December 2026, then opened again. check_enums.py only compares the forum names;
this check opens each one.

The forums come from the app's code, so the check follows it: every `ForumType` constant named in FILES, mapped to its
value through ForumType.kt. A forum that does not answer 200 with a list fails. The ones in HIDDEN are not shown in the
app because they do not open; they are opened too, and one that opens again is printed as a notice, so it can be shown.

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
#the files that open a forum by its constant
FILES = [JAVA + "presentation/presenter/forum/ForumPresenter.kt",
         JAVA + "presentation/view/shikimorimain/ShikimoriMainFragment.kt"]
HOST = "https://shikimori.io"

#forums the app would show if they opened
HIDDEN = {
    "my_clubs": "«Моя лента»: 422 for guests and signed-in users since December 2026 (checked 2026-12-17)",
    "cosplay": "«Косплей»: 404, and not in /api/forums since December 2026 (checked 2026-12-20)",
}

CONSTANT = re.compile(r'SerializedName\(\s*"([^"]+)"[^)]*\)\s*([A-Z_]+)\s*\(')


def read(path):
    return open(os.path.join(ROOT, path), encoding="utf-8").read()


def app_forums():
    """The forums the app opens: each value with the first of FILES that names it."""
    values = dict((name, value) for value, name in CONSTANT.findall(read(FORUM_TYPE)))
    forums = {}
    for path in FILES:
        names = re.findall(r"ForumType\.([A-Z_]+)", read(path))
        unknown = sorted(set(names) - set(values))
        if unknown or not names:
            raise SystemExit("::error file=%s::no value in ForumType.kt for %s"
                             % (path, ", ".join(unknown) or "any forum: none is named here"))
        for name in names:
            forums.setdefault(values[name], path)
    return forums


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
    shown = app_forums()
    answers = {}
    try:
        for forum in sorted(set(shown) | set(HIDDEN)):
            time.sleep(0.4)  # shikimori allows 5 requests a second
            answers[forum] = opens(forum)
    except Unreachable as e:
        print("::warning::shikimori unreachable, the forums were not checked: %s" % e)
        return

    failed = False
    for forum, answer in answers.items():
        if forum in shown and answer:
            print("::error file=%s::the app opens forum %s, and /api/topics answers %s" % (shown[forum], forum, answer))
            failed = True
        elif forum in shown:
            print("forum %s: ok" % forum)
        elif answer:
            print("forum %s: does not open (%s), not shown in the app: %s" % (forum, answer, HIDDEN[forum]))
        else:
            print("::notice file=tools/check_forums.py::forum %s opens again: show it in the app and remove it from HIDDEN" % forum)

    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
