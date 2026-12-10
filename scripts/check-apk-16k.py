#!/usr/bin/env python3
"""Require arm64 native libraries in an APK and check their 16 KB alignment."""

import argparse
import struct
import sys
import zipfile
import zlib
from pathlib import Path

PAGE_SIZE = 16 * 1024
PROGRAM_HEADER = struct.Struct("<II6Q")


def elf_errors(data):
    # The Android arm64 ABI uses little-endian ELF64 and EM_AARCH64 (183).
    if (
        len(data) < 64
        or data[:7] != b"\x7fELF\x02\x01\x01"
        or struct.unpack_from("<H", data, 18)[0] != 183
    ):
        raise ValueError("expected a little-endian AArch64 ELF64 file")

    (table_offset,) = struct.unpack_from("<Q", data, 32)
    entry_size, entry_count = struct.unpack_from("<HH", data, 54)
    if (
        table_offset < 64
        or entry_size != PROGRAM_HEADER.size
        or table_offset + entry_count * entry_size > len(data)
    ):
        raise ValueError("invalid ELF program header table")

    found_load = False
    for index in range(entry_count):
        entry_offset = table_offset + index * entry_size
        kind, _, offset, vaddr, _, _, _, alignment = PROGRAM_HEADER.unpack_from(
            data, entry_offset
        )
        if kind != 1:  # PT_LOAD
            continue

        found_load = True
        segment = f"PT_LOAD[{index}]"
        if alignment < PAGE_SIZE or alignment & (alignment - 1):
            yield f"{segment} p_align={alignment:#x}, expected a power of two >= {PAGE_SIZE:#x}"
        delta = offset - vaddr
        for modulus in dict.fromkeys((PAGE_SIZE, alignment)):
            if modulus > 1 and delta % modulus:
                yield (
                    f"{segment} p_offset={offset:#x}, p_vaddr={vaddr:#x} "
                    f"are not congruent modulo {modulus:#x}"
                )

    if not found_load:
        yield "no PT_LOAD segments"


def packaging_error(apk_file, entry, extract_native_libs):
    if entry.compress_type == zipfile.ZIP_DEFLATED:
        if not extract_native_libs:
            return "compressed .so requires Android's extract-native-libs mode"
        return None
    if entry.compress_type != zipfile.ZIP_STORED:
        return f"unsupported APK compression method {entry.compress_type}"

    # Padding is in the local header and can differ from the central directory.
    apk_file.seek(entry.header_offset)
    header = apk_file.read(30)
    if len(header) != 30 or header[:4] != b"PK\x03\x04":
        return "invalid ZIP local file header"
    name_size, extra_size = struct.unpack_from("<HH", header, 26)
    data_offset = entry.header_offset + len(header) + name_size + extra_size
    if data_offset % PAGE_SIZE:
        return f"ZIP data offset {data_offset:#x} is not 16 KB aligned"
    return None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument(
        "--extract-native-libs",
        action="store_true",
        help="allow DEFLATE when the APK is packaged with native library extraction",
    )
    args = parser.parse_args()

    checked = failures = 0
    try:
        with args.apk.open("rb") as apk_file, zipfile.ZipFile(apk_file) as apk:
            for entry in apk.infolist():
                name = entry.filename
                directory, _, filename = name.rpartition("/")
                if directory != "lib/arm64-v8a" or not filename.endswith(".so"):
                    continue
                checked += 1
                prefix = f"{args.apk}:{name}"
                error = packaging_error(apk_file, entry, args.extract_native_libs)
                errors = [error] if error else []
                try:
                    errors.extend(elf_errors(apk.read(entry)))
                except (
                    ValueError, zipfile.BadZipFile, OSError, EOFError, RuntimeError, zlib.error
                ) as exc:
                    errors.append(str(exc))
                for error in errors:
                    print(f"{prefix}: {error}", file=sys.stderr)
                failures += bool(errors)
    except (OSError, zipfile.BadZipFile) as exc:
        print(f"{args.apk}: {exc}", file=sys.stderr)
        return 1

    if not checked:
        print(f"{args.apk}: no arm64 .so files in lib/arm64-v8a/", file=sys.stderr)
        return 1

    print(f"{args.apk}: checked {checked} arm64 .so file(s), {failures} failed")
    return int(failures > 0)


if __name__ == "__main__":
    sys.exit(main())
