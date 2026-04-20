import os
base = r'C:\Users\AnchalDubey\Desktop\GenAI\office-supply-mgmt'
dirs = [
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
    r'src\test\java\com\officesupply',
]
for d in dirs:
    path = os.path.join(base, d)
    os.makedirs(path, exist_ok=True)
    print(f'Created: {path}')
print('All directories created successfully!')
