#!/usr/bin/env python3
import os
import re
import csv
from pathlib import Path
from typing import Dict, List

def count_dependencies(content: str) -> int:
    """统计依赖数量，支持多种注入方式"""
    count = 0
    
    # 1. 构造器注入（@RequiredArgsConstructor + private final）
    if '@RequiredArgsConstructor' in content:
        # 匹配 private final Type fieldName; 格式
        private_final_pattern = r'private\s+final\s+\w+(?:<[^>]+>)?\s+\w+\s*;'
        count += len(re.findall(private_final_pattern, content))
    
    # 2. 字段注入（@Autowired / @Resource）
    field_injection_pattern = r'@(?:Autowired|Resource)\s*(?:private\s+)?(?:final\s+)?\w+(?:<[^>]+>)?\s+\w+\s*;'
    count += len(re.findall(field_injection_pattern, content))
    
    # 3. Setter注入（方法上的@Autowired）
    setter_injection_pattern = r'@Autowired\s+public\s+void\s+set\w+\s*\('
    count += len(re.findall(setter_injection_pattern, content))
    
    return count

def count_code_lines(content: str) -> int:
    """统计代码行数（排除空行和注释）"""
    lines = content.split('\n')
    code_lines = 0
    in_block_comment = False
    
    for line in lines:
        stripped = line.strip()
        
        # 跳过空行
        if not stripped:
            continue
        
        # 处理块注释
        if '/*' in stripped:
            in_block_comment = True
        if '*/' in stripped:
            in_block_comment = False
            continue
        if in_block_comment:
            continue
        
        # 跳过单行注释
        if stripped.startswith('//') or stripped.startswith('*'):
            continue
        
        code_lines += 1
    
    return code_lines

def count_public_methods(content: str) -> int:
    """统计公共方法数量（排除getter/setter）"""
    # 匹配 public ReturnType methodName(
    pattern = r'public\s+(?!class|interface|enum)\w+(?:<[^>]+>)?\s+(\w+)\s*\('
    matches = re.findall(pattern, content)
    
    # 排除getter/setter/is方法
    excluded = {'get', 'set', 'is'}
    count = sum(1 for method_name in matches 
                if not any(method_name.startswith(prefix) for prefix in excluded))
    
    return count

def count_all_methods(content: str) -> int:
    """统计所有方法数量（包括私有方法，排除getter/setter）"""
    # 匹配 public/private/protected ReturnType methodName(
    pattern = r'(?:public|private|protected)\s+(?!class|interface|enum)\w+(?:<[^>]+>)?\s+(\w+)\s*\('
    matches = re.findall(pattern, content)
    
    # 排除getter/setter/is方法
    excluded = {'get', 'set', 'is'}
    count = sum(1 for method_name in matches 
                if not any(method_name.startswith(prefix) for prefix in excluded))
    
    return count

def calculate_cyclomatic_complexity(content: str) -> int:
    """计算圈复杂度"""
    complexity = 1  # 基础复杂度
    
    # 统计决策点
    patterns = [
        r'\bif\s*\(',           # if语句
        r'\bfor\s*\(',          # for循环
        r'\bwhile\s*\(',        # while循环
        r'\bswitch\s*\(',       # switch语句
        r'\bcase\s+',           # case分支
        r'\bcatch\s*\(',        # catch块
        r'\?\s*[^:]+\s*:',      # 三元运算符
        r'&&\s*',               # 逻辑与
        r'\|\|\s*',             # 逻辑或
    ]
    
    for pattern in patterns:
        complexity += len(re.findall(pattern, content))
    
    return complexity

def analyze_service(file_path: str) -> Dict:
    """分析单个Service文件"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
    except Exception as e:
        print(f"Error reading {file_path}: {e}")
        return None
    
    # 统计各项指标
    total_lines = len(content.split('\n'))
    code_lines = count_code_lines(content)
    public_methods = count_public_methods(content)
    all_methods = count_all_methods(content)
    cyclomatic_complexity = calculate_cyclomatic_complexity(content)
    dependencies = count_dependencies(content)
    
    # 计算平均复杂度（使用所有方法数）
    avg_complexity = (cyclomatic_complexity / all_methods 
                      if all_methods > 0 else 0)
    
    return {
        'service': Path(file_path).stem,
        'public_methods': public_methods,
        'all_methods': all_methods,
        'cyclomatic_complexity': cyclomatic_complexity,
        'total_lines': total_lines,
        'code_lines': code_lines,
        'dependencies': dependencies,
        'avg_complexity': round(avg_complexity, 2)
    }

def main():
    service_dir = '/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service'
    
    # 收集所有Service文件
    service_files = []
    for root, dirs, files in os.walk(service_dir):
        # 排除support子目录
        if 'support' in root:
            continue
        for file in files:
            if file.endswith('Service.java'):
                service_files.append(os.path.join(root, file))
    
    print(f"Found {len(service_files)} service files to analyze...")
    
    # 分析所有Service
    results = []
    for file_path in service_files:
        result = analyze_service(file_path)
        if result:
            results.append(result)
            print(f"✓ {result['service']}: {result['total_lines']} lines, {result['dependencies']} deps, CC={result['cyclomatic_complexity']}")
    
    # 按圈复杂度排序
    results.sort(key=lambda x: x['cyclomatic_complexity'], reverse=True)
    
    # 保存结果
    output_file = '/Users/wangzc/codes_motives/motives-erp/.trae/documents/service-complexity-analysis-fixed.csv'
    with open(output_file, 'w', newline='', encoding='utf-8') as f:
        fieldnames = ['service', 'public_methods', 'all_methods', 'cyclomatic_complexity', 
                      'total_lines', 'code_lines', 'dependencies', 'avg_complexity']
        writer = csv.DictWriter(f, fieldnames=fieldnames)
        writer.writeheader()
        writer.writerows(results)
    
    print(f"\n✅ Analysis complete!")
    print(f"Results saved to: {output_file}")
    print(f"Total services analyzed: {len(results)}")
    
    # 输出TOP 10复杂度最高的Service
    print(f"\n📊 TOP 10 Highest Complexity Services:")
    for i, r in enumerate(results[:10], 1):
        print(f"{i}. {r['service']}: CC={r['cyclomatic_complexity']}, "
              f"Lines={r['total_lines']}, Deps={r['dependencies']}, "
              f"AvgCC={r['avg_complexity']}")

if __name__ == '__main__':
    main()
