#!/usr/bin/env python3
"""Remove @Builder, @NoArgsConstructor, @AllArgsConstructor from DTO files."""
import os
import re

DTO_DIR = "motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto"

def process_file(path):
    with open(path, "r", encoding="utf-8") as f:
        content = f.read()
    original = content
    # Remove annotation lines
    for ann in ["@Builder", "@NoArgsConstructor", "@AllArgsConstructor", "@Builder.Default"]:
        content = re.sub(rf"^\s*{re.escape(ann)}\s*\n", "", content, flags=re.MULTILINE)
    # Remove imports
    for imp in ["import lombok.Builder;", "import lombok.NoArgsConstructor;", "import lombok.AllArgsConstructor;"]:
        content = content.replace(imp + "\n", "")
        content = content.replace(imp, "")
    # Clean up multiple consecutive blank lines (max 2)
    content = re.sub(r"\n{3,}", "\n\n", content)
    if content != original:
        with open(path, "w", encoding="utf-8") as f:
            f.write(content)
        return True
    return False

count = 0
for name in os.listdir(DTO_DIR):
    if name.endswith(".java"):
        path = os.path.join(DTO_DIR, name)
        if process_file(path):
            count += 1
            print(path)
print(f"Modified {count} files")
