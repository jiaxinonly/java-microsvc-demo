package demo.ms.payment;

/**
 * 支付服务 Dubbo 接口。order-service 通过 Dubbo RPC 调用 payment-service 的实现。
 */
public interface PaymentService {

    /**
     * 查询某笔订单的支付状态。
     *
     * @param orderId 订单号
     * @return 支付状态，例如 PAID / UNPAID
     */
    String queryPaymentStatus(String orderId);
}
