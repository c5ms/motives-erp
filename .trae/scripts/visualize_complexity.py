#!/usr/bin/env python3
import pandas as pd
import matplotlib.pyplot as plt
import matplotlib
matplotlib.use('Agg')

df = pd.read_csv('/Users/wangzc/codes_motives/motives-erp/.trae/documents/service-complexity-analysis.csv')

df_sorted = df.sort_values('cyclomatic_complexity', ascending=False)

plt.figure(figsize=(16, 8))
plt.plot(range(len(df_sorted)), df_sorted['cyclomatic_complexity'], marker='o', linewidth=2, markersize=4)
plt.xlabel('Service (按圈复杂度降序)', fontsize=12)
plt.ylabel('圈复杂度', fontsize=12)
plt.title('Service 圈复杂度排序图', fontsize=14, fontweight='bold')
plt.grid(True, alpha=0.3)

top_n = 10
for i in range(min(top_n, len(df_sorted))):
    plt.annotate(df_sorted.iloc[i]['service'], 
                 xy=(i, df_sorted.iloc[i]['cyclomatic_complexity']),
                 xytext=(5, 5), textcoords='offset points', fontsize=8)

plt.tight_layout()
plt.savefig('/Users/wangzc/codes_motives/motives-erp/.trae/documents/cyclomatic_complexity_chart.png', dpi=150)
plt.close()

df_avg_sorted = df[df['avg_complexity'] > 0].sort_values('avg_complexity', ascending=False)

plt.figure(figsize=(16, 8))
plt.plot(range(len(df_avg_sorted)), df_avg_sorted['avg_complexity'], marker='o', linewidth=2, markersize=4, color='orange')
plt.xlabel('Service (按平均复杂度降序)', fontsize=12)
plt.ylabel('平均复杂度 (圈复杂度/公共方法数)', fontsize=12)
plt.title('Service 平均复杂度排序图', fontsize=14, fontweight='bold')
plt.grid(True, alpha=0.3)

for i in range(min(top_n, len(df_avg_sorted))):
    plt.annotate(df_avg_sorted.iloc[i]['service'], 
                 xy=(i, df_avg_sorted.iloc[i]['avg_complexity']),
                 xytext=(5, 5), textcoords='offset points', fontsize=8)

plt.tight_layout()
plt.savefig('/Users/wangzc/codes_motives/motives-erp/.trae/documents/avg_complexity_chart.png', dpi=150)
plt.close()

print("可视化图表已生成:")
print("1. 圈复杂度排序图: /Users/wangzc/codes_motives/motives-erp/.trae/documents/cyclomatic_complexity_chart.png")
print("2. 平均复杂度排序图: /Users/wangzc/codes_motives/motives-erp/.trae/documents/avg_complexity_chart.png")
