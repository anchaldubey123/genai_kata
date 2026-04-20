#!/usr/bin/env python3
import os
import sys

base_path = r'C:\Users\AnchalDubey\Desktop\GenAI\office-supply-mgmt'

# Create all directories
directories = [
    os.path.join(base_path, r'src\main\java\com\officesupply\config'),
    os.path.join(base_path, r'src\main\java\com\officesupply\model'),
    os.path.join(base_path, r'src\main\java\com\officesupply\dto'),
    os.path.join(base_path, r'src\main\java\com\officesupply\repository'),
    os.path.join(base_path, r'src\main\java\com\officesupply\service'),
    os.path.join(base_path, r'src\main\java\com\officesupply\controller'),
    os.path.join(base_path, r'src\main\java\com\officesupply\exception'),
    os.path.join(base_path, r'src\main\java\com\officesupply\factory'),
    os.path.join(base_path, r'src\main\resources\templates\admin'),
    os.path.join(base_path, r'src\main\resources\templates\employee'),
    os.path.join(base_path, r'src\main\resources\templates\fragments'),
    os.path.join(base_path, r'src\main\resources\static\css'),
    os.path.join(base_path, r'src\test\java\com\officesupply'),
]

print(f"Creating directory structure at: {base_path}\n")

for directory in directories:
    try:
        os.makedirs(directory, exist_ok=True)
        print(f'✓ Created: {directory}')
    except Exception as e:
        print(f'✗ Error creating {directory}: {e}')
        sys.exit(1)

print(f'\n✓ All {len(directories)} directories created successfully!')

# Verify by listing the directory tree
print("\nVerifying directory structure:")
for root, dirs, files in os.walk(base_path):
    level = root.replace(base_path, '').count(os.sep)
    indent = ' ' * 2 * level
    print(f'{indent}{os.path.basename(root)}/')
    subindent = ' ' * 2 * (level + 1)
    for d in dirs:
        print(f'{subindent}{d}/')
