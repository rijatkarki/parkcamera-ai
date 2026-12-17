const fs=require('node:fs');
fs.writeFileSync('index.html',fs.readFileSync('template.html','utf8').replace('/* ENGINE */',fs.readFileSync('engine.js','utf8')));
