package ru.loans.loan_request_service.kafka;


import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.loans.loan_request_service.dto.PaymentDto;

import java.util.Set;

@RequiredArgsConstructor
@Slf4j
@Component
public class KafkaConsumer {

    private final Validator validator;

    @KafkaListener(topics = "payment-topic", groupId = "loan-request-service-group")
    public void listen(ConsumerRecord<String, PaymentDto> record) {
        log.info(String.format("Ключ: %s, Значение: %s", record.key(), record.value()));
        log.info(String.format("Партиция: %s, Смещение: %s", record.partition(), record.offset()));

        PaymentDto paymentDto = record.value();

        Set<ConstraintViolation <PaymentDto>> violations = validator.validate(paymentDto);

        if(!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        log.info("Получено сообщение: {}", paymentDto);
    }
}
