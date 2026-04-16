package com.digicore.model.dtos;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDetails {

    private String accountNumber;
    private String email;
    private String accountName;

}
