package mx.att.digital.api.tmf632.services;

import lombok.*;
import mx.att.digital.api.tmf632.models.ProductOrderDomain;

import java.math.BigDecimal;

/**
 * V1.0 Conservative, minimal mapping for TMF632 ProductOrder.
 * - No invented data; only connector fields + minimal fixed values where allowed.
 * - Covers: GET /productOrder/{id}
 * - Two inputs: PrepaidPayload and PostpaidPayload (minimal DTOs matching connectors' minimum fields).
 */
public final class ProductOrderMapper {

    private ProductOrderMapper() {}

    // ====== PREPAID ======

    /**
     * DTO representing the minimum payload from prepaid connector.
     */
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PrepaidPayload {
        private String transactionId;
        private String msisdn;
        private BigDecimal amount;
        private String currency;
        private String status;     // e.g., SUCCESS
        private String timestamp;  // e.g., 2025-11-25T09:00:00
    }

    /**
     * Converts a prepaid payload to ProductOrderDomain.
     *
     * @param p the prepaid payload
     * @return the product order domain object, or null if invalid
     */
    public static ProductOrderDomain fromPrepaid(PrepaidPayload p) {
        if (p == null || isBlank(p.getTransactionId())) return null;

        ProductOrderDomain.ProductOfferingRef poRef =
            ProductOrderDomain.ProductOfferingRef.builder().id("PO-PREPAID-TOPUP").build();

        ProductOrderDomain.Product product = ProductOrderDomain.Product.builder()
            .id(p.getTransactionId())
            .name("Recarga prepago")
            .productOffering(poRef)
            .build();

        ProductOrderDomain.OrderItem item = ProductOrderDomain.OrderItem.builder()
            .id(p.getTransactionId())
            .product(product)
            .quantity(1)
            .price((p.getAmount() != null || p.getCurrency() != null)
                    ? ProductOrderDomain.Price.builder()
                        .amount(p.getAmount())
                        .currency(p.getCurrency())
                        .build()
                    : null)
            .build();

        // Feature MSISDN (solo si viene)
        if (!isBlank(p.getMsisdn())) {
            item.getProductFeature().add(
                ProductOrderDomain.ProductFeature.builder()
                    .name("MSISDN").value(p.getMsisdn()).build()
            );
        }

        ProductOrderDomain.PartyRef party = null;
        if (!isBlank(p.getMsisdn())) {
            party = ProductOrderDomain.PartyRef.builder().id(p.getMsisdn()).build();
        }

        ProductOrderDomain po = ProductOrderDomain.builder()
            .id(p.getTransactionId())
            .status(normalizeStatus(p.getStatus()))
            .orderDate(appendZ(p.getTimestamp()))
            .build();

        po.getOrderItem().add(item);
        if (party != null) {
            po.getParty().add(party);
        }

        return po;
    }

    // ====== POSTPAID ======

    /**
     * DTO representing the minimum payload from postpaid connector.
     */
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PostpaidPayload {
        private String orderId;
        private String customerId;
        private String serviceId;
        private String status;     // e.g., ACTIVATED | PENDING
        private String timestamp;  // e.g., 2025-11-25T09:05:00
    }

    /**
     * Converts a postpaid payload to ProductOrderDomain.
     *
     * @param p the postpaid payload
     * @return the product order domain object, or null if invalid
     */
    public static ProductOrderDomain fromPostpaid(PostpaidPayload p) {
        if (p == null || isBlank(p.getOrderId())) return null;

        ProductOrderDomain.ProductOfferingRef poRef =
            ProductOrderDomain.ProductOfferingRef.builder().id("PO-POSTPAID-SERVICE").build();

        ProductOrderDomain.Product product = ProductOrderDomain.Product.builder()
            .id(p.getServiceId())
            .name("Servicio pospago")
            .productOffering(poRef)
            .build();

        ProductOrderDomain.OrderItem item = ProductOrderDomain.OrderItem.builder()
            .id(p.getOrderId())
            .product(product)
            .quantity(1)
            .build();

        // Feature serviceId (solo si viene)
        if (!isBlank(p.getServiceId())) {
            item.getProductFeature().add(
                ProductOrderDomain.ProductFeature.builder()
                    .name("serviceId").value(p.getServiceId()).build()
            );
        }

        ProductOrderDomain.PartyRef party = null;
        if (!isBlank(p.getCustomerId())) {
            party = ProductOrderDomain.PartyRef.builder().id(p.getCustomerId()).build();
        }

        ProductOrderDomain po = ProductOrderDomain.builder()
            .id(p.getOrderId())
            .status(normalizeStatus(p.getStatus()))
            .orderDate(appendZ(p.getTimestamp()))
            .build();

        po.getOrderItem().add(item);
        if (party != null) {
            po.getParty().add(party);
        }

        return po;
    }

    // ====== helpers ======
    private static String normalizeStatus(String raw) {
        if (raw == null) return "failed";
        String v = raw.trim().toUpperCase();
        if (v.equals("SUCCESS") || v.equals("ACTIVATED") || v.equals("DONE")) return "completed";
        if (v.equals("PENDING") || v.equals("PROCESSING")) return "inProgress";
        return "failed";
    }

    private static String appendZ(String ts) {
        if (isBlank(ts)) return null;
        return ts.endsWith("Z") ? ts : ts + "Z";
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
