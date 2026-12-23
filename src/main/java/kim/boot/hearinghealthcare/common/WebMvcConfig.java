package kim.boot.hearinghealthcare.common;

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    // Only the actual React Router page paths are forwarded; API and asset paths are excluded.
    public static final List<String> UI_ROUTES = List.of(
            "/", "/signup", "/login", "/mypage", "/mypage/password", "/mypage/withdraw",
            "/products", "/notices", "/faqs", "/company-info", "/hearing-aids",
            "/hearing-aids/{id}/settings", "/hearing-aids/{id}/usage-logs", "/hearing-aids/{id}/status-logs",
            "/hearing-tests", "/hearing-tests/{id}/results", "/feedbacks", "/inquiries",
            "/ai", "/ml", "/ml/results", "/recommendations", "/ml/noise-environment", "/ml/hearing-change",
            "/ml/setting-recommendation", "/ml/device-anomaly", "/ml/hearing-pattern", "/ml/user-environment",
            "/ml/abnormal-usage", "/admin", "/admin/products", "/admin/notices", "/admin/faqs",
            "/admin/company-info", "/admin/inquiries", "/admin/status-verification");

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String path : UI_ROUTES) {
            registry.addViewController(path).setViewName("forward:/index.html");
        }
    }
}
