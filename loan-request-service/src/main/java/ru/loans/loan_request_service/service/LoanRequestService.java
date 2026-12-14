package ru.loans.loan_request_service.service;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.loans.loan_request_service.model.loanrequest.LoanRequest;
import ru.loans.loan_request_service.model.loanrequest.LoanRequestStatus;
import ru.loans.loan_request_service.repository.LoanRequestRepository;

@Service
@AllArgsConstructor
public class LoanRequestService {

    @Autowired
    private final LoanRequestRepository loanRequestRepository;

    public boolean save(LoanRequest loanRequest) {
        loanRequest.setStatus(LoanRequestStatus.NEW);
        return loanRequestRepository.saveLoanRequest(loanRequest) > 0;
    }
}
