package mx.att.digital.api.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Rewrites the short form "/v5/**" into the canonical TMF path "/partyManagement/v5/**".
 * Temporary alias to support gateway calls on /v5 while controllers keep their current base path.
 */
@Configuration
public class ApiPathRewriteFilterConfig {
  private static final String TARGET_PREFIX = "/partyManagement";

    /**
     * Configures a filter that rewrites incoming requests from /v5/** to /partyManagement/v5/**.
     * This allows the gateway to use the short form while maintaining the canonical path internally.
     *
     * @return the configured filter registration bean with the path rewrite filter
     */
    @Bean
  public FilterRegistrationBean<OncePerRequestFilter> apiPathRewriteFilter() {
    FilterRegistrationBean<OncePerRequestFilter> reg = new FilterRegistrationBean<>();
    reg.setFilter(new OncePerRequestFilter() {
      @Override
      protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
          throws ServletException, IOException {
        String uri = request.getRequestURI(); // e.g. "/v5/individual/123"
        if (uri != null && uri.startsWith("/v5/")) {
          String target = TARGET_PREFIX + uri;
          request.getRequestDispatcher(target).forward(request, response);
          return;
        }
        chain.doFilter(request, response);
      }
    });
    reg.setOrder(0);
    return reg;
  }
}
