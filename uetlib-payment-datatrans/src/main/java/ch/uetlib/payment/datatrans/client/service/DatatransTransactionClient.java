package ch.uetlib.payment.datatrans.client.service;

import ch.uetlib.payment.datatrans.client.model.transactions.DatatransInitializeTransaction;
import ch.uetlib.payment.datatrans.client.model.transactions.DatatransInitializeTransactionResponse;
import ch.uetlib.payment.datatrans.client.model.transactions.DatatransTransactionStatusResponse;
import ch.uetlib.payment.datatrans.client.service.feign.DatatransTransactionsFeignClient;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class DatatransTransactionClient {

    private final DatatransTransactionsFeignClient transactionsFeignClient;

    public DatatransTransactionClient(
            final DatatransTransactionsFeignClient transactionsFeignClient) {
        this.transactionsFeignClient = transactionsFeignClient;
    }

    public DatatransInitializeTransactionResponse initializeTransaction(
            final DatatransInitializeTransaction initializeTransaction) {
        return initializeTransaction(initializeTransaction, null);
    }

    public DatatransInitializeTransactionResponse initializeTransaction(
            final DatatransInitializeTransaction initializeTransaction,
            @Nullable final String idempotencyKey) {
        final var feignResponse =
                transactionsFeignClient.initializeTransaction(
                        initializeTransaction, idempotencyKey);

        final var builder = Objects.requireNonNull(feignResponse.getBody()).toBuilder();

        // The Location header is absent in the mobile-token flow, so only set the redirect url
        // when the header is present.
        final var location = feignResponse.getHeaders().getLocation();
        if (location != null) {
            builder.redirectUrl(location.toString());
        }

        final var response = builder.build();

        final var option = initializeTransaction.option();
        final var returnMobileToken =
                option != null && Boolean.TRUE.equals(option.returnMobileToken());
        if (returnMobileToken && response.mobileToken() == null) {
            throw new IllegalStateException(
                    "Datatrans response for transaction "
                            + response.transactionId()
                            + " is missing the mobileToken, although the transaction was"
                            + " initialized with option.returnMobileToken=true.");
        }
        if (!returnMobileToken && response.redirectUrl() == null) {
            throw new IllegalStateException(
                    "Datatrans response for transaction "
                            + response.transactionId()
                            + " is missing the redirectUrl, although the transaction was"
                            + " initialized without option.returnMobileToken=true.");
        }

        return response;
    }

    public DatatransTransactionStatusResponse getTransactionStatus(final String transactionId) {
        return transactionsFeignClient.getTransactionStatus(transactionId);
    }
}
