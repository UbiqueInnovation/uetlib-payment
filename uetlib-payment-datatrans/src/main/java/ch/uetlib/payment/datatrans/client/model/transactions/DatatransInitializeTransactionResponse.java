package ch.uetlib.payment.datatrans.client.model.transactions;

import static java.util.Objects.requireNonNull;

import ch.uetlib.core.validator.ExactlyOneNotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

import org.jspecify.annotations.Nullable;

/**
 * @param redirectUrl not set in response from datatrans, but returned as header `Location` and set
 *     by the DatatransTransactionsClient. Also not set when the transaction was initialized with
 *     {@code option.returnMobileToken=true} instead of a redirect flow.
 * @param mobileToken set by datatrans when the transaction was initialized with {@code
 *     option.returnMobileToken=true}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@ExactlyOneNotNull(fields = {"redirectUrl", "mobileToken"})
public record DatatransInitializeTransactionResponse(
        @JsonProperty(required = true) @NotBlank String transactionId,
        @Nullable @NotBlank String redirectUrl,
        @Nullable String mobileToken) {

    public static DatatransInitializeTransactionResponseBuilder builder() {
        return DatatransInitializeTransactionResponseBuilder.builder();
    }

    public DatatransInitializeTransactionResponseBuilder toBuilder() {
        return new DatatransInitializeTransactionResponseBuilder(this);
    }

    public static final class DatatransInitializeTransactionResponseBuilder {
        private @Nullable String transactionId;
        private @Nullable String redirectUrl;
        private @Nullable String mobileToken;

        private DatatransInitializeTransactionResponseBuilder() {}

        private DatatransInitializeTransactionResponseBuilder(
                final DatatransInitializeTransactionResponse other) {
            this.transactionId = other.transactionId();
            this.redirectUrl = other.redirectUrl();
            this.mobileToken = other.mobileToken();
        }

        public static DatatransInitializeTransactionResponseBuilder builder() {
            return new DatatransInitializeTransactionResponseBuilder();
        }

        public DatatransInitializeTransactionResponseBuilder transactionId(
                final String transactionId) {
            this.transactionId = transactionId;
            return this;
        }

        public DatatransInitializeTransactionResponseBuilder redirectUrl(final String redirectUrl) {
            this.redirectUrl = redirectUrl;
            return this;
        }

        public DatatransInitializeTransactionResponseBuilder mobileToken(final String mobileToken) {
            this.mobileToken = mobileToken;
            return this;
        }

        public DatatransInitializeTransactionResponse build() {
            requireNonNull(transactionId, "transactionId must not be null");

            return new DatatransInitializeTransactionResponse(
                    transactionId, redirectUrl, mobileToken);
        }
    }
}
