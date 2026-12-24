package com.consorcioplatform.comum;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SessaoFilter extends OncePerRequestFilter {

    public static final String HEADER_SESSAO = "X-Session-Id";
    private static final Pattern PADRAO_VALIDO = Pattern.compile("^[a-zA-Z0-9_-]{1,64}$");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        try {
            String header = request.getHeader(HEADER_SESSAO);
            if (header != null && PADRAO_VALIDO.matcher(header.trim()).matches()) {
                SessaoContext.setSessaoId(header.trim());
            } else {
                SessaoContext.setSessaoId(SessaoContext.SESSAO_PADRAO);
            }
            filterChain.doFilter(request, response);
        } finally {
            SessaoContext.limpar();
        }
    }
}
