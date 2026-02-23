#!/usr/bin/env python3
"""
批量重构脚本：将command/query/vo文件的default导出改为命名导出
"""

import os
import re
from pathlib import Path
from typing import List, Tuple, Set

# 配置
TARGET_DIRS = [
    "/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/command",
    "/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/query",
    "/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/vo",
]
SRC_DIR = "/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src"

# 需要处理的文件扩展名
TARGET_EXTENSIONS = {'.ts', '.vue'}


def find_target_files() -> List[Path]:
    """查找所有目标文件"""
    target_files = []
    for dir_path in TARGET_DIRS:
        for file in Path(dir_path).glob('*.ts'):
            target_files.append(file)
    return target_files


def extract_interface_name(file_path: Path) -> str:
    """从文件名提取接口名称"""
    return file_path.stem


def convert_export(file_path: Path) -> bool:
    """
    将文件的default导出改为命名导出
    返回是否进行了修改
    """
    content = file_path.read_text(encoding='utf-8')
    
    # 检查是否已经是命名导出
    if 'export interface' in content and 'export default interface' not in content and 'export default {' not in content:
        return False
    
    # 提取接口名称
    interface_name = extract_interface_name(file_path)
    
    # 替换 export default interface 为 export interface
    old_pattern = rf'export default interface {interface_name}'
    new_pattern = f'export interface {interface_name}'
    
    new_content = re.sub(old_pattern, new_pattern, content)
    
    if new_content != content:
        file_path.write_text(new_content, encoding='utf-8')
        print(f"✓ 修改文件导出: {file_path.relative_to(SRC_DIR)}")
        return True
    return False


def convert_internal_imports(file_path: Path) -> bool:
    """
    将文件内部的default导入改为命名导入
    返回是否进行了修改
    """
    content = file_path.read_text(encoding='utf-8')
    original_content = content
    
    # 模式1: import type XxxDto from ".../dto/XxxDto" (DTO导入)
    pattern1 = r'import type (\w+Dto) from (["\'].*dto.*Dto["\'])'
    
    def replace_single_import(match):
        var_name = match.group(1)
        path = match.group(2)
        return f'import type {{ {var_name} }} from {path}'
    
    content = re.sub(pattern1, replace_single_import, content)
    
    # 模式2: import type XxxVo from ".../vo/XxxVo" (VO导入)
    pattern2 = r'import type (\w+Vo) from (["\'].*vo.*Vo["\'])'
    
    content = re.sub(pattern2, replace_single_import, content)
    
    # 模式3: import type XxxQuery from ".../query/XxxQuery" (Query导入)
    pattern3 = r'import type (\w+Query) from (["\'].*query.*Query["\'])'
    
    content = re.sub(pattern3, replace_single_import, content)
    
    # 模式4: import type XxxCommand from ".../command/XxxCommand" (Command导入)
    pattern4 = r'import type (\w+Command) from (["\'].*command.*Command["\'])'
    
    content = re.sub(pattern4, replace_single_import, content)
    
    if content != original_content:
        file_path.write_text(content, encoding='utf-8')
        print(f"✓ 修改文件内部导入: {file_path.relative_to(SRC_DIR)}")
        return True
    return False


def find_all_import_files() -> List[Path]:
    """查找所有可能引用这些文件的文件"""
    import_files = []
    for ext in TARGET_EXTENSIONS:
        import_files.extend(Path(SRC_DIR).rglob(f'*{ext}'))
    return import_files


def convert_imports(file_path: Path) -> bool:
    """
    将文件中的default导入改为命名导入
    返回是否进行了修改
    """
    content = file_path.read_text(encoding='utf-8')
    original_content = content
    
    # 模式1: import type XxxDto from ".../dto/XxxDto"
    pattern1 = r'import type (\w+Dto) from (["\'].*dto.*Dto["\'])'
    
    def replace_single_import(match):
        var_name = match.group(1)
        path = match.group(2)
        return f'import type {{ {var_name} }} from {path}'
    
    content = re.sub(pattern1, replace_single_import, content)
    
    # 模式2: import type XxxVo from ".../vo/XxxVo"
    pattern2 = r'import type (\w+Vo) from (["\'].*vo.*Vo["\'])'
    
    content = re.sub(pattern2, replace_single_import, content)
    
    # 模式3: import type XxxQuery from ".../query/XxxQuery"
    pattern3 = r'import type (\w+Query) from (["\'].*query.*Query["\'])'
    
    content = re.sub(pattern3, replace_single_import, content)
    
    # 模式4: import type XxxCommand from ".../command/XxxCommand"
    pattern4 = r'import type (\w+Command) from (["\'].*command.*Command["\'])'
    
    content = re.sub(pattern4, replace_single_import, content)
    
    # 模式5: import XxxCommand from ".../command/XxxCommand" (不带type关键字)
    pattern5 = r'import (\w+Command) from (["\'].*command.*Command["\'])'
    
    def replace_single_import_no_type(match):
        var_name = match.group(1)
        path = match.group(2)
        return f'import {{ {var_name} }} from {path}'
    
    content = re.sub(pattern5, replace_single_import_no_type, content)
    
    if content != original_content:
        file_path.write_text(content, encoding='utf-8')
        print(f"✓ 修改引用文件: {file_path.relative_to(SRC_DIR)}")
        return True
    return False


def main():
    print("=" * 60)
    print("开始重构command/query/vo文件：将default导出改为命名导出")
    print("=" * 60)
    
    # 第一步：修改文件的导出
    print("\n步骤1：修改文件的导出...")
    target_files = find_target_files()
    print(f"找到 {len(target_files)} 个目标文件")
    
    modified_export_count = 0
    for target_file in target_files:
        if convert_export(target_file):
            modified_export_count += 1
    
    print(f"修改了 {modified_export_count} 个文件的导出")
    
    # 第二步：修改文件内部的导入（多次运行直到没有修改）
    print("\n步骤2：修改文件内部的导入...")
    modified_internal_import_count = 0
    max_iterations = 5
    for iteration in range(max_iterations):
        iteration_modified = 0
        for target_file in target_files:
            if convert_internal_imports(target_file):
                iteration_modified += 1
        modified_internal_import_count += iteration_modified
        if iteration_modified == 0:
            break
    
    print(f"修改了 {modified_internal_import_count} 个文件的内部导入")
    
    # 第三步：修改引用文件
    print("\n步骤3：修改引用文件...")
    import_files = find_all_import_files()
    print(f"找到 {len(import_files)} 个可能引用这些文件的文件")
    
    modified_import_count = 0
    for import_file in import_files:
        if convert_imports(import_file):
            modified_import_count += 1
    
    print(f"修改了 {modified_import_count} 个引用文件")
    
    print("\n" + "=" * 60)
    print("重构完成！")
    print(f"总计修改: {modified_export_count} 个文件导出 + {modified_internal_import_count} 个文件内部导入 + {modified_import_count} 个引用文件")
    print("=" * 60)


if __name__ == "__main__":
    main()
