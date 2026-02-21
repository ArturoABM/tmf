package mx.att.digital.api.tmf632.services;

import mx.att.digital.api.tmf632.models.ProductOrderDomain;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Product order mapper test.
 */
class ProductOrderMapperTest {

    /**
     * Test from prepaid with complete payload.
     */
    @Test
    void testFromPrepaid_WithCompletePayload() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .msisdn("5512345678")
            .amount(new BigDecimal("100.00"))
            .currency("MXN")
            .status("SUCCESS")
            .timestamp("2025-11-25T09:00:00")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNotNull(result);
        assertEquals("TXN-12345", result.getId());
        assertEquals("completed", result.getStatus());
        assertEquals("2025-11-25T09:00:00Z", result.getOrderDate());
        assertEquals(1, result.getOrderItem().size());
        assertEquals(1, result.getParty().size());

        ProductOrderDomain.OrderItem item = result.getOrderItem().get(0);
        assertEquals("TXN-12345", item.getId());
        assertNotNull(item.getPrice());
        assertEquals(new BigDecimal("100.00"), item.getPrice().getAmount());
        assertEquals("MXN", item.getPrice().getCurrency());
    }

    /**
     * Test from prepaid with null payload.
     */
    @Test
    void testFromPrepaid_WithNullPayload() {
        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(null);

        // Assert
        assertNull(result);
    }

    /**
     * Test from prepaid with null transaction id.
     */
    @Test
    void testFromPrepaid_WithNullTransactionId() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId(null)
            .msisdn("5512345678")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNull(result);
    }

    /**
     * Test from prepaid with empty transaction id.
     */
    @Test
    void testFromPrepaid_WithEmptyTransactionId() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("   ")
            .msisdn("5512345678")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNull(result);
    }

    /**
     * Test from prepaid without msisdn.
     */
    @Test
    void testFromPrepaid_WithoutMsisdn() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .amount(new BigDecimal("50.00"))
            .currency("MXN")
            .status("SUCCESS")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNotNull(result);
        assertTrue(result.getParty().isEmpty());
        assertTrue(result.getOrderItem().get(0).getProductFeature().isEmpty());
    }

    /**
     * Test from prepaid with timestamp with z.
     */
    @Test
    void testFromPrepaid_WithTimestampWithZ() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .timestamp("2025-11-25T09:00:00Z")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNotNull(result);
        assertEquals("2025-11-25T09:00:00Z", result.getOrderDate());
    }

    /**
     * Test from postpaid with complete payload.
     */
    @Test
    void testFromPostpaid_WithCompletePayload() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .customerId("CUST-123")
            .serviceId("SRV-456")
            .status("ACTIVATED")
            .timestamp("2025-11-25T09:05:00")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNotNull(result);
        assertEquals("ORD-67890", result.getId());
        assertEquals("completed", result.getStatus());
        assertEquals("2025-11-25T09:05:00Z", result.getOrderDate());
        assertEquals(1, result.getOrderItem().size());
        assertEquals(1, result.getParty().size());

        ProductOrderDomain.OrderItem item = result.getOrderItem().get(0);
        assertEquals("ORD-67890", item.getId());
        assertEquals(1, item.getProductFeature().size());
    }

    /**
     * Test from postpaid with null payload.
     */
    @Test
    void testFromPostpaid_WithNullPayload() {
        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(null);

        // Assert
        assertNull(result);
    }

    /**
     * Test from postpaid with null order id.
     */
    @Test
    void testFromPostpaid_WithNullOrderId() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId(null)
            .customerId("CUST-123")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNull(result);
    }

    /**
     * Test from postpaid with empty order id.
     */
    @Test
    void testFromPostpaid_WithEmptyOrderId() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("   ")
            .customerId("CUST-123")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNull(result);
    }

    /**
     * Test from postpaid without customer id.
     */
    @Test
    void testFromPostpaid_WithoutCustomerId() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .serviceId("SRV-456")
            .status("PENDING")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNotNull(result);
        assertTrue(result.getParty().isEmpty());
    }

    /**
     * Test from postpaid status normalization pending.
     */
    @Test
    void testFromPostpaid_StatusNormalization_Pending() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .status("PENDING")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertEquals("inProgress", result.getStatus());
    }

    /**
     * Test from postpaid status normalization processing.
     */
    @Test
    void testFromPostpaid_StatusNormalization_Processing() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .status("PROCESSING")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertEquals("inProgress", result.getStatus());
    }

    /**
     * Test from postpaid status normalization done.
     */
    @Test
    void testFromPostpaid_StatusNormalization_Done() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .status("DONE")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertEquals("completed", result.getStatus());
    }

    /**
     * Test from postpaid status normalization failed.
     */
    @Test
    void testFromPostpaid_StatusNormalization_Failed() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .status("FAILED")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertEquals("failed", result.getStatus());
    }

    /**
     * Test from prepaid status normalization null status.
     */
    @Test
    void testFromPrepaid_StatusNormalization_NullStatus() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .status(null)
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertEquals("failed", result.getStatus());
    }

    /**
     * Test from prepaid with null amount and currency.
     */
    @Test
    void testFromPrepaid_WithNullAmountAndCurrency() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .msisdn("5512345678")
            .amount(null)
            .currency(null)
            .status("SUCCESS")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNotNull(result);
        assertNull(result.getOrderItem().get(0).getPrice());
    }

    /**
     * Test from prepaid with only amount.
     */
    @Test
    void testFromPrepaid_WithOnlyAmount() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .amount(new BigDecimal("100.00"))
            .currency(null)
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getOrderItem().get(0).getPrice());
        assertEquals(new BigDecimal("100.00"), result.getOrderItem().get(0).getPrice().getAmount());
    }

    /**
     * Test from prepaid with only currency.
     */
    @Test
    void testFromPrepaid_WithOnlyCurrency() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .amount(null)
            .currency("MXN")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getOrderItem().get(0).getPrice());
        assertEquals("MXN", result.getOrderItem().get(0).getPrice().getCurrency());
    }

    /**
     * Test from prepaid with null timestamp.
     */
    @Test
    void testFromPrepaid_WithNullTimestamp() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .timestamp(null)
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNotNull(result);
        assertNull(result.getOrderDate());
    }

    /**
     * Test from prepaid with blank msisdn.
     */
    @Test
    void testFromPrepaid_WithBlankMsisdn() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = ProductOrderMapper.PrepaidPayload.builder()
            .transactionId("TXN-12345")
            .msisdn("   ")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPrepaid(payload);

        // Assert
        assertNotNull(result);
        assertTrue(result.getParty().isEmpty());
        assertTrue(result.getOrderItem().get(0).getProductFeature().isEmpty());
    }

    /**
     * Test from postpaid with null service id.
     */
    @Test
    void testFromPostpaid_WithNullServiceId() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .customerId("CUST-123")
            .serviceId(null)
            .status("ACTIVATED")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNotNull(result);
        assertTrue(result.getOrderItem().get(0).getProductFeature().isEmpty());
    }

    /**
     * Test from postpaid with blank service id.
     */
    @Test
    void testFromPostpaid_WithBlankServiceId() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .customerId("CUST-123")
            .serviceId("   ")
            .status("ACTIVATED")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNotNull(result);
        assertTrue(result.getOrderItem().get(0).getProductFeature().isEmpty());
    }

    /**
     * Test from postpaid with blank customer id.
     */
    @Test
    void testFromPostpaid_WithBlankCustomerId() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .customerId("   ")
            .serviceId("SRV-456")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNotNull(result);
        assertTrue(result.getParty().isEmpty());
    }

    /**
     * Test from postpaid with null timestamp.
     */
    @Test
    void testFromPostpaid_WithNullTimestamp() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .timestamp(null)
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNotNull(result);
        assertNull(result.getOrderDate());
    }

    /**
     * Test from postpaid with blank timestamp.
     */
    @Test
    void testFromPostpaid_WithBlankTimestamp() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .timestamp("   ")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertNotNull(result);
        assertNull(result.getOrderDate());
    }

    /**
     * Test from postpaid status normalization null status.
     */
    @Test
    void testFromPostpaid_StatusNormalization_NullStatus() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .status(null)
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertEquals("failed", result.getStatus());
    }

    /**
     * Test from postpaid status normalization lowercase success.
     */
    @Test
    void testFromPostpaid_StatusNormalization_LowercaseSuccess() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .status("success")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertEquals("completed", result.getStatus());
    }

    /**
     * Test from postpaid status normalization lowercase pending.
     */
    @Test
    void testFromPostpaid_StatusNormalization_LowercasePending() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .status("pending")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertEquals("inProgress", result.getStatus());
    }

    /**
     * Test from postpaid status normalization unknown status.
     */
    @Test
    void testFromPostpaid_StatusNormalization_UnknownStatus() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = ProductOrderMapper.PostpaidPayload.builder()
            .orderId("ORD-67890")
            .status("UNKNOWN")
            .build();

        // Act
        ProductOrderDomain result = ProductOrderMapper.fromPostpaid(payload);

        // Assert
        assertEquals("failed", result.getStatus());
    }

    /**
     * Test prepaid payload all args constructor.
     */
    @Test
    void testPrepaidPayload_AllArgsConstructor() {
        // Arrange & Act
        ProductOrderMapper.PrepaidPayload payload = new ProductOrderMapper.PrepaidPayload(
            "TXN-123", "5512345678", new BigDecimal("100"), "MXN", "SUCCESS", "2025-11-25T09:00:00"
        );

        // Assert
        assertEquals("TXN-123", payload.getTransactionId());
        assertEquals("5512345678", payload.getMsisdn());
        assertEquals(new BigDecimal("100"), payload.getAmount());
        assertEquals("MXN", payload.getCurrency());
        assertEquals("SUCCESS", payload.getStatus());
        assertEquals("2025-11-25T09:00:00", payload.getTimestamp());
    }

    /**
     * Test postpaid payload all args constructor.
     */
    @Test
    void testPostpaidPayload_AllArgsConstructor() {
        // Arrange & Act
        ProductOrderMapper.PostpaidPayload payload = new ProductOrderMapper.PostpaidPayload(
            "ORD-123", "CUST-456", "SRV-789", "ACTIVATED", "2025-11-25T09:00:00"
        );

        // Assert
        assertEquals("ORD-123", payload.getOrderId());
        assertEquals("CUST-456", payload.getCustomerId());
        assertEquals("SRV-789", payload.getServiceId());
        assertEquals("ACTIVATED", payload.getStatus());
        assertEquals("2025-11-25T09:00:00", payload.getTimestamp());
    }

    /**
     * Test prepaid payload setters.
     */
    @Test
    void testPrepaidPayload_Setters() {
        // Arrange
        ProductOrderMapper.PrepaidPayload payload = new ProductOrderMapper.PrepaidPayload();

        // Act
        payload.setTransactionId("TXN-999");
        payload.setMsisdn("5599999999");
        payload.setAmount(new BigDecimal("200"));
        payload.setCurrency("USD");
        payload.setStatus("FAILED");
        payload.setTimestamp("2025-12-01T10:00:00");

        // Assert
        assertEquals("TXN-999", payload.getTransactionId());
        assertEquals("5599999999", payload.getMsisdn());
        assertEquals(new BigDecimal("200"), payload.getAmount());
        assertEquals("USD", payload.getCurrency());
        assertEquals("FAILED", payload.getStatus());
        assertEquals("2025-12-01T10:00:00", payload.getTimestamp());
    }

    /**
     * Test postpaid payload setters.
     */
    @Test
    void testPostpaidPayload_Setters() {
        // Arrange
        ProductOrderMapper.PostpaidPayload payload = new ProductOrderMapper.PostpaidPayload();

        // Act
        payload.setOrderId("ORD-999");
        payload.setCustomerId("CUST-999");
        payload.setServiceId("SRV-999");
        payload.setStatus("PENDING");
        payload.setTimestamp("2025-12-01T10:00:00");

        // Assert
        assertEquals("ORD-999", payload.getOrderId());
        assertEquals("CUST-999", payload.getCustomerId());
        assertEquals("SRV-999", payload.getServiceId());
        assertEquals("PENDING", payload.getStatus());
        assertEquals("2025-12-01T10:00:00", payload.getTimestamp());
    }
}
