package ch.uetlib.payment.datatrans.client.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import ch.uetlib.payment.datatrans.client.model.transactions.*;
import ch.uetlib.payment.datatrans.client.service.feign.DatatransTransactionsFeignClient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.net.URI;

@ExtendWith(MockitoExtension.class)
class DatatransTransactionClientTest {

    @Mock private DatatransTransactionsFeignClient feignClient;

    @InjectMocks private DatatransTransactionClient client;

    @Test
    void initializeTransaction_extractsLocationHeaderAndSetsRedirectUrl() {
        final var request =
                DatatransInitializeTransaction.builder()
                        .currency(DatatransCurrency.CHF)
                        .refno("REF-123")
                        .amount(1000L)
                        .build();

        final var mockBody =
                DatatransInitializeTransactionResponse.builder()
                        .transactionId("240313170447077783")
                        .redirectUrl("placeholder")
                        .build();

        final var headers = new HttpHeaders();
        headers.setLocation(
                URI.create("https://pay.sandbox.datatrans.com/v1/start/240313170447077783"));

        final var feignResponse = ResponseEntity.ok().headers(headers).body(mockBody);

        when(feignClient.initializeTransaction(request, null)).thenReturn(feignResponse);

        final var result = client.initializeTransaction(request);

        assertThat(result).isNotNull();
        assertThat(result.transactionId()).isEqualTo("240313170447077783");
        assertThat(result.redirectUrl())
                .isEqualTo("https://pay.sandbox.datatrans.com/v1/start/240313170447077783");

        verify(feignClient).initializeTransaction(request, null);
    }

    @Test
    void initializeTransaction_mobileTokenFlowWithoutLocationHeader() {
        final var request =
                DatatransInitializeTransaction.builder()
                        .currency(DatatransCurrency.CHF)
                        .refno("REF-123")
                        .amount(1000L)
                        .option(
                                DatatransInitializeTransactionOption.builder()
                                        .returnMobileToken(true)
                                        .build())
                        .build();

        final var mockBody =
                DatatransInitializeTransactionResponse.builder()
                        .transactionId("240313170447077783")
                        .mobileToken("mobile-token")
                        .build();

        final var feignResponse = ResponseEntity.ok().body(mockBody);

        when(feignClient.initializeTransaction(request, null)).thenReturn(feignResponse);

        final var result = client.initializeTransaction(request);

        assertThat(result.transactionId()).isEqualTo("240313170447077783");
        assertThat(result.mobileToken()).isEqualTo("mobile-token");
        assertThat(result.redirectUrl()).isNull();
    }

    @Test
    void initializeTransaction_mobileTokenFlowButNoMobileToken_throws() {
        final var request =
                DatatransInitializeTransaction.builder()
                        .currency(DatatransCurrency.CHF)
                        .refno("REF-123")
                        .amount(1000L)
                        .option(
                                DatatransInitializeTransactionOption.builder()
                                        .returnMobileToken(true)
                                        .build())
                        .build();

        final var mockBody =
                DatatransInitializeTransactionResponse.builder()
                        .transactionId("240313170447077783")
                        .build();

        when(feignClient.initializeTransaction(request, null))
                .thenReturn(ResponseEntity.ok().body(mockBody));

        assertThatThrownBy(() -> client.initializeTransaction(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("missing the mobileToken");
    }

    @Test
    void initializeTransaction_redirectFlowButNoRedirectUrl_throws() {
        final var request =
                DatatransInitializeTransaction.builder()
                        .currency(DatatransCurrency.CHF)
                        .refno("REF-123")
                        .amount(1000L)
                        .build();

        final var mockBody =
                DatatransInitializeTransactionResponse.builder()
                        .transactionId("240313170447077783")
                        .build();

        when(feignClient.initializeTransaction(request, null))
                .thenReturn(ResponseEntity.ok().body(mockBody));

        assertThatThrownBy(() -> client.initializeTransaction(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("missing the redirectUrl");
    }

    @Test
    void initializeTransaction_withIdempotencyKey_passesHeaderToFeignClient() {
        final var request =
                DatatransInitializeTransaction.builder()
                        .currency(DatatransCurrency.CHF)
                        .refno("REF-123")
                        .amount(1000L)
                        .build();

        final var mockBody =
                DatatransInitializeTransactionResponse.builder()
                        .transactionId("240313170447077783")
                        .mobileToken("mobile-token")
                        .build();

        final var headers = new HttpHeaders();
        headers.setLocation(
                URI.create("https://pay.sandbox.datatrans.com/v1/start/240313170447077783"));

        final var feignResponse = ResponseEntity.ok().headers(headers).body(mockBody);

        when(feignClient.initializeTransaction(request, "conversation-1"))
                .thenReturn(feignResponse);

        final var result = client.initializeTransaction(request, "conversation-1");

        assertThat(result.transactionId()).isEqualTo("240313170447077783");
        assertThat(result.redirectUrl())
                .isEqualTo("https://pay.sandbox.datatrans.com/v1/start/240313170447077783");

        verify(feignClient).initializeTransaction(request, "conversation-1");
    }

    @Test
    void initializeTransaction_withoutIdempotencyKey_omitsHeader() {
        final var request =
                DatatransInitializeTransaction.builder()
                        .currency(DatatransCurrency.CHF)
                        .refno("REF-123")
                        .amount(1000L)
                        .build();

        final var mockBody =
                DatatransInitializeTransactionResponse.builder()
                        .transactionId("240313170447077783")
                        .build();

        final var headers = new HttpHeaders();
        headers.setLocation(
                URI.create("https://pay.sandbox.datatrans.com/v1/start/240313170447077783"));

        final var feignResponse = ResponseEntity.ok().headers(headers).body(mockBody);

        when(feignClient.initializeTransaction(request, null)).thenReturn(feignResponse);

        client.initializeTransaction(request, null);

        verify(feignClient).initializeTransaction(request, null);
    }

    @Test
    void getTransactionStatus_delegatesToFeignClient() {
        final var trxId = "240313170447077783";
        final var expectedResponse = mock(DatatransTransactionStatusResponse.class);

        when(feignClient.getTransactionStatus(trxId)).thenReturn(expectedResponse);

        final var result = client.getTransactionStatus(trxId);

        assertThat(result).isSameAs(expectedResponse);
        verify(feignClient).getTransactionStatus(trxId);
    }
}
