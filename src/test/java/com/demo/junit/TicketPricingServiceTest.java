package com.demo.junit;

import com.demo.service.TicketPricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - TicketPricingService Unit Tests (TC_JU_22 - TC_JU_29)")
class TicketPricingServiceTest {

    private TicketPricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new TicketPricingService();
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -50000.0})
    @DisplayName("TC_JU_22: Tính tiền thất bại khi ticketPrice <= 0 (BR-PRICE-01)")
    void testCalculateTotalInvalidTicketPrice(double invalidPrice) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.calculateTotal(invalidPrice, 2, null),
                "Giá vé <= 0 phải ném IllegalArgumentException"
        );
        assertEquals("Giá vé phải lớn hơn 0", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3})
    @DisplayName("TC_JU_23: Tính tiền thất bại khi quantity < 1 (BR-PRICE-01)")
    void testCalculateTotalInvalidQuantity(int invalidQuantity) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.calculateTotal(100_000, invalidQuantity, null),
                "Số lượng vé < 1 phải ném IllegalArgumentException"
        );
        assertEquals("Số lượng vé phải >= 1", ex.getMessage());
    }

    @ParameterizedTest(name = "qty={0} -> expectedTotal={1}")
    @CsvSource({
            "1, 100000",
            "3, 300000",
            "4, 360000",
            "7, 630000",
            "8, 680000",
            "10, 850000"
    })
    @DisplayName("TC_JU_24: Giảm giá theo bậc số lượng vé 1-3 (0%), 4-7 (10%), >=8 (15%) (BR-PRICE-02)")
    void testBulkDiscountTiersWithoutPromo(int quantity, double expectedTotal) {
        double actual = pricingService.calculateTotal(100_000, quantity, null);
        assertEquals(expectedTotal, actual,
                "Tổng tiền với giá 100.000 và số lượng " + quantity + " không khớp bậc giảm giá");
    }

    @Test
    @DisplayName("TC_JU_25: Mã POPCORN20 dưới ngưỡng (< 400k) và đạt ngưỡng (>= 400k) (BR-PRICE-03)")
    void testPopcorn20ThresholdAndCaseInsensitive() {
        // 100_000 * 4 * 0.90 = 360_000 (< 400_000 -> không giảm thêm, không ném lỗi)
        double belowThreshold = pricingService.calculateTotal(100_000, 4, "POPCORN20");
        assertEquals(360_000.0, belowThreshold,
                "POPCORN20 khi afterBulk < 400.000 không được giảm thêm");

        // 100_000 * 5 * 0.90 = 450_000 (>= 400_000 -> giảm 20% = 90_000 -> còn 360_000)
        double eligible = pricingService.calculateTotal(100_000, 5, " popcorn20 ");
        assertEquals(360_000.0, eligible,
                "POPCORN20 viết thường có khoảng trắng khi afterBulk = 450.000 phải giảm 20% còn 360.000");
    }

    @Test
    @DisplayName("TC_JU_26: Mã POPCORN20 áp dụng trần giảm giá tối đa 150.000 VNĐ (BR-PRICE-03)")
    void testPopcorn20MaxCap() {
        // 150_000 * 8 = 1_200_000; bulk 15% -> afterBulk = 1_020_000
        // 20% của 1_020_000 = 204_000 > MAX_CAP 150_000 -> chỉ giảm 150_000 -> 870_000
        double actual = pricingService.calculateTotal(150_000, 8, "POPCORN20");
        assertEquals(870_000.0, actual,
                "Mức giảm POPCORN20 phải bị chặn tối đa ở 150.000 VNĐ (tổng 870.000)");
    }

    @Test
    @DisplayName("TC_JU_27: Mã MEMBER10 dưới ngưỡng (< 200k) và đạt ngưỡng chưa chạm trần (BR-PRICE-03)")
    void testMember10ThresholdAndNormalDiscount() {
        // 95_000 * 2 = 190_000 (< 200_000 -> không giảm thêm)
        double belowThreshold = pricingService.calculateTotal(95_000, 2, "MEMBER10");
        assertEquals(190_000.0, belowThreshold,
                "MEMBER10 khi afterBulk < 200.000 không được giảm thêm");

        // 100_000 * 3 = 300_000 (>= 200_000 -> giảm 10% = 30_000 -> còn 270_000)
        double eligible = pricingService.calculateTotal(100_000, 3, " member10 ");
        assertEquals(270_000.0, eligible,
                "MEMBER10 khi afterBulk = 300.000 phải giảm 10% còn 270.000");
    }

    @Test
    @DisplayName("TC_JU_28 [R-01]: Mã MEMBER10 phải áp trần giảm giá tối đa 80.000 VNĐ (BR-PRICE-03)")
    void testMember10MaxCap() {
        // 200_000 * 5 = 1_000_000; bulk 10% -> afterBulk = 900_000
        // 10% của 900_000 = 90_000 > MAX_CAP 80_000 -> theo BR-PRICE-03 chỉ được giảm 80_000 -> 820_000
        double actual = pricingService.calculateTotal(200_000, 5, "MEMBER10");
        assertEquals(820_000.0, actual,
                "Vi phạm BR-PRICE-03 (R-01): Mã MEMBER10 phải giới hạn mức giảm tối đa 80.000 VNĐ (kỳ vọng 820.000)");
    }

    @Test
    @DisplayName("TC_JU_29: Mã khuyến mãi không hợp lệ ném lỗi & làm tròn kết quả Math.round (BR-PRICE-03, BR-PRICE-04)")
    void testInvalidPromoCodeAndRounding() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.calculateTotal(100_000, 2, "VIP50"),
                "Mã khuyến mãi không tồn tại phải ném IllegalArgumentException"
        );
        assertEquals("Mã khuyến mãi không hợp lệ", ex.getMessage());

        double rounded = pricingService.calculateTotal(33_333.6, 1, "   ");
        assertEquals(33_334.0, rounded,
                "Mã khuyến mãi chỉ gồm khoảng trắng phải bị bỏ qua và tổng tiền phải làm tròn bằng Math.round");
    }
}
