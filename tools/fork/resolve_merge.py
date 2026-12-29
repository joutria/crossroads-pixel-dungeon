#!/usr/bin/env python3
"""Settles the harmless conflicts of a merge with Shattered. Run by tools/sync-upstream.sh, in the middle of a merge.

Git stops when both sides touched the same or neighbouring lines, even if the changes have nothing to do with each
other. This looks at each conflict again, word by word:
 - files that are ours alone (OURS below) keep our version;
 - a conflict where each side changed different words gets both changes;
 - where ours only says something our own way (tools/fork/wordings.txt), Shattered's new lines get that wording too, and
   lines it took out go;
 - lines of ours beside something Shattered changed, and lines both added at the same place, are all kept;
 - the same words changed by both sides, or a file deleted by one side, is left for a person.
Everything settled here is written to build/merge-report.txt, to be read before committing: both changes are kept,
but whether they still make sense together is for a person to say.

  tools/fork/resolve_merge.py                      settle the merge in progress
  tools/fork/resolve_merge.py --simulate REF BASE  only count, as if REF were merged and BASE were the common version
"""
import os
import re
import subprocess
import sys
import tempfile

# Shattered's changes to these are never wanted: its own page, icons, shop pictures and forms, or empty files it leaves for forks
OURS = re.compile(r"^(README\.md|docs/PULL_REQUEST_TEMPLATE\.md|docs/FUNDING\.yml|metadata/.*"
                  r"|android/src/\w+/res/mipmap-.*|desktop/src/main/assets/icons/.*"
                  r"|core/src/main/assets/custom/.*|core/src/main/assets/messages/custom/.*)$")
TOKEN = re.compile(r"\w+|[^\S\n]+|\n|[^\w\s]")
REPORT = "build/merge-report.txt"
WORDINGS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "wordings.txt")


def git(*args, check=True, data=None):
    p = subprocess.run(["git", *args], capture_output=True, input=data)
    if check and p.returncode:
        sys.exit("git %s: %s" % (" ".join(args), p.stderr.decode()))
    return p.stdout


def read_wordings():
    """(pattern, replacement) of each line of tools/fork/wordings.txt"""
    rules = []
    with open(WORDINGS, encoding="utf-8") as f:
        for n, line in enumerate(f, 1):
            line = line.rstrip("\n")
            if not line or line.startswith("#"):
                continue
            shattered, arrow, ours = line.partition("  =>  ")
            if not arrow:
                sys.exit("%s:%d: write PATTERN  =>  OURS" % (WORDINGS, n))
            rules.append((re.compile(shattered), ours))
    return rules


def reworded(ours, base, theirs):
    """base and theirs in our wording, with only the wordings that ours really uses there"""
    for pattern, wording in read_wordings():
        new = pattern.sub(wording, base)
        if new != base and new.count("\n") == base.count("\n") and closer(ours, base, new):
            base, theirs = new, pattern.sub(wording, theirs)
    return base, theirs


def closer(ours, before, after):
    """does the wording make every line it changes one that ours has?"""
    have = {plain(l) for l in ours.split("\n")}
    changed = [plain(a) for b, a in zip(before.split("\n"), after.split("\n")) if a != b]
    return all(any(a and a in h for h in have) for a in changed)


def plain(line):
    """a line without its notes or the space around it"""
    return re.sub(r"/\*.*?\*/|//.*", "", line).replace(" ", "").strip()


def same(a, b):
    return [plain(l) for l in a.split("\n") if plain(l)] == [plain(l) for l in b.split("\n") if plain(l)]


def balanced(text):
    """whole statements or members: every brace it opens it closes, in order"""
    depth = 0
    for c in "\n".join(re.sub(r"//.*|\"(\\\\.|[^\"\\\\])*\"", "", l) for l in text.split("\n")):
        depth += (c == "{") - (c == "}")
        if depth < 0:
            return False
    return depth == 0


def keep_beside(ours, base, theirs):
    """ours is base with whole lines added before or after it: they stay on that side of what Shattered has now"""
    if not theirs.strip() and base.strip():
        return None  # Shattered took out what they stood beside: whether they are still wanted is for a person
    if ours.endswith(base) and balanced(ours[:len(ours) - len(base)]):
        return ours[:len(ours) - len(base)] + theirs
    if base and ours.startswith(base) and balanced(ours[len(base):]):
        return theirs + ours[len(base):]
    return None


def merge_file(ours, base, theirs, *options):
    """git merge-file on three byte strings: the result and how many conflicts are left"""
    with tempfile.TemporaryDirectory() as folder:
        names = []
        for name, data in (("ours", ours), ("base", base), ("theirs", theirs)):
            names.append(os.path.join(folder, name))
            with open(names[-1], "wb") as f:
                f.write(data)
        p = subprocess.run(["git", "merge-file", "-p", *options,
                            "-L", "ours", "-L", "base", "-L", "theirs", *names], capture_output=True)
    if p.returncode < 0 or p.returncode > 127:
        raise ValueError(p.stderr.decode())
    return p.stdout, p.returncode


def words(text):
    # one word per line, with line breaks written out so that they are words too
    return "".join(t.replace("\n", "\\n") + "\n" for t in TOKEN.findall(text)).encode()


def merge_words(ours, base, theirs):
    """both changes together, or None if they touch the same words"""
    if not base.strip() or not ours.strip() or not theirs.strip():
        return None  # one side added or removed the whole block: there is nothing to compare word by word
    merged, conflicts = merge_file(words(ours), words(base), words(theirs))
    if conflicts:
        return None
    return "".join("\n" if t == "\\n" else t for t in merged.decode().split("\n"))


def settle_imports(ours, base, theirs):
    """imports have no order that matters: what each side added, without what each side removed"""
    sides = [[l for l in t.split("\n") if l.strip()] for t in (ours, base, theirs)]
    if not all(l.startswith("import ") for side in sides for l in side):
        return None
    ours, base, theirs = sides
    kept = [l for l in ours if l in theirs or l not in base]
    return "".join(l + "\n" for l in kept + [l for l in theirs if l not in base and l not in kept])


CONFLICT = re.compile(r"^<<<<<<< ours\n(.*?)^\|\|\|\|\|\|\| base\n(.*?)^=======\n(.*?)^>>>>>>> theirs\n", re.S | re.M)


def settle(path, ours, base, theirs, report):
    """the file with as many conflicts settled as possible, how many were settled and how many are left"""
    merged, conflicts = merge_file(ours, base, theirs, "--diff3")
    if not conflicts:
        return merged, 0, 0
    settled = left = 0

    def one(match):
        nonlocal settled, left
        both = settle_text(path, *match.groups())
        if both is None:
            left += 1
            return match.group(0)
        settled += 1
        report.append("=== %s\n--- ours\n%s--- before\n%s--- Shattered\n%s--- result\n%s\n" % ((path,) + match.groups() + (both,)))
        return both

    return CONFLICT.sub(one, merged.decode()).encode(), settled, left


def settle_text(path, ours, base, theirs):
    """one conflict: what the file should say, or None if a person has to decide"""
    both = settle_imports(ours, base, theirs)
    if both is not None:
        return both
    if path.endswith(".java"):
        # before comparing word by word, which would put Shattered's new words inside our wording
        base, theirs = reworded(ours, base, theirs)
        if base.strip() and same(ours, base):
            return theirs  # nothing of ours but the wording, which Shattered's lines now have too
    both = merge_words(ours, base, theirs)
    if both is None and path.endswith(".java"):
        both = keep_beside(ours, base, theirs)
    return both


def conflicted(listing):
    """path -> {stage: blob} from the lines of git ls-files -u or merge-tree -z"""
    files = {}
    for line in listing:
        if not line:
            continue
        info, path = line.split(b"\t", 1)
        _, blob, stage = info.decode().split()
        files.setdefault(path.decode(), {})[int(stage)] = blob
    return files


def main():
    simulate = "--simulate" in sys.argv
    if simulate:
        ref, base = sys.argv[-2:]
        out = git("merge-tree", "--write-tree", "-z", "--merge-base=" + base, "HEAD", ref, check=False).split(b"\0")
        listing = out[1:out.index(b"", 1)] if b"" in out[1:] else []
    else:
        os.chdir(git("rev-parse", "--show-toplevel").decode().strip())
        listing = git("ls-files", "-u", "-z").split(b"\0")

    report, open_files, total = [], [], 0
    for path, stages in sorted(conflicted(listing).items()):
        if OURS.match(path):
            total += 1
            report.append("=== %s\nours kept\n" % path)
            if not simulate:
                if 2 in stages:
                    git("checkout", "--ours", "--", path)
                    git("add", "--", path)
                else:
                    git("rm", "-q", "--cached", "--", path)
                    if os.path.exists(path):
                        os.remove(path)
            continue
        if len(stages) < 3:
            open_files.append((path, "added or deleted by one side"))
            continue
        blobs = [git("cat-file", "blob", stages[s]) for s in (2, 1, 3)]
        try:
            result, settled, left = settle(path, *blobs, report)
        except (ValueError, UnicodeDecodeError):
            open_files.append((path, "not text"))
            continue
        total += settled
        if not simulate:
            with open(path, "wb") as f:
                f.write(result)
            if not left:
                git("add", "--", path)
        if left:
            open_files.append((path, "%d to settle by hand" % left))

    if report:
        os.makedirs(os.path.dirname(REPORT), exist_ok=True)
        with open(REPORT, "w") as f:
            f.write("\n".join(report))
        print("Settled without help: %d. Read them in %s before committing." % (total, REPORT))
    for path, why in open_files:
        print("  %s: %s" % (path, why))
    print("Files left to settle by hand: %d" % len(open_files))
    return 1 if open_files else 0


if __name__ == "__main__":
    sys.exit(main())
