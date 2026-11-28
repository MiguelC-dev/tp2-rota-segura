# TP2 — Rota Segura
### Sistema de Locação de Veículos

**Aluno:** Miguel Correia Oliveira da Silva
**Curso:** Desenvolvimento de Software Multiplataforma  
**Semestre:** 2º semestre  
**Atividade:** TP2 — Interface Gráfica e Persistência de Dados

---
# Rota Segura — Sistema de Locação de Veículos

## Sobre o projeto

O Rota Segura é um sistema de gerenciamento de locação de veículos desenvolvido em Java. O projeto foi desenvolvido como continuação da primeira etapa da atividade, evoluindo de uma aplicação executada no terminal para uma aplicação com interface gráfica e persistência de dados em banco de dados relacional.

O sistema permite gerenciar veículos e clientes, realizar locações, controlar devoluções e consultar relatórios com o histórico dos contratos.

Nesta segunda etapa, foram utilizadas tecnologias como Java Swing, JDBC, MySQL e Maven, mantendo a organização do código em camadas para separar a interface visual, as regras de negócio e o acesso aos dados.

## Funcionalidades

### Veículos
- Cadastro de veículos.
- Consulta de veículos pela placa.
- Listagem dos veículos cadastrados.
- Edição das informações.
- Exclusão de veículos.
- Controle de disponibilidade.
- Classificação nas categorias Popular, Sedan e SUV.

### Clientes
- Cadastro de clientes.
- Consulta pelo CPF.
- Listagem dos clientes cadastrados.
- Edição dos dados.
- Exclusão de clientes.
- Verificação de CPF duplicado e campos obrigatórios.

### Locações
- Seleção de clientes cadastrados.
- Seleção de veículos disponíveis.
- Registro das datas de início e devolução prevista.
- Cálculo do valor previsto da locação.
- Atualização da disponibilidade do veículo.
- Fechamento de contratos.
- Cálculo do valor final conforme a data real de devolução.
- Registro da data efetiva de devolução.

### Relatórios
- Consulta do histórico de locações.
- Identificação de contratos ativos e finalizados.
- Visualização dos dados dos clientes e veículos.
- Exibição dos valores registrados nas locações.
- Resumo com a quantidade de contratos e a soma dos valores registrados.

## Tecnologias utilizadas

| Tecnologia | Utilização |
|---|---|
| Java 17 | Desenvolvimento do sistema |
| Java Swing | Construção das interfaces gráficas |
| JDBC | Comunicação entre Java e o banco de dados |
| MySQL | Armazenamento das informações |
| MySQL Connector/J | Driver de conexão JDBC |
| Maven | Gerenciamento de dependências e compilação |
| SQL | Criação das tabelas e relacionamentos |

## Organização do projeto

O projeto foi organizado em pacotes, separando as responsabilidades de cada parte da aplicação.

```text
RotaSegura/
├── .gitignore
├── README.md
├── pom.xml
├── banco/
│   └── rota_segura.sql
├── config/
│   └── db.properties.example
└── src/
    ├── App.java
    ├── conexao/
    │   └── Conexao.java
    ├── dao/
    │   ├── ClienteDAO.java
    │   ├── VeiculoDAO.java
    │   └── LocacaoDAO.java
    ├── excecoes/
    │   ├── DataInvalidaException.java
    │   └── VeiculoIndisponivelException.java
    ├── interfaces/
    │   └── GeradorRelatorio.java
    ├── modelo/
    │   ├── Cliente.java
    │   ├── Locacao.java
    │   ├── Veiculo.java
    │   ├── Popular.java
    │   ├── Sedan.java
    │   └── SUV.java
    ├── servico/
    │   ├── ClienteService.java
    │   ├── LocacaoService.java
    │   └── VeiculoService.java
    └── telas/
        ├── TelaPrincipal.java
        ├── TelaVeiculos.java
        ├── TelaClientes.java
        ├── TelaLocacoes.java
        └── TelaRelatorios.java
```

## Arquitetura em camadas

Para facilitar a manutenção e organização do sistema, o projeto utiliza uma separação de responsabilidades.

**Camada de apresentação (View)**

É responsável pelas interfaces gráficas, formulários, tabelas, botões e mensagens apresentadas ao usuário. Foi desenvolvida com Java Swing.

**Camada de regras de negócio (Service)**

Contém as validações e regras utilizadas nas operações do sistema, como verificação de dados, disponibilidade dos veículos e finalização das locações.

**Camada de persistência (DAO)**

Responsável pelas operações de inserção, consulta, alteração e remoção no banco de dados. Utiliza JDBC e instruções SQL.

**Camada de modelo (Model)**

Contém as classes que representam os principais elementos do sistema, como clientes, veículos e locações.

O fluxo das operações segue esta organização:

```text
Tela (View)
     |
     v
Service (Regras de negócio)
     |
     v
DAO (Acesso aos dados)
     |
     v
Banco de dados MySQL
```

## Banco de dados

O sistema utiliza o MySQL para armazenar as informações.

O banco possui três tabelas principais:

| Tabela | Descrição |
|---|---|
| clientes | Armazena os dados dos clientes. |
| veiculos | Armazena os veículos, suas categorias e disponibilidade. |
| locacoes | Registra os contratos, datas, valores e situação das locações. |

As tabelas possuem relacionamentos por meio de chaves estrangeiras.

Um cliente pode possuir várias locações ao longo do tempo, assim como um veículo pode participar de diferentes contratos. Cada locação está vinculada a um cliente e a um veículo.

As tabelas utilizam o mecanismo InnoDB, permitindo trabalhar com transações e integridade referencial.

### Estrutura da tabela de locações

A tabela `locacoes` possui informações como:

- Identificação do cliente.
- Identificação do veículo.
- Data de início.
- Data de devolução prevista.
- Data de devolução real.
- Valor total.
- Situação do contrato.

A situação pode ser `ATIVA` ou `FINALIZADA`.

## Cálculo dos valores

O cálculo da locação considera a diária do veículo, o seguro e a manutenção.

A fórmula utilizada é:

**Valor total = (Diária + Seguro + Manutenção) × Quantidade de dias**

Cada categoria de veículo possui seus próprios valores, definidos nas respectivas classes.

No momento da abertura da locação, o sistema calcula o valor previsto considerando o período informado.

Quando o contrato é finalizado, o cálculo é realizado novamente utilizando a data real da devolução. Dessa forma, o valor final considera a duração efetiva da locação.

## Integridade e transações

O sistema possui mecanismos para manter a consistência das informações.

Na abertura de uma locação, o banco verifica a disponibilidade do veículo, registra o contrato e atualiza sua situação.

No fechamento, o sistema registra a data real de devolução, atualiza o valor final, altera a situação do contrato e libera o veículo.

Essas operações utilizam transações com `commit()` e `rollback()`, evitando que alterações relacionadas sejam parcialmente registradas quando ocorre uma falha.

Além disso, as chaves estrangeiras impedem a exclusão de clientes e veículos que possuam locações vinculadas, preservando o histórico dos contratos.

## Como executar o projeto

Para executar o Rota Segura em outro computador, é necessário ter:

- Java JDK 17 ou superior.
- Apache Maven instalado.
- MySQL instalado e em execução.
- Acesso à internet na primeira compilação, para baixar as dependências do Maven.

### 1. Baixar o projeto

Clone o repositório:

```bash
git clone [LINK_DO_REPOSITORIO]
```

Entre na pasta do projeto:

```bash
cd tp1-rota-segura
```

### 2. Criar o banco de dados

O projeto disponibiliza o arquivo `banco/rota_segura.sql`.

No MySQL Workbench, abra esse arquivo e execute seu conteúdo para criar o banco e as tabelas necessárias.

O banco utilizado pelo sistema possui o nome:

```sql
rota_segura
```

### 3. Configurar a conexão

Na pasta `config`, existe o arquivo:

```text
db.properties.example
```

Faça uma cópia desse arquivo com o nome:

```text
db.properties
```

No Windows PowerShell:

```powershell
Copy-Item config\db.properties.example config\db.properties
```

No Linux ou macOS:

```bash
cp config/db.properties.example config/db.properties
```

Abra o arquivo `config/db.properties` e configure os dados de acesso ao MySQL:

```properties
db.url=jdbc:mysql://localhost:3306/rota_segura
db.usuario=SEU_USUARIO
db.senha=SUA_SENHA
```

Substitua os valores pelos dados da instalação local do MySQL.

O arquivo `db.properties` é ignorado pelo Git para evitar que as credenciais pessoais sejam publicadas no repositório.

### 4. Compilar o projeto

Na pasta principal do projeto, execute:

```bash
mvn clean compile
```

O Maven fará a compilação das classes Java e utilizará as dependências definidas no `pom.xml`.

### 5. Executar o sistema

Depois da compilação, execute:

```bash
mvn exec:java
```

A aplicação será iniciada pela classe `App.java`, abrindo a interface gráfica principal do Rota Segura.

## Utilização do sistema

Após iniciar a aplicação, o usuário encontrará o menu principal com as opções disponíveis.

**Veículos:** permite cadastrar, consultar, editar, excluir e visualizar a disponibilidade dos veículos.

**Clientes:** permite cadastrar, consultar, editar, excluir e visualizar os clientes registrados.

**Locações:** permite selecionar um cliente e um veículo disponível, informar as datas e registrar o contrato. Também permite selecionar uma locação ativa para realizar a devolução e finalizar o contrato.

**Relatórios:** apresenta o histórico das locações, a situação dos contratos, as datas e os valores registrados.

As datas devem ser informadas no formato `AAAA-MM-DD`.

## Considerações finais

A segunda etapa do Rota Segura representa a evolução da aplicação desenvolvida anteriormente. A utilização de interfaces gráficas tornou a interação com o sistema mais organizada, enquanto a integração com banco de dados permite armazenar as informações de maneira persistente.

A separação em camadas facilita a manutenção do código e permite que as regras de negócio e as operações de banco sejam mantidas separadas da interface visual.

O projeto também utiliza transações para manter a integridade das operações de locação, principalmente durante a abertura e o fechamento dos contratos.
