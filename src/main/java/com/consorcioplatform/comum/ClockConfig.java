package com.consorcioplatform.comum;

import com.consorcioplatform.apuracao.dominio.ApuradorSorteio;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public ApuradorSorteio apuradorSorteio() {
        return new ApuradorSorteio();
    }
}
