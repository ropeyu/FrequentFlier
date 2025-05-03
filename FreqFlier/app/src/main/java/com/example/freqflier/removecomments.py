#!/usr/bin/env python3
"""
remove_java_comments.py

Removes all // comments from .java files in the current directory,
but leaves any // sequences inside string or character literals intact.
Backs up each original file with a .bak extension.
"""

import glob
import os

def strip_line_comments(line: str) -> str:
    """
    Walk through the line character by character.
    When not inside a string/char literal, if we see '//', stop there.
    """
    result = []
    i = 0
    in_str = False       # currently inside a double-quoted string
    in_char = False      # currently inside a single-quoted literal
    escape = False       # previous char was backslash

    while i < len(line):
        ch = line[i]

        if escape:
            # if previous was backslash, just output this char
            result.append(ch)
            escape = False

        elif ch == '\\':
            # start escape in string/char
            result.append(ch)
            escape = True

        elif in_str:
            result.append(ch)
            if ch == '"':
                in_str = False

        elif in_char:
            result.append(ch)
            if ch == "'":
                in_char = False

        else:
            # not in any literal
            if ch == '"':
                in_str = True
                result.append(ch)
            elif ch == "'":
                in_char = True
                result.append(ch)
            elif ch == '/' and i + 1 < len(line) and line[i+1] == '/':
                # start of // comment outside literals: break
                break
            else:
                result.append(ch)

        i += 1

    return ''.join(result)

def process_file(path: str):
    backup = path + '.bak'
    if not os.path.exists(backup):
        os.rename(path, backup)

    with open(backup, 'r', encoding='utf-8') as src, \
         open(path, 'w', encoding='utf-8') as dst:
        for line in src:
            cleaned = strip_line_comments(line)
            dst.write(cleaned)

def main():
    for java_file in glob.glob("*.java"):
        print(f"Processing {java_file}…")
        process_file(java_file)
    print("Done. Original files saved with .bak extensions.")

if __name__ == "__main__":
    main()
