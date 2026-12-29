#!/usr/bin/env python3
"""Checks that the layers of the game stay apart (docs/fork/LAYERS.md). Needs Python and git only.

  core/, SPD-classes/    Shattered. Holds no Java file of ours, and never names an addon's class
  addons/<version>/      what comes from each other version. Uses Shattered and crossroads/, but no other addon, unless
                         its addon.txt says "needs"; the rest goes through fork/AddonLinks
  crossroads/            ours: uses everything, and decides what goes in and in which order

  tools/fork/layers.py          check (what the checks workflow runs)
  tools/fork/layers.py --list   also show who uses whom
"""
import collections
import os
import re
import sys

import spd_footprint

ROOT = spd_footprint.ROOT
FIELDS = ('name', 'by', 'source', 'license', 'reviewed', 'brings')
FORK = 'com.shatteredpixel.shatteredpixeldungeon.fork.'
COMMENTS = re.compile(r'/\*.*?\*/|//[^\n]*', re.S)
NAMED = re.compile(re.escape(FORK) + r'((?:[a-z]\w*\.)*[A-Z]\w*)')
WILDCARD = re.compile(r'import (?:static )?' + re.escape(FORK) + r'([\w.]*?)\.?\*;')


def read_addon(name):
    """addon.txt: a word, spaces and its value on each line"""
    info = {}
    with open(os.path.join(ROOT, 'addons', name, 'addon.txt'), encoding='utf-8') as f:
        for line in f:
            if line.strip() and not line.startswith('#'):
                key, _, value = line.strip().partition(' ')
                info[key] = value.strip()
    return info


def addon_names():
    return sorted(d for d in os.listdir(os.path.join(ROOT, 'addons')) if os.path.isdir(os.path.join(ROOT, 'addons', d)))


def java_files(*folder):
    top = os.path.join(ROOT, *folder)
    for where, _, files in os.walk(top):
        for f in sorted(files):
            if f.endswith('.java'):
                yield os.path.relpath(os.path.join(where, f), top).replace(os.sep, '/')


def used(text, package, classes, by_package):
    """our classes that a file names: in full or imported, with a wildcard, or as neighbours in its package"""
    text = COMMENTS.sub('', text)
    found = {n for n in NAMED.findall(text) if n in classes}
    near = [p for p in WILDCARD.findall(text)] + ([package] if package is not None else [])
    words = set(re.findall(r'\b[A-Z]\w*', text)) if near else ()
    for p in near:
        found |= {c for c in by_package[p] if c.rpartition('.')[2] in words}
    return found


def main():
    problems = []
    addons = {}
    for name in addon_names():
        try:
            addons[name] = read_addon(name)
        except FileNotFoundError:
            problems.append(f'addons/{name} has no addon.txt')
            continue
        for field in FIELDS:
            if not addons[name].get(field):
                problems.append(f'addons/{name}/addon.txt has no "{field}"')
    needs = {a: set(info.get('needs', '').split()) for a, info in addons.items()}
    for a in needs:
        for b in sorted(needs[a] - set(addons)):
            problems.append(f'addons/{a}/addon.txt needs "{b}", which is not an addon')

    # which layer each of our classes belongs to
    layer, paths, by_package = {}, {}, collections.defaultdict(list)
    prefix = FORK.replace('.', '/')
    for name, folder in [('crossroads', ('crossroads', 'java'))] + [(a, ('addons', a, 'java')) for a in addons]:
        for path in java_files(*folder):
            if not path.startswith(prefix):
                problems.append(f'{"/".join(folder)}/{path}: our classes go in the package {FORK[:-1]}')
                continue
            cls = path[len(prefix):-5].replace('/', '.')
            if cls in layer:
                problems.append(f'{cls} is in two layers: {layer[cls]} and {name}')
            layer[cls], paths[cls] = name, '/'.join(folder + (path,))
            by_package[cls.rpartition('.')[0]].append(cls)

    # addons only use the addons they say they need
    count = collections.Counter()
    for cls, name in sorted(layer.items()):
        with open(os.path.join(ROOT, paths[cls]), encoding='utf-8') as f:
            for other in sorted(used(f.read(), cls.rpartition('.')[0], layer, by_package)):
                if layer[other] == name:
                    continue
                count[name, layer[other]] += 1
                if name != 'crossroads' and layer[other] != 'crossroads' and layer[other] not in needs[name]:
                    problems.append(f'{paths[cls]} uses {other}, of the addon {layer[other]}')
    for a in sorted(needs):
        for b in sorted(needs[a] & set(addons)):
            if not count[a, b]:
                problems.append(f'addons/{a}/addon.txt says it needs {b}, but nothing of it is used')
    waiting, order = dict(needs), []
    while waiting:
        free = [a for a in sorted(waiting) if not waiting[a] & set(waiting)]
        if not free:
            problems.append('these addons need each other in a circle: ' + ', '.join(sorted(waiting)))
            break
        order += free
        for a in free:
            del waiting[a]

    # Shattered's folders hold Shattered's files, and know our hooks but no addon
    base = spd_footprint.read_list()[0]
    spd_footprint.ensure_tag(base)
    theirs = set(spd_footprint.git('ls-tree', '-r', '--name-only', base, 'core', 'SPD-classes').stdout.splitlines())
    for folder in ('core/src/main/java', 'SPD-classes/src/main/java'):
        for path in java_files(folder):
            if f'{folder}/{path}' not in theirs:
                problems.append(f'{folder}/{path} is not in Shattered {base}: it goes in crossroads/ or addons/')
                continue
            with open(os.path.join(ROOT, folder, path), encoding='utf-8') as f:
                for other in sorted(used(f.read(), None, layer, by_package)):
                    if layer[other] != 'crossroads':
                        problems.append(f'{folder}/{path} uses {other}, of the addon {layer[other]}: call it from fork/ForkHooks')

    sizes = collections.Counter(layer.values())
    print(f'{len(addons)} addons with {sum(sizes[a] for a in addons)} classes, and {sizes["crossroads"]} of our own, on top of Shattered {base}.')
    if '--list' in sys.argv:
        for a in order:
            print(f'  {a:14} {sizes[a]:4} classes' + (f', needs {", ".join(sorted(needs[a]))}' if needs[a] else ''))
        for (a, b), n in sorted(count.items()):
            print(f'  {a} -> {b}: {n}')
    if problems:
        print('\nThe layers are mixed (docs/fork/LAYERS.md):')
        for p in problems:
            print('  ' + p)
        sys.exit(1)


if __name__ == '__main__':
    main()
