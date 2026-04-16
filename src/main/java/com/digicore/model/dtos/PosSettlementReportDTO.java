package com.digicore.model.dtos;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PosSettlementReportDTO {

    private String accountName;
    private String accountNumber;
    private String merchantId;
    private String terminalId;
    private String pan;
    private String stan;
    private String status;
    private String rrn;
    private String netAmount;
    private String finalAmount;
    private String mscAmount;
    private String incomeShareAmount;
    private String vat;
    private String statusString;
    private String processor;
    private String transactionDate;
    private String settlementDate;
    private String transactionType;

}
