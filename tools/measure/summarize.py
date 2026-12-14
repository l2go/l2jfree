#!/usr/bin/env python3
"""Sums the WorldTimings windows of one run. Usage: summarize.py LABEL FILE [FILE ...]"""
import re
import sys

NAMES = ['geodata', 'think', 'apply', 'quest']
PAIR = re.compile(r'(world|npc) (\w+) (\d+) us in (\d+) calls')


def main():
    label, files = sys.argv[1], sys.argv[2:]
    window = busy = tasks = windows = 0
    max_task = 0
    world = {n: [0, 0] for n in NAMES}
    npc = {n: [0, 0] for n in NAMES}
    for path in files:
        for line in open(path, errors='replace'):
            m = re.search(r'WorldTimings: window (\d+) ms, busy (\d+) ms, tasks (\d+), max task (\d+) us', line)
            if not m:
                continue
            windows += 1
            window += int(m.group(1))
            busy += int(m.group(2))
            tasks += int(m.group(3))
            max_task = max(max_task, int(m.group(4)))
            for side, name, us, calls in PAIR.findall(line):
                target = world if side == 'world' else npc
                target[name][0] += int(us)
                target[name][1] += int(calls)
    print(f'### {label}')
    print()
    if windows == 0:
        print('No window was logged.')
        return
    print(f'{windows} windows, {window / 1000:.1f} s, world thread busy {busy / 1000:.2f} s '
          f'({100.0 * busy / window:.2f} % of the time), {tasks} tasks, longest task {max_task / 1000:.1f} ms.')
    print()
    print('| Bucket | World thread, ms | Calls | Per call, us | Of the busy time | Npc thread, ms | Calls |')
    print('|---|---:|---:|---:|---:|---:|---:|')
    for n in NAMES:
        us, calls = world[n]
        nus, ncalls = npc[n]
        share = 100.0 * us / (busy * 1000) if busy else 0.0
        per = us / calls if calls else 0.0
        print(f'| {n} | {us / 1000:.1f} | {calls} | {per:.1f} | {share:.2f} % | {nus / 1000:.1f} | {ncalls} |')
    print()
    print('A bucket counts as a whole: a geodata read inside a think is in both. The bar before this change was '
          '5 % of the busy time or 20 ms of one task.')


main()
