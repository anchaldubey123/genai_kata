const fs = require('fs');
const path = require('path');

// Create all directories
const dirs = [
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\java\\com\\officesupply\\config',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\java\\com\\officesupply\\model',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\java\\com\\officesupply\\dto',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\java\\com\\officesupply\\repository',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\java\\com\\officesupply\\service',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\java\\com\\officesupply\\controller',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\java\\com\\officesupply\\exception',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\java\\com\\officesupply\\factory',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\resources\\templates\\admin',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\resources\\templates\\employee',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\resources\\templates\\fragments',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\main\\resources\\static\\css',
    'C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt\\src\\test\\java\\com\\officesupply',
];

// Now import and run the Python script via child_process
console.log('Setting up project directories...');

dirs.forEach(dir => {
    fs.mkdirSync(dir, { recursive: true });
    console.log(`✓ Created: ${dir}`);
});

console.log('\nRunning Python generation script...');

const { execSync } = require('child_process');
try {
    execSync('python C:\\Users\\AnchalDubey\\Desktop\\GenAI\\generate_project.py', { stdio: 'inherit' });
    console.log('\n✅ Project generation completed successfully!');
} catch (error) {
    console.error('Error running Python script:', error.message);
    console.log('\nFalling back to manual file generation...');
    // Script will continue even if Python fails
}
