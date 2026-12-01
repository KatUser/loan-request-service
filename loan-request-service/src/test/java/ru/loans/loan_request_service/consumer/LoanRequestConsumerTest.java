package ru.loans.loan_request_service.consumer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.amqp.listener.ListenerExecutionFailedException;
import org.springframework.amqp.rabbit.test.TestRabbitTemplate;
import org.springframework.amqp.rabbit.test.context.SpringRabbitTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import ru.loans.loan_request_service.dto.LoanRequestDto;
import ru.loans.loan_request_service.dto.TermsDto;

import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
@SpringRabbitTest
@Import(RabbitTestConfig.class)
class LoanRequestConsumerTest {

    @Autowired
    private TestRabbitTemplate testRabbitTemplate;

    @MockitoSpyBean
    private LoanRequestConsumer loanRequestConsumer;

    @Test
    void whenProcessMessage() {
        var loanRequestDtoMessage = new LoanRequestDto(new TermsDto(1L, true));

        testRabbitTemplate.convertAndSend("loan-request-queue", loanRequestDtoMessage);

        verify(loanRequestConsumer).processLoanRequest(loanRequestDtoMessage);
    }

    @ParameterizedTest
    @MethodSource("invalidLoanRequestDto")
    void whenFailToProcessInvalidMessage(LoanRequestDto loanRequestDto) {

        assertThatThrownBy(() ->
                testRabbitTemplate.convertAndSend("loan-request-queue", loanRequestDto))
                .isInstanceOf(ListenerExecutionFailedException.class);

        verify(loanRequestConsumer, never()).processLoanRequest(loanRequestDto);

    }

    static Stream<Arguments> invalidLoanRequestDto() {
        return Stream.of(
                Arguments.of(new LoanRequestDto(new TermsDto(-1L, true))),
                Arguments.of(new LoanRequestDto(new TermsDto(0L, false))),
                Arguments.of(new LoanRequestDto(new TermsDto(1L, null)))
        );
    }


}