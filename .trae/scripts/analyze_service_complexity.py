#!/usr/bin/env python3
import os
import re
import csv
from pathlib import Path

def analyze_service(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    lines = content.split('\n')
    
    public_methods = 0
    cyclomatic_complexity = 1
    code_lines = 0
    dependencies = 0
    
    in_comment = False
    in_method = False
    brace_count = 0
    
    for line in lines:
        stripped = line.strip()
        
        if not stripped or stripped.startswith('//') or stripped.startswith('*'):
            continue
        
        if stripped.startswith('/*'):
            in_comment = True
            continue
        if stripped.endswith('*/'):
            in_comment = False
            continue
        if in_comment:
            continue
        
        code_lines += 1
        
        if '@Autowired' in stripped or '@Resource' in stripped:
            dependencies += 1
        
        if re.search(r'\bpublic\s+\w+\s+\w+\s*\(', stripped):
            if not re.search(r'\bget[A-Z]\w*\s*\(|\bset[A-Z]\w*\s*\(|\bis[A-Z]\w*\s*\(', stripped):
                public_methods += 1
                in_method = True
        
        if in_method:
            if '{' in stripped:
                brace_count += stripped.count('{')
            if '}' in stripped:
                brace_count -= stripped.count('}')
            
            if brace_count == 0:
                in_method = False
        
        if not stripped.startswith('//'):
            if re.search(r'\bif\s*\(', stripped):
                cyclomatic_complexity += 1
            if re.search(r'\bfor\s*\(', stripped):
                cyclomatic_complexity += 1
            if re.search(r'\bwhile\s*\(', stripped):
                cyclomatic_complexity += 1
            if re.search(r'\bswitch\s*\(', stripped):
                cyclomatic_complexity += 1
            if re.search(r'\bcase\s+', stripped):
                cyclomatic_complexity += 1
            if re.search(r'\bcatch\s*\(', stripped):
                cyclomatic_complexity += 1
            if '?' in stripped and ':' in stripped:
                cyclomatic_complexity += 1
    
    avg_complexity = cyclomatic_complexity / public_methods if public_methods > 0 else 0
    
    return {
        'service': Path(file_path).stem,
        'public_methods': public_methods,
        'cyclomatic_complexity': cyclomatic_complexity,
        'code_lines': code_lines,
        'dependencies': dependencies,
        'avg_complexity': round(avg_complexity, 2)
    }

def main():
    service_dir = '/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service'
    
    service_files = []
    for root, dirs, files in os.walk(service_dir):
        if 'support' in root:
            continue
        for file in files:
            if file.endswith('Service.java'):
                service_files.append(os.path.join(root, file))
    
    results = []
    for file_path in service_files:
        try:
            result = analyze_service(file_path)
            results.append(result)
            print(f"Analyzed: {result['service']}")
        except Exception as e:
            print(f"Error analyzing {file_path}: {e}")
    
    results.sort(key=lambda x: x['cyclomatic_complexity'], reverse=True)
    
    output_file = '/Users/wangzc/codes_motives/motives-erp/.trae/documents/service-complexity-analysis.csv'
    with open(output_file, 'w', newline='', encoding='utf-8') as f:
        writer = csv.DictWriter(f, fieldnames=['service', 'public_methods', 'cyclomatic_complexity', 'code_lines', 'dependencies', 'avg_complexity'])
        writer.writeheader()
        writer.writerows(results)
    
    print(f"\nAnalysis complete. Results saved to: {output_file}")
    print(f"Total services analyzed: {len(results)}")

if __name__ == '__main__':
    main()
