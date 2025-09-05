package com.email.Email_Writer;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class EmailRequest {
    private String emailContent;
    private String tone;
}
