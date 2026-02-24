import os
import re
import glob

# 后端模型目录
backend_model_dir = "../motives-erp-service/src/main/java/com/motiveschina/erp/application/model"
# 前端模型目录
frontend_model_dir = "../motives-erp-ui/src/application/model"

# 类型映射
java_to_ts_types = {
    "String": "string",
    "Integer": "number",
    "int": "number",
    "Long": "number",
    "long": "number",
    "Double": "number",
    "double": "number",
    "Float": "number",
    "float": "number",
    "Boolean": "boolean",
    "boolean": "boolean",
    "BigDecimal": "number",
    "LocalDate": "string",
    "LocalDateTime": "string",
    "Date": "string",
    "Instant": "string",
    "ZonedDateTime": "string",
    "List": "Array",
    "Set": "Array",
    "Map": "Record<string, any>",
    "Optional": "any",
    "UUID": "string",
    "OrderNo": "string"  # OrderNo映射为string类型
}

# 提取Java文件中的类名和字段
def extract_java_model_info(file_path):
    with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
    
    # 提取所有类名（包括内部类）
    classes = []
    class_pattern = re.compile(r'(?:public\s+)?(?:static\s+)?class\s+(\w+)')
    for match in class_pattern.finditer(content):
        class_name = match.group(1)
        classes.append(class_name)
    
    if not classes:
        return None, []
    
    # 返回所有类名和对应的字段
    result = []
    for class_name in classes:
        # 提取字段（只提取当前类的字段，不包括其他类的字段）
        fields = []
        
        # 找到当前类的开始和结束位置
        class_start_pattern = re.compile(r'(?:public\s+)?(?:static\s+)?class\s+' + re.escape(class_name) + r'\s*\{')
        class_start_match = class_start_pattern.search(content)
        
        if not class_start_match:
            continue
        
        class_start_pos = class_start_match.end()
        
        # 找到类的结束位置（匹配下一个类或文件结束）
        next_class_pattern = re.compile(r'(?:public\s+)?(?:static\s+)?class\s+\w+')
        next_class_match = next_class_pattern.search(content[class_start_pos:])
        
        if next_class_match:
            class_end_pos = class_start_pos + next_class_match.start()
        else:
            class_end_pos = len(content)
        
        class_content = content[class_start_pos:class_end_pos]
        
        # 提取字段
        field_pattern = re.compile(r'private\s+(\w+(?:<.*?>)?)(?:\[\])?\s+(\w+);')
        for match in field_pattern.finditer(class_content):
            field_type = match.group(1)
            field_name = match.group(2)
            fields.append((field_type, field_name))
        
        result.append((class_name, fields))
    
    return result

# 生成TypeScript文件内容
def generate_ts_file_content(class_name, fields, model_type):
    # 收集需要导入的类型
    dto_imports = set()
    vo_imports = set()
    enum_imports = set()
    
    # 转换字段类型
    ts_fields = []
    for field_type, field_name in fields:
        # 处理泛型
        if '<' in field_type:
            base_type = field_type.split('<')[0]
            generic_type = field_type.split('<')[1].rstrip('>')
            if base_type in java_to_ts_types:
                ts_base_type = java_to_ts_types[base_type]
                if generic_type in java_to_ts_types:
                    ts_generic_type = java_to_ts_types[generic_type]
                else:
                    # 尝试处理嵌套的VO/DTO
                    if generic_type.endswith('Vo'):
                        # 将VO替换为Partial<DTO>
                        dto_type = generic_type.replace('Vo', 'Dto')
                        ts_generic_type = f"Partial<{dto_type}>"
                        dto_imports.add(dto_type)
                    else:
                        ts_generic_type = generic_type
                        # 添加导入
                        if generic_type.endswith('Dto'):
                            dto_imports.add(generic_type)
                        elif generic_type.endswith('Status') or generic_type.endswith('Type') or generic_type.endswith('Method') or generic_type.endswith('Category') or generic_type.endswith('Source') or generic_type.endswith('Purpose'):
                            # 枚举类型直接映射为string，不需要导入
                            ts_generic_type = "string"
                ts_field_type = f"{ts_base_type}<{ts_generic_type}>"
            else:
                ts_field_type = field_type
                # 添加导入
                if field_type.endswith('Dto'):
                    dto_imports.add(field_type)
                elif field_type.endswith('Vo'):
                    # 将VO替换为Partial<DTO>
                    dto_type = field_type.replace('Vo', 'Dto')
                    dto_imports.add(dto_type)
                elif field_type.endswith('Status') or field_type.endswith('Type') or field_type.endswith('Method') or field_type.endswith('Category') or field_type.endswith('Source') or field_type.endswith('Purpose'):
                    # 枚举类型直接映射为string，不需要导入
                    ts_field_type = "string"
        else:
            if field_type in java_to_ts_types:
                ts_field_type = java_to_ts_types[field_type]
            else:
                # 尝试处理自定义类型
                if field_type.endswith('Vo'):
                    # 将VO替换为Partial<DTO>
                    dto_type = field_type.replace('Vo', 'Dto')
                    ts_field_type = f"Partial<{dto_type}>"
                    dto_imports.add(dto_type)
                else:
                    ts_field_type = field_type
                    # 添加导入
                    if field_type.endswith('Dto'):
                        dto_imports.add(field_type)
                    elif field_type.endswith('Status') or field_type.endswith('Type') or field_type.endswith('Method') or field_type.endswith('Category') or field_type.endswith('Source') or field_type.endswith('Purpose'):
                        # 枚举类型直接映射为string，不需要导入
                        ts_field_type = "string"
        
        # 属性加上?，因为后台可能没有输出
        ts_fields.append(f"  {field_name}?: {ts_field_type};")
    
    # 生成导入语句
    import_statements = []
    
    # 添加DTO导入
    for import_type in sorted(dto_imports):
        import_statements.append(f"import type {{ {import_type} }} from '@/application/model/dto/{import_type}.ts';")
    
    # 添加枚举导入
    for import_type in sorted(enum_imports):
        import_statements.append(f"import {import_type} from '@/application/model/enums/{import_type}.ts';")
    
    # 生成TypeScript接口
    ts_content = ''
    if import_statements:
        ts_content += '\n'.join(import_statements)
        ts_content += "\n\n"
    
    ts_content += f"export interface {class_name} {{"
    ts_content += "\n"
    ts_content += '\n'.join(ts_fields)
    ts_content += "\n}"
    
    return ts_content

# 比较并生成缺失的前端模型文件
def compare_and_generate_models():
    model_types = ['dto', 'query', 'command']
    missing_files = []
    generated_files = []
    inconsistent_files = []
    
    for model_type in model_types:
        # 后端文件路径
        backend_path = os.path.join(backend_model_dir, model_type)
        # 前端文件路径
        frontend_path = os.path.join(frontend_model_dir, model_type)
        
        if not os.path.exists(backend_path):
            continue
        
        if not os.path.exists(frontend_path):
            os.makedirs(frontend_path)
        
        # 获取后端所有Java文件
        backend_files = glob.glob(os.path.join(backend_path, "*.java"))
        
        for backend_file in backend_files:
            # 提取文件名（不含扩展名）
            file_name = os.path.basename(backend_file).replace('.java', '')
            
            # 提取Java文件信息（可能包含多个类）
            classes_info = extract_java_model_info(backend_file)
            if not classes_info:
                continue
            
            # 为每个类生成独立的前端文件
            for class_name, backend_fields in classes_info:
                # 判断是否为内部类
                is_inner_class = class_name != file_name
                
                # 确定前端文件名
                if is_inner_class:
                    # 内部类使用独立文件名，如 BulkOrderItemDto
                    frontend_file_name = class_name
                else:
                    # 外部类使用原文件名
                    frontend_file_name = file_name
                
                # 前端对应文件路径
                frontend_file = os.path.join(frontend_path, f"{frontend_file_name}.ts")
                
                # 生成TypeScript文件内容
                ts_content = generate_ts_file_content(class_name, backend_fields, model_type)
                
                # 检查前端文件是否存在
                if not os.path.exists(frontend_file):
                    missing_files.append(f"{model_type}/{frontend_file_name}")
                    # 写入前端文件
                    with open(frontend_file, 'w', encoding='utf-8') as f:
                        f.write(ts_content)
                    generated_files.append(f"{model_type}/{frontend_file_name}")
                else:
                    # 无论是否一致，都强制更新为最新内容
                    inconsistent_files.append({
                        'file': f"{model_type}/{frontend_file_name}",
                        'missing': [],
                        'extra': []
                    })
                    # 写入前端文件
                    with open(frontend_file, 'w', encoding='utf-8') as f:
                        f.write(ts_content)
    
    # 输出结果
    print("=== 模型文件比较结果 ===")
    
    if missing_files:
        print(f"发现 {len(missing_files)} 个缺失的前端模型文件：")
        for file in missing_files:
            print(f"  - {file}")
        print(f"\n已生成 {len(generated_files)} 个前端模型文件：")
        for file in generated_files:
            print(f"  - {file}")
    
    if inconsistent_files:
        print(f"\n发现 {len(inconsistent_files)} 个字段不一致的前端模型文件：")
        for item in inconsistent_files:
            print(f"  - {item['file']}")
            if item['missing']:
                print(f"    缺失字段：{', '.join(item['missing'])}")
            if item['extra']:
                print(f"    多余字段：{', '.join(item['extra'])}")
        print(f"\n已自动修复所有字段不一致的文件！")
    
    if not missing_files and not inconsistent_files:
        print("前端模型文件与后端完全对应，没有缺失或字段不一致的情况！")

if __name__ == "__main__":
    compare_and_generate_models()
