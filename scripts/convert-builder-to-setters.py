#!/usr/bin/env python3
"""Convert Dto.builder().field(x).build() to new Dto().setField(x) in converter files."""
import os
import re

CONVERTER_DIR = "motives-erp-service/src/main/java/com/motiveschina/erp/application/converter"

def convert_builder_block(content):
    """Convert a single builder block. Match Dto.builder()...build() or var x = Dto.builder()..."""
    # Pattern: XxxDto.builder() or XxxDto.XxxInnerDto.builder()
    # .fieldName(value) -> .setFieldName(value)
    # .build() -> remove
    def replacer(m):
        dto_class = m.group(1)  # e.g. MaterialTypeDto or BulkOrderDto.BulkOrderItemDto
        fields = m.group(2)     # the .field(value) ... part
        # Convert .field(value) to .setField(value) - capitalize first letter
        def field_to_setter(fm):
            fname = fm.group(1)
            fval = fm.group(2)
            setter = 'set' + fname[0].upper() + fname[1:]
            return f'.{setter}({fval})'
        fields = re.sub(r'\.(\w+)\(([^)]+)\)', field_to_setter, fields)
        # Remove .build()
        fields = re.sub(r'\.build\(\)\s*$', '', fields)
        return f'new {dto_class}(){fields}'
    # Match return XxxDto.builder() ... .build();
    pattern = r'return\s+([A-Za-z0-9_.]+Dto)\.builder\(\)\s*(.*?)\.build\(\)\s*;'
    content = re.sub(pattern, lambda m: 'return new ' + m.group(1) + '()' + 
        re.sub(r'\.(\w+)\(([^)]+)\)', lambda fm: '.set' + fm.group(1)[0].upper() + fm.group(1)[1:] + '(' + fm.group(2) + ')', m.group(2)) + ';', content, flags=re.DOTALL)
    return content

# Simpler: just do regex replace for the pattern
# return XxxDto.builder(\n) .field1(v1)\n .field2(v2)\n ... .build();
# Problem: the regex is complex due to nested parens in values

# Alternative: line-by-line processing
def process_file(path):
    with open(path, "r", encoding="utf-8") as f:
        lines = f.readlines()
    out = []
    i = 0
    while i < len(lines):
        line = lines[i]
        # Check for "return XxxDto.builder()" or "var x = XxxDto.builder()"
        m = re.search(r'(return\s+|var\s+\w+\s+=\s+)([A-Za-z0-9_.]+Dto)\.builder\(\)', line)
        if m:
            prefix, dto_class = m.group(1), m.group(2)
            # Collect lines until .build()
            block = [line]
            i += 1
            while i < len(lines) and '.build()' not in lines[i]:
                block.append(lines[i])
                i += 1
            if i < len(lines):
                block.append(lines[i])
                i += 1
            full_block = ''.join(block)
            # Convert .field(val) to .setField(val)
            def repl(m):
                f = m.group(1)
                return '.set' + f[0].upper() + f[1:] + '('
            full_block = re.sub(r'\.(\w+)\s*\(', repl, full_block)
            full_block = full_block.replace('.build()', '')
            full_block = full_block.replace(dto_class + '.builder()', 'new ' + dto_class + '()')
            out.append(full_block)
            continue
        out.append(line)
        i += 1
    with open(path, "w", encoding="utf-8") as f:
        f.writelines(out)

# Actually the logic is complex - builder can span lines, and we need to handle
# "var builder = XxxDto.builder()" then "builder.field()" then "return builder.build()"
# Let me just do manual search_replace for the remaining files. I'll get the list and do them.
print("Run manual replacements for complex cases")
