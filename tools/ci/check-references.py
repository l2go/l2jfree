#!/usr/bin/env python3
"""Checks that the reference files of the tests are not rewritten to make a change pass.

Two rules, both over the history of the branch (the job fetches all of it):

1. A directory that holds a SOURCE file is frozen from the commit that added it: no file in it may be modified,
   deleted or renamed afterwards. New files may be added. A recorded case that proves to depend on the clock may be
   deleted if the directory's RETRACTED file names it with the reason.
2. The ledger of the modernization (ledger/ledger.json) only goes down. For every version of it in the history of the
   branch since the merge base with the main branch, no value (the total of a metric, or the value of one class) is
   above the one of the version before it, or above the one of ledger/origin.json. Classes that moved are matched
   through ledger/renames.tsv (old name, a tab, new name), which a move or a rename must extend. origin.json itself
   is frozen like the directories of rule 1.

Usage: check-references.py [BASE_REF]   (default origin/main)
"""
import json
import subprocess
import sys

RESOURCE_ROOTS = ('engine/java/game/src/test/resources', 'engine/java/platform/src/test/resources')


SOURCE_ROOTS = ['engine/java/' + module + '/src/main/java' for module in
                ('commons', 'contract', 'game', 'login', 'network', 'platform', 'scripting')]


def git(*args, check=True):
    result = subprocess.run(['git', *args], capture_output=True, text=True)
    if check and result.returncode != 0:
        sys.exit(f'git {" ".join(args)} failed: {result.stderr.strip()}')
    return result.stdout


def frozen_directories():
    names = git('ls-files', '--', *RESOURCE_ROOTS).splitlines()
    return sorted({name.rsplit('/', 1)[0] for name in names if name.endswith('/SOURCE')})


def added_in(path):
    commits = git('log', '--diff-filter=A', '--format=%H', '--', path).split()
    return commits[-1] if commits else None


def check_frozen(errors):
    for directory in frozen_directories():
        start = added_in(directory + '/SOURCE')
        if start is None:
            continue
        changed = git('diff', '--diff-filter=MDR', '--name-only', f'{start}..HEAD', '--', directory).split()
        retracted = retractions(directory)
        for name in changed:
            if name in retracted and not exists_at_head(name):
                continue
            errors.append(f'{name} is a reference file frozen by {directory}/SOURCE and was changed after {start[:9]}')


def retractions(directory):
    """Files a reference directory gave up, listed in RETRACTED (path, a tab, the reason): a recorded case that turned
    out to depend on the clock. Only a deletion is excused, and only for a file that is named with its reason."""
    text = git('show', f'HEAD:{directory}/RETRACTED', check=False)
    names = set()
    for line in text.splitlines():
        parts = line.split('\t')
        if line.strip() and not line.startswith('#') and len(parts) >= 2 and parts[1].strip():
            names.add(parts[0])
    return names


def exists_at_head(path):
    return bool(git('ls-files', '--', path).strip())


def load(path, revision):
    text = git('show', f'{revision}:{path}', check=False)
    return json.loads(text) if text.strip() else None


def renames(revision):
    out = {}
    for root in RESOURCE_ROOTS:
        text = git('show', f'{revision}:{root}/ledger/renames.tsv', check=False)
        for line in text.splitlines():
            if line.strip() and not line.startswith('#'):
                old, new = line.split('\t')[:2]
                out[old] = new
    return out


def mapped(version, rename):
    result = {}
    for metric, body in version.get('metrics', {}).items():
        classes = {}
        for name, value in body.get('classes', {}).items():
            while name in rename and rename[name] != name:
                name = rename[name]
            classes[name] = classes.get(name, 0) + value
        result[metric] = {'total': body.get('total', 0), 'classes': classes}
    return result


def holds(revision, name):
    path = name.split('$')[0].replace('.', '/') + '.java'
    for root in SOURCE_ROOTS:
        if 'class SingletonHolder' in git('show', f'{revision}:{root}/{path}', check=False):
            return True
    return False


def opened(version, origin, revision, rename):
    """The classes of worldDoors that had a holder class when the ledger began and have none at this revision."""
    doors = mapped(version, rename).get('metrics' if False else 'worldDoors', {}).get('classes', {})
    return {name for name in doors if holds(origin, name) and not holds(revision, name)}


def without(body, names):
    classes = {name: value for name, value in body['classes'].items() if name not in names}
    return {'total': body['total'] - sum(body['classes'].values()) + sum(classes.values()), 'classes': classes}


def worse(before, after, rename, replaced):
    problems = []
    before = mapped(before, rename)
    after = mapped(after, rename)
    for versions in (before, after):
        if 'worldDoors' in versions:
            versions['worldDoors'] = without(versions['worldDoors'], replaced)
    for metric, body in after.items():
        old = before.get(metric)
        if old is None:
            problems.append(f'{metric}: a metric that the earlier version does not have')
            continue
        if body['total'] > old['total']:
            problems.append(f'{metric}: total {old["total"]} -> {body["total"]}')
        for name, value in body['classes'].items():
            if value > old['classes'].get(name, 0):
                problems.append(f'{metric}: {name} {old["classes"].get(name, 0)} -> {value}')
    return problems


def check_ledger(errors, base_ref):
    for root in RESOURCE_ROOTS:
        ledger = f'{root}/ledger/ledger.json'
        origin = f'{root}/ledger/origin.json'
        if not git('ls-files', '--', ledger).strip():
            continue
        start = added_in(origin)
        if start is not None:
            for name in git('diff', '--diff-filter=MDR', '--name-only', f'{start}..HEAD', '--', origin).split():
                errors.append(f'{name} is the origin of the ledger and was changed after {start[:9]}')
        base = git('merge-base', base_ref, 'HEAD').strip()
        versions = git('log', '--reverse', '--format=%H', f'{base}..HEAD', '--', ledger).split()
        rename = renames('HEAD')
        origin_version = load(origin, 'HEAD')
        previous = origin_version
        for commit in versions:
            version = load(ledger, commit)
            if version is None:
                continue
            replaced = opened(version, start, commit, rename)
            for reference, label in ((previous, 'the version before'), (origin_version, 'origin.json')):
                if reference is None:
                    continue
                for problem in worse(reference, version, rename, replaced):
                    errors.append(f'ledger.json at {commit[:9]} grows against {label}: {problem}')
            previous = version


def main():
    base_ref = sys.argv[1] if len(sys.argv) > 1 else 'origin/main'
    errors = []
    check_frozen(errors)
    check_ledger(errors, base_ref)
    for error in errors:
        print(f'::error::{error}')
    if errors:
        sys.exit(1)
    print('the reference files are as they were recorded')


main()
