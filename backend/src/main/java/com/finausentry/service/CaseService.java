package com.finausentry.service;

import com.finausentry.dto.CaseCreateRequest;
import com.finausentry.dto.CaseUpdateRequest;
import com.finausentry.model.CaseStatus;
import com.finausentry.model.InvestigationCase;
import java.util.List;

public interface CaseService {
    List<InvestigationCase> getAllCases(CaseStatus status);
    InvestigationCase getCaseById(Long id);
    InvestigationCase createCase(CaseCreateRequest request);
    InvestigationCase updateCase(Long id, CaseUpdateRequest request);
}
