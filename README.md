# Trabalho de Qualidade de Software 
## Grupo RTV: Rafaella Lenzi, Thiago Moutinho e Leonardo Vaz
Este repositório é o ponto central da entrega: todos os artefatos estão linkados abaixo.

## Sistemas sob teste
 
Usamos dois sistemas, que se complementam: o Adopet tem as classes de maior complexidade ciclomática (testes unitários) e a Lanchonete tem interface web (testes manuais e, na Entrega 2, testes de sistema).
 
| Sistema | Repositório do grupo | Repositório de origem |
| --- | --- | --- |
| Adopet (API REST de adoção de animais) | Este repositório | [repo-software-testing-courses/Adopet](https://github.com/repo-software-testing-courses/Adopet) |
| Lanchonete Online (sistema de pedidos) | [RTV-QS/Lanchonete](https://github.com/RTV-QS/Lanchonete) | [repo-software-testing-courses/APS-04-Lanchonete-Online-em-Java](https://github.com/repo-software-testing-courses/APS-04-Lanchonete-Online-em-Java) |

## Entrega 1
 
| Item | Artefato | Link |
| --- | --- | --- |
| 1. Escopo dos sistemas | Plano de Teste, seção 1.1 | [Plano de Teste](https://docs.google.com/document/d/140v4290iqe8Y4YQBjYshYHFi0e81EmsRfP9LbHvgTYg/edit) |
| 2. Testes unitários | Classes de teste e planilhas de casos (ver tabela abaixo) | [`src/test/java`](src/test/java/com/trabappcorp/Adopet/unit) · [`docs/entrega1/testes-unitarios`](docs/entrega1/testes-unitarios) |
| 3. Plano de Teste (IEEE 829) | Documento no Google Docs | [Plano de Teste](https://docs.google.com/document/d/140v4290iqe8Y4YQBjYshYHFi0e81EmsRfP9LbHvgTYg/edit) |
| 4. Testes manuais | Casos e execução, por funcionalidade (ver tabela abaixo) | [`docs/entrega1/testes-manuais`](https://github.com/RTV-QS/Lanchonete/tree/master/docs/entrega1/testes-manuais) |
| 5. Issues | GitHub Issues dos dois forks | [Adopet](https://github.com/RTV-QS/Adopet/issues) · [Lanchonete](https://github.com/RTV-QS/Lanchonete/issues) |
 
### Testes unitários (Adopet)

Toda a suíte roda sem banco de dados, com um único comando:

```bash
mvn test
```

Verificada com JDK 21 e JDK 27. O Mockito 4 não suporta oficialmente JDKs acima do
21; neles a suíte depende da flag `-Dnet.bytebuddy.experimental=true`, já configurada
no surefire do [`pom.xml`](pom.xml) — ver Plano de Teste, seção 4.2. Os testes que apontam defeitos confirmados estão marcados com
`@Disabled` referenciando a issue correspondente, conforme a regra de triagem da
seção 2.3 do Plano de Teste, de forma que a suíte fica verde e os defeitos
seguem rastreáveis.

| Integrante | Classe sob teste | Classe de teste | Casos de teste |
| --- | --- | --- | --- |
| Leonardo Vaz | `AuthenticationResource` | [`AuthenticationResourceTest`](src/test/java/com/trabappcorp/Adopet/unit/AuthenticationResourceTest.java) | [Planilha CT-AU](https://docs.google.com/spreadsheets/d/1GhxLh4pKMCooLMxSzE9t9OwpoMXqXKp_mi8opR8Rtg4/edit?usp=sharing) · [CSV](docs/entrega1/testes-unitarios/casos-teste-CT-AU.csv) |
| Rafaella Lenzi | `AdotantesResource` | [`AdotantesResourceTest`](src/test/java/com/trabappcorp/Adopet/unit/AdotantesResourceTest.java) | [Planilha CT-AR](https://docs.google.com/spreadsheets/d/1APhWzYmzxmuvqNNjlrEM5k-AwzITs-DdwDaY5x-xIso/edit?usp=sharing) · [CSV](docs/entrega1/testes-unitarios/casos-teste-CT-AR.csv) |
| Thiago Moutinho | `PetDAO` | [`PetDAOTest`](src/test/java/com/trabappcorp/Adopet/unit/PetDAOTest.java) | [Planilha CT-PD](https://docs.google.com/spreadsheets/d/1GkhHNag2HELng9fmL7-IeLcRrW7HCyH6v-2yqn9nmfE/edit?gid=653849097#gid=653849097) · [CSV](docs/entrega1/testes-unitarios/casos-teste-CT-PD.csv) |
 
### Testes manuais (Lanchonete)
 
| Integrante | Funcionalidade | Registro |
| --- | --- | --- |
| Rafaella Lenzi | Carrinho e finalização do pedido | TestLink: [relatório de execução](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Carrinho/TestPlanExecutionReportCarrinho.pdf) · [métricas](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Carrinho/GeneralTestPlanReportCarrinho.pdf) · [plano](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Carrinho/TestPlanReportCarrinho.pdf) · [casos (XML)](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Carrinho/testlink-carrinho.xml) · Casos de Teste: [Planilha CT-CR](https://docs.google.com/spreadsheets/d/1g0kw0XVC-zGDFqql9p14jj0e2WOVgpvdOolvmPowzfQ/edit?usp=sharing) · [CSV](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Carrinho/casos-teste-CT-CR.csv) |
| Thiago Moutinho | Consulta do cardápio | TestLink: [relatório de execução](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Cardapio/TestPlanExecutionReportCardapio.pdf) · [métricas](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Cardapio/GeneralTestPlanReportCardapio.pdf) · [plano](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Cardapio/TestPlanReportCardapio.pdf) · [casos (XML)](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Cardapio/testlink-cardapio.xml) · Casos de Teste: [Planilha CT-CM](https://docs.google.com/spreadsheets/d/1s804vJgAWxABjeclZdjeu7lKhMkM5VmKrtJ1LX6WDwA/edit?gid=1149687537#gid=1149687537) · [CSV](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Cardapio/casos-teste-CT-CM.csv) |
| Leonardo Vaz | Cadastro e login do cliente | TestLink: [relatório de execução](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/CadastroLogin/TestPlanExecutionReportCadastroLogin.pdf) · [métricas](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/CadastroLogin/GeneralTestPlanReportCadastroLogin.pdf) · [plano](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/CadastroLogin/TestPlanReportCadastroLogin.pdf) · [casos (XML)](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/CadastroLogin/testlink-cadastro-login.xml) · Casos de Teste: [Planilha CT-AL](https://docs.google.com/spreadsheets/d/1x4TJoBn1zPQOh_yKTHckskp6BNqWBVY8SZEQvnCfwCg/edit?usp=sharing) · [CSV](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/CadastroLogin/casos-teste-CT-AL.csv) · [Verificação de backend](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/CadastroLogin/verificacao-backend-cadastro-login.md) |
 
### Defeitos encontrados

**Adopet (testes unitários)**

| Issue | Resumo | Caso de teste |
| --- | --- | --- |
| [Adopet#2](https://github.com/RTV-QS/Adopet/issues/2) | `updateFiltro` aceita valor negativo como peso máximo | CT-AR-11 |
| [Adopet#3](https://github.com/RTV-QS/Adopet/issues/3) | `updateFiltro` aceita NaN como valor numérico | CT-AR-12 |
| [Adopet#4](https://github.com/RTV-QS/Adopet/issues/4) | `updateFiltro` altera o filtro mesmo quando a requisição é rejeitada | CT-AR-15 |
| [Adopet#5](https://github.com/RTV-QS/Adopet/issues/5) | `getFiltro` retorna 500 quando o filtro contém NaN | CT-AR-20 |
| [Adopet#6](https://github.com/RTV-QS/Adopet/issues/6) | `register` grava o adotante com o login no lugar do nome | CT-AU-19 |
| [Adopet#7](https://github.com/RTV-QS/Adopet/issues/7) | `register` conclui o cadastro sem data de nascimento quando o campo vem vazio | CT-AU-26 |
| [Adopet#8](https://github.com/RTV-QS/Adopet/issues/8) | `register` rejeita data no formato ISO de data (`yyyy-MM-dd`) | CT-AU-28 |
| [Adopet#9](https://github.com/RTV-QS/Adopet/issues/9) | `register` aceita número negativo de animais no cadastro de instituição | CT-AU-36 |
| [Adopet#10](https://github.com/RTV-QS/Adopet/issues/10) | `register` aceita instituição com mais animais do que a capacidade | CT-AU-37 |
| [Adopet#11](https://github.com/RTV-QS/Adopet/issues/11) | `register` aceita instituição sem certificações, embora a coluna seja NOT NULL | CT-AU-38 |
| [Adopet#12](https://github.com/RTV-QS/Adopet/issues/12) | `register` consulta o banco antes de validar os parâmetros da requisição | CT-AU-17 |
| [Adopet#13](https://github.com/RTV-QS/Adopet/issues/13) | `authenticate` devolve a mensagem interna da exceção no corpo da resposta | CT-AU-10 |
| [Adopet#14](https://github.com/RTV-QS/Adopet/issues/14) | Token JWT é emitido sem expiração | CT-AU-11 |
| [Adopet#15](https://github.com/RTV-QS/Adopet/issues/15) | Senha é gravada e comparada em texto puro | CT-AU-43 |

**Lanchonete (testes manuais)**

| Issue | Resumo | Caso de teste |
| --- | --- | --- |
| [Lanchonete#1](https://github.com/RTV-QS/Lanchonete/issues/1) | Valor total do pedido ignora a quantidade dos itens | CT-CR-08 |
| [Lanchonete#2](https://github.com/RTV-QS/Lanchonete/issues/2) | Pedido é criado com o carrinho vazio | CT-CR-09 |
| [Lanchonete#3](https://github.com/RTV-QS/Lanchonete/issues/3) | Forma de pagamento e de entrega não são exigidas nem registradas | CT-CR-10, CT-CR-11 |
| [Lanchonete#4](https://github.com/RTV-QS/Lanchonete/issues/4) | Quantidades do carrinho são perdidas ao recarregar a página | CT-CR-12 |
| [Lanchonete#5](https://github.com/RTV-QS/Lanchonete/issues/5) | Carrinho não é compartilhado entre abas | CT-CR-13 |
| [Lanchonete#6](https://github.com/RTV-QS/Lanchonete/issues/6) | Adicionar o mesmo lanche duas vezes não aumenta a quantidade | CT-CR-14 |
| [Lanchonete#7](https://github.com/RTV-QS/Lanchonete/issues/7) | Pedido é aceito com a lanchonete fechada | CT-CR-15 |
| [Lanchonete#8](https://github.com/RTV-QS/Lanchonete/issues/8) | Cadastro permite usuário duplicado e o dono original perde o acesso à conta | CT-AL-06, CT-AL-07 |
| [Lanchonete#9](https://github.com/RTV-QS/Lanchonete/issues/9) | Login de usuário com apóstrofo falha com erro 500 por SQL concatenado | CT-AL-10 |
| [Lanchonete#10](https://github.com/RTV-QS/Lanchonete/issues/10) | Cadastro não valida nenhum campo: grava cliente com nome ou usuário vazio | CT-AL-03, CT-AL-04, CT-AL-05 |
| [Lanchonete#11](https://github.com/RTV-QS/Lanchonete/issues/11) | Logout invalida apenas o token apresentado e os tokens antigos não expiram | CT-AL-17 |
| [Lanchonete#12](https://github.com/RTV-QS/Lanchonete/issues/12) | Cadastro aceita senha composta apenas de espaços | CT-AL-08 |
| [Lanchonete#13](https://github.com/RTV-QS/Lanchonete/issues/13) | Tela de login pede E-mail, mas o sistema autentica por nome de usuário | CT-AL-19 |
| [Lanchonete#14](https://github.com/RTV-QS/Lanchonete/issues/14) | Conexões com o banco nunca são fechadas e esgotam o PostgreSQL | [Verificação de backend](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/CadastroLogin/verificacao-backend-cadastro-login.md) |

## Entrega 2

| Item | Artefato | Link |
| --- | --- | --- |
| 1. Melhoria dos testes unitários | Classes de teste, planilhas de casos e linha de base de cobertura (ver seção abaixo) | [`AdotantesResourceTest`](src/test/java/com/trabappcorp/Adopet/unit/AdotantesResourceTest.java) · [CSV CT-AR](docs/entrega1/testes-unitarios/casos-teste-CT-AR.csv) · [`AuthenticationResourceTest`](src/test/java/com/trabappcorp/Adopet/unit/AuthenticationResourceTest.java) · [CSV CT-AU](docs/entrega1/testes-unitarios/casos-teste-CT-AU.csv) · [`PetDAOTest`](src/test/java/com/trabappcorp/Adopet/unit/PetDAOTest.java) · [CSV CT-PD](docs/entrega1/testes-unitarios/casos-teste-CT-PD.csv) · [`docs/entrega2/jacoco-linha-de-base`](docs/entrega2/jacoco-linha-de-base) |
| 2. Testes de integração | Classes de teste e planilhas de casos (ver tabela abaixo) | [`src/test/java/.../integration`](src/test/java/com/trabappcorp/Adopet/integration) · [`docs/entrega2/testes-integracao`](docs/entrega2/testes-integracao) · [`PetDAOIT`](src/test/java/com/trabappcorp/Adopet/integration/PetDAOIT.java) · [CSV CTI-PD](docs/entrega2/testes-integracao/casos-teste-CTI-PD.csv) |
| 4. Testes de sistema | Testes E2E com Selenium na Lanchonete, com requisitos não funcionais de segurança (ver seção abaixo) | [`CarrinhoE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CarrinhoE2E.java) · [`CadastroLoginE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CadastroLoginE2E.java) · [`CardapioE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CardapioE2E.java) · [screenshots](https://github.com/RTV-QS/Lanchonete/tree/master/docs/entrega2/e2e) · [PR Lanchonete#19](https://github.com/RTV-QS/Lanchonete/pull/19) |
| 5. Técnicas funcional, estrutural e baseada em defeitos | Cobertura de branches (JaCoCo) e escore de mutação (PIT) por classe (ver "Melhoria dos testes unitários") | [`pom.xml`](pom.xml) · [`docs/entrega2/jacoco-linha-de-base`](docs/entrega2/jacoco-linha-de-base) · [`docs/entrega2/jacoco`](docs/entrega2/jacoco) · [`docs/entrega2/pit`](docs/entrega2/pit)|
| 6. Inspeção do código-fonte | Análise do SonarQube e correções por integrante, com prints antes e depois (ver seção abaixo) | [SonarQube Cloud](https://sonarcloud.io/project/overview?id=RTV-QS_Adopet) · [`docs/entrega2/sonar`](docs/entrega2/sonar) |

### Melhoria dos testes unitários (Adopet)

O `AdotantesResourceTest` passou de 24 para 36 casos (CT-AR-01 a CT-AR-36). Todas as
dependências ficam isoladas por dublês do Mockito: `HttpServletRequest`, `UsuarioDAO` (via
`mockStatic`), `Adotante` e `FiltroAdotante`. Os casos verificam *quais* setters foram
chamados e com que valor, não só o estado final. O Mockito roda em modo estrito
(`STRICT_STUBS`), então um stub não usado faz o teste falhar. Os testes unitários foram
movidos para o subpacote [`unit`](src/test/java/com/trabappcorp/Adopet/unit).

Cobertura e mutação são medidas com JaCoCo e PIT, configurados no [`pom.xml`](pom.xml):

```bash
mvn clean test                                             # testes + JaCoCo → target/site/jacoco
mvn test-compile org.pitest:pitest-maven:mutationCoverage  # PIT → target/pit-reports
```

| `AdotantesResource` | Linha de base | Atual | Meta |
| --- | --- | --- | --- |
| Cobertura de branches (todas-arestas), JaCoCo | 0% (0/30) | 100% (30/30) | ≥ 80% |
| Escore de mutação, PIT | — | 94% (31/33) | ≥ 80% |

A linha de base (código original, antes dos testes) está em
[`docs/entrega2/jacoco-linha-de-base`](docs/entrega2/jacoco-linha-de-base). Os dois
mutantes sobreviventes removem os `System.out.println(ex)` dos blocos `catch`: só alteram
a saída de depuração, sem efeito no comportamento especificado.

O `AuthenticationResourceTest` passou de 48 para 50 casos (CT-AU-01 a CT-AU-50). Os dois
casos novos fecham as arestas que a medição com JaCoCo apontou como não exercitadas no
`register`: o CT-AU-49 cadastra um adotante válido e confere a instância persistida, e o
CT-AU-50 cobre a instituição sem capacidade. A inspeção do SonarQube (item 6) acrescentou
a classe de produção [`ChaveJwt`](src/main/java/Utils/ChaveJwt.java), com cinco casos
próprios em [`ChaveJwtTest`](src/test/java/com/trabappcorp/Adopet/unit/ChaveJwtTest.java)
(CT-CJ-01 a CT-CJ-05).

| `AuthenticationResource` | Linha de base | Atual | Meta |
| --- | --- | --- | --- |
| Cobertura de branches (todas-arestas), JaCoCo | 0% (0/42) | 98% (41/42) | ≥ 80% |
| Escore de mutação, PIT | — | 93% (28/30) | ≥ 80% |

A `ChaveJwt` fica em 90% das arestas (9/10) e 100% de escore de mutação (9/9).

A aresta que falta no `AuthenticationResource` é inalcançável: é o lado falso do
`else if (perfil.equals("adotante"))`, e a condição externa só deixa passar `doador` ou
`adotante`, caso que o ramo anterior já tratou. As quatro linhas sem cobertura são o
`catch (Exception)` do `authenticate`, exercitado só pelo CT-AU-10, que está `@Disabled`
pelo defeito [Adopet#13](https://github.com/RTV-QS/Adopet/issues/13): com ele habilitado,
a cobertura de linhas vai a 100% (99/99). Dos dois mutantes sobreviventes, um é esse mesmo
trecho sem cobertura, e o outro remove um `System.out.println(ex)` de bloco `catch`.

O `PetDAOTest` passou de 84 para 86 execuções (CT-PD-C0 a C63, CT-PD-L, CT-PD-R01 e R02,
CT-PD-S01 e S02). A inspeção do SonarQube (item 6) trocou o JPQL concatenado do `findPetsFor`
pela Criteria API, e a suíte acompanhou: o oráculo deixou de ser o texto do JPQL e passou a
ser a estrutura da consulta. Com dublês do Mockito para `EntityManager`, `CriteriaBuilder`,
`CriteriaQuery`, `Root`, `Join`, `Path`, `ParameterExpression`, `Predicate` e `TypedQuery`
(e `mockStatic` do `EntityManagerSingleton`), cada caso confere qual restrição foi criada,
sobre qual atributo, com qual operador (`lessThan` ou `equal`), em que ordem, e que o valor
do filtro entra só como parâmetro vinculado, com o valor exato. Todos os casos conferem
também que nenhuma consulta é montada como texto. Os dois casos novos (CT-PD-S01 e S02)
cobrem as duas arestas do `getInstance`, que a linha de base apontava como não exercitadas.

| `PetDAO` | Linha de base | Atual | Meta |
| --- | --- | --- | --- |
| Cobertura de branches (todas-arestas), JaCoCo | 0% (0/28) | 100% (26/26) | ≥ 80% |
| Escore de mutação, PIT | — | 100% (15/15) | ≥ 80% |

O total de arestas caiu de 28 para 26 porque a correção do Sonar mudou o código: as duas
arestas do `if (queryWhere.length() > 0)`, que decidia se o `WHERE 1=1` entrava no JPQL,
deixaram de existir. Antes da correção, a suíte da Entrega 1 ficava em 93% das arestas
(26/28) e 88% de escore de mutação (15/17); o que faltava era o `getInstance`.

### Testes de integração (Adopet)

Os testes de integração (`*IT.java`) rodam pelo `maven-failsafe-plugin`, na fase
`verify`, depois dos testes unitários:

```bash
mvn verify   # unitários + integração; cobertura dos ITs em target/site/jacoco-it
```

Também não precisam de MySQL. Cada caso faz requisições HTTP reais à API, publicada
num servidor Grizzly dentro do próprio teste, e passa por Jersey, `AuthorizeFilter`
(JWT), os resources, os DAOs e o Hibernate até um banco H2 em memória em modo de
compatibilidade MySQL. O esquema é gerado pelo Hibernate a partir das entidades. Só o
banco é substituído: o restante da pilha é o código real da aplicação. A montagem do
ambiente está em [`AmbienteIntegracao`](src/test/java/com/trabappcorp/Adopet/integration/AmbienteIntegracao.java).

A gravação é conferida por uma conexão JDBC separada, que só enxerga o que foi de fato
confirmado no banco. Cada caso cadastra e autentica os próprios usuários pela API, de
modo que os casos não dependem da ordem de execução. Como na suíte unitária, os casos
que apontam defeito ficam com `@Disabled` referenciando a issue. A cobertura dos testes 
de integração sai num relatório separado, em target/site/jacoco-it. Na AdotantesResource,
eles alcançam 96% dos branches (29/30) e 86% das linhas (68/79).

O `PetDAOIT` (CTI-PD-01 a CTI-PD-09) executa o `findPetsFor` de verdade, pelo Hibernate até
o H2, incluindo o JOIN entre `Pet` e `Variacao`. É ele que mostra que a troca do JPQL
concatenado pela Criteria API manteve o comportamento: os nove casos passam tanto com o
código original quanto com o corrigido. Os casos CTI-PD-04 a 06 confirmam que os limites
(`alturaMenor`, `pesoMenor`, `gastoMensalMenor`) são estritos, e o CTI-PD-09 manda um valor
de injeção (`x' OR '1'='1`) no filtro de espécie e confere que ele é tratado como dado. Na
`PetDAO`, os ITs alcançam 100% dos branches (26/26).

| Integrante | Classe sob teste | Classe de teste | Casos de teste |
| --- | --- | --- | --- |
| Rafaella Lenzi | `AdotantesResource` | [`AdotantesResourceIT`](src/test/java/com/trabappcorp/Adopet/integration/AdotantesResourceIT.java) | [CSV CTI-AR](docs/entrega2/testes-integracao/casos-teste-CTI-AR.csv) |
| Thiago Moutinho | `PetDAO` | [`PetDAOIT`](src/test/java/com/trabappcorp/Adopet/integration/PetDAOIT.java) | [CSV CTI-PD](docs/entrega2/testes-integracao/casos-teste-CTI-PD.csv) |

### Testes de sistema (Lanchonete)

Os testes de sistema rodam na Lanchonete, que tem interface web (o Adopet é só API). A
classe [`CarrinhoE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CarrinhoE2E.java) usa Selenium
com Chrome headless e percorre o fluxo como um cliente: menu, login, carrinho, pagamento e
finalização. Quando o resultado só existe no banco, ele é conferido por JDBC.

A suíte cobre os casos de maior risco da planilha CT-CR, em vez de todos: E2E é o tipo de
teste mais lento e mais frágil, então vale onde só ele enxerga o problema. Os casos que só
manipulam a interface do carrinho continuam manuais.

| Caso | O que verifica | Resultado |
| --- | --- | --- |
| CT-CR-01 | Acesso ao carrinho sem login redireciona para o login | Passa |
| CT-CR-07 | Pedido com um item, do menu até o banco | Passa |
| CT-CR-08 | Pedido com quantidade 3 | `@Disabled`: [Lanchonete#1](https://github.com/RTV-QS/Lanchonete/issues/1) |
| CT-CR-19 | **Segurança (requisito não funcional):** cliente logado não registra pedido em nome de outro cliente | `@Disabled`: [Lanchonete#20](https://github.com/RTV-QS/Lanchonete/issues/20) |

Cada caso cria os próprios dados (cliente e lanche com nomes únicos) por JDBC, em vez de
pelo painel do admin, para ser independente e repetível. Os testes ficam no profile
`e2e` porque precisam da aplicação no ar. No Codespaces, com `docker-compose up --build -d`
e o Chrome instalado:

```bash
mvn verify -Pe2e
```

A classe [`CadastroLoginE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CadastroLoginE2E.java)
percorre o cadastro e o login do cliente pela mesma via. O que não aparece na tela — o
hash MD5 da senha, a linha de endereço criada, as linhas de `tb_tokens` — é conferido por
JDBC.

| Caso | O que verifica | Resultado |
| --- | --- | --- |
| CT-AL-01 | Cadastro válido pela interface, com a senha gravada como hash e o endereço criado | Passa |
| CT-AL-02 | Login logo depois do cadastro, com o formato do cookie e a linha em `tb_tokens` | Passa |
| CT-AL-13 | Login com os campos vazios, recusado pela tela sem chamar o servidor | Passa |
| CT-AL-07 | **Segurança (requisito não funcional):** o dono da conta continua entrando depois de um cadastro duplicado | `@Disabled`: [Lanchonete#8](https://github.com/RTV-QS/Lanchonete/issues/8) |
| CT-AL-17 | **Segurança (requisito não funcional):** o logout encerra todas as sessões do cliente | `@Disabled`: [Lanchonete#11](https://github.com/RTV-QS/Lanchonete/issues/11) |

Os dados de cada caso também nascem com nome único por execução. O endereço da aplicação
sai de `-Dlanchonete.host`, com `localhost` como padrão, para a suíte rodar tanto no
Codespaces quanto com os contêineres no WSL e o Maven no Windows.

A classe [`CardapioE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CardapioE2E.java)
automatiza a consulta do cardápio, que na Entrega 1 foi testada manualmente. A massa
(lanches, bebidas e ingredientes, ativos e inativos) é gravada por JDBC com nomes únicos a
cada execução, no lugar da massa fixa QA-TM do TestLink. Os casos de recarga e de cliques
repetidos (CT-CM-09, 10 e 12) continuam manuais.

| Caso | O que verifica | Resultado |
| --- | --- | --- |
| CT-CM-01 e 02 | Lanches ativos com nome, descrição e preço; lanche inativo fora do cardápio | Passa |
| CT-CM-03 e 04 | Bebidas ativas com descrição, preço e tipo; bebida inativa fora do cardápio | Passa |
| CT-CM-05 e 06 | Alternância entre Lanches, Bebidas e Porções, sem duplicar cartões | Passa |
| CT-CM-07 e 08 | Ingredientes de cada lanche, sem contaminar o cartão do outro | Passa |
| CT-CM-11 | Loja fechada: aviso e nenhum produto carregado | Passa |
| CT-CM-13 | **Segurança (requisito não funcional):** nome e descrição com HTML e script são exibidos como texto, sem executar nada (XSS armazenado) | Passa |
| CT-CM-14 | Produto com a sequência "erro" na descrição (por exemplo, "bezerro") não impede o cardápio de carregar | `@Disabled`: [Lanchonete#22](https://github.com/RTV-QS/Lanchonete/issues/22) |

Rodando a suíte E2E várias vezes seguidas, o Postgres chega ao limite de conexões e todos os
casos passam a falhar: é o defeito [Lanchonete#14](https://github.com/RTV-QS/Lanchonete/issues/14)
(conexões nunca fechadas). Reiniciar o contêiner da aplicação libera as conexões.

| Integrante | Funcionalidade | Classe de teste | Casos de teste |
| --- | --- | --- | --- |
| Rafaella Lenzi | Carrinho e finalização do pedido | [`CarrinhoE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CarrinhoE2E.java) | [CSV CT-CR](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Carrinho/casos-teste-CT-CR.csv) · [screenshots](https://github.com/RTV-QS/Lanchonete/tree/master/docs/entrega2/e2e/carrinho-screenshots) |
| Leonardo Vaz | Cadastro e login do cliente | [`CadastroLoginE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CadastroLoginE2E.java) | [CSV CT-AL](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/CadastroLogin/casos-teste-CT-AL.csv) · [screenshots](https://github.com/RTV-QS/Lanchonete/tree/master/docs/entrega2/e2e/cadastro-login-screenshots) |
| Thiago Moutinho | Consulta do cardápio | [`CardapioE2E`](https://github.com/RTV-QS/Lanchonete/blob/master/src/test/java/e2e/CardapioE2E.java) | [CSV CT-CM](https://github.com/RTV-QS/Lanchonete/blob/master/docs/entrega1/testes-manuais/Cardapio/casos-teste-CT-CM.csv) · [screenshots](https://github.com/RTV-QS/Lanchonete/tree/master/docs/entrega2/e2e/cardapio-screenshots) |

### Defeitos encontrados

**Adopet (testes de integração)**

| Issue | Resumo | Caso de teste |
| --- | --- | --- |
| [Adopet#23](https://github.com/RTV-QS/Adopet/issues/23) | `AuthorizeFilter` devolve 500 para JWT com assinatura inválida | CTI-AR-13 |
| [Adopet#24](https://github.com/RTV-QS/Adopet/issues/24) | `updateFiltro` devolve 500 quando um campo de texto excede o tamanho da coluna | CTI-AR-16 |
| [Adopet#25](https://github.com/RTV-QS/Adopet/issues/25) | Requisição rejeitada deixa alteração pendente no `EntityManager` compartilhado, gravada no banco pelo commit de outro usuário (relacionada: [#4](https://github.com/RTV-QS/Adopet/issues/4)) | CTI-AR-08 |

Os casos CTI-AR-09 e CTI-AR-16 também confirmam, na integração, defeitos já abertos na
Entrega 1 ([Adopet#3](https://github.com/RTV-QS/Adopet/issues/3) e
[Adopet#4](https://github.com/RTV-QS/Adopet/issues/4)).

**Lanchonete (testes de sistema)**

| Issue | Resumo | Caso de teste |
| --- | --- | --- |
| [Lanchonete#20](https://github.com/RTV-QS/Lanchonete/issues/20) | Pedido é registrado em nome do cliente informado na requisição, não do cliente logado | CT-CR-19 |
| [Lanchonete#22](https://github.com/RTV-QS/Lanchonete/issues/22) | Cardápio inteiro deixa de carregar quando algum produto tem "erro" no nome ou na descrição | CT-CM-14 |

Os casos CT-CR-08, CT-AL-07 e CT-AL-17 confirmam, no teste de sistema, defeitos já abertos
na Entrega 1 ([Lanchonete#1](https://github.com/RTV-QS/Lanchonete/issues/1),
[Lanchonete#8](https://github.com/RTV-QS/Lanchonete/issues/8) e [Lanchonete#11](https://github.com/RTV-QS/Lanchonete/issues/11)).

### Inspeção (SonarQube)

A inspeção usa o [SonarQube Cloud](https://sonarcloud.io/project/overview?id=RTV-QS_Adopet) com o perfil
padrão (Sonar way). A análise "antes" é da `main`, com o código original, e a "depois" é da
`main` depois do merge de cada correção. Cada integrante corrige os problemas de pelo menos uma classe.

A correção do segredo do JWT muda a configuração da aplicação: o segredo passa a vir da
propriedade `adopet.jwt.secret` ou da variável `ADOPET_JWT_SECRET`. Sem nenhuma das duas,
a aplicação sobe com uma chave aleatória e registra aviso em log — os tokens emitidos
deixam de valer a cada reinicialização, o que serve para desenvolvimento e não para
produção.

| Classe | Integrante | Problemas | Correções | Prints | PR |
| --- | --- | --- | --- | --- | --- |
| [`JpaDAO`](src/main/java/DAO/JpaDAO.java) | Rafaella Lenzi | `merge` descartava o retorno de `EntityManager.merge` (defeito latente, sem chamadores atuais); `ex.printStackTrace()` nos blocos `catch` | `merge` passou a devolver a entidade gerenciada; `java.util.logging.Logger` nos métodos com rollback; `try/catch` redundante removido de `removeById` | [antes](docs/entrega2/sonar/jpadao-antes.png) · [depois](docs/entrega2/sonar/jpadao-depois.png) | [#26](https://github.com/RTV-QS/Adopet/pull/26) |
| [`AuthenticationResource`](src/main/java/com/trabappcorp/Adopet/AuthenticationResource.java) e [`AuthorizeFilter`](src/main/java/filters/AuthorizeFilter.java) | Leonardo Vaz | Segredo do JWT fixo no código e repetido nas duas classes (`java:S6437`, BLOCKER: “Credentials should not be hard-coded”) | Segredo externalizado em [`ChaveJwt`](src/main/java/Utils/ChaveJwt.java), resolvido por propriedade de sistema ou variável de ambiente, com chave aleatória e aviso em log quando não há configuração; as duas classes passaram a usar `ChaveJwt.get()` | [antes](docs/entrega2/sonar/jwt-antes.png) · [depois](docs/entrega2/sonar/jwt-depois.png) | [#27](https://github.com/RTV-QS/Adopet/pull/27) |
| [`PetDAO`](src/main/java/DAO/PetDAO.java) | Thiago Moutinho | `findPetsFor` montava o JPQL concatenando trechos de texto e o nome da entidade (`java:S2077`, MAJOR: “Make sure using a dynamically formatted SQL query is safe here”). Os valores do filtro já iam por `setParameter`, então não havia injeção explorável, mas a consulta dependia de cada trecho concatenado continuar seguro | Consulta reescrita com a Criteria API: cada filtro não nulo vira um `Predicate` (`lessThan` ou `equal`) e o valor entra como `ParameterExpression`; nenhum JPQL é montado como texto. Comportamento conferido pelo [`PetDAOIT`](src/test/java/com/trabappcorp/Adopet/integration/PetDAOIT.java), que passa com o código antes e depois | [antes](docs/entrega2/sonar/petdao-antes.png) · [depois](docs/entrega2/sonar/petdao-depois.png) | [#28](https://github.com/RTV-QS/Adopet/pull/28) |
