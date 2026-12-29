#!/usr/bin/env python3
"""Measures how much of the fork is written inside Shattered's own files, and fails if a large inline change appears.

Jose (Dec 28 2026): "Create a separate file with additional dialogs, in that way you can bring shattered while keeping
our changes in the future. This should be the approach for shattered related content."

Our changes live in our own files (crossroads/ and addons/), and Shattered's files only call them with small hooks. A block of
our code inside one of Shattered's files is where an SPD update collides with us, so this keeps them small:
 - it compares every Java file that Shattered has (at the release named in tools/fork/spd-footprint.txt) with ours;
 - it counts the lines of code we added or changed there, block by block (blank lines, comments, imports and lines that
   are only a brace don't count);
 - a block may have at most 3 such lines, unless spd-footprint.txt names the file, with the largest block it may have
   and why it can't be a small hook there (an enum's values can't come from another file, for example);
 - and all of them together may not pass the total in spd-footprint.txt (today's count with room for a few dozen more
   one-line hooks), so they can't creep back either.
When a change makes the numbers smaller, lower them in spd-footprint.txt so they stay small.

  tools/fork/spd_footprint.py            check (what the checks workflow runs)
  tools/fork/spd_footprint.py --list     also list every block over 3 lines, largest first

It needs Shattered's release in the repository: if the tag isn't there (a shallow checkout), it fetches that one tag.
After merging a new SPD release, tools/sync-upstream.sh writes its tag in spd-footprint.txt.
"""
import os
import re
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
LIST = os.path.join(ROOT, 'tools', 'fork', 'spd-footprint.txt')
UPSTREAM = 'https://github.com/00-Evan/shattered-pixel-dungeon.git'
SMALL = 3
HEADROOM = 50  # one-line hooks the total leaves room for
SPD_PACKAGE = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/'

NOT_CODE = {'{', '}', '};', '});', '})', '(', ')', ');', '@Override', '} else {', 'else', 'try {', '} finally {'}


def git(*args, check=True):
    r = subprocess.run(['git', '-C', ROOT] + list(args), capture_output=True, text=True)
    if check and r.returncode != 0:
        sys.exit('git ' + ' '.join(args) + ' failed:\n' + r.stderr)
    return r


def read_list():
    base, total, files = None, None, {}
    with open(LIST, encoding='utf-8') as f:
        for n, line in enumerate(f, 1):
            line = line.strip()
            if not line or line.startswith('#'):
                continue
            key, _, rest = line.partition(' ')
            if key == 'base':
                base = rest.strip()
            elif key == 'total':
                total = int(rest.strip())
            else:
                size, _, why = rest.strip().partition(' ')
                if not size.isdigit() or not why.strip():
                    sys.exit(f'{LIST}:{n}: write "FILE LARGEST-BLOCK WHY", got: {line}')
                files[key] = (int(size), why.strip())
    if not base or total is None:
        sys.exit(f'{LIST} needs a "base TAG" line and a "total N" line')
    return base, total, files


def ensure_tag(tag):
    if git('rev-parse', '--verify', '--quiet', tag + '^{commit}', check=False).returncode == 0:
        return
    print(f'Fetching Shattered {tag} to compare with...')
    git('fetch', '--quiet', '--depth=1', '--no-tags', UPSTREAM, f'+refs/tags/{tag}:refs/tags/{tag}')


def is_code(text):
    s = text.strip()
    if not s or s in NOT_CODE:
        return False
    return not (s.startswith('//') or s.startswith('/*') or s.startswith('*') or s.startswith('import '))


def blocks(tag):
    """Each block of our changes in a file of Shattered's: (file, line, code lines, first line)."""
    out = git('diff', '-U0', '--diff-filter=M', '--no-color', tag, '--', '*.java').stdout
    found, cur, h = [], None, None
    for line in out.splitlines():
        if line.startswith('+++ '):
            cur = line[6:] if line.startswith('+++ b/') else None
        elif line.startswith('@@'):
            m = re.match(r'@@ -\d+(?:,\d+)? \+(\d+)', line)
            h = {'file': cur, 'line': int(m.group(1)), 'add': [], 'del': []}
            found.append(h)
        elif h is not None and line.startswith('+'):
            h['add'].append(line[1:])
        elif h is not None and line.startswith('-'):
            h['del'].append(line[1:])
    result = []
    for h in found:
        n = max(sum(map(is_code, h['add'])), sum(map(is_code, h['del'])))
        if n:
            first = next((t.strip() for t in h['add'] if t.strip()), '(lines taken out)')
            result.append((h['file'], h['line'], n, first))
    return result


def short(path):
    return path[len(SPD_PACKAGE):] if path.startswith(SPD_PACKAGE) else path


def main():
    base, total, allowed = read_list()
    ensure_tag(base)
    found = blocks(base)

    problems = []
    largest = {}
    for path, line, n, first in found:
        f = short(path)
        largest[f] = max(largest.get(f, 0), n)
        limit = allowed.get(f, (SMALL, None))[0]
        if n > limit:
            where = f'{path}:{line}'
            if f in allowed:
                problems.append(f'{where}: a block of {n} lines, spd-footprint.txt allows {limit} in this file. {first[:80]}')
            else:
                problems.append(f'{where}: a block of {n} lines of ours inside a file of Shattered\'s. {first[:80]}')

    count = sum(n for _, _, n, _ in found)
    files = len({p for p, _, _, _ in found})
    print(f'Fork code inside Shattered\'s files (compared with {base}): {count} lines in {len(found)} blocks of {files} files; '
          f'{sum(1 for b in found if b[2] > SMALL)} blocks over {SMALL} lines.')
    if count > total:
        problems.append(f'{count} lines of ours inside Shattered\'s files, spd-footprint.txt allows {total} in all.')

    if '--list' in sys.argv:
        for path, line, n, first in sorted(found, key=lambda b: -b[2]):
            if n > SMALL:
                print(f'  {n:4}  {short(path)}:{line}  {first[:90]}')

    lower = [f'{f} {allowed[f][0]} -> {largest.get(f, 0)}' for f in allowed if largest.get(f, 0) < allowed[f][0]]
    if count + HEADROOM < total:
        lower.insert(0, f'total {total} -> {count + HEADROOM}')
    if lower:
        print('These can go down in tools/fork/spd-footprint.txt: ' + '; '.join(lower))

    if problems:
        print()
        print('Our code goes in our own files (crossroads/ and addons/), and Shattered\'s files only call it, so that its updates')
        print('merge cleanly (docs/fork/UPDATING.md). Move these into a fork class and leave a call of a line or two:')
        for p in problems:
            print('  ' + p)
        sys.exit(1)


if __name__ == '__main__':
    main()
