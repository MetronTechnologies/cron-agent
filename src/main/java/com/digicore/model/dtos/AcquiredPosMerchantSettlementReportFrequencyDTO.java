package com.digicore.model.dtos;


import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AcquiredPosMerchantSettlementReportFrequencyDTO {

    private Long id;
    private String frequency;
    private LocalDateTime lastDispatchDate;
    private Long acquiredPosMerchantId;

}
