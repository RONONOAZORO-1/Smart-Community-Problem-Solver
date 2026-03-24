const fs = require('fs');
const path = require('path');

const modelsDir = path.join(__dirname, 'src/main/java/com/cps/model');
const reposDir = path.join(__dirname, 'src/main/java/com/cps/repository');

// 1. Clean up corrupted directories
fs.rmSync(modelsDir, { recursive: true, force: true });
fs.rmSync(reposDir, { recursive: true, force: true });
fs.mkdirSync(modelsDir, { recursive: true });
fs.mkdirSync(reposDir, { recursive: true });

function formatCode(code) {
    return code.replace(/javax\.persistence/g, 'jakarta.persistence')
               .replace(/javax\.validation/g, 'jakarta.validation');
}

// 2. Extract Entities and Repositories by comment delimiters
function splitByComments(sourceFile, targetDir) {
    const content = fs.readFileSync(sourceFile, 'utf8');
    const pkgMatch = content.match(/package\s+([a-zA-Z0-9_.]+);/);
    const pkg = pkgMatch ? pkgMatch[1] : '';
    
    const imports = [];
    const importRegex = /^import\s+[^;]+;/gm;
    let match;
    while ((match = importRegex.exec(content)) !== null) {
        imports.push(formatCode(match[0]));
    }
    
    const parts = content.split('// =============');
    for (let i = 1; i < parts.length; i++) {
        let blockStr = parts[i].trim();
        if (!blockStr) continue;
        
        const firstNewline = blockStr.indexOf('\n');
        const codeBlock = blockStr.substring(firstNewline + 1).trim();
        
        const nameMatch = codeBlock.match(/(?:class|interface|enum|record)\s+([A-Za-z0-9_]+)/);
        if (!nameMatch) continue;
        const className = nameMatch[1];
        
        let finalCode = codeBlock.replace(/\b(class|interface|enum|record)\b/, "public $1")
                                 .replace(/public\s+public/, "public");
        finalCode = formatCode(finalCode);
        
        const fileContent = `package ${pkg};\n\n${imports.join('\n')}\n\n${finalCode}\n`;
        fs.writeFileSync(path.join(targetDir, `${className}.java`), fileContent);
        console.log(`Extracted: ${className}.java`);
    }
}

splitByComments(path.join(__dirname, '../Backend/backend_Entities.java'), modelsDir);
splitByComments(path.join(__dirname, '../Backend/backend_Repositories.java'), reposDir);

// 3. Just copy User and Problem files directly
function copyDirectly(sourceFile, targetFile) {
    let content = fs.readFileSync(sourceFile, 'utf8');
    content = formatCode(content);
    fs.writeFileSync(targetFile, content);
    console.log(`Restored: ${path.basename(targetFile)}`);
}

copyDirectly(path.join(__dirname, '../Backend/backend_User.java'), path.join(modelsDir, 'User.java'));
copyDirectly(path.join(__dirname, '../Backend/backend_Problem.java'), path.join(modelsDir, 'Problem.java'));

console.log("Extraction and restoration complete.");
