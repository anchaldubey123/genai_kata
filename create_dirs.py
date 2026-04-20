#!/usr/bin/env python3
import os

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

print("Creating directory structure...")
for directory in directories:
    full_path = os.path.join(base_path, directory)
    os.makedirs(full_path, exist_ok=True)
    print(f'✓ Created: {directory}')

print('\n✓ All directories created successfully!')
print(f'\nBase path: {base_path}')
