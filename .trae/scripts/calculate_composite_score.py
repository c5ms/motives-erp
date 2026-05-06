#!/usr/bin/env python3
import csv

services = []
with open('/Users/wangzc/codes_motives/motives-erp/.trae/documents/service-complexity-analysis.csv', 'r') as f:
    reader = csv.DictReader(f)
    for row in reader:
        service = {
            'name': row['service'],
            'public_methods': int(row['public_methods']),
            'cyclomatic_complexity': int(row['cyclomatic_complexity']),
            'code_lines': int(row['code_lines']),
            'dependencies': int(row['dependencies']),
            'avg_complexity': float(row['avg_complexity'])
        }
        
        score = (
            service['cyclomatic_complexity'] * 0.4 +
            service['avg_complexity'] * 10 * 0.3 +
            service['public_methods'] * 0.15 +
            service['code_lines'] / 100 * 0.1 +
            service['dependencies'] * 0.05
        )
        
        service['score'] = round(score, 2)
        
        if service['cyclomatic_complexity'] > 20 or service['avg_complexity'] > 5:
            service['need_optimize'] = '🔴 高优先级'
        elif service['cyclomatic_complexity'] > 15 or service['avg_complexity'] > 3:
            service['need_optimize'] = '🟡 中优先级'
        else:
            service['need_optimize'] = '✅ 正常'
        
        services.append(service)

services.sort(key=lambda x: x['score'], reverse=True)

print("Service,公共方法数,圈复杂度,平均复杂度,代码行数,依赖数,综合评分,优化建议")
for s in services:
    print(f"{s['name']},{s['public_methods']},{s['cyclomatic_complexity']},{s['avg_complexity']},{s['code_lines']},{s['dependencies']},{s['score']},{s['need_optimize']}")
