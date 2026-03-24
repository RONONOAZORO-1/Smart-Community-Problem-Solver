const fs = require('fs');
const path = require('path');

function splitFile(filePath) {
    if (!fs.existsSync(filePath)) return;
    const content = fs.readFileSync(filePath, 'utf8');
    const lines = content.split('\n');
    
    let currentFile = null;
    let currentContent = [];

    for (let i = 0; i < lines.length; i++) {
        const line = lines[i];
        const match = line.match(/^\/\/\s*(src\/components\/[^.\s]+\.jsx?|\.css|src\/.*\.css)/);
        
        if (match || line.includes('============= AuthForm Stylesheet =============')) {
            if (currentFile && currentContent.length > 0) {
                fs.mkdirSync(path.dirname(currentFile), { recursive: true });
                fs.writeFileSync(currentFile, currentContent.join('\n'));
            }
            
            if (line.includes('AuthForm Stylesheet')) {
                currentFile = path.join(__dirname, 'src/components/Auth/AuthForm.css');
            } else {
                let p = match ? match[1] : '';
                currentFile = path.join(__dirname, p);
            }
            currentContent = [line];
        } else {
            if (!currentFile) {
                // Default to the first file encountered if no explicit comment
                const possibleMatch = lines[0].match(/^\/\/\s*(src\/components\/[^.\s]+\.jsx?)/);
                if (possibleMatch) {
                    currentFile = path.join(__dirname, possibleMatch[1]);
                }
            }
            currentContent.push(line);
        }
    }
    
    if (currentFile && currentContent.length > 0) {
        fs.mkdirSync(path.dirname(currentFile), { recursive: true });
        fs.writeFileSync(currentFile, currentContent.join('\n'));
    }
}

const pages = [
  'src/pages/HomePage.jsx',
  'src/pages/DashboardPage.jsx',
  'src/pages/VolunteerPage.jsx',
  'src/pages/LeaderboardPage.jsx',
  'src/pages/AdminDashboard.jsx',
  'src/pages/NotFoundPage.jsx',
  'src/components/Common/Navbar.jsx',
  'src/components/Common/Footer.jsx'
];

for (const page of pages) {
    const name = path.basename(page, '.jsx');
    const content = `import React from 'react';\nimport { Link } from 'react-router-dom';\n\nconst ${name} = () => {\n  return <div style={{padding: '2rem'}}><h1>${name}</h1><p>This is a placeholder component that needs to be implemented.</p><Link to="/">Go Home</Link></div>;\n};\n\nexport default ${name};\n`;
    const fullPath = path.join(__dirname, page);
    if(!fs.existsSync(fullPath)) {
        fs.mkdirSync(path.dirname(fullPath), { recursive: true });
        fs.writeFileSync(fullPath, content);
    }
}

splitFile(path.join(__dirname, 'src/components/Auth/index.jsx'));
splitFile(path.join(__dirname, 'src/components/Problem/index.jsx'));

try {
  fs.unlinkSync(path.join(__dirname, 'src/components/Auth/index.jsx'));
  fs.unlinkSync(path.join(__dirname, 'src/components/Problem/index.jsx'));
} catch(e) {}

console.log('Script completed successfully!');
