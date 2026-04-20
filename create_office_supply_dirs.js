const fs = require('fs');
const path = require('path');

const basePath = 'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt';

const directories = [
    path.join(basePath, 'src\\main\\java\\com\\officesupply\\config'),
    path.join(basePath, 'src\\main\\java\\com\\officesupply\\model'),
    path.join(basePath, 'src\\main\\java\\com\\officesupply\\dto'),
    path.join(basePath, 'src\\main\\java\\com\\officesupply\\repository'),
    path.join(basePath, 'src\\main\\java\\com\\officesupply\\service'),
    path.join(basePath, 'src\\main\\java\\com\\officesupply\\controller'),
    path.join(basePath, 'src\\main\\java\\com\\officesupply\\exception'),
    path.join(basePath, 'src\\main\\java\\com\\officesupply\\factory'),
    path.join(basePath, 'src\\main\\resources\\templates\\admin'),
    path.join(basePath, 'src\\main\\resources\\templates\\employee'),
    path.join(basePath, 'src\\main\\resources\\templates\\fragments'),
    path.join(basePath, 'src\\main\\resources\\static\\css'),
    path.join(basePath, 'src\\test\\java\\com\\officesupply'),
];

console.log(`Creating directory structure at: ${basePath}\n`);

directories.forEach(dir => {
    try {
        fs.mkdirSync(dir, { recursive: true });
        console.log(`✓ Created: ${dir}`);
    } catch (err) {
        console.error(`✗ Error creating ${dir}: ${err.message}`);
        process.exit(1);
    }
});

console.log(`\n✓ All ${directories.length} directories created successfully!`);

// Verify by listing the directory tree
console.log("\nVerifying directory structure:");
const listDir = (dir, indent = '') => {
    try {
        const files = fs.readdirSync(dir);
        files.forEach(file => {
            const fullPath = path.join(dir, file);
            const stat = fs.statSync(fullPath);
            if (stat.isDirectory()) {
                console.log(`${indent}${file}/`);
                listDir(fullPath, indent + '  ');
            }
        });
    } catch (err) {
        console.error(`Error reading directory: ${err.message}`);
    }
};

listDir(basePath);
