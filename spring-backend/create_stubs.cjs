const fs = require('fs');
const path = require('path');
const modelsDir = path.join(__dirname, 'src/main/java/com/cps/model');

function createStub(className, extraFields = '') {
    const code = `package com.cps.model;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "${className.toLowerCase()}s")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ${className} {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    ${extraFields}
}
`;
    fs.writeFileSync(path.join(modelsDir, `${className}.java`), code);
    console.log(`Created stub for ${className}`);
}

createStub('Notification', `
    @Column(name = "user_id")
    private Long userId;
    
    @Column
    private String message;
    
    @Column
    private String notificationType;
    
    @Column
    private Boolean isRead;
`);

createStub('Review');
createStub('Dispute');
createStub('AdminReport');
createStub('Analytics');
