import os
import re
import json

# Configuration
PROJECT_ROOT = r'd:\codes\motives-erp\motives-erp-ui\src'
PACKAGE_JSON_PATH = r'd:\codes\motives-erp\motives-erp-ui\package.json'

# Icon Mapping: IconPark -> Element Plus
# Based on visual similarity and common usage
ICON_MAP = {
    'CheckOne': 'CircleCheck',
    'Play': 'VideoPlay',
    'Search': 'Search',
    'ShoppingCart': 'ShoppingCart',
    'Switch': 'Sort',  # or Refresh
    'Undo': 'RefreshLeft',
    'Delete': 'Delete',
    'Edit': 'Edit',
    'FileText': 'Document',
    'Upload': 'Upload',
    'Add': 'Plus',
    'Calendar': 'Calendar',
    'Copy': 'CopyDocument',
    'Refresh': 'Refresh',
    'Save': 'Check', # Common replacement if no FloppyDisk
    'List': 'List',
    'Calculator': 'Cpu',
    'Check': 'Check',
    'Checklist': 'Tickets',
    'Send': 'Position',
    'Share': 'Share',
    'DocDetail': 'Document',
    'Setting': 'Setting',
    'CloseOne': 'CircleClose',
    'Back': 'Back',
    'Comment': 'Comment',
    'Exchange': 'Refresh',
    'Info': 'InfoFilled',
    'Trend': 'TrendCharts',
    'Dollar': 'Money',
    'Plan': 'Calendar',
    'Truck': 'Van',
    'FileDoc': 'Document',
    'Loading': 'Loading',
    'Viewfinder': 'View',
    'Plus': 'Plus',
    'Book': 'Notebook',
    'Download': 'Download',
    'UploadWeb': 'UploadFilled',
    'ApplicationOne': 'Menu',
    'Home': 'HomeFilled',
    'Right': 'ArrowRight',
    'Dot': 'MoreFilled',
    'ArrowDown': 'ArrowDown',
    'FullScreen': 'FullScreen',
    'OverallReduction': 'Aim',
    'Audit': 'Stamp',
    'BankCard': 'CreditCard',
    'ChartLine': 'DataLine',
    'Label': 'CollectionTag',
    'ManualGear': 'Operation',
    'Order': 'Tickets',
    'Ship': 'Ship',
    'Tool': 'Tools',
    'Warehousing': 'House',
    'Close': 'Close',
    'ChartStock': 'DataLine',
    'Sort': 'Sort',
}

# New AppIcon.vue content
NEW_APP_ICON_CONTENT = """<template>
  <el-icon :size="size" :color="color">
    <component :is="icon" />
  </el-icon>
</template>

<script lang="ts" setup>
import type { Component } from 'vue'

interface Props {
  icon: Component
  size?: number | string
  color?: string
}

defineProps<Props>()
</script>
"""

def process_file(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    original_content = content
    
    # 1. Check for IconPark imports
    import_pattern = re.compile(r'import\s+\{(.*?)\}\s+from\s+["\']@icon-park/vue-next["\'];?')
    match = import_pattern.search(content)
    
    if not match:
        # Special check for AppIcon.vue which might import from lib/runtime
        if 'AppIcon.vue' in file_path and '@icon-park/vue-next' in content:
            # Replace AppIcon.vue entirely if it's the component definition
             # But let's handle imports first.
             pass
        else:
             return # No IconPark usage

    # Handle AppIcon.vue specifically
    if file_path.endswith('AppIcon.vue'):
        print(f"Replacing AppIcon.vue: {file_path}")
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(NEW_APP_ICON_CONTENT)
        return

    # Process imports
    def replace_import(m):
        imports_str = m.group(1)
        # Split by comma and strip
        imports = [i.strip() for i in imports_str.split(',') if i.strip()]
        
        new_imports = []
        
        for imp in imports:
            # Handle "as" alias? Assuming simple imports for now based on analysis
            if ' as ' in imp:
                # complex case, log warning
                print(f"WARNING: 'as' import found in {file_path}: {imp}")
                name = imp.split(' as ')[0].strip()
            else:
                name = imp
            
            # Filter out types that are not needed
            if name in ['IIconBase', 'StrokeLinecap', 'StrokeLinejoin', 'Theme']:
                continue
                
            new_name = ICON_MAP.get(name, name) # Default to same name if not mapped
            if name not in ICON_MAP:
                print(f"WARNING: Unknown icon '{name}' in {file_path}. Keeping name.")
            
            new_imports.append(new_name)
        
        if not new_imports:
            return "" # Remove import line if empty
            
        # Deduplicate
        new_imports = sorted(list(set(new_imports)))
        return f'import {{{", ".join(new_imports)}}} from "@element-plus/icons-vue";'

    new_content = import_pattern.sub(replace_import, content)
    
    # Remove runtime imports if any (e.g. in AppIcon consumers? Unlikely but check)
    runtime_import_pattern = re.compile(r'import\s+.*?\s+from\s+["\']@icon-park/vue-next/lib/runtime["\'];?')
    new_content = runtime_import_pattern.sub('', new_content)

    # Replace usages in code
    # This is tricky because we need to replace the variable names used.
    # We already updated the import to use the NewName.
    # Now we need to update usages of OldName to NewName.
    
    # Re-parse the original imports to know what to rename
    match = import_pattern.search(original_content)
    if match:
        imports_str = match.group(1)
        imports = [i.strip() for i in imports_str.split(',') if i.strip()]
        
        for name in imports:
            if name in ['IIconBase', 'StrokeLinecap', 'StrokeLinejoin', 'Theme']:
                continue
            
            new_name = ICON_MAP.get(name, name)
            if new_name != name:
                # Replace whole word matches
                # Avoid replacing inside strings if possible, but for code variables it's needed
                # Regex boundary \b
                new_content = re.sub(r'\b' + re.escape(name) + r'\b', new_name, new_content)

    if new_content != original_content:
        print(f"Updating {file_path}")
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(new_content)

def process_package_json():
    if not os.path.exists(PACKAGE_JSON_PATH):
        print("package.json not found")
        return

    with open(PACKAGE_JSON_PATH, 'r', encoding='utf-8') as f:
        data = json.load(f)
    
    changed = False
    deps = data.get('dependencies', {})
    if '@icon-park/vue-next' in deps:
        print("Removing @icon-park/vue-next from dependencies")
        del deps['@icon-park/vue-next']
        changed = True
        
    if '@element-plus/icons-vue' not in deps:
        print("Adding @element-plus/icons-vue to dependencies")
        deps['@element-plus/icons-vue'] = '^2.3.1' # Use a recent version
        changed = True

    if changed:
        data['dependencies'] = deps
        with open(PACKAGE_JSON_PATH, 'w', encoding='utf-8') as f:
            json.dump(data, f, indent=2)

def main():
    print("Starting migration...")
    
    # Walk through source files
    for root, dirs, files in os.walk(PROJECT_ROOT):
        for file in files:
            if file.endswith('.vue') or file.endswith('.ts'):
                process_file(os.path.join(root, file))
    
    process_package_json()
    print("Migration completed.")

if __name__ == '__main__':
    main()
