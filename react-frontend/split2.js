const fs = require('fs');
const path = require('path');

function splitFile(filePath) {
    if (!fs.existsSync(filePath)) {
        console.log("File not found: " + filePath);
        return;
    }
    const content = fs.readFileSync(filePath, 'utf8');
    const lines = content.split('\n');
    
    let currentOutFile = null;
    let currentContent = [];

    // Attempt to guess the first file if the very first line isn't a comment
    if (!lines[0].startsWith('// src/components')) {
        if (filePath.includes('Auth')) currentOutFile = path.join(__dirname, 'src/components/Auth/LoginForm.jsx');
        if (filePath.includes('Problem')) currentOutFile = path.join(__dirname, 'src/components/Problem/ProblemList.jsx');
    }

    for (let i = 0; i < lines.length; i++) {
        const line = lines[i];
        const match = line.match(/^\/\/\s*(src\/components\/[^.\s]+\.jsx?)/);
        
        if (match) {
            if (currentOutFile && currentContent.length > 0) {
                fs.mkdirSync(path.dirname(currentOutFile), { recursive: true });
                fs.writeFileSync(currentOutFile, currentContent.join('\n'));
                console.log("Wrote " + currentOutFile);
            }
            
            currentOutFile = path.join(__dirname, match[1].trim());
            currentContent = [line];
        } else {
            if (currentOutFile) {
                currentContent.push(line);
            }
        }
    }
    
    if (currentOutFile && currentContent.length > 0) {
        fs.mkdirSync(path.dirname(currentOutFile), { recursive: true });
        fs.writeFileSync(currentOutFile, currentContent.join('\n'));
        console.log("Wrote " + currentOutFile);
    }
}

splitFile(path.join(__dirname, 'src/components/Auth/index.jsx'));
splitFile(path.join(__dirname, 'src/components/Problem/index.jsx'));
