const fs = require('fs');
const path = require('path');

function splitJavaFile(filePath) {
    if (!fs.existsSync(filePath)) {
        console.log(`File not found: ${filePath}`);
        return;
    }
    const content = fs.readFileSync(filePath, 'utf8');
    
    // Split by 'package ' keyword at the start of a line
    const blocks = content.split(/(?=^package )/m);
    
    let createdFiles = 0;
    
    blocks.forEach(block => {
        if (!block.trim()) return;
        
        // Extract package
        const pkgMatch = block.match(/package\s+([a-zA-Z0-9_.]+);/);
        if (!pkgMatch) return;
        
        const pkg = pkgMatch[1];
        const dirPath = path.join(__dirname, 'src/main/java', ...pkg.split('.'));
        fs.mkdirSync(dirPath, { recursive: true });
        
        // Extract imports
        const imports = [];
        const importRegex = /^import\s+[^;]+;/gm;
        let match;
        while ((match = importRegex.exec(block)) !== null) {
            imports.push(match[0]);
        }
        
        const classStartRegex = /(?:@[A-Za-z0-9_(.,=")\s]+\s*)*public\s+(?:abstract\s+)?(class|interface|enum|record)\s+([A-Za-z0-9_]+)/g;
        
        let matches = [];
        let m;
        while ((m = classStartRegex.exec(block)) !== null) {
            matches.push({
                index: m.index,
                className: m[2],
                fullMatch: m[0]
            });
        }
        
        for (let i = 0; i < matches.length; i++) {
            const current = matches[i];
            const next = matches[i + 1];
            const endIdx = next ? next.index : block.length;
            
            const classContent = block.substring(current.index, endIdx).trim();
            const fileContent = `package ${pkg};\n\n${imports.join('\n')}\n\n${classContent}\n`;
            
            fs.writeFileSync(path.join(dirPath, `${current.className}.java`), fileContent);
            console.log(`Created ${pkg}.${current.className}`);
            createdFiles++;
        }
    });
    
    if (createdFiles > 0) {
        fs.unlinkSync(filePath);
        console.log(`Deleted original concatenated file: ${filePath}`);
    }
}

splitJavaFile(path.join(__dirname, 'src/main/java/com/cps/model/Entities.java'));
splitJavaFile(path.join(__dirname, 'src/main/java/com/cps/model/User.java'));
splitJavaFile(path.join(__dirname, 'src/main/java/com/cps/model/Problem.java'));
splitJavaFile(path.join(__dirname, 'src/main/java/com/cps/repository/Repositories.java'));
