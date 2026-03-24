const fs = require('fs');
const path = require('path');

function splitFile(filePath, isAuth) {
    if (!fs.existsSync(filePath)) {
        console.log("File not found: " + filePath);
        return;
    }
    const content = fs.readFileSync(filePath, 'utf8');
    const lines = content.split('\n');
    
    let currentOutFile = null;
    let currentContent = [];

    // Fallback if no initial comment
    if (isAuth) {
        currentOutFile = path.join(__dirname, 'src/components/Auth/LoginForm.jsx');
    } else {
        currentOutFile = path.join(__dirname, 'src/components/Problem/ProblemList.jsx');
    }

    for (let i = 0; i < lines.length; i++) {
        const line = lines[i];
        // Matches // src/components/Auth/LoginForm.jsx
        const match = line.match(/^\/\/\s*(src\/components\/[^.\s]+\.jsx?)/);
        
        if (match || line.includes('============= AuthForm Stylesheet =============')) {
            if (currentOutFile && currentContent.length > 0) {
                fs.mkdirSync(path.dirname(currentOutFile), { recursive: true });
                fs.writeFileSync(currentOutFile, currentContent.join('\n'));
                console.log("Wrote " + currentOutFile);
            }
            
            if (line.includes('AuthForm Stylesheet')) {
                currentOutFile = path.join(__dirname, 'src/components/Auth/AuthForm.css');
            } else {
                currentOutFile = path.join(__dirname, match[1].trim());
            }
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

splitFile(path.join(__dirname, '../Frontend/frontend_AuthComponents.jsx'), true);
splitFile(path.join(__dirname, '../Frontend/frontend_ProblemComponents.jsx'), false);
