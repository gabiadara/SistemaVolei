# Sistema de Gerenciamento de Partidas de Vôlei

## Identificação

- **Nome completo:** Gabriela Adara Amarante
- **Matrícula:** 202410004741

## Sobre o projeto

Sistema de gerenciamento de partidas de vôlei com interface gráfica desenvolvida em Java Swing, seguindo as regras tradicionais do vôlei de quadra (melhor de cinco sets: os quatro primeiros até 25 pontos e o quinto até 15 pontos, sempre com vantagem mínima de 2 pontos).

A aplicação permite cadastrar as equipes, acompanhar a pontuação em tempo real e visualizar o andamento dos sets e o resultado final da partida.

Ao término de cada set e ao encerramento da partida, os eventos (`SET_FINALIZADO` e `PARTIDA_FINALIZADA`) são publicados em formato JSON no tópico `volei-eventos` do **Apache RocketMQ** e consumidos em segundo plano por um `PushConsumer`, exibindo notificações na interface e garantindo a confirmação da mensagem final antes do encerramento da aplicação.

## Tecnologias utilizadas

- **Java 17**
- **Java Swing** (interface gráfica)
- **Maven**
- **Apache RocketMQ Java Client 5.0.7** e **Apache RocketMQ Server 5.3.2**
- **Docker Compose**
- **JUnit 5**
- **Gson** (serialização e leitura de payloads JSON)

## Padrões de projeto

- **Singleton (`GerenciadorPartida`):** garante uma única instância do gerenciador responsável por manter a partida ativa em memória durante a execução.
- **Builder (`PartidaBuilder`):** encapsula a validação das equipes e a montagem do objeto `Partida`.
- **Facade (`PartidaFacade`):** fornece uma interface única e simplificada para a interface gráfica, centralizando a inicialização do RocketMQ, início da partida, registro de pontos, consulta de placar e encerramento seguro.
- **Observer (`ObservadorPartida`, `NotificadorPartida`, `Partida`):** desacopla a regra de negócio da partida da camada de mensageria, notificando o `NotificadorPartida` sempre que um set ou a partida são finalizados para envio ao `RocketMQProducer`.

Documentação detalhada disponível em `doc/PadroesDeProjetoAdara.pdf`.

## Como executar o projeto

Execute os comandos abaixo na raiz do projeto, na seguinte ordem:

1. **Executar os testes automatizados:**

```bash
mvn test
```

Compila o projeto com Java 17 e executa os testes unitários JUnit 5 das regras de pontuação e dos padrões de projeto, sem exigir o RocketMQ em execução.

2. **Iniciar os serviços do Apache RocketMQ:**

```bash
docker compose up -d
```

Inicia os serviços do RocketMQ 5.3.2 (`namesrv`, `broker`, `proxy` e `topic-init`), disponibilizando a comunicação com a aplicação e criando o tópico `volei-eventos` e o grupo consumidor `volei-eventos-consumer`.

3. **Executar a aplicação:**

```bash
mvn exec:java
```

Abre a interface gráfica do sistema, permite cadastrar os nomes das duas equipes e acompanhar a partida até o resultado final.

4. **Encerrar os serviços do Docker após a execução:**

```bash
docker compose down
```

Para e remove os containers e a rede criados pelo Docker Compose.

## Demonstração em vídeo

Link do vídeo: https://drive.google.com/file/d/13a6v0dKx5t2LBH40Iekb6RpiXMxX3I2d/view?usp=sharing
