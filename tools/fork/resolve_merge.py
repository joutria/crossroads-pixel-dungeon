#!/usr/bin/env python3
"""Settles the harmless conflicts of a merge with Shattered. Run by tools/sync-upstream.sh, in the middle of a merge.

Git stops when both sides touched the same or neighbouring lines, even if the changes have nothing to do with each
other. This looks at each conflict again, word by word:
 - files that are ours alone (OURS below) keep our version;
 - a conflict where each side changed different words gets both changes;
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


def git(*args, check=True, data=None):
    p = subprocess.run(["git", *args], capture_output=True, input=data)
    if check and p.returncode:
        sys.exit("git %s: %s" % (" ".join(args), p.stderr.decode()))
    return p.stdout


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
        both = settle_imports(*match.groups())
        if both is None:
            both = merge_words(*match.groups())
        if both is None:
            left += 1
            return match.group(0)
        settled += 1
        report.append("=== %s\n--- ours\n%s--- before\n%s--- Shattered\n%s--- result\n%s\n" % ((path,) + match.groups() + (both,)))
        return both

    return CONFLICT.sub(one, merged.decode()).encode(), settled, left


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
