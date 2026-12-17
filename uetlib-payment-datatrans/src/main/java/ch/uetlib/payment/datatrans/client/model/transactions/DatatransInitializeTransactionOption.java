package ch.uetlib.payment.datatrans.client.model.transactions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import org.jspecify.annotations.Nullable;

/**
 * @param returnMobileToken Return a mobile token instead of a redirect url. E.g. for the Datatrans
 *     mobile SDK flow.
 * @param createAlias Create an alias for the card used in the transaction.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DatatransInitializeTransactionOption(
        @Nullable Boolean returnMobileToken, @Nullable Boolean createAlias) {

    public static DatatransInitializeTransactionOptionBuilder builder() {
        return new DatatransInitializeTransactionOptionBuilder();
    }

    public DatatransInitializeTransactionOptionBuilder toBuilder() {
        return new DatatransInitializeTransactionOptionBuilder(this);
    }

    public static final class DatatransInitializeTransactionOptionBuilder {
        private @Nullable Boolean returnMobileToken;
        private @Nullable Boolean createAlias;

        private DatatransInitializeTransactionOptionBuilder() {}

        private DatatransInitializeTransactionOptionBuilder(
                final DatatransInitializeTransactionOption other) {
            this.returnMobileToken = other.returnMobileToken();
            this.createAlias = other.createAlias();
        }

        public DatatransInitializeTransactionOptionBuilder returnMobileToken(
                final Boolean returnMobileToken) {
            this.returnMobileToken = returnMobileToken;
            return this;
        }

        public DatatransInitializeTransactionOptionBuilder createAlias(final Boolean createAlias) {
            this.createAlias = createAlias;
            return this;
        }

        public DatatransInitializeTransactionOption build() {
            return new DatatransInitializeTransactionOption(returnMobileToken, createAlias);
        }
    }
}
