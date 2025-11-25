package mx.att.digital.api.tmf632.models;

import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal TMF632 ProductOrder DTO for responses.
 * Only includes the fields required by the conservative V1 mapping.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOrderDomain {
    private String id;
    private String status;       // completed | inProgress | failed
    private String orderDate;    // ISO8601 with 'Z'
    @Builder.Default
    private List<OrderItem> orderItem = new ArrayList<>();
    @Builder.Default
    private List<PartyRef> party = new ArrayList<>();
    @Builder.Default
    private String orderType = "serviceActivation";
    @Builder.Default
    private String priority = "normal";

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OrderItem {
        private String id;
        @Builder.Default
        private String action = "add";
        private Product product;
        @Builder.Default
        private Integer quantity = 1;
        private Price price;
        @Builder.Default
        private List<ProductFeature> productFeature = new ArrayList<>();
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Product {
        private String id;
        private String name;
        private ProductOfferingRef productOffering;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProductOfferingRef {
        private String id;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Price {
        private BigDecimal amount;
        private String currency;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProductFeature {
        private String name;
        private String value;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PartyRef {
        private String id;
        @Builder.Default
        private String role = "customer";
    }
}
