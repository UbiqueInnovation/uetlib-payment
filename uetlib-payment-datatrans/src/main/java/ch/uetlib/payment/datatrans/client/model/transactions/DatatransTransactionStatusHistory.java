package ch.uetlib.payment.datatrans.client.model.transactions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

import org.jspecify.annotations.Nullable;

import java.time.ZonedDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DatatransTransactionStatusHistory(
        @JsonProperty(required = true) @NotBlank String action,
        @Nullable Long amount,
        @Nullable Boolean autoSettle,
        @Nullable String source,
        @Nullable ZonedDateTime date,
        @Nullable Boolean success,
        @Nullable String ip) {}
