r"""Compare shikimori's smileys with the ones the app has.

The comment input's «Смайлики» sheet opens at once and without a connection, so the app carries the list itself,
app/src/main/res/raw/smileys.json: the answer of /api/constants/smileys, each smiley's code and its picture's path, in
the site's order. This check fails when the two differ: a smiley the site added (the sheet does not offer it), one it
dropped (the sheet writes a code that stays plain text), another path or another order.

Usage:
    python tools/check_smileys.py           compare
    python tools/check_smileys.py --write   write the live list into the app's file

Exit 1 on a difference. Shikimori unreachable is a warning, not a failure, as in check_enums.py. Anonymous requests.
"""
import json, os, sys

from refresh_graphql_schema import Unreachable, request_json

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
APP_FILE = "app/src/main/res/raw/smileys.json"
URL = "https://shikimori.io/api/constants/smileys"


def as_text(smileys):
    #one smiley per line: a change shows as its own line in a diff
    rows = ",\n".join("  " + json.dumps(smiley, ensure_ascii=False) for smiley in smileys)
    return "[\n" + rows + "\n]\n"


def main():
    #a Windows console's own encoding fails on some of the codes
    sys.stdout.reconfigure(encoding="utf-8")
    try:
        answer = request_json(URL)
    except Unreachable as e:
        print("::warning::shikimori is unreachable, nothing was checked: %s" % e)
        return
    live = [{"bbcode": smiley["bbcode"], "path": smiley["path"]} for smiley in answer]
    if not live:
        sys.exit("::error::%s answered with no smileys: the check sees nothing" % URL)

    path = os.path.join(ROOT, APP_FILE)
    if "--write" in sys.argv[1:]:
        with open(path, "w", encoding="utf-8", newline="\n") as f:
            f.write(as_text(live))
        print("wrote %d smileys" % len(live))
        return

    with open(path, encoding="utf-8") as f:
        ours = json.load(f)
    if ours == live:
        print("ok, %d smileys" % len(live))
        return

    paths = {smiley["bbcode"]: smiley["path"] for smiley in live}
    our_paths = {smiley["bbcode"]: smiley["path"] for smiley in ours}
    for code in paths:
        if code not in our_paths:
            print("::error file=%s::the site added the smiley %s" % (APP_FILE, code))
        elif paths[code] != our_paths[code]:
            print("::error file=%s::the picture of %s is now %s" % (APP_FILE, code, paths[code]))
    for code in our_paths:
        if code not in paths:
            print("::error file=%s::the site no longer has the smiley %s" % (APP_FILE, code))
    if paths == our_paths:
        print("::error file=%s::the site's order changed" % APP_FILE)
    print("run tools/check_smileys.py --write")
    sys.exit(1)


if __name__ == "__main__":
    main()
