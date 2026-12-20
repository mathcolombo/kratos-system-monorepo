package br.edu.pos.kratos.planos.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Informa em toda resposta, inclusive nas de erro, qual instância atendeu
@Component
public class InstanciaFilter extends OncePerRequestFilter {

    private final InstanciaInfo instancia;

    public InstanciaFilter(InstanciaInfo instancia) {
        this.instancia = instancia;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.setHeader("X-Instance-Port", instancia.porta());
        chain.doFilter(request, response);
    }
}
