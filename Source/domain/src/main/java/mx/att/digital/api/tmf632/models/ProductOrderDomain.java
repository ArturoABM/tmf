package mx.att.digital.api.tmf632.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    /**
     * Represents an order item within a product order.
     * Contains product details, pricing, and features.
     */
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

    /**
     * Represents a product within an order item.
     * Links to a product offering reference.
     */
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Product {
        private String id;
        private String name;
        private ProductOfferingRef productOffering;
    }

    /**
     * Reference to a product offering.
     */
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProductOfferingRef {
        private String id;
    }

    /**
     * Represents pricing information for an order item.
     */
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Price {
        private BigDecimal amount;
        private String currency;
    }

    /**
     * Represents a feature or characteristic of a product.
     */
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProductFeature {
        private String name;
        private String value;
    }

    /**
     * Reference to a party (customer) associated with the order.
     */
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PartyRef {
        private String id;
        @Builder.Default
        private String role = "customer";
    }
}
