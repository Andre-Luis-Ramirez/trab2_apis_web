package br.edu.utfpr.td.tsi.consumidor;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class Consumidor {

	public static final double VALOR_SUSPEITO = 40000.0;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@RabbitListener(queues = RabbitConfig.FILA_TRANSACOES)
	public void escutar(String msg) throws InterruptedException {
		try {
			Transacao transacao = objectMapper.readValue(msg, Transacao.class);

			// Imprime na saida padrao os dados da transacao recebida
			System.out.println(transacao);

			// Simula espera programada de 1 segundo por transacao
			Thread.sleep(1000);

			// Transacoes com valor >= R$ 40.000 sao notificadas via exchange fanout
			double valor = Double.parseDouble(transacao.getValor());
			if (valor >= VALOR_SUSPEITO) {
				rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_SUSPEITAS, "", msg);
			}

		} catch (InterruptedException e) {
			throw e;
		} catch (Exception e) {
			System.err.println("Erro ao processar mensagem: " + e.getMessage());
		}
	}

}
