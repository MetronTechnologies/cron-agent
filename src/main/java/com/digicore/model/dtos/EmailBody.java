package com.digicore.model.dtos;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class EmailBody {

    private String body;
    private String title;
    private String recipient;
    private String cc;
    private String attahcmentFile;
    private String attachmentContentType;
    private String attachementFileName;

}
