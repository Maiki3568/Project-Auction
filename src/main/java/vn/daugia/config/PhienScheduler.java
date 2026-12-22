package vn.daugia.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.daugia.service.SpDao;

@Component
public class PhienScheduler {
    private static final Logger log = LoggerFactory.getLogger(PhienScheduler.class);
    private final SpDao spDao;

    public PhienScheduler(SpDao spDao) {
        this.spDao = spDao;
    }

    @Scheduled(fixedDelay = 5000)
    public void tick() {
        try {
            spDao.capNhatPhien();
        } catch (Exception ex) {
            log.warn("Lỗi cập nhật phiên định kỳ: {}", ex.getMessage());
        }
    }
}
