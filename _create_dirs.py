import os

base = r'C:\Users\AnchalDubey\Desktop\GenAI\office-supply-mgmt'
dirs = [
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

for d in dirs:
    path = os.path.join(base, d)
    os.makedirs(path, exist_ok=True)
    print(f'Created: {path}')

print('\nDone! All directories created.')
