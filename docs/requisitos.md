# Gocoffe: requisitos e modelagem

**Versão:** 0.3 (três áreas: cliente, funcionário e administrador) · **Data:** 24/12/2026

Itens marcados com **[proposta]** não estavam no pedido original. Foram aceitos em 24/12/2026 e podem ser revistos.

## 1. Problema e objetivo

Em uma cafeteria com atendimento só no balcão, o cliente enfrenta fila para pedir e não sabe quando o café fica pronto. A equipe anota pedidos à mão, perde a ordem da fila e não tem histórico de vendas.

O Gocoffe permite que o cliente peça pelo celular e seja avisado na hora da retirada. A cafeteria ganha um painel para gerenciar cardápio, fila de pedidos e vendas.

O projeto também é um portfólio full stack, publicado em uma VPS da HostGator.

É também um projeto de aprendizado: o autor escreve o código e usa IA para tirar dúvidas, entender o porquê das decisões e revisar.

## 2. Atores

| Ator | Acesso | O que faz |
|---|---|---|
| Cliente | Sem cadastro; informa nome e telefone | Vê o cardápio, pede e acompanha o pedido |
| Funcionário | Login com e-mail e senha, em tablet ou celular | Vê a fila e muda o status dos pedidos |
| Administrador | Login com e-mail e senha, pela web | Gerencia cafés, equipe, pedidos e vendas |

### Permissões

| Ação | Cliente | Funcionário | Administrador |
|---|---|---|---|
| Fazer e acompanhar o próprio pedido | Sim | Não | Não |
| Ver a fila e receber alerta de novo pedido | Não | Sim | Sim |
| Avançar o status do pedido | Não | Sim | Sim |
| Cancelar pedido | Não | Não | Sim |
| Cadastrar, editar e desligar cafés | Não | Não | Sim |
| Consultar vendas | Não | Não | Sim |
| Gerenciar a equipe | Não | Não | Sim |

O login é um só: depois de entrar, o funcionário vai para a fila e o administrador vai para o painel. A API também confere o perfil em cada chamada; esconder o botão na tela não basta.

## 3. Escopo da primeira versão

**Dentro:** cardápio aberto por QR Code, carrinho, pedido, acompanhamento em tempo real, alerta de pedido pronto (também fora do site, com Web Push), fila do funcionário, painel administrativo e histórico de vendas.

**Fora:** pagamento online, entrega em domicílio, controle de quantidade em estoque, várias lojas, cupons, WhatsApp/SMS e variações do produto (tamanho, leite, adicionais).

## 4. Requisitos funcionais

### Funcionário e administração

RF01, RF04, RF05 e RF06 valem para funcionário e administrador. Os demais são só do administrador.

| ID | Requisito |
|---|---|
| RF01 | Entrar e sair do painel com e-mail e senha |
| RF02 | Cadastrar e editar café com nome, descrição, preço e foto |
| RF03 | Ativar ou desativar um café |
| RF04 | Receber novos pedidos em tempo real, com alerta sonoro |
| RF05 | Ver os pedidos em aberto, do mais antigo para o mais novo |
| RF06 | Avançar o status do pedido |
| RF07 | Consultar o histórico de vendas por período, com quantidade de pedidos e total vendido |
| RF08 | Cancelar um pedido, informando o motivo **[proposta]** |
| RF16 | Cadastrar, editar e desativar pessoas da equipe, com perfil de funcionário ou administrador |

### Cliente

| ID | Requisito |
|---|---|
| RF09 | Ver os cafés disponíveis, com foto, descrição e preço |
| RF10 | Adicionar cafés ao carrinho, alterar quantidades e remover itens |
| RF11 | Informar nome e telefone e confirmar o pedido |
| RF12 | Receber o número do pedido e um link de acompanhamento |
| RF13 | Acompanhar o status sem recarregar a página |
| RF14 | Receber o alerta "Olá! Seu pedido #001 está pronto para retirada." |
| RF15 | Ver a confirmação de que o pedido foi entregue |
| RF17 | Permitir notificações e receber o aviso de pedido pronto com o site em segundo plano ou fechado |

## 5. Fluxo do pedido

```mermaid
stateDiagram-v2
    [*] --> RECEIVED: cliente confirma
    RECEIVED --> PREPARING: iniciar preparo
    PREPARING --> READY: pedido pronto
    READY --> DELIVERED: cliente retirou
    RECEIVED --> CANCELED: cancelar (proposta)
    PREPARING --> CANCELED: cancelar (proposta)
    DELIVERED --> [*]
    CANCELED --> [*]
```

| Status no código | Texto na tela | O que o cliente vê |
|---|---|---|
| `RECEIVED` | Pedido recebido | Número do pedido e status |
| `PREPARING` | Em preparação | Status atualizado |
| `READY` | Pronto para retirada | **Alerta com som e mensagem de retirada** |
| `DELIVERED` | Entregue | Confirmação discreta na tela, sem som |
| `CANCELED` | Cancelado | Aviso com o motivo |

O pedido original cita notificação tanto em "entregue" quanto em "pronto". Aqui o alerta principal fica em **Pronto**, quando o cliente ainda precisa agir.

## 6. Regras de negócio

| ID | Regra |
|---|---|
| RN01 | Só cafés ativos aparecem no cardápio e podem ser pedidos. A API confere isso de novo na confirmação. |
| RN02 | O servidor calcula o total. Preços enviados pelo navegador são ignorados. |
| RN03 | O item do pedido guarda o nome e o preço do momento da compra. Mudanças no cardápio não alteram vendas antigas. |
| RN04 | O status segue a ordem do fluxo, sem pular etapas nem voltar. |
| RN05 | O pedido precisa de ao menos um item, com quantidade de 1 a 20 por café **[proposta]**. |
| RN06 | O número exibido (#001) recomeça a cada dia, no fuso da cafeteria **[proposta]**. |
| RN07 | O link de acompanhamento usa um código aleatório, nunca o número do pedido. Assim, ninguém vê o pedido de outra pessoa trocando o número. |
| RN08 | Cafés são desativados, não excluídos, para preservar o histórico. |
| RN09 | Vendas são contadas só com pedidos entregues. |
| RN10 | Reenviar a mesma confirmação (clique duplo ou falha de rede) não cria outro pedido. |
| RN11 | O pagamento é feito no balcão, na retirada **[proposta]**. |
| RN12 | Pessoas da equipe são desativadas, não excluídas, para preservar quem alterou cada pedido. |

## 7. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF01 | Mudanças de status aparecem para o cliente em até 2 segundos, com conexão estável |
| RNF02 | Se a conexão em tempo real cair, a tela reconecta e busca o estado atual, sem perder pedidos |
| RNF03 | Cliente: celular. Funcionário: tablet e celular. Administrador: computador |
| RNF04 | HTTPS, senha com hash, sessão em cookie `HttpOnly` e proteção CSRF |
| RNF05 | Limite de tentativas no login e na criação de pedidos |
| RNF06 | Foto em JPEG, PNG ou WebP, com até 5 MB, validada pelo conteúdo e salva com nome gerado |
| RNF07 | Nome e telefone são dados pessoais (LGPD): visíveis só no painel, fora dos logs e com prazo de retenção definido |
| RNF08 | Backup diário do banco e das fotos, com restauração testada |
| RNF09 | Testes automatizados das regras de negócio e do fluxo completo do pedido |
| RNF10 | Listas que crescem sem limite são paginadas no servidor (ver a seção 9) |

### Limites dos alertas no navegador

- **Som no painel:** navegadores costumam bloquear áudio antes de uma interação. O painel terá um botão "Ativar som" e um aviso visível enquanto ele estiver desligado.
- **Site aberto:** o cliente vê o alerta na página de acompanhamento, com som.
- **Site em segundo plano ou fechado:** o aviso chega por Web Push, se o cliente tiver permitido as notificações. O som segue a configuração do celular.
- **Android:** o sistema acorda o navegador para mostrar o aviso.
- **iPhone:** o Web Push só funciona se o cliente adicionar o site à Tela de Início, a partir do iOS 16.4.
- **Quando pedir a permissão:** só depois da confirmação do pedido, em um botão "Avise-me quando estiver pronto". Quem nega dificilmente volta atrás.
- **Sem permissão:** o cliente acompanha pela página. Um painel no balcão com os números prontos é uma evolução possível **[proposta]**.

## 8. Modelo de dados

```mermaid
erDiagram
    COFFEES ||--o{ ORDER_ITEMS : "aparece em"
    ORDERS ||--|{ ORDER_ITEMS : contem
    ORDERS ||--|{ ORDER_STATUS_HISTORY : registra
    USERS |o--o{ ORDER_STATUS_HISTORY : altera
    ORDERS ||--o{ PUSH_SUBSCRIPTIONS : avisa

    USERS {
        uuid id PK
        varchar name
        varchar email UK
        varchar password_hash
        varchar role "EMPLOYEE ou ADMIN"
        boolean active
        timestamptz created_at
        timestamptz updated_at
    }
    COFFEES {
        uuid id PK
        varchar name
        varchar description
        numeric price "10,2 e maior que zero"
        varchar photo_filename
        boolean active
        timestamptz created_at
        timestamptz updated_at
    }
    ORDERS {
        uuid id PK
        uuid tracking_code UK
        uuid idempotency_key UK
        date order_date "unico com daily_number"
        int daily_number
        varchar customer_name
        varchar customer_phone
        varchar status
        numeric total
        varchar cancellation_reason
        int version "controle de concorrencia"
        timestamptz created_at
        timestamptz updated_at
    }
    ORDER_ITEMS {
        uuid id PK
        uuid order_id FK
        uuid coffee_id FK
        varchar coffee_name "copia da compra"
        numeric unit_price "copia da compra"
        int quantity
    }
    ORDER_STATUS_HISTORY {
        uuid id PK
        uuid order_id FK
        uuid user_id FK "nulo na criacao"
        varchar status
        timestamptz changed_at
    }
    PUSH_SUBSCRIPTIONS {
        uuid id PK
        uuid order_id FK
        varchar endpoint "endereco de envio do navegador"
        varchar p256dh "chave do navegador"
        varchar auth "chave do navegador"
        timestamptz created_at
    }
    DAILY_COUNTERS {
        date counter_date PK
        int last_number
    }
```

- Todos os ids são UUID, para não revelar a sequência dos registros. A aplicação gera o valor; o `DEFAULT gen_random_uuid()` cobre inserções feitas direto no banco. `daily_counters` usa a data como chave.
- As tabelas ficam no plural. Isso também evita `order` e `user`, que são palavras reservadas no PostgreSQL.
- `daily_counters` é incrementada na mesma transação que cria o pedido, para que dois pedidos simultâneos não recebam o mesmo número.
- `version` impede que dois atendentes alterem o mesmo pedido ao mesmo tempo sem perceber.
- `push_subscriptions` guarda só o necessário para enviar o aviso e é apagada quando o pedido é entregue ou cancelado.

### Convenção de idioma

| Em inglês | Em português |
|---|---|
| Classes, métodos e variáveis | Textos das telas |
| Tabelas, colunas e migrations | Mensagens de erro e validação |
| Rotas e campos JSON da API | Documentação e mensagens de commit |

## 9. API

### Pública

| Método | Rota | Uso |
|---|---|---|
| GET | `/api/coffees` | Cardápio ativo |
| GET | `/api/photos/{photoFilename}` | Foto do café, com cache de um ano |
| POST | `/api/orders` | Cria o pedido; exige o cabeçalho `Idempotency-Key` |
| GET | `/api/orders/{trackingCode}` | Estado atual do pedido |
| GET | `/api/orders/{trackingCode}/events` | Atualizações em tempo real |
| POST | `/api/orders/{trackingCode}/push-subscriptions` | Registra o navegador para receber o aviso de pedido pronto |

### Equipe (funcionário ou administrador)

| Método | Rota | Uso |
|---|---|---|
| POST | `/api/login` (não exige sessão) e `/api/logout` | Sessão |
| GET | `/api/me` | Nome, e-mail e perfil de quem está conectado |
| GET | `/api/staff/orders?open=true` | Fila |
| PATCH | `/api/staff/orders/{id}/status` | Avança o status; recebe `version` |
| GET | `/api/staff/orders/events` | Novos pedidos em tempo real |

### Administrativa (só administrador)

| Método | Rota | Uso |
|---|---|---|
| GET, POST | `/api/admin/coffees` | Lista e cadastra |
| PUT | `/api/admin/coffees/{id}` | Edita |
| PUT | `/api/admin/coffees/{id}/photo` | Envia a foto |
| PATCH | `/api/admin/coffees/{id}/active` | Ativa ou desativa |
| POST | `/api/admin/orders/{id}/cancellation` | Cancela com motivo; recebe `version` |
| GET, POST | `/api/admin/users` | Lista e cadastra a equipe |
| PUT | `/api/admin/users/{id}` | Edita, muda o perfil ou desativa |
| GET | `/api/admin/sales?from=&to=&page=&size=` | Histórico paginado e totais do período |

Exemplo de criação:

```json
{
  "customer": { "name": "Ana", "phone": "11999990000" },
  "items": [{ "coffeeId": "8e6eab3d-b69d-46d4-b833-28db150804f7", "quantity": 2 }]
}
```

Erros: `400` dados inválidos, `401` sem login, `403` sem permissão, `404` não encontrado, `409` café indisponível, transição inválida, versão desatualizada, e-mail repetido ou último administrador ativo, `429` excesso de requisições.

### Paginação

A regra é paginar o que cresce sem limite. Listas pequenas ou que precisam aparecer inteiras ficam sem paginação.

| Rota | Pagina? | Motivo |
|---|---|---|
| `GET /api/admin/sales` | **Sim** | Cresce a cada pedido entregue |
| `GET /api/coffees` | Não | O cliente vê o cardápio inteiro, que é pequeno |
| `GET /api/staff/orders?open=true` | Não | Esconder um pedido em outra página faria a equipe esquecê-lo |
| `GET /api/admin/coffees` e `GET /api/admin/users` | Por enquanto, não | São dezenas de itens; rever se passarem de 100 |

**Como funciona:**

- `page` começa em 0; `size` é 20 por padrão, com máximo de 100 **[proposta]**.
- A resposta traz `content`, `page`, `size`, `totalElements` e `totalPages`, em um DTO próprio.
- A ordem é fixa, do mais novo para o mais antigo, com o `id` como desempate. Sem desempate, um item pode se repetir ou sumir entre as páginas.
- Os totais de vendas consideram **todo o período**, não só a página exibida.

## 10. Arquitetura proposta

```mermaid
flowchart LR
    C[Celular do cliente] -->|HTTPS| N[Nginx]
    E[Tablet ou celular do funcionário] -->|HTTPS| N
    A[Painel web do administrador] -->|HTTPS| N
    N --> W[Angular: arquivos estáticos]
    N -->|/api| S[Spring Boot]
    S --> P[(PostgreSQL)]
    S --> F[(Volume de fotos)]
    S -.->|eventos SSE| N
```

| Camada | Escolha | Motivo |
|---|---|---|
| Backend | Java 21 e Spring Boot | Mesma base do seu projeto `java-auth-api` |
| Banco | PostgreSQL e Flyway | Dados relacionais, transações e migrações versionadas |
| Frontend | Angular 22, TypeScript e Tailwind CSS 4 | Um só projeto com três áreas (cliente, funcionário e administrador), cada uma carregada sob demanda e gerada como arquivos estáticos |
| Tempo real | Server-Sent Events (SSE) | Os avisos só vão do servidor para o navegador; é mais simples que WebSocket |
| Login | Sessão em cookie | O SSE nativo do navegador não envia cabeçalho de token; o cookie resolve isso no mesmo domínio |
| Publicação | Docker Compose, Nginx e Let's Encrypt | Ambiente reproduzível, com HTTPS |

Cuidados de implementação:

- Emitir o evento só depois que a transação for gravada.
- Desligar o buffer do Nginx nas rotas de eventos e enviar um sinal periódico para manter a conexão.
- Rodar uma única instância do backend. Mais de uma exigiria um canal compartilhado de eventos.
- Não expor a porta do PostgreSQL na internet.

### VPS da HostGator

Antes de contratar, confirme:

- plano **VPS com acesso root**, não hospedagem compartilhada;
- Ubuntu LTS e permissão para instalar Docker, que a pesquisa não confirmou;
- pelo menos 2 GB de RAM; 4 GB dão mais folga para Java e PostgreSQL. As imagens devem ser geradas fora da VPS;
- domínio ou subdomínio apontado para o IP do servidor.

## 11. Critérios de aceitação principais

1. **Pedido:** dado um café ativo de R$ 8,00, quando o cliente pede 2 unidades, então o total gravado é R$ 16,00 e ele recebe número e link.
2. **Café indisponível:** dado um café no carrinho que foi desativado, quando o cliente confirma, então o pedido é recusado e a tela informa qual item saiu.
3. **Novo pedido:** dado o painel aberto com som ativo, quando chega um pedido, então ele aparece na fila e o som toca, sem recarregar.
4. **Pedido pronto:** dada a página de acompanhamento aberta, quando o funcionário marca Pronto, então o cliente vê o alerta com o número do pedido.
5. **Ordem do status:** dado um pedido recebido, quando alguém tenta marcá-lo como entregue, então a API responde `409` e nada muda.
6. **Preço histórico:** dado um pedido entregue, quando o preço do café muda, então o valor da venda continua igual.
7. **Clique duplo:** dadas duas confirmações com a mesma chave, então existe apenas um pedido.
8. **Privacidade:** dado um código inexistente, quando alguém o consulta, então recebe `404`, sem dados de outros clientes.
9. **Permissão:** dado um funcionário logado, quando ele tenta mudar um preço ou cancelar um pedido, então a API responde `403` e nada muda.
10. **Aviso fora do site:** dado um cliente que permitiu as notificações e saiu do site, quando o funcionário marca Pronto, então o celular mostra o aviso com o número do pedido.

## 12. Etapas de entrega

| Etapa | Entrega | Pronto quando |
|---|---|---|
| 1. Base | Repositório, backend, frontend, banco e testes automáticos no GitHub | O ambiente sobe com um comando |
| 2. Cardápio | Login com perfis, equipe, cadastro com foto e cardápio público | O café cadastrado aparece para o cliente |
| 3. Pedido | Carrinho, confirmação e fila do funcionário | Os critérios 1, 2, 7, 8 e 9 passam |
| 4. Tempo real | Status, alerta sonoro, aviso de pronto e Web Push | Os critérios 3, 4, 5 e 10 passam |
| 5. Vendas | Histórico paginado, filtros e totais | O critério 6 passa e os totais não mudam ao trocar de página |
| 6. Produção | VPS, HTTPS, backup e README com capturas | O fluxo completo funciona no domínio público |

Uma publicação simples já ao fim da etapa 2 reduz o risco de descobrir problemas da VPS só no final.

### Depois da primeira versão

1. **Promoções e fidelidade, ainda na web:** combos, "compre 1, leve 2" e desconto para quem ativar os avisos. Dão ao cliente um motivo para voltar.
2. **Aplicativo do cliente em Kotlin:** Kotlin Multiplatform com Compose Multiplatform, para Android e iPhone, usando a mesma API. As telas do protótipo servem de guia, mas o código em Angular não é reaproveitado.

O aplicativo vem por último porque pouca gente instala um só para pedir um café; ele faz sentido para o cliente frequente. Também tem custo de publicação nas lojas, e a versão para iPhone exige um Mac.

### Bônus: virtual threads

Estudo prático, feito depois da etapa 4, quando pedidos e eventos em tempo real já existirem. Não bloqueia nenhuma entrega.

**Onde usar:** tarefas que passam a maior parte do tempo esperando banco ou rede.

| Parte | Uso |
|---|---|
| Requisições HTTP, como a confirmação de pedidos | Uma virtual thread por requisição, com `spring.threads.virtual.enabled=true` |
| Envio dos eventos SSE | Uma virtual thread por envio, para que um celular com internet lenta não atrase os outros |

**O que elas não resolvem:**

- Não aceleram um pedido isolado nem cálculos; permitem atender mais esperas ao mesmo tempo.
- O limite passa a ser o pool de conexões do banco.
- Não evitam conflitos entre pedidos simultâneos. Numeração, clique duplo e mudança de status continuam protegidos por transação e pelas restrições do banco.

**Passos:**

1. Testar pedidos simultâneos: 50 confirmações ao mesmo tempo geram 50 números diferentes.
2. Medir com threads comuns: tempo de resposta, pedidos por segundo e erros.
3. Ativar as virtual threads e repetir a mesma medição.
4. Enviar os eventos SSE em virtual threads, depois que a transação for gravada e sem inverter a ordem dos eventos de um mesmo pedido.
5. Avaliar a troca do Java 21 pelo 25: o Spring Boot recomenda Java 24 ou mais recente para virtual threads.

**Pronto quando:** o teste de pedidos simultâneos passa nos dois modos e o README mostra a comparação, mesmo que o ganho seja pequeno.

## 13. Decisões

Sugestões aceitas em 24/12/2026 como ponto de partida.

| # | Pergunta | Decisão |
|---|---|---|
| 1 | A stack será Spring Boot e Angular? | Sim |
| 2 | O pagamento será no balcão? | Sim |
| 3 | Pedidos podem ser cancelados? Só pelo administrador? | Sim, só pelo administrador e antes de ficar pronto |
| 4 | A numeração recomeça todo dia? | Sim |
| 5 | O alerta com a página aberta basta na primeira versão? | Não. Revisto em 29/12/2026: a primeira versão inclui Web Push |
| 6 | Haverá um administrador ou vários, com permissões diferentes? | Dois perfis: funcionário e administrador; o primeiro administrador é criado na instalação |
| 7 | Há horário de funcionamento que bloqueie pedidos? | Não na primeira versão |
| 8 | Por quanto tempo guardar nome e telefone? | 90 dias; depois, anonimizar e manter a venda |
| 9 | O cliente usa a web ou um aplicativo? | Web na primeira versão; aplicativo em Kotlin depois das promoções (29/12/2026) |

## Fontes

- [Servidores VPS da HostGator](https://www.hostgator.com.br/servidores-vps)
- [Análise de terceiros sobre os planos VPS da HostGator](https://tudosobrehospedagemdesites.com.br/hostgator/servidor-vps)
- [WebKit: Web Push no iOS e iPadOS](https://webkit.org/blog/13878/web-push-for-web-apps-on-ios-and-ipados)
- [web.dev: perguntas frequentes sobre notificações push](https://web.dev/articles/push-notifications-faq)
- [JetBrains: plataformas do Kotlin Multiplatform](https://github.com/JetBrains/kotlin-multiplatform-dev-docs/blob/master/topics/overview/supported-platforms.md)
