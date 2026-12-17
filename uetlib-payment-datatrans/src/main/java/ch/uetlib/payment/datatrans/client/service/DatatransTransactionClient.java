package ch.uetlib.payment.datatrans.client.service;

import static java.util.Objects.requireNonNull;

import ch.uetlib.payment.datatrans.client.model.transactions.DatatransInitializeTransaction;
import ch.uetlib.payment.datatrans.client.model.transactions.DatatransInitializeTransactionResponse;
import ch.uetlib.payment.datatrans.client.model.transactions.DatatransTransactionStatusResponse;
import ch.uetlib.payment.datatrans.client.service.feign.DatatransTransactionsFeignClient;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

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

        final var response = requireNonNull(feignResponse.getBody());
        final var transactionId = response.transactionId();

        final var option = initializeTransaction.option();
        final var returnMobileToken =
                option != null && Boolean.TRUE.equals(option.returnMobileToken());
        if (returnMobileToken) {
            if (response.mobileToken() == null) {
                throw new IllegalStateException(
                        "Datatrans response for transaction "
                                + transactionId
                                + " is missing the mobileToken, although the transaction was"
                                + " initialized with option.returnMobileToken=true.");
            }

            return response;
        }

        final var location = feignResponse.getHeaders().getLocation();
        if (location == null) {
            throw new IllegalStateException(
                    "Datatrans response for transaction "
                            + transactionId
                            + " is missing the redirectUrl, although the transaction was"
                            + " initialized without option.returnMobileToken=true.");
        }

        return response.toBuilder().redirectUrl(location.toString()).build();
    }

    public DatatransTransactionStatusResponse getTransactionStatus(final String transactionId) {
        return transactionsFeignClient.getTransactionStatus(transactionId);
    }
}
