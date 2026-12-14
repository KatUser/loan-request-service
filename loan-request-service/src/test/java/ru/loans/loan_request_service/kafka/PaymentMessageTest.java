package ru.loans.loan_request_service.kafka;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import ru.loans.loan_request_service.dto.PaymentDto;

import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@EmbeddedKafka(partitions = 1, topics = "payment-topic")
@ExtendWith(MockitoExtension.class)
public class PaymentMessageTest {

    @Autowired
    private KafkaTemplate<String, PaymentDto> kafkaTemplate;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Mock
    private Validator validator = mock(Validator.class);

    @Mock
    private ConsumerRecord<String, PaymentDto> record = mock(ConsumerRecord.class);

    @InjectMocks
    private KafkaConsumer kafkaConsumer;

    @Test
    void shouldPlaceMessageInQueue() throws ExecutionException, InterruptedException, TimeoutException {

        Map<String, Object> consumerProps =
                KafkaTestUtils.consumerProps(
                        embeddedKafka,
                        "payment-test-group",
                        true
                );

        DefaultKafkaConsumerFactory<String, PaymentDto> cf =
                new DefaultKafkaConsumerFactory<>(
                        consumerProps,
                        new StringDeserializer(),
                        new JacksonJsonDeserializer<>(PaymentDto.class)
                );


        try (Consumer<String, PaymentDto> consumer = cf.createConsumer()) {

            embeddedKafka.consumeFromAnEmbeddedTopic(
                    consumer,
                    "payment-topic"
            );


            kafkaTemplate.send(
                    "payment-topic",
                    new PaymentDto(1000L)
            ).get(10, TimeUnit.SECONDS);

            ConsumerRecord<String, PaymentDto> record =
                    KafkaTestUtils.getSingleRecord(
                            consumer,
                            "payment-topic",
                            Duration.ofSeconds(10)
                    );
            assertThat(record).isNotNull();
            assertThat(record.value().paymentAmount()).isEqualTo(1000L);
        }
    }

    @Test
    void shouldThrowExceptionWhenPaymentIsInvalid() {

        PaymentDto paymentDto = new PaymentDto(-100L);

        when(record.value()).thenReturn(paymentDto);

        Set<ConstraintViolation<PaymentDto>> violations =
                Set.of(mock(ConstraintViolation.class));

        when(validator.validate(paymentDto))
                .thenReturn(violations);

        assertThatThrownBy(() -> kafkaConsumer.listen(record))
                .isInstanceOf(ConstraintViolationException.class);

        verify(validator).validate(paymentDto);
    }

}