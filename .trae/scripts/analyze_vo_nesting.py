#!/usr/bin/env python3
import os
import re
from pathlib import Path
from collections import defaultdict

def analyze_vo_file(file_path):
    """分析单个VO文件，找出嵌套的其他VO"""
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 提取VO类名
    class_name_match = re.search(r'public\s+class\s+(\w+Vo)\s+', content)
    if not class_name_match:
        return None
    
    class_name = class_name_match.group(1)
    
    # 找出所有字段声明（包括private、protected、public）
    # 匹配模式：private Type fieldName;
    field_pattern = r'(?:private|protected|public)\s+(\w+(?:<[^>]+>)?)\s+(\w+)\s*[;=]'
    fields = re.findall(field_pattern, content)
    
    # 找出嵌套的VO字段
    nested_vos = []
    for field_type, field_name in fields:
        # 检查是否是Vo类型（排除基本类型、包装类、String、集合等）
        if field_type.endswith('Vo') and not field_type.startswith(('List', 'Set', 'Map', 'Collection')):
            # 排除自身引用
            if field_type != class_name:
                nested_vos.append({
                    'type': field_type,
                    'name': field_name
                })
    
    return {
        'class_name': class_name,
        'file_path': file_path,
        'nested_vos': nested_vos,
        'nested_count': len(nested_vos)
    }

def main():
    vo_dir = '/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/model/vo'
    
    # 收集所有VO文件
    vo_files = []
    for file in os.listdir(vo_dir):
        if file.endswith('Vo.java'):
            vo_files.append(os.path.join(vo_dir, file))
    
    print(f"找到 {len(vo_files)} 个VO文件")
    
    # 分析所有VO
    results = []
    for file_path in vo_files:
        result = analyze_vo_file(file_path)
        if result and result['nested_count'] > 0:
            results.append(result)
    
    # 按嵌套数量排序
    results.sort(key=lambda x: x['nested_count'], reverse=True)
    
    # 输出统计结果
    print(f"\n发现 {len(results)} 个VO存在嵌套违规：\n")
    
    for i, result in enumerate(results, 1):
        print(f"{i}. {result['class_name']} ({result['nested_count']}个嵌套)")
        for nested in result['nested_vos']:
            print(f"   - {nested['type']} {nested['name']}")
    
    # 生成统计报告
    print(f"\n" + "="*60)
    print("统计汇总：")
    print(f"总VO数：{len(vo_files)}")
    print(f"违规VO数：{len(results)}")
    print(f"违规率：{len(results)/len(vo_files)*100:.1f}%")
    
    # 按严重程度分组
    severe = [r for r in results if r['nested_count'] >= 3]
    medium = [r for r in results if r['nested_count'] == 2]
    light = [r for r in results if r['nested_count'] == 1]
    
    print(f"\n严重程度分布：")
    print(f"  重度违规（≥3个）：{len(severe)}个")
    print(f"  中度违规（2个）：{len(medium)}个")
    print(f"  轻度违规（1个）：{len(light)}个")
    
    # 统计嵌套关系
    nested_relations = defaultdict(int)
    for result in results:
        for nested in result['nested_vos']:
            nested_relations[nested['type']] += 1
    
    print(f"\n被嵌套最多的VO：")
    for vo_type, count in sorted(nested_relations.items(), key=lambda x: x[1], reverse=True)[:10]:
        print(f"  {vo_type}: 被嵌套{count}次")

if __name__ == '__main__':
    main()
