package com.finausentry.service;

import java.util.Map;

public interface ReportService {
    Map<String, Object> generateComplianceSummary();
    String exportTransactionsCsv();
    String exportCasesCsv();
}
