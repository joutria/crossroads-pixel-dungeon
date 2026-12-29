#!/usr/bin/env python3
"""What a new Shattered release means for us, before it is merged: a list to work through, always the same one.

git only stops where both changed the same lines. This looks for the rest: what merges without a word and breaks later
(a class with the name of one of ours, a floor number we use, a line that forgets the Rat King, a class that saves look for).

  tools/fork/release_report.py v4.1.0            against the release we have (the base of tools/fork/spd-footprint.txt)
  tools/fork/release_report.py v4.1.0 v4.0.4     against another one
  tools/fork/release_report.py --after           once merged: Shattered's new lines that still lack our wording

Also writes build/release-report.md. tools/sync-upstream.sh runs it. What to do with each part: docs/fork/UPDATING.md.
"""
import os
import re
import subprocess
import sys

import redirects
import spd_footprint
from resolve_merge import read_wordings

ROOT = spd_footprint.ROOT
REPORT = os.path.join(ROOT, 'build', 'release-report.md')
JAVA = ('core/src/main/java', 'SPD-classes/src/main/java')
OURS = ('crossroads/java', 'addons')
SPD = spd_footprint.SPD_PACKAGE
TEXTS = 'core/src/main/assets/messages/'
ENUMS = ('actors/hero/HeroClass', 'actors/hero/HeroSubClass', 'actors/hero/Talent', 'Badges')
CLASS = re.compile(r'\b(?:class|enum|interface)\s+([A-Z]\w*)')
#floors beside the way down: Shattered uses 0 and 1, ours start at 2 (docs/fork/UPDATING.md)
BRANCH = re.compile(r'\b(?:dest)?[bB]ranch\s*(?:==|!=|=|<=|>=|<|>)\s*(?:[2-9]|\d\d+)\b'
                    r'|LevelTransition\s*\([^;]*,\s*(?:[2-9]|\d\d+)\s*,\s*LevelTransition\.Type')
#a wording that is only for conflicts: Shattered walks its creatures in many places where a copy isn't needed
QUIET = 'level\\.mobs'
VERSION = re.compile(r'appVersionCode\s*=\s*(\d+)')
CONVERSION = re.compile(r'\bversion\s*<=?\s*[\w.]*\bv\d')
LOOT = re.compile(r'^\s*(\w+)\.classes\s*=\s*new Class<\?>\[\]\s*\{(.*?)\}', re.S | re.M)


def git(*args, check=True):
    return spd_footprint.git(*args, check=check).stdout


def show(ref, path):
    return git('show', f'{ref}:{path}', check=False)


def no_comments(text):
    return re.sub(r'/\*.*?\*/|//[^\n]*', '', text, flags=re.S)


def class_names(text):
    return set(CLASS.findall(no_comments(re.sub(r'"(?:\\.|[^"\\\n])*"', '""', text))))


def enum_values(text):
    """the constants of the first enum with values in a file: NAME( or NAME, at the start of a line or after a comma"""
    text = no_comments(text)
    start = re.search(r'\benum\s+\w+[^{]*\{', text)
    if not start:
        return []
    depth, body = 0, []
    for c in text[start.end():]:
        if depth == 0 and c in ';}':
            break
        depth += (c in '({') - (c in ')}')
        if depth == 0 and c != ')' and c != '}':
            body.append(c)
    return [v.strip() for v in ''.join(body).split(',') if re.fullmatch(r'[A-Z][A-Z0-9_]*', v.strip())]


def text_keys(text):
    return {l.split('=', 1)[0].strip() for l in text.splitlines() if '=' in l and not l.lstrip().startswith('#')}


def loot_lists(text):
    return {cat: re.findall(r'(\w+(?:\.\w+)*)\.class', body) for cat, body in LOOT.findall(no_comments(text))}


def wordings():
    return [r for r in read_wordings() if QUIET not in r[0].pattern]


def needs_wording(line, rules):
    """the line in our words, or None if it is fine as it is"""
    code = re.sub(r'//.*', '', line)
    new = code
    for pattern, ours in rules:
        new = pattern.sub(ours, new)
    return new.strip() if new != code else None


def added_lines(diff):
    """(path, line) of each line a diff adds"""
    path, out = None, []
    for l in diff.splitlines():
        if l.startswith('+++ '):
            path = l[6:] if l.startswith('+++ b/') else None
        elif l.startswith('+') and path:
            out.append((path, l[1:]))
    return out


def short(path):
    return path[len(SPD):] if path.startswith(SPD) else path


def changes(base, ref, *paths):
    """status -> [path or (old, new)] between two releases"""
    out = {}
    for l in git('diff', '--name-status', '-M', base, ref, '--', *paths).splitlines():
        kind, *names = l.split('\t')
        out.setdefault(kind[0], []).append(names[0] if len(names) == 1 else tuple(names))
    return out


def grep_classes(ref, *folders):
    """simple name -> file of every class declared in those folders"""
    found = {}
    lines = git('grep', '-E', r'\b(class|enum|interface) +[A-Z]', *([ref] if ref else []), '--', *folders, check=False)
    for l in lines.splitlines():
        if ref:
            l = l.split(':', 1)[1]
        path, _, code = l.partition(':')
        if not path.endswith('.java') or code.lstrip().startswith(('*', '//', '/*')):
            continue
        for name in class_names(code):
            found.setdefault(name, path)
    return found


def report(ref, base):
    decide, know = [], []

    def add(where, title, lines):
        if lines:
            where.append((title, lines))

    java = changes(base, ref, *JAVA)
    lines = added_lines(git('diff', '-U0', '-M', base, ref, '--', *JAVA))

    # the same thing under one name
    theirs, before = grep_classes(ref, *JAVA), grep_classes(base, *JAVA)
    ours = grep_classes(None, *OURS)
    add(decide, 'Shattered adds a class with the name of one of ours. Is it the same thing? Then keep one, and saves must find it',
        [f'`{n}`: {short(theirs[n])} and ours in {ours[n]}' for n in sorted((set(theirs) - set(before)) & set(ours)) if not theirs[n].endswith('/Assets.java')])
    for f in ENUMS:
        path = SPD + f + '.java'
        new = [v for v in enum_values(show(ref, path)) if v not in enum_values(show(base, path))]
        here = enum_values(open(os.path.join(ROOT, path), encoding='utf-8').read())
        add(decide, f'{os.path.basename(f)} has new values under a name we use too', [f'`{v}`' for v in new if v in here])
        add(decide if f.endswith('HeroClass') else know, f'New in {os.path.basename(f)}'
            + (': a new hero moves the numbers of ours (`ordinal()`: last hero played, portraits) and the Rat King needs them too'
               if f.endswith('HeroClass') else ''), [f'`{v}`' for v in new if v not in here])
    own_texts = text_keys(open(os.path.join(ROOT, TEXTS + 'custom/custom.properties'), encoding='utf-8').read())
    clash = []
    for names in changes(base, ref, TEXTS).values():
        for name in names:
            path = name if isinstance(name, str) else name[1]
            if '/custom/' in path or re.search(r'_[a-z]{2,3}(-\w+)?\.properties$', path) or not path.endswith('.properties'):
                continue
            for key in sorted(text_keys(show(ref, path)) & own_texts):
                if show(ref, path) != show(base, path):
                    clash.append(f'`{key}`')
    add(decide, 'Texts that both have, in a file Shattered changed: ours hides theirs', clash)

    # what saves look for
    gone = [short(p) for p in java.get('D', [])]
    moved = [f'{short(a)} -> {short(b)}' for a, b in java.get('R', [])]
    aliases = show(ref, SPD + 'ShatteredPixelDungeon.java')
    add(decide, 'Classes removed or moved. If a save can hold one, it needs `Bundle.addAlias` or it is lost',
        [p + (' (Shattered adds an alias)' if ' -> ' in p and os.path.basename(p.split(' -> ')[0])[:-5] in aliases else '')
         for p in gone + moved])
    add(know, 'Shattered converts older saves here: try a run of ours from before',
        [f'{short(p)}: `{l.strip()}`' for p, l in lines if CONVERSION.search(l)])
    codes = [int(m.group(1)) for m in (VERSION.search(show(r, 'build.gradle')) for r in (base, ref)) if m]
    if len(codes) == 2:
        mine = VERSION.search(open(os.path.join(ROOT, 'build.gradle'), encoding='utf-8').read())
        if mine and codes[1] < int(mine.group(1)):
            add(decide, 'Its version number is lower than ours, and ours may never go down', [f'{codes[1]} < {mine.group(1)}'])
        else:
            add(know, 'Version number', [f'{codes[0]} -> {codes[1]}'])

    # what merges without a conflict and is wrong for us
    add(decide, 'Shattered uses a floor branch from 2 up, which are our zones and regions',
        [f'{short(p)}: `{l.strip()}`' for p, l in lines if BRANCH.search(re.sub(r'//.*', '', l))])
    rules = wordings()
    add(decide, 'New lines that need our wording. git may merge them as they are: check with `--after`',
        [f'{short(p)}: `{l.strip()}`' for p, l in lines if p.startswith(SPD) and needs_wording(l, rules)])

    # what our layer sends to ours by itself (tools/fork/redirects.txt), and what it can't any more
    redirected, broken = redirects.release(ref, base)
    add(decide, 'Lines we send to ours that Shattered changes or removes. The build stops until each rule of tools/fork/redirects.txt '
                'is written again for the new line (or removed, if the call is gone)',
        [f'{r.where}: `{r.old}` -> `{r.new}` (redirects.txt line {r.line})' for r in broken])
    add(know, "New lines of Shattered that the build sends to ours (tools/fork/redirects.txt). Read each once: where Shattered's own "
              "call is the right one, add an exception under its rule",
        [f'{f}:{n}: `{a}` -> `{b}`' for f, n, a, b, r in redirected])

    # what is new
    old, new = (loot_lists(show(r, SPD + 'items/Generator.java')) for r in (base, ref))
    add(know, 'New loot. Saved games are safe (NewReleaseTest); look at its chance beside ours',
        [f'{cat}: ' + ', '.join(f'`{i}`' for i in items if i not in old.get(cat, []))
         for cat, items in new.items() if set(items) - set(old.get(cat, []))])
    groups = {}
    for p in java.get('A', []):
        folder, _, name = short(p).rpartition('/')
        groups.setdefault(folder, []).append(name[:-5])
    add(know, 'New files', [f'{folder}: {", ".join(sorted(names))}' for folder, names in sorted(groups.items())])
    hooked = set(git('grep', '-lE', '//fork|fork\\.', '--', *JAVA, check=False).splitlines())
    touched = set(java.get('M', [])) & hooked
    add(know, 'Files changed by both: read their diff even where git found no conflict', [', '.join(short(p) for p in sorted(touched))] if touched else [])
    return decide, know


def written(ref, base, decide, know):
    out = [f'# Shattered {base} -> {ref}', '']
    out += ['## To settle before merging', ''] if decide else ['Nothing to settle before merging.', '']
    for part, box in ((decide, '- [ ] '), (None, ''), (know, '- ')):
        if part is None:
            out += ['## To know', '']
            continue
        for title, lines in part:
            out += [f'### {title}', ''] + [box + l for l in lines] + ['']
    return '\n'.join(out)


def after():
    """Shattered's lines that the last merge brought and that still lack our wording"""
    if git('rev-parse', '-q', '--verify', 'MERGE_HEAD', check=False):  # conflicts being settled
        before = 'HEAD'
    else:
        merge = git('log', '-1', '--merges', '--format=%H', '--grep=^Merge upstream Shattered').strip()
        if not merge:
            sys.exit('No merge of a Shattered release found.')
        before = merge + '^1'
    rules, left = wordings(), []
    for p, l in added_lines(git('diff', '-U0', before, '--', *JAVA)):
        if p.startswith(SPD) and needs_wording(l, rules):
            left.append(f'  {short(p)}: {l.strip()}\n    ours: {needs_wording(l, rules)}')
    print('\n'.join(['Lines still in Shattered\'s words. Change them, or leave them if that is right there:'] + left)
          if left else 'Every new line has our wording.')
    layer, _ = redirects.run_tree()
    problems = layer.problems()
    print(f'The build sends {len(layer.lines)} lines of Shattered\'s code to ours (tools/fork/redirects.txt).'
          + ('' if not problems else ' These rules need a look first:\n' + '\n'.join(problems)))


def main():
    args = [a for a in sys.argv[1:]]
    if args == ['--after']:
        return after()
    if not args or len(args) > 2 or args[0].startswith('-'):
        sys.exit(__doc__)
    ref, base = args[0], args[1] if len(args) == 2 else spd_footprint.read_list()[0]
    for tag in (base, ref):
        spd_footprint.ensure_tag(tag)
    text = written(ref, base, *report(ref, base))
    os.makedirs(os.path.dirname(REPORT), exist_ok=True)
    with open(REPORT, 'w', encoding='utf-8') as f:
        f.write(text)
    print(text)


if __name__ == '__main__':
    main()
