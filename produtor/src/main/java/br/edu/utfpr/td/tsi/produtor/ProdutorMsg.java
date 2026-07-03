package br.edu.utfpr.td.tsi.produtor;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class ProdutorMsg {

	public static final String FILA_TRANSACOES = "transacoes.financeiras";

	@Autowired
	private RabbitTemplate rabbitTemplate;

	private final ObjectMapper objectMapper = new ObjectMapper();

	public void enviar(Transacao transacao) {
		try {
			String json = objectMapper.writeValueAsString(transacao);
			rabbitTemplate.convertAndSend(FILA_TRANSACOES, json);
		} catch (JsonProcessingException e) {
			System.err.println("Erro ao serializar transacao: " + e.getMessage());
		}
	}

}
