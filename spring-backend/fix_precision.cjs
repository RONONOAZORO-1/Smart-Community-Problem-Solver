const fs = require('fs');
const path = require('path');

function cleanFile(fileName) {
    const fullPath = path.join(__dirname, 'src/main/java/com/cps/model', fileName);
    let code = fs.readFileSync(fullPath, 'utf8');
    
    code = code.replace(/,\s*precision\s*=\s*\d+,\s*scale\s*=\s*\d+/g, '');
    code = code.replace(/precision\s*=\s*\d+,\s*scale\s*=\s*\d+,\s*/g, '');
    code = code.replace(/\(\s*precision\s*=\s*\d+,\s*scale\s*=\s*\d+\s*\)/g, '');
    
    fs.writeFileSync(fullPath, code);
    console.log(`Cleaned ${fileName}`);
}

['VolunteerProfile.java', 'User.java', 'ProblemAssignment.java', 'Problem.java'].forEach(cleanFile);
