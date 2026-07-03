package br.edu.utfpr.td.tsi.consumidor;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

	public static final String FILA_TRANSACOES = "transacoes.financeiras";
	public static final String EXCHANGE_SUSPEITAS = "transacoes.suspeitas";
	public static final String FILA_POLICIA_FEDERAL = "policia.federal";
	public static final String FILA_RECEITA_FEDERAL = "receita.federal";

	// Fila principal de transacoes financeiras
	@Bean
	public Queue filaTransacoes() {
		return new Queue(FILA_TRANSACOES, true);
	}

	// Exchange do tipo fanout para transacoes suspeitas
	@Bean
	public FanoutExchange exchangeSuspeitas() {
		return new FanoutExchange(EXCHANGE_SUSPEITAS, true, false);
	}

	// Filas dos orgaos notificados
	@Bean
	public Queue filaPoliciaFederal() {
		return new Queue(FILA_POLICIA_FEDERAL, true);
	}

	@Bean
	public Queue filaReceitaFederal() {
		return new Queue(FILA_RECEITA_FEDERAL, true);
	}

	// Bindings: o exchange fanout envia simultaneamente para as duas filas
	@Bean
	public Binding bindingPoliciaFederal() {
		return BindingBuilder.bind(filaPoliciaFederal()).to(exchangeSuspeitas());
	}

	@Bean
	public Binding bindingReceitaFederal() {
		return BindingBuilder.bind(filaReceitaFederal()).to(exchangeSuspeitas());
	}

}
