package ru.loans.loan_request_service.consumer;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.test.TestRabbitTemplate;
import org.springframework.amqp.rabbit.test.context.SpringRabbitTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.loans.loan_request_service.dto.LoanRequestDto;
import ru.loans.loan_request_service.dto.TermsDto;

import static org.mockito.Mockito.verify;

@SpringBootTest
@SpringRabbitTest
class LoanRequestConsumerTest {

    @Autowired
    private TestRabbitTemplate testRabbitTemplate;

    @Autowired
    private LoanRequestConsumer loanRequestConsumer;

    @Test
    void whenProcessMessage() {
        var loanRequestDtoMessage = new LoanRequestDto(new TermsDto(1L, true));
        testRabbitTemplate.convertAndSend("loan-request-queue", loanRequestDtoMessage);
        verify(loanRequestConsumer).processLoanRequest(loanRequestDtoMessage);
    }
}