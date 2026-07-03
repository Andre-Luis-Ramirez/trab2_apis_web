package br.edu.utfpr.td.tsi.produtor;

import java.util.List;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class Main {

	public static void main(String[] args) {
		SpringApplication.run(Main.class, args);
	}

	@Autowired
	private ProdutorMsg produtorMsg;

	@Autowired
	private LeitorCSV leitorCSV;

	@Value("${arquivo.csv}")
	private String arquivoCsv;

	// Declara a fila de transacoes financeiras no broker (durable)
	@Bean
	public Queue filaTransacoes() {
		return new Queue(ProdutorMsg.FILA_TRANSACOES, true);
	}

	@PostConstruct
	public void init() {
		System.out.println("Lendo arquivo CSV: " + arquivoCsv);
		List<Transacao> transacoes = leitorCSV.ler(arquivoCsv);
		System.out.println("Total de transacoes lidas: " + transacoes.size());

		for (Transacao t : transacoes) {
			produtorMsg.enviar(t);
		}

		System.out.println("Todas as transacoes foram enviadas para a fila '"
				+ ProdutorMsg.FILA_TRANSACOES + "'");
	}

}
