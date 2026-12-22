package demo.ms.payment;

import org.apache.dubbo.config.annotation.DubboService;

@DubboService
public class PaymentServiceImpl implements PaymentService {

    @Override
    public String queryPaymentStatus(String orderId) {
        // 简单的规则：奇数订单号视为已支付，其余未支付
        try {
            long n = Long.parseLong(orderId);
            return (n % 2 == 0) ? "PAID" : "UNPAID";
        } catch (NumberFormatException e) {
            return "UNKNOWN";
        }
    }
}
