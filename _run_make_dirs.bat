@echo off
python "%~dp0_make_dirs.py"
if errorlevel 1 (
    echo Python failed, trying Node...
    node -e "const fs=require('fs');const b='C:\\Users\\AnchalDubey\\Desktop\\GenAI\\office-supply-mgmt';['src\\main\\java\\com\\officesupply\\config','src\\main\\java\\com\\officesupply\\model','src\\main\\java\\com\\officesupply\\dto','src\\main\\java\\com\\officesupply\\repository','src\\main\\java\\com\\officesupply\\service','src\\main\\java\\com\\officesupply\\controller','src\\main\\java\\com\\officesupply\\exception','src\\main\\java\\com\\officesupply\\factory','src\\main\\resources\\templates\\admin','src\\main\\resources\\templates\\employee','src\\main\\resources\\templates\\fragments','src\\main\\resources\\static\\css','src\\test\\java\\com\\officesupply'].forEach(d=>{fs.mkdirSync(b+'\\\\'+d,{recursive:true});console.log('Created: '+b+'\\\\'+d)});console.log('Done!');"
)
