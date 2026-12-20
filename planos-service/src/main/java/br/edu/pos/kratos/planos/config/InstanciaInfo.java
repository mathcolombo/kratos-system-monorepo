package br.edu.pos.kratos.planos.config;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

// Identifica qual instância respondeu, para comprovar o Load Balancing
@Component
public class InstanciaInfo {

    private final Environment environment;

    public InstanciaInfo(Environment environment) {
        this.environment = environment;
    }

    public String porta() {
        return environment.getProperty("local.server.port", "desconhecida");
    }

    public String origem() {
        return "planos-service:" + porta();
    }
}
