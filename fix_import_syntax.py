#!/usr/bin/env python3
"""
修复导入语句：移除末尾的分号并改为命名导入
"""

import re
from pathlib import Path

SRC_DIR = "/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src"

# 需要处理的文件扩展名
TARGET_EXTENSIONS = {'.ts', '.vue'}


def find_all_files() -> list[Path]:
    """查找所有文件"""
    all_files = []
    for ext in TARGET_EXTENSIONS:
        all_files.extend(Path(SRC_DIR).rglob(f'*{ext}'))
    return all_files


def fix_imports(file_path: Path) -> bool:
    """
    修复导入语句中的语法错误
    返回是否进行了修改
    """
    content = file_path.read_text(encoding='utf-8')
    original_content = content
    
    # 模式1: import type XxxDto from ".../dto/XxxDto.ts";
    # 匹配任何以Dto结尾的文件名（在.ts之前）
    pattern1 = r'import type (\w+Dto) from (["\'][^"\']*Dto[^"\']*["\']);'
    
    def fix_import(match):
        var_name = match.group(1)
        path = match.group(2)
        # 移除路径末尾的.ts
        path = path.replace('.ts"', '"').replace(".ts'", "'")
        return f'import type {{ {var_name} }} from {path}'
    
    content = re.sub(pattern1, fix_import, content)
    
    # 模式2: import type XxxQuery from ".../query/XxxQuery.ts";
    pattern2 = r'import type (\w+Query) from (["\'][^"\']*Query[^"\']*["\']);'
    
    content = re.sub(pattern2, fix_import, content)
    
    # 模式3: import type XxxVo from ".../vo/XxxVo.ts";
    pattern3 = r'import type (\w+Vo) from (["\'][^"\']*Vo[^"\']*["\']);'
    
    content = re.sub(pattern3, fix_import, content)
    
    # 模式4: import type XxxCommand from ".../command/XxxCommand.ts";
    pattern4 = r'import type (\w+Command) from (["\'][^"\']*Command[^"\']*["\']);'
    
    content = re.sub(pattern4, fix_import, content)
    
    if content != original_content:
        file_path.write_text(content, encoding='utf-8')
        print(f"✓ 修复文件: {file_path.relative_to(SRC_DIR)}")
        return True
    return False


def main():
    print("=" * 60)
    print("修复导入语句中的语法错误")
    print("=" * 60)
    
    all_files = find_all_files()
    print(f"找到 {len(all_files)} 个文件")
    
    modified_count = 0
    for file_path in all_files:
        if fix_imports(file_path):
            modified_count += 1
    
    print(f"修复了 {modified_count} 个文件")
    print("=" * 60)


if __name__ == "__main__":
    main()
