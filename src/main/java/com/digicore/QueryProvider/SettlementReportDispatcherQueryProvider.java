package com.digicore.QueryProvider;


import com.digicore.config.utils.DateRange;
import com.digicore.model.dtos.AcquiredPosMerchantSettlementReportFrequencyDTO;
import com.digicore.model.dtos.CustomerDetails;
import com.digicore.model.dtos.PosSettlementReportDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class SettlementReportDispatcherQueryProvider {

    @Value("${queries.settlement-dispatcher.acquired-pos-merchant-settlement-report-frequency}")
    private String acquiredPosMerchantSettlementReportFrequencyQuery;

    @Value("${queries.settlement-dispatcher.settlement-account-number}")
    private String settlementAccountNumberQuery;

    @Value("${queries.settlement-dispatcher.archived-pos-settlement-transactions}")
    private String archivedPosSettlementTransactionsQuery;

    @Autowired
    private JdbcTemplate mssqlJdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedJdbcTemplate;

    public SettlementReportDispatcherQueryProvider(
            @Qualifier("mssqlDataSource") DataSource mssqlDataSource
    ) {
        this.mssqlJdbcTemplate = new JdbcTemplate(mssqlDataSource);
    }

    public List<AcquiredPosMerchantSettlementReportFrequencyDTO> getAcquiredPosMerchantSettlementReportFrequency() {
        List<Map<String, Object>> frequencies = mssqlJdbcTemplate.queryForList(acquiredPosMerchantSettlementReportFrequencyQuery);
        return frequencies.stream().map(
                x -> AcquiredPosMerchantSettlementReportFrequencyDTO
                        .builder()
                        .acquiredPosMerchantId((Long) x.get("acquired_pos_merchant_id"))
                        .lastDispatchDate((LocalDateTime) x.get("last_dispatch_date"))
                        .frequency(String.valueOf( x.get("frequency")))
                        .id((Long) x.get("id"))
                        .build()
        ).collect(Collectors.toList());
    }


    public List<CustomerDetails> getCustomerDetails(String acquiredMerchantId) {
        return mssqlJdbcTemplate
                .queryForList(settlementAccountNumberQuery, acquiredMerchantId)
                .stream()
                .map(x -> CustomerDetails
                        .builder()
                        .accountNumber(String.valueOf( x.get("account_number")))
                        .email(String.valueOf( x.get("email")))
                        .accountName(String.valueOf( x.get("account_name")))
                        .build()
                )
                .collect(Collectors.toList());


    }

    public List<PosSettlementReportDTO> getPosSettlementTransactions(List<String> accountNumbers, DateRange dateRange) {

        Map<String, Object> params = new HashMap<>();
        params.put("accounts", accountNumbers);
        params.put("startDate", dateRange.start);
        params.put("endDate", dateRange.end);

        return namedJdbcTemplate
                .queryForList(archivedPosSettlementTransactionsQuery, params)
                .stream()
                .map(x -> PosSettlementReportDTO
                        .builder()
                        .accountName(String.valueOf( x.get("account_name")))
                        .accountNumber(String.valueOf( x.get("account_number")))
                        .merchantId(String.valueOf( x.get("merchant_id")))
                        .terminalId(String.valueOf( x.get("terminal_id")))
                        .pan(String.valueOf( x.get("pan")))
                        .stan(String.valueOf( x.get("stan")))
                        .status(String.valueOf( x.get("status")))
                        .rrn(String.valueOf( x.get("rrn")))
                        .netAmount(String.valueOf( x.get("net_amount")))
                        .finalAmount(String.valueOf( x.get("final_amount")))
                        .mscAmount(String.valueOf( x.get("msc_amount")))
                        .incomeShareAmount(String.valueOf( x.get("income_share_amount")))
                        .vat(String.valueOf( x.get("vat")))
                        .statusString(String.valueOf( x.get("status_string")))
                        .processor(String.valueOf( x.get("processor")))
                        .transactionDate(String.valueOf( x.get("transaction_date")))
                        .settlementDate(String.valueOf( x.get("settlement_date")))
                        .transactionType(String.valueOf( x.get("transaction_type")))
                        .build()
                )
                .collect(Collectors.toList());
    }


}
