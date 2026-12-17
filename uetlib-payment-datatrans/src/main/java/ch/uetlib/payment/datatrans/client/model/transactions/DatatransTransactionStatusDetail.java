package ch.uetlib.payment.datatrans.client.model.transactions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.Valid;

import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DatatransTransactionStatusDetail(
        @Nullable @Valid DatatransTransactionStatusDetailInit init,
        @Nullable @Valid DatatransTransactionStatusDetailAuthorize authorize,
        @Nullable @Valid DatatransTransactionStatusDetailSettle settle,
        @Nullable @Valid DatatransTransactionStatusDetailCredit credit,
        @Nullable @Valid DatatransTransactionStatusDetailCancel cancel,
        @Nullable @Valid DatatransTransactionStatusDetailFail fail) {}
