package com.inohub.travel.common.util;

import com.razorpay.*;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RazorpayUtilTest {

    @Mock
    private RazorpayClient razorpayClient;

    @Mock
    private OrderClient orderClient;

    @Mock
    private PaymentClient paymentClient;

    @Mock
    private Order mockOrder;

    @Mock
    private Refund mockRefund;

    @InjectMocks
    private RazorpayUtil razorpayUtil;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(razorpayUtil, "secret", "test_secret_key");
    }

    @Test
    void validatePayment_Success() throws RazorpayException {
        try (MockedStatic<Utils> mockedStatic = mockStatic(Utils.class)) {
            mockedStatic.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString()))
                    .thenReturn(true);

            boolean result = razorpayUtil.validatePayment("order123", "pay123", "signature");

            assertTrue(result);
            mockedStatic.verify(() -> Utils.verifyPaymentSignature(any(JSONObject.class), eq("test_secret_key")));
        }
    }

    @Test
    void validatePayment_InvalidSignature() throws RazorpayException {
        try (MockedStatic<Utils> mockedStatic = mockStatic(Utils.class)) {
            mockedStatic.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString()))
                    .thenReturn(false);

            boolean result = razorpayUtil.validatePayment("order123", "pay123", "invalid_sig");

            assertFalse(result);
        }
    }

    @Test
    void validatePayment_ThrowsException() {
        try (MockedStatic<Utils> mockedStatic = mockStatic(Utils.class)) {
            mockedStatic.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString()))
                    .thenThrow(new RazorpayException("bad signature"));

            RazorpayException ex = assertThrows(RazorpayException.class, () -> {
                razorpayUtil.validatePayment("order123", "pay123", "bad_sig");
            });

            assertEquals("bad signature", ex.getMessage());
        }
    }
}
