# Trabalho 2 — APIs e Web Services (TSIN35B)

Aplicação distribuída para processamento de transações financeiras utilizando
troca de mensagens por eventos com o protocolo AMQP e o broker RabbitMQ.

## Arquitetura

```
transacoes.csv ──> [Produtor] ──> fila "transacoes.financeiras" ──> [Consumidor]
                                                                        │
                                                       valor >= R$ 40.000
                                                                        │
                                                                        ▼
                                                exchange fanout "transacoes.suspeitas"
                                                          │                │
                                                          ▼                ▼
                                              fila "policia.federal"  fila "receita.federal"
                                                          │                │
                                                          ▼                ▼
                                              [Polícia Federal]      [Receita Federal]
```

## Módulos

- **produtor** — Lê o arquivo `transacoes.csv` e converte cada registro em um
  evento (JSON), enviado à fila `transacoes.financeiras`.
- **consumidor** — Consome os eventos da fila `transacoes.financeiras`, imprime
  a transação na saída padrão e simula 1 segundo de processamento por transação.
  Transações com valor **igual ou superior a R$ 40.000** são publicadas no
  exchange fanout `transacoes.suspeitas`, que replica a mensagem simultaneamente
  para as filas `policia.federal` e `receita.federal`. Este módulo também declara
  o exchange, as filas e os bindings no broker.
- **consumidor-orgao** — Consumidor dos órgãos notificados. O mesmo executável
  atende Polícia Federal ou Receita Federal, conforme parâmetros.

## Requisitos

- Java 17+
- Maven 3.8+
- RabbitMQ acessível (configurado por padrão para o servidor da disciplina em
  `application.properties`; pode ser alterado para `localhost`)

## Compilação

Em cada módulo (`produtor`, `consumidor`, `consumidor-orgao`):

```
mvn clean package
```

Os JARs executáveis são gerados em `target/`.

## Execução (ordem sugerida para a demonstração)

1. **Consumidor dos órgãos** (dois terminais):

```
java -jar consumidor-orgao/target/consumidor-orgao-0.0.1-SNAPSHOT.jar --orgao.fila=policia.federal --orgao.nome="Policia Federal"
java -jar consumidor-orgao/target/consumidor-orgao-0.0.1-SNAPSHOT.jar --orgao.fila=receita.federal --orgao.nome="Receita Federal"
```

2. **Consumidor principal** (declara exchange/filas/bindings ao iniciar):

```
java -jar consumidor/target/consumidor-0.0.1-SNAPSHOT.jar
```

3. **Produtor** (o arquivo `transacoes.csv` deve estar no diretório atual, ou
   informe outro caminho com `--arquivo.csv=<caminho>`):

```
java -jar produtor/target/produtor-0.0.1-SNAPSHOT.jar
```

Obs.: para demonstrar o acúmulo de 1.000 mensagens na fila (como na saída
esperada do enunciado), execute o Produtor **antes** do Consumidor principal e
observe a fila `transacoes.financeiras` no painel de gerenciamento do RabbitMQ.

## Observações

- A espera de 1 segundo por transação é simulada com `Thread.sleep(1000)` no
  consumidor.
- As mensagens trafegam em formato JSON, ex.:
  `{"codigo":"5","cedente":"Brannigan","pagador":"Crowne","valor":"95334.95","vencimento":"07/11/2021"}`
