package vn.daugia.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.daugia.service.SpDao;

@Component
public class PhienScheduler {
    private static final Logger log = LoggerFactory.getLogger(PhienScheduler.class);
    private final SpDao spDao;
    private final int paymentTimeoutHours;

    public PhienScheduler(SpDao spDao,
                          @Value("${app.order-payment-timeout-hours:48}") int paymentTimeoutHours) {
        this.spDao = spDao;
        this.paymentTimeoutHours = paymentTimeoutHours;
    }

    @Scheduled(fixedDelay = 5000)
    public void tick() {
        try {
            spDao.capNhatPhien();
        } catch (Exception ex) {
            log.warn("Lỗi cập nhật phiên định kỳ: {}", ex.getMessage());
        }
        try {
            spDao.huyDonQuaHan(paymentTimeoutHours);
        } catch (Exception ex) {
            log.warn("Lỗi huỷ đơn quá hạn định kỳ: {}", ex.getMessage());
        }
    }
}
