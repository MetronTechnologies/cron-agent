package com.digicore.job.implementation;


import com.digicore.QueryProvider.SettlementReportDispatcherQueryProvider;
import com.digicore.config.utils.DateRange;
import com.digicore.config.utils.GenericExcelExporter;
import com.digicore.config.utils.HttpRestClient;
import com.digicore.config.utils.ProcessDateResolver;
import com.digicore.model.dtos.AcquiredPosMerchantSettlementReportFrequencyDTO;
import com.digicore.model.dtos.CustomerDetails;
import com.digicore.model.dtos.PosSettlementReportDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementReportDispatcherImpl {

    @Value("${file-path.settlement-report}")
    private String settlementReportTemplateFilePath;

    @Value("${fidelity.authorization}")
    private String fidelityAuthorization;

    @Value("${fidelity.url}")
    private String fidelityUrl;

    @Autowired
    private HttpRestClient httpRestClient;

    @Autowired
    private SettlementReportDispatcherQueryProvider settlementReportDispatcherQueryProvider;

    public void dispatchSettlementReport(){
        List<AcquiredPosMerchantSettlementReportFrequencyDTO> acquiredPosMerchantSettlementReportFrequency =
                settlementReportDispatcherQueryProvider.getAcquiredPosMerchantSettlementReportFrequency();

        for(AcquiredPosMerchantSettlementReportFrequencyDTO settlementReportFrequency : acquiredPosMerchantSettlementReportFrequency){
            if(ProcessDateResolver.isDue(settlementReportFrequency.getFrequency())){
                dispatchAcquiredMerchantSettlementReport(
                        settlementReportFrequency.getAcquiredPosMerchantId(),
                        settlementReportFrequency.getFrequency()
                );
            }
        }

    }

    public void dispatchAcquiredMerchantSettlementReport(Long acquiredMerchantId, String acquiredPosMerchantSettlementReportFrequency){

        List<CustomerDetails> customerDetails = settlementReportDispatcherQueryProvider.getCustomerDetails(String.valueOf(acquiredMerchantId));
        List<String> settlementAccountNumber = customerDetails
                .stream()
                .map(CustomerDetails::getAccountNumber)
                .collect(Collectors.toList());

        DateRange dateRange = ProcessDateResolver.getDateRange(acquiredPosMerchantSettlementReportFrequency);

        log.info("Account numbers to be used for acquirer merchant id --> {}", acquiredMerchantId);
        for(String s : settlementAccountNumber){
            log.info("Account number --> {}", s);
        }
        log.info("Date range to be used for acquirer merchant id --> {}", acquiredMerchantId);
        log.info("Start date --> {}", dateRange.start);
        log.info("End date --> {}", dateRange.end);

        List<PosSettlementReportDTO> posSettlementTransactions = settlementReportDispatcherQueryProvider.getPosSettlementTransactions(settlementAccountNumber, dateRange);

        if(posSettlementTransactions.isEmpty()) return;

        log.info("Numbers of transaction gotten --> {}", posSettlementTransactions.size());

        String excelBase64;
        String htmlFile;

        try{
            excelBase64 = GenericExcelExporter.exportToExcelBase64(posSettlementTransactions);
            htmlFile = readHtmlFile(settlementReportTemplateFilePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        htmlFile = htmlFile
                .replace("{{addresseeName}}", customerDetails.get(0).getAccountName())
                .replace("{{settlementfrequency}}", acquiredPosMerchantSettlementReportFrequency)
                .replace("{{start}}", dateRange.start.toLocalDate().toString())
                .replace("{{end}}", dateRange.end.toLocalDate().toString());

        HashMap<String, Object> requestBody = new HashMap<>();
        requestBody.put("body", htmlFile);
        requestBody.put("title", acquiredPosMerchantSettlementReportFrequency + " Settlement Report for " + dateRange.start.toLocalDate().toString() + " to " + dateRange.end.toLocalDate().toString());
        requestBody.put("recipient", customerDetails.get(0).getEmail());
        requestBody.put("cc", customerDetails.get(0).getEmail());
        requestBody.put("attahcmentFile", excelBase64);
        requestBody.put("attachmentContentType", "");
        requestBody.put("attachementFileName", acquiredPosMerchantSettlementReportFrequency + " Settlement Report.xlsx");

        HashMap<String, String> headers = new HashMap<>();
        headers.put("Authorization", fidelityAuthorization);

        httpRestClient.post(fidelityUrl, requestBody, String.class, headers);
        log.info("Dispense for {}", customerDetails.get(0).getEmail());

    }

    public String readHtmlFile(String filePath) throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        return new String(bytes);
    }

}
