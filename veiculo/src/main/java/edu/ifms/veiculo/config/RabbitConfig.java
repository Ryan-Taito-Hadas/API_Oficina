package edu.ifms.veiculo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

  public static final String EXCHANGE = "oficina.ordem-finalizada";
  public static final String FILA = "veiculo.ordem-finalizada";

  @Bean
  public FanoutExchange exchange() {
    return new FanoutExchange(EXCHANGE);
  }

  @Bean
  public Queue fila() {
    return new Queue(FILA);
  }

  @Bean
  public Binding binding(Queue fila, FanoutExchange exchange) {
    return BindingBuilder.bind(fila).to(exchange);
  }

  @Bean
  public MessageConverter messageConverter() {
    return new JacksonJsonMessageConverter();
  }

}
