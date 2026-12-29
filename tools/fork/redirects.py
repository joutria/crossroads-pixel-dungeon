#!/usr/bin/env python3
"""Our layer's "!important": Shattered's calls that must reach our version instead of theirs, wherever Shattered writes them.

Jose (Dec 29 2026): "If they're using a function we have modified so much it's not the same any more, we need to make
sure our layer takes those function calls and redirects them the right way, kind of what !important does in css."

Shattered's files keep Shattered's own words. tools/fork/redirects.txt lists what we send elsewhere (a hero class check
that must count the Rat King, a trinket that may be an ability, the floor number a player sees, a window of ours that
replaces theirs), and the build applies that list to Shattered's code as it compiles it (crossroads/redirects.gradle):
the game that runs has our calls, the files we merge have theirs. So a call that a new Shattered release brings goes to
ours by itself, and a line of theirs that we redirect can't conflict with a line of ours, as there is none.

This file reads the same list the same way, for what Python looks at:
  tools/fork/redirects.py                  check the list against today's code: every rule still finds its line
  tools/fork/redirects.py --list           also every line that is redirected, and how
  tools/fork/redirects.py --show FILE      a Shattered file as it is compiled
  tools/fork/redirects.py --same-as DIR    the build wrote DIR (core/build/redirected/java) exactly as this would
  tools/fork/redirects.py --release REF [BASE]   what a Shattered release brings that the list redirects, or breaks
  tools/fork/redirects.py --history TAG...  the same for each of Shattered's older releases, in a table

What to do when a check fails is in docs/fork/UPDATING.md ("Redirects").
"""
import os
import re
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
RULES = os.path.join(ROOT, 'tools', 'fork', 'redirects.txt')
JAVA = 'core/src/main/java'
SPD = 'com/shatteredpixel/shatteredpixeldungeon/'
TRINKETS = SPD + 'items/trinkets/'


class Rule:
    def __init__(self, kind, where, old, new, why, line):
        self.kind, self.where, self.old, self.new, self.why, self.line = kind, where, old, new, why, line
        self.excepts = []  # (file, text, line number in redirects.txt)
        self.pattern = None

    def name(self):
        return f'redirects.txt:{self.line}'


def java_replacement(text):
    """a Java replacement ($1) as Python writes it (\\1)"""
    return re.sub(r'\$(\d)', r'\\\1', text.replace('\\', '\\\\'))


def read_rules(path=RULES):
    imports, rules, why = [], [], ''
    with open(path, encoding='utf-8') as f:
        for n, raw in enumerate(f, 1):
            line = raw.rstrip('\n')
            if not line.strip():
                why = ''
                continue
            if line.startswith('#'):
                why = (why + ' ' + line[1:].strip()).strip()
                continue
            if line.startswith('import '):
                imports.append(line[len('import '):].strip())
                continue
            if line.startswith('  except '):
                where, sep, text = line[len('  except '):].partition(': ')
                if not sep or not rules or rules[-1].kind != 'everywhere':
                    sys.exit(f'{path}:{n}: "  except FILE: TEXT" goes under an "everywhere:" rule')
                rules[-1].excepts.append((where.strip(), text.strip(), n))
                continue
            head, sep, rest = line.partition(': ')
            old, arrow, new = rest.partition('  =>  ')
            if not sep or not arrow:
                sys.exit(f'{path}:{n}: write "everywhere: PATTERN  =>  OURS" or "in FILE: SHATTERED\'S LINE  =>  OURS", got: {line}')
            if head == 'everywhere':
                rules.append(Rule('everywhere', None, old.strip(), new.strip(), why, n))
            elif head.startswith('in '):
                rules.append(Rule('in', head[3:].strip(), old.strip(), new.strip(), why, n))
            else:
                sys.exit(f'{path}:{n}: a rule starts with "everywhere:" or "in FILE:", got: {line}')
            if '\n' in new:
                sys.exit(f'{path}:{n}: ours must stay one line, so line numbers stay true')
    return imports, rules


def trinket_names(files):
    """{trinket}: the trinkets of Shattered's items/trinkets/, as an alternation"""
    names = sorted(os.path.basename(p)[:-5] for p in files
                   if p.startswith(TRINKETS) and p.endswith('.java') and p.count('/') == TRINKETS.count('/'))
    names = [n for n in names if n not in ('Trinket', 'TrinketCatalyst')]
    return '(?:' + '|'.join(names) + ')'


def compile_rules(rules, files):
    for r in rules:
        if r.kind == 'everywhere':
            r.pattern = re.compile(r.old.replace('{trinket}', trinket_names(files)))
            r.py_new = java_replacement(r.new)


def short(path):
    return path[len(SPD):] if path.startswith(SPD) else path


def code_of(line):
    """a line without its comment at the end: rules never look at comments"""
    out, i, quote = [], 0, None
    while i < len(line):
        c = line[i]
        if quote:
            if c == '\\':
                out.append(line[i:i + 2])
                i += 2
                continue
            if c == quote:
                quote = None
        elif c in '"\'':
            quote = c
        elif line.startswith('//', i):
            break
        out.append(c)
        i += 1
    return ''.join(out)


class Layer:
    """the rules, with what they found"""

    def __init__(self, files, rules_path=RULES):
        self.imports, self.rules = read_rules(rules_path)
        compile_rules(self.rules, files)
        self.found = {id(r): 0 for r in self.rules}
        self.excused = {}
        self.lines = []  # (file, number, before, after, rule)

    def transform(self, path, text):
        """the file as it is compiled. Same number of lines, same columns before each change"""
        rel = short(path)
        out, used = [], set()
        lines = text.split('\n')
        for n, line in enumerate(lines, 1):
            new = line
            stripped = line.strip()
            done = False
            for r in self.rules:
                if r.kind == 'in' and r.where == rel and stripped == r.old:
                    new = line[:len(line) - len(line.lstrip())] + r.new
                    self.found[id(r)] += 1
                    self.lines.append((rel, n, stripped, r.new, r))
                    used.add(r.new)
                    done = True
                    break
            if not done and not stripped.startswith(('//', '*', '/*')):
                code = code_of(line)
                rest = line[len(code):]
                for r in self.rules:
                    if r.kind != 'everywhere' or not r.pattern.search(code):
                        continue
                    if any(w == rel and t in stripped for w, t, _ in r.excepts):
                        for w, t, k in r.excepts:
                            if w == rel and t in stripped:
                                self.excused[k] = self.excused.get(k, 0) + 1
                        continue
                    after = r.pattern.sub(r.py_new, code)
                    if after != code:
                        self.found[id(r)] += 1
                        self.lines.append((rel, n, code.strip(), after.strip(), r))
                        used.add(after)
                        code = after
                new = code + rest
            out.append(new)
        if used:
            needed = [i for i in self.imports if re.search(r'\b' + re.escape(i.rsplit('.', 1)[1]) + r'\b', ' '.join(used))]
            if needed:
                for k, line in enumerate(out):
                    if line.startswith('package '):
                        out[k] = line + ''.join(f' import {i};' for i in needed)
                        break
        return '\n'.join(out)

    def problems(self):
        """what has to be fixed, with how: an empty list when all is well"""
        out = []
        for r in self.rules:
            if r.kind == 'in' and not self.found[id(r)]:
                out.append(f'{r.name()}: Shattered no longer has the line `{r.old}` in {r.where}, which we send to `{r.new}`.\n'
                           f'    Read what Shattered did with it (git log -p -S"{r.old[:40]}" -- core/), then write this rule for its new line, '
                           f'or remove it if the call is gone. Until then the game would run Shattered\'s line there.')
            for where, text, k in r.excepts:
                if not self.excused.get(k):
                    out.append(f'redirects.txt:{k}: nothing in {where} holds `{text}` any more. Remove this exception.')
        return out


def git(*args, check=True):
    r = subprocess.run(['git', '-C', ROOT] + list(args), capture_output=True, text=True)
    if check and r.returncode:
        sys.exit('git ' + ' '.join(args) + ' failed:\n' + r.stderr)
    return r.stdout


def tree_files(ref=None):
    """paths under core/src/main/java/ of every Java file, at REF or in the working tree"""
    if ref:
        return [p[len(JAVA) + 1:] for p in git('ls-tree', '-r', '--name-only', ref, '--', JAVA).split() if p.endswith('.java')]
    out = []
    for d, _, fs in os.walk(os.path.join(ROOT, JAVA)):
        out += [os.path.relpath(os.path.join(d, f), os.path.join(ROOT, JAVA)).replace(os.sep, '/') for f in fs if f.endswith('.java')]
    return sorted(out)


def read(path, ref=None):
    if ref:
        return git('show', f'{ref}:{JAVA}/{path}', check=False)
    with open(os.path.join(ROOT, JAVA, path), encoding='utf-8') as f:
        return f.read()


def run_tree(ref=None, rules_path=RULES):
    files = tree_files(ref)
    layer = Layer(files, rules_path)
    out = {p: layer.transform(p, read(p, ref)) for p in files}
    return layer, out


def check(listing):
    layer, _ = run_tree()
    by_rule = {}
    for f, n, a, b, r in layer.lines:
        by_rule.setdefault(r.line, []).append((f, n, a, b))
    print(f'{len(layer.lines)} lines of Shattered\'s code are redirected to ours by {len(layer.rules)} rules (tools/fork/redirects.txt).')
    if listing:
        for r in layer.rules:
            print(f'\n{r.name()} {r.kind}{" " + r.where if r.where else ""}: {r.why}')
            for f, n, a, b in by_rule.get(r.line, []):
                print(f'  {f}:{n}\n    {a}\n    -> {b}')
    bad = layer.problems()
    if bad:
        print('\n' + '\n'.join(bad))
        sys.exit(1)


def same_as(folder):
    _, out = run_tree()
    wrong = []
    for p, text in out.items():
        path = os.path.join(folder, p)
        if not os.path.exists(path):
            wrong.append(f'{p}: missing')
            continue
        with open(path, encoding='utf-8') as f:
            if f.read() != text:
                wrong.append(f'{p}: different')
    if wrong:
        sys.exit('The build redirects differently from tools/fork/redirects.py. crossroads/redirects.gradle and this file must read\n'
                 'redirects.txt the same way: fix the one that is wrong.\n  ' + '\n  '.join(wrong[:20]))
    print(f'The build redirected the {len(out)} files exactly as redirects.py does.')


def added(base, ref):
    """{path: [(line number in REF, text)]} of the lines REF adds or changes"""
    out, path, n = {}, None, 0
    for l in git('diff', '-U0', base, ref, '--', JAVA).splitlines():
        if l.startswith('+++ '):
            path = l[6 + len(JAVA) + 1:] if l.startswith('+++ b/') else None
        elif l.startswith('@@'):
            n = int(re.search(r'\+(\d+)', l).group(1))
        elif l.startswith('+') and path:
            out.setdefault(path, []).append((n, l[1:]))
            n += 1
    return out


def release(ref, base, rules_path=RULES):
    """what the list does with a Shattered release: new lines it redirects, and rules whose line the release changes"""
    layer = Layer(tree_files(ref), rules_path)
    news = added(base, ref)
    redirected = []
    for path, lines in news.items():
        text = read(path, ref).split('\n')
        before = len(layer.lines)
        layer.transform(path, '\n'.join(text))
        new_numbers = {n for n, _ in lines}
        redirected += [(f, n, a, b, r) for f, n, a, b, r in layer.lines[before:] if n in new_numbers]
    broken = []
    for r in layer.rules:
        if r.kind == 'in':
            had = sum(1 for l in read(SPD + r.where, base).split('\n') if l.strip() == r.old)
            has = sum(1 for l in read(SPD + r.where, ref).split('\n') if l.strip() == r.old)
            if had and not has:
                broken.append(r)
    return redirected, broken


def release_cli(ref, base):
    redirected, broken = release(ref, base)
    print(f'# Redirects: Shattered {base} -> {ref}\n')
    print(f'{len(redirected)} new lines of Shattered call something we redirect. The build sends them to ours by itself: read each')
    print('once, and add an exception to tools/fork/redirects.txt where Shattered\'s own call is the right one.\n')
    for f, n, a, b, r in redirected:
        print(f'- {f}:{n} ({r.name()})\n    `{a}`\n    -> `{b}`')
    print(f'\n{len(broken)} lines that we redirect are changed or gone in this release. The build will stop until each rule is written again:\n')
    for r in broken:
        print(f'- {r.where}: `{r.old}` -> `{r.new}` ({r.name()})')


def history(tags):
    print('| Shattered release | new lines it brought that we redirect | lines we redirect that it changed |')
    print('|---|---|---|')
    for base, ref in zip(tags, tags[1:]):
        redirected, broken = release(ref, base)
        kinds = {}
        for *_, r in redirected:
            k = r.why.split(' (')[0]
            kinds[k] = kinds.get(k, 0) + 1
        print(f'| {base} -> {ref} | {len(redirected)}' + (' (' + '; '.join(f'{v} {k}' for k, v in kinds.items()) + ')' if kinds else '')
              + f' | {len(broken)} |')


def main():
    args = sys.argv[1:]
    if not args or args == ['--list']:
        return check(bool(args))
    if args[0] == '--show' and len(args) == 2:
        path = args[1].replace('\\', '/')
        path = path.split(JAVA + '/', 1)[-1]
        layer = Layer(tree_files())
        return print(layer.transform(path, read(path)))
    if args[0] == '--same-as' and len(args) == 2:
        return same_as(args[1])
    if args[0] == '--release' and len(args) in (2, 3):
        base = args[2] if len(args) == 3 else read_base()
        return release_cli(args[1], base)
    if args[0] == '--history' and len(args) >= 3:
        return history(args[1:])
    sys.exit(__doc__)


def read_base():
    with open(os.path.join(ROOT, 'tools', 'fork', 'spd-footprint.txt'), encoding='utf-8') as f:
        for line in f:
            if line.startswith('base '):
                return line.split()[1]
    sys.exit('No "base" line in tools/fork/spd-footprint.txt')


if __name__ == '__main__':
    main()
