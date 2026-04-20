#!/usr/bin/env python3
"""
Directory structure creation script for office-supply-mgmt project
"""
import os
import sys
from pathlib import Path

def create_directory_structure():
    """Create the complete Maven project directory structure"""
    
    base_path = Path(r'C:\Users\AnchalDubey\Desktop\GenAI\office-supply-mgmt')
    
    # Define all directories to create
    directories = [
        'src/main/java/com/officesupply/config',
        'src/main/java/com/officesupply/model',
        'src/main/java/com/officesupply/dto',
        'src/main/java/com/officesupply/repository',
        'src/main/java/com/officesupply/service',
        'src/main/java/com/officesupply/controller',
        'src/main/java/com/officesupply/exception',
        'src/main/java/com/officesupply/factory',
        'src/main/resources/templates/admin',
        'src/main/resources/templates/employee',
        'src/main/resources/templates/fragments',
        'src/main/resources/static/css',
        'src/test/java/com/officesupply',
    ]
    
    print(f"Creating directory structure at: {base_path}\n")
    
    created_count = 0
    error_count = 0
    
    for directory in directories:
        dir_path = base_path / directory.replace('/', os.sep)
        try:
            dir_path.mkdir(parents=True, exist_ok=True)
            print(f'✓ Created: {directory}')
            created_count += 1
        except Exception as e:
            print(f'✗ Error creating {directory}: {e}')
            error_count += 1
    
    print(f'\n{"="*60}')
    print(f'✓ Successfully created {created_count} directories')
    if error_count > 0:
        print(f'✗ Failed to create {error_count} directories')
        return False
    print(f'{"="*60}')
    
    # Verify structure
    print('\nVerifying directory structure:\n')
    try:
        for root, dirs, files in os.walk(base_path):
            level = root.replace(str(base_path), '').count(os.sep)
            indent = '  ' * level
            folder_name = os.path.basename(root)
            if folder_name == '':
                folder_name = base_path.name
            print(f'{indent}{folder_name}/')
            
            subindent = '  ' * (level + 1)
            for d in sorted(dirs):
                print(f'{subindent}{d}/')
    except Exception as e:
        print(f'Error verifying structure: {e}')
        return False
    
    return True

if __name__ == '__main__':
    success = create_directory_structure()
    sys.exit(0 if success else 1)
