#!/usr/bin/env python3
"""Data for backup.sh: a player with progress, and the check that it all reached the other copy of the game.
   backup_data.py seed DIR             writes the files and the settings of the beta (beta/) and of Google Play (play/)
   backup_data.py check BETA PLAY      compares the files pulled from each one after restoring"""
import gzip, json, os, sys
import xml.etree.ElementTree as xml

SPD = "com.shatteredpixel.shatteredpixeldungeon."
FILES = ["rankings.dat", "badges.dat", "journal.dat", "fork_heirloom.dat", "fork_last_death.dat", "fork_run_logs.dat"]
SKIPPED = {"fork_tester", "fork_dev_menu", "fork_run_log_asked", "fork_run_log_send"}  # ForkBackup.SKIPPED
MARK = "fork_backup_test_"  # settings of this test, one of each type, that the game itself never writes

def write(path, data):
    with gzip.open(path, "wt") as f: json.dump(data, f)

def read(path):
    raw = open(path, "rb").read()
    return json.loads(gzip.decompress(raw) if raw[:2] == b"\x1f\x8b" else raw)

def settings(path, values):
    m = xml.Element("map")
    for k, v in values.items():
        if isinstance(v, str): xml.SubElement(m, "string", name=k).text = v
        else: xml.SubElement(m, {bool: "boolean", int: "int"}[type(v)], name=k, value=str(v).lower())
    xml.ElementTree(m).write(path, encoding="utf-8", xml_declaration=True)

def prefs(path):
    return {e.get("name"): (e.tag, e.get("value") if e.get("value") is not None else e.text) for e in xml.parse(path).getroot()}

def seed(d):
    here = os.path.dirname(os.path.abspath(__file__))
    for n in "beta", "play": os.makedirs(f"{d}/{n}", exist_ok=True)
    base = {"version": 937, "intro": False, "music": False}
    settings(f"{d}/beta/settings.xml", {**base, "fork_tester": True, "fork_dev_menu": True, "fork_run_log_asked": True,
        "fork_run_log_send": True, "fork_scene_dream_MAGE": True, "fork_tale_saved": "HUNTRESS", "last_class": 2,
        MARK + "yes": True, MARK + "number": 42, MARK + "text": "ñ, á & <ok>"})
    settings(f"{d}/play/settings.xml", {**base, "fork_tester": False})
    record = {"__className": SPD + "Rankings$Record", "win": False, "score": 1234, "custom_seed": "", "daily": False,
        "class": "MAGE", "tier": 2, "level": 9, "depth": 8, "ascending": False, "date": "2026-12-20", "version": "v2.1",
        "gameID": "backup-test"}
    write(f"{d}/beta/rankings.dat", {"records": [record], "latest": 0, "total": 7, "won": 1, "latest_daily": 0,
        "daily_history_dates": [], "daily_history_scores": []})
    write(f"{d}/beta/badges.dat", {"badges": ["MONSTERS_SLAIN_1", "MONSTERS_SLAIN_2", "MASTERY_MAGE"]})
    write(f"{d}/beta/journal.dat", read(f"{here}/save/journal.dat"))
    write(f"{d}/beta/fork_heirloom.dat", {"item": {"__className": SPD + "items.weapon.melee.WornShortsword", "quantity": 1,
        "level": 3, "levelKnown": True, "cursed": False, "cursedKnown": True}, "depth": 8})
    write(f"{d}/beta/fork_last_death.dat", {"killer": SPD + "actors.mobs.Rat"})
    write(f"{d}/beta/fork_run_logs.dat", {"runs": [], "sent": []})

def check(beta, play):
    bad = []
    for f in FILES:
        a, b = (f"{x}/{f}" for x in (beta, play))
        if not os.path.exists(a): bad.append(f"{f}: missing in the beta")
        elif not os.path.exists(b): bad.append(f"{f}: did not arrive")
        elif read(a) != read(b): bad.append(f"{f}: different\n  beta {json.dumps(read(a))[:400]}\n  play {json.dumps(read(b))[:400]}")
        else: print(f"  {f}: same")
    a, b = prefs(f"{beta}/settings.xml"), prefs(f"{play}/settings.xml")
    marks = [k for k in a if k.startswith(MARK)]
    if len(marks) != 3: bad.append(f"the beta lost the settings of the test: {marks}")
    for k in sorted(set(a) - SKIPPED):
        if a[k] != b.get(k): bad.append(f"setting {k}: {a[k]} became {b.get(k)}")
    print(f"  {len(set(a) - SKIPPED)} settings compared")
    if a.get("fork_tester") != ("boolean", "true"): bad.append("the beta is not a tester, the next checks prove nothing")
    if b.get("fork_tester", ("", ""))[1] == "true": bad.append("the tester mark reached Google Play")
    for k in SKIPPED - {"fork_tester"}:
        if k in b and b[k][1] == "true": bad.append(f"{k} reached Google Play")
    print("\n".join(bad))
    return 1 if bad else 0

if sys.argv[1] == "seed": seed(sys.argv[2])
else: sys.exit(check(sys.argv[2], sys.argv[3]))
