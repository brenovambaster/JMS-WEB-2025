- [JmsExemploTopic](#jmsexemplotopic)
  - [📋 Sobre o Projeto](#-sobre-o-projeto)
    - [🎯 Problema Resolvido](#-problema-resolvido)
  - [🏗️ Arquitetura](#️-arquitetura)
  - [🚀 Componentes](#-componentes)
    - [1. Produtor: `ProdutorServlet.java`](#1-produtor-produtorservletjava)
    - [2. Assinantes (Message Driven Beans)](#2-assinantes-message-driven-beans)
      - [`AssinanteUm.java`](#assinanteumjava)
      - [`AssinanteDois.java`](#assinantedoisjava)
      - [`AssinanteTres.java`](#assinantetresjava)
  - [⚙️ Pré-requisitos](#️-pré-requisitos)
  - [🔧 Configuração do Servidor WildFly](#-configuração-do-servidor-wildfly)
    - [1. Criar o Tópico JMS](#1-criar-o-tópico-jms)
    - [2. Iniciar o WildFly com perfil completo](#2-iniciar-o-wildfly-com-perfil-completo)
  - [📦 Build e Deploy](#-build-e-deploy)
    - [Via Maven:](#via-maven)
    - [Deploy no WildFly:](#deploy-no-wildfly)
  - [🧪 Testando a Aplicação](#-testando-a-aplicação)
    - [1. Acesse o Servlet Produtor:](#1-acesse-o-servlet-produtor)
    - [2. Envie diferentes tipos de mensagens:](#2-envie-diferentes-tipos-de-mensagens)
    - [3. Verifique os logs do servidor:](#3-verifique-os-logs-do-servidor)
  - [📂 Estrutura do Projeto](#-estrutura-do-projeto)
  - [🔑 Conceitos-Chave](#-conceitos-chave)
    - [Jakarta Messaging (JMS)](#jakarta-messaging-jms)
    - [Topic (Tópico) vs Queue (Fila)](#topic-tópico-vs-queue-fila)
    - [Message Selectors (Filtros)](#message-selectors-filtros)
    - [Message Driven Bean (MDB)](#message-driven-bean-mdb)
  - [🎓 Vantagens do Modelo Topic com JMS](#-vantagens-do-modelo-topic-com-jms)
  - [📚 Tecnologias Utilizadas](#-tecnologias-utilizadas)
  - [🤝 Autores](#-autores)
  - [📄 Licença](#-licença)
  - [🔗 Links Úteis](#-links-úteis)


# JmsExemploTopic

Projeto de exemplo demonstrando o uso de **Jakarta Messaging (JMS) 3.0** com o padrão **Publish-Subscribe (Topic)** em um servidor de aplicação WildFly.

## 📋 Sobre o Projeto

Este projeto implementa um sistema de mensageria assíncrona utilizando tópicos JMS, onde:

- Um **Produtor** (`ProdutorServlet`) envia mensagens para um tópico central
- Múltiplos **Assinantes** (Message Driven Beans) recebem cópias das mensagens
- **Filtros (Message Selectors)** permitem roteamento inteligente de mensagens

### 🎯 Problema Resolvido

Em sistemas distribuídos, é comum precisar notificar múltiplos componentes quando um evento ocorre. Por exemplo, quando uma notícia urgente é publicada:

1. O site deve ser atualizado
2. Emails devem ser enviados
3. Logs de auditoria devem ser gravados
4. Alertas devem ser disparados

**Sem JMS:** O código ficaria acoplado, lento e frágil (se um componente falhar, todos falham).

**Com JMS:** O produtor simplesmente publica a mensagem no tópico, e o servidor entrega cópias para todos os assinantes interessados, de forma assíncrona e desacoplada.

## 🏗️ Arquitetura

```
┌─────────────────┐
│  ProdutorServlet│ (HTTP Servlet)
│  Envia mensagem │
└────────┬────────┘
         │
         ▼
┌─────────────────────┐
│  java:/topic/       │
│  ExemploTopic       │ (Gerenciado pelo WildFly)
└────────┬────────────┘
         │
    ┌────┴────┬──────────────┐
    ▼         ▼              ▼
┌─────────┐ ┌──────────┐ ┌──────────────┐
│Assinante│ │Assinante │ │Assinante Tres│
│   Um    │ │  Dois    │ │  (Filtrado)  │
└─────────┘ └──────────┘ └──────────────┘
```

## 🚀 Componentes

### 1. Produtor: `ProdutorServlet.java`

Servlet acessível via HTTP que:
- Cria mensagens de texto (`TextMessage`)
- Adiciona propriedades customizadas (`tipoNoticia`, `prioridade`)
- Envia para o tópico `java:/topic/ExemploTopic`

**Anotações principais:**
- `@WebServlet`: Expõe o servlet em `/ProdutorServlet`
- `@Inject JMSContext`: Injeta o contexto JMS gerenciado pelo CDI
- `@Resource Topic`: Busca o tópico configurado no servidor

### 2. Assinantes (Message Driven Beans)

#### `AssinanteUm.java`
Recebe **todas** as mensagens do tópico (sem filtros).

#### `AssinanteDois.java`
Também recebe **todas** as mensagens (pode simular um log de auditoria).

#### `AssinanteTres.java`
Recebe **apenas** mensagens que atendem ao filtro:
```java
messageSelector = "tipoNoticia = 'urgente' AND prioridade = 1"
```

**Anotações principais:**
- `@MessageDriven`: Define a classe como um MDB
- `@ActivationConfigProperty`:
  - `destinationLookup`: Nome JNDI do tópico
  - `destinationType`: Define como `jakarta.jms.Topic`
  - `messageSelector`: Filtro SQL-92 (opcional)

## ⚙️ Pré-requisitos

- **Java 11+**
- **Maven 3.6+**
- **WildFly 27+** (ou outro servidor compatível com Jakarta EE 10)
- **NetBeans IDE** (opcional, mas recomendado)

## 🔧 Configuração do Servidor WildFly

### 1. Criar o Tópico JMS

Execute no console do WildFly (CLI):

```bash
/subsystem=messaging-activemq/server=default/jms-topic=ExemploTopic:add(entries=["java:/topic/ExemploTopic"])
```

Ou adicione manualmente no `standalone-full.xml`:

```xml
<jms-topic name="ExemploTopic" entries="java:/topic/ExemploTopic"/>
```

### 2. Iniciar o WildFly com perfil completo

```bash
standalone.bat --server-config=standalone-full.xml
```

## 📦 Build e Deploy

### Via Maven:

```bash
mvn clean package
```

O arquivo `JmsExemploTopic-1.0.war` será gerado em `target`.

### Deploy no WildFly:

1. Copie o WAR para `wildfly/standalone/deployments/`
2. Ou use o console de administração: `http://localhost:9990`
3. Ou pelo NetBeans: botão direito no projeto → **Run**

## 🧪 Testando a Aplicação

### 1. Acesse o Servlet Produtor:

```
http://localhost:8080/JmsExemploTopic-1.0/ProdutorServlet
```

### 2. Envie diferentes tipos de mensagens:

- **Urgente (Prioridade 1):**
  ```
  http://localhost:8080/JmsExemploTopic-1.0/ProdutorServlet?tipo=urgente&prioridade=1
  ```
  → AssinanteTres receberá esta mensagem (filtro ativo)

- **Normal (Prioridade 2):**
  ```
  http://localhost:8080/JmsExemploTopic-1.0/ProdutorServlet?tipo=normal&prioridade=2
  ```
  → Apenas AssinanteUm e AssinanteDois receberão

- **Crítica (Prioridade 1):**
  ```
  http://localhost:8080/JmsExemploTopic-1.0/ProdutorServlet?tipo=critica&prioridade=1
  ```
  → AssinanteTres **não** receberá (tipo diferente de 'urgente')

### 3. Verifique os logs do servidor:

Abra a aba **Output** no NetBeans ou o console do WildFly para ver:

```
>>> ASSINANTE 01 Recebeu: Notícia urgente: ...
>>> ASSINANTE 02 (Auditoria) também leu: ...
>>> ASSINANTE 03 (FILTRADO - Urgente/Alta) recebeu notícia urgente com prioridade 1: ...
```

## 📂 Estrutura do Projeto

```
JmsExemploTopic/
├── pom.xml                           # Configuração Maven
├── src/
│   ├── main/
│   │   ├── java/br/com/brenovambaster/jmsexemplotopic/
│   │   │   ├── ProdutorServlet.java   # Servlet produtor
│   │   │   ├── AssinanteUm.java       # MDB sem filtro
│   │   │   ├── AssinanteDois.java     # MDB sem filtro
│   │   │   └── AssinanteTres.java     # MDB com filtro
│   │   ├── resources/META-INF/
│   │   │   └── persistence.xml        # Configuração JPA (vazia)
│   │   └── webapp/
│   │       ├── index.html             # Página inicial
│   │       └── WEB-INF/
│   │           ├── beans.xml          # Ativa CDI
│   │           └── web.xml            # Configuração web
```

## 🔑 Conceitos-Chave

### Jakarta Messaging (JMS)

API da Jakarta EE para mensageria assíncrona e desacoplada entre componentes.

### Topic (Tópico) vs Queue (Fila)

| Característica    | Topic                 | Queue                    |
| ----------------- | --------------------- | ------------------------ |
| **Modelo**        | Publish-Subscribe     | Point-to-Point           |
| **Destinatários** | Múltiplos (broadcast) | Apenas 1                 |
| **Uso**           | Notificações, eventos | Processamento de tarefas |

### Message Selectors (Filtros)

Sintaxe SQL-92 para filtrar mensagens baseada em propriedades:

```java
// No produtor:
textMessage.setStringProperty("tipoNoticia", "urgente");
textMessage.setIntProperty("prioridade", 1);

// No assinante:
messageSelector = "tipoNoticia = 'urgente' AND prioridade = 1"
```

**Operadores suportados:**
- `=`, `<>`, `<`, `>`, `<=`, `>=`
- `AND`, `OR`, `NOT`
- `BETWEEN`, `IN`, `LIKE`, `IS NULL`

### Message Driven Bean (MDB)

EJB especial que é "acordado" automaticamente pelo servidor quando mensagens chegam:

- Não possui interface de negócio
- Implementa `MessageListener`
- Método `onMessage(Message)` é invocado pelo container

## 🎓 Vantagens do Modelo Topic com JMS

1. **Desacoplamento:** Produtor não conhece os consumidores
2. **Escalabilidade:** Adicione novos assinantes sem modificar o produtor
3. **Resiliência:** Se um assinante falhar, os outros continuam funcionando
4. **Roteamento Inteligente:** Message selectors filtram no servidor (performance)
5. **Assincronismo:** O produtor não espera os consumidores processarem

## 📚 Tecnologias Utilizadas

- **Jakarta EE 10** (Jakarta Servlet, Jakarta Messaging, Jakarta CDI, Jakarta EJB)
- **WildFly 27+** (Servidor de aplicação)
- **Maven 3** (Gerenciamento de dependências)
- **Java 11** (Linguagem de programação)

## 🤝 Autores
- [Artur P Neto]()
- [Breno Vambaster](https://github.com/brenovambaster)
- [Filipe Abner](https://github.com/FilipeAbner)
- [Julia](https://github.com/scognamiglioo)
- [Pablo]()

## 📄 Licença

Este projeto é de código aberto para fins educacionais.

---

## 🔗 Links Úteis

- [Jakarta Messaging Specification](https://jakarta.ee/specifications/messaging/)
- [WildFly Documentation](https://docs.wildfly.org/)
- [Jakarta EE Tutorial](https://eclipse-ee4j.github.io/jakartaee-tutorial/)

