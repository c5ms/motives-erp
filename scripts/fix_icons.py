import os
import re

PROJECT_ROOT = r'd:\codes\motives-erp\motives-erp-ui\src'

# Fix mapping for icons that were missed in the first pass
# These icons are currently imported from @element-plus/icons-vue but might not exist there
FIX_MAP = {
    'Box': 'Box', # if Box exists, keep it. If not, map to Goods. Let's assume Box exists.
    'CheckCorrect': 'CircleCheck',
    'ReduceOne': 'Remove',
    'TableFile': 'Tickets',
    'FactoryBuilding': 'OfficeBuilding',
    'Folder': 'Folder', # Keep Folder
    'Clear': 'CircleClose',
    'Delete': 'Delete', # Already correct
    'Search': 'Search', # Already correct
    'Undo': 'RefreshLeft', # Already correct
}

# Only apply fixes for known invalid ones
REAL_FIXES = {
    'CheckCorrect': 'CircleCheck',
    'ReduceOne': 'Remove',
    'TableFile': 'Tickets',
    'FactoryBuilding': 'OfficeBuilding',
    'Clear': 'CircleClose',
}

def process_file(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    original_content = content
    
    # Look for imports from @element-plus/icons-vue
    import_pattern = re.compile(r'import\s+\{(.*?)\}\s+from\s+["\']@element-plus/icons-vue["\'];?')
    match = import_pattern.search(content)
    
    if not match:
        return

    imports_str = match.group(1)
    imports = [i.strip() for i in imports_str.split(',') if i.strip()]
    
    new_imports = []
    needs_update = False
    
    # Track renames for usage replacement
    renames = {}
    
    for imp in imports:
        if imp in REAL_FIXES:
            new_name = REAL_FIXES[imp]
            renames[imp] = new_name
            new_imports.append(new_name)
            needs_update = True
        else:
            new_imports.append(imp)
            
    if not needs_update:
        return

    # Update imports
    new_imports = sorted(list(set(new_imports)))
    new_import_stmt = f'import {{{", ".join(new_imports)}}} from "@element-plus/icons-vue";'
    
    new_content = import_pattern.sub(new_import_stmt, content)
    
    # Update usages
    for old_name, new_name in renames.items():
        # Regex to replace usage
        new_content = re.sub(r'\b' + re.escape(old_name) + r'\b', new_name, new_content)
        
    if new_content != original_content:
        print(f"Fixing {file_path}")
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(new_content)

def main():
    print("Starting fix...")
    for root, dirs, files in os.walk(PROJECT_ROOT):
        for file in files:
            if file.endswith('.vue') or file.endswith('.ts'):
                process_file(os.path.join(root, file))
    print("Fix completed.")

if __name__ == '__main__':
    main()
