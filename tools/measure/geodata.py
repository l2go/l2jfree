#!/usr/bin/env python3
"""Synthetic geodata for the measurement branch: three regions around the route of the bot, not for git.

Most blocks are flat, one in four is complex, one in sixteen is multilevel with three layers, so that the read has
both kinds of block to walk. Every cell is open to all four sides: the bot must not be stopped by a wall.
Usage: geodata.py OUT_DIR RX_RY [RX_RY ...]
"""
import struct
import sys
from pathlib import Path

GROUND = -3104  # a multiple of 8: the low bits of a cell are the passage


def cell(height, nswe=15):
    return struct.pack('<h', (height << 1) | nswe)


def region():
    out = bytearray()
    for block in range(65536):
        if block % 16 == 0:
            out.append(2)
            for c in range(64):
                out.append(3)
                for layer in (GROUND + 240, GROUND, GROUND - 240):
                    out += cell(layer)
        elif block % 4 == 1:
            out.append(1)
            for c in range(64):
                out += cell(GROUND + 8 * ((block + c) % 3 - 1))
        else:
            out.append(0)
            out += struct.pack('<h', GROUND)
    return bytes(out)


def main():
    out = Path(sys.argv[1]) / 'data' / 'geodata'
    out.mkdir(parents=True, exist_ok=True)
    data = region()
    names = sys.argv[2:]
    for name in names:
        (out / (name + '.l2j')).write_bytes(data)
    (out / 'geo_index.txt').write_text(''.join(name + '\n' for name in names))
    print('wrote', len(names), 'regions of', len(data), 'bytes to', out)


main()
