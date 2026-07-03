package br.edu.utfpr.td.tsi.orgao;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ConsumidorOrgao {

	@Value("${orgao.nome}")
	private String nomeOrgao;

	// A fila e definida pela propriedade 'orgao.fila'
	// (policia.federal ou receita.federal)
	@RabbitListener(queues = "${orgao.fila}")
	public void escutar(String msg) {
		System.out.println(nomeOrgao);
		System.out.println("Processando transação suspeita: " + msg);
	}

}
