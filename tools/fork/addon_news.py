#!/usr/bin/env python3
"""Lists what changed in the other versions of Pixel Dungeon since we last looked at them (the "reviewed" line of each
addons/<version>/addon.txt). Changes nothing: their code is never merged, because each one is built on its own old copy of
Shattered. What is worth having is written again as a piece of its addon (docs/fork/LAYERS.md).

  tools/fork/addon_news.py                 all of them
  tools/fork/addon_news.py remixed yapd    only these
  tools/fork/addon_news.py --seen remixed  remember that we have looked at everything up to today
"""
import datetime
import os
import re
import subprocess
import sys

import layers

SHOWN = 30


def git(folder, *args):
    env = dict(os.environ, GIT_TERMINAL_PROMPT='0')
    return subprocess.run(['git', '-C', folder] + list(args), capture_output=True, text=True, env=env)


def news(source, reviewed, since, folder):
    """(their newest commit, the lines of what came after the reviewed one), or (None, why not)"""
    r = git(layers.ROOT, 'ls-remote', source, 'HEAD')
    if r.returncode or not r.stdout:
        return None, [r.stderr.strip() or 'no answer']
    head = r.stdout.split()[0]
    if head == reviewed:
        return head, []
    # only the list of commits, without their files. From some days before, because commits reach a branch late
    os.makedirs(folder, exist_ok=True)
    git(folder, 'init', '-q', '--bare')
    start = (datetime.date.fromisoformat(since) - datetime.timedelta(days=60)).isoformat()
    r = git(folder, 'fetch', '-q', '--filter=tree:0', f'--shallow-since={start}', source, 'HEAD')
    if r.returncode:
        return None, [r.stderr.strip()]
    known = git(folder, 'cat-file', '-e', reviewed + '^{commit}').returncode == 0
    r = git(folder, 'log', '--no-merges', '--format=%cs %h %s', 'FETCH_HEAD', *(['^' + reviewed] if known else [f'--since={since}']))
    return head, r.stdout.splitlines()


def main():
    seen = '--seen' in sys.argv
    names = [a for a in sys.argv[1:] if not a.startswith('--')]
    if seen and not names:
        sys.exit('Say which ones: tools/fork/addon_news.py --seen remixed')
    for wrong in set(names) - set(layers.addon_names()):
        sys.exit(f'There is no addon "{wrong}". There are: ' + ', '.join(layers.addon_names()))
    failed = False
    for name in names or layers.addon_names():
        info = layers.read_addon(name)
        m = re.fullmatch(r'([0-9a-f]{40}) (\d{4}-\d\d-\d\d)', info['reviewed'])
        if not m:
            continue  # nothing to follow
        head, lines = news(info['source'], *m.groups(), os.path.join(layers.ROOT, 'build', 'addon-news', name + '.git'))
        if head is None:
            failed = True
            print(f'{info["name"]}: could not be read. {lines[0]}')
            continue
        print(f'{info["name"]}: ' + (f'{len(lines)} changes since {m.group(2)}, {info["source"]}/compare/{m.group(1)[:10]}...{head[:10]}' if lines else 'nothing new'))
        for line in lines[:SHOWN]:
            print('  ' + line[:150])
        if len(lines) > SHOWN:
            print(f'  ... and {len(lines) - SHOWN} more')
        if seen:
            path = os.path.join(layers.ROOT, 'addons', name, 'addon.txt')
            with open(path, encoding='utf-8') as f:
                text = f.read()
            with open(path, 'w', encoding='utf-8') as f:
                f.write(text.replace(info['reviewed'], f'{head} {datetime.date.today().isoformat()}'))
    sys.exit(1 if failed else 0)


if __name__ == '__main__':
    main()
