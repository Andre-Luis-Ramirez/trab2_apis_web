package br.edu.utfpr.td.tsi.produtor;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class LeitorCSV {

	public List<Transacao> ler(String caminho) {
		List<Transacao> transacoes = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(caminho))) {
			String linha = reader.readLine(); // pula o cabecalho

			while ((linha = reader.readLine()) != null) {
				if (linha.isBlank())
					continue;

				String[] campos = linha.split(",");
				if (campos.length < 5)
					continue;

				Transacao t = new Transacao(
						campos[0].trim(),
						campos[1].trim(),
						campos[2].trim(),
						campos[3].trim(),
						campos[4].trim());
				transacoes.add(t);
			}
		} catch (IOException e) {
			System.err.println("Erro ao ler o arquivo CSV: " + e.getMessage());
		}

		return transacoes;
	}

}
