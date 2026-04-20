#!/usr/bin/env python3
import os
import sys

base_path = r'C:\Users\AnchalDubey\Desktop\GenAI\office-supply-mgmt'

directories = [
    r'src\main\java\com\officesupply\config',
    r'src\main\java\com\officesupply\model',
    r'src\main\java\com\officesupply\dto',
    r'src\main\java\com\officesupply\repository',
    r'src\main\java\com\officesupply\service',
    r'src\main\java\com\officesupply\controller',
    r'src\main\java\com\officesupply\exception',
    r'src\main\java\com\officesupply\factory',
    r'src\main\resources\templates\admin',
    r'src\main\resources\templates\employee',
    r'src\main\resources\templates\fragments',
    r'src\main\resources\static\css',
    r'src\test\java\com\officesupply'
]

try:
    for dir_path in directories:
        full_path = os.path.join(base_path, dir_path)
        os.makedirs(full_path, exist_ok=True)
        print(f'✓ Created: {full_path}')
    
    print('\n' + '='*60)
    print('All directories created successfully!')
    print('='*60)
    
    # Verify by listing all created directories
    print('\nVerifying directory structure:')
    for root, dirs, files in os.walk(base_path):
        level = root.replace(base_path, '').count(os.sep)
        indent = ' ' * 2 * level
        print(f'{indent}{os.path.basename(root)}/')
        subindent = ' ' * 2 * (level + 1)
        for d in dirs:
            print(f'{subindent}{d}/')
    
except Exception as e:
    print(f'Error creating directories: {e}', file=sys.stderr)
    sys.exit(1)
