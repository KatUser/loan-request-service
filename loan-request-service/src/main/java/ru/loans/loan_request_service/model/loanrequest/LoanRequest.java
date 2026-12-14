package ru.loans.loan_request_service.model.loanrequest;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import ru.loans.loan_request_service.model.terms.Terms;

@Builder
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Table("loan_request")
public class LoanRequest {

    @EqualsAndHashCode.Include
    @Id
    private Long id;

    private LoanRequestStatus status;

    private Terms terms;
}
