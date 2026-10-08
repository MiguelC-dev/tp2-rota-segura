# tp1-rota-segura
Trabalho P1 | Técnicas de Programação 

# Rota Segura - Sistema de Locação de Veículos

Projeto desenvolvido para a disciplina de Programação Orientada a Objetos.

## Integrante

Nome: Miguel Correia
2-Semestre

---

## Sobre o projeto

O Rota Segura é um sistema simples para gerenciamento de locação de veículos. A ideia do projeto é permitir que uma empresa consiga cadastrar sua frota e seus clientes, realizar locações, controlar a disponibilidade dos veículos e consultar os registros das locações realizadas.

O sistema foi desenvolvido em Java, utilizando os principais conceitos de Programação Orientada a Objetos solicitados na atividade.

Entre as funcionalidades implementadas estão:

* Cadastro de veículos;
* Listagem de veículos;
* Cadastro de clientes;
* Listagem de clientes;
* Criação de locações;
* Controle da disponibilidade dos veículos;
* Devolução de veículos;
* Cálculo do valor da locação;
* Geração de relatório;
* Tratamento de situações inválidas;
* Salvamento do histórico em arquivo de texto.

---

## Estrutura do projeto

O projeto foi separado em alguns pacotes para facilitar a organização das classes.


src/
├── App.java
│
├── modelo/
│   ├── Veiculo.java
│   ├── Popular.java
│   ├── Sedan.java
│   ├── SUV.java
│   ├── Cliente.java
│   └── Locacao.java
│
├── excecoes/
│   ├── VeiculoIndisponivelException.java
│   └── DataInvalidaException.java
│
└── interfaces/
    └── GeradorRelatorio.java


A classe `App` é responsável pelo menu e pela interação com o usuário.

O pacote `modelo` contém as classes principais do sistema.

O pacote `excecoes` contém as exceções criadas especificamente para algumas situações do sistema.

O pacote `interfaces` contém a interface utilizada para padronizar a geração dos relatórios.

---

## Funcionamento do sistema

Ao iniciar o programa, é apresentado um menu com as opções disponíveis:


1 - Cadastrar veículo
2 - Listar veículos
3 - Cadastrar cliente
4 - Listar clientes
5 - Nova locação
6 - Devolver veículo
7 - Relatório
0 - Sair


O usuário pode começar cadastrando os veículos e os clientes. Depois disso, é possível realizar uma locação informando o cliente, o veículo e as datas.

Quando uma locação é criada, o veículo passa a ficar indisponível. Dessa forma, o mesmo veículo não pode ser alugado novamente enquanto estiver em uma locação ativa.

Ao realizar a devolução, o veículo volta a ficar disponível.

---

## Veículos

O sistema trabalha com três tipos de veículos:

* Popular
* Sedan
* SUV

Cada tipo possui valores diferentes de diária, seguro e manutenção.

| Tipo    |    Diária |   Seguro | Manutenção |
| ------- | --------: | -------: | ---------: |
| Popular | R$ 100,00 | R$ 30,00 |   R$ 50,00 |
| Sedan   | R$ 150,00 | R$ 45,00 |   R$ 70,00 |
| SUV     | R$ 200,00 | R$ 60,00 |  R$ 100,00 |

Esses valores são definidos nas classes correspondentes a cada tipo de veículo.

---

## Cálculo da locação

O valor final é calculado de acordo com a quantidade de dias da locação.

A fórmula utilizada é:


Valor total = (diária + seguro + manutenção) × quantidade de dias


Por exemplo, para um veículo Popular alugado durante 3 dias:

(100 + 30 + 50) × 3

180 × 3

R$ 540,00


---

## Conceitos de orientação a objetos utilizados

### Encapsulamento

Os atributos das classes são privados e o acesso a eles é feito através de métodos.

Por exemplo, na classe `Veiculo`:


private String placa;
private String modelo;
private int ano;
private boolean disponivel;


Os métodos `get` e `set` são utilizados quando é necessário acessar ou alterar essas informações.

### Herança

A classe `Veiculo` serve como classe base para os diferentes tipos de veículos.

As classes `Popular`, `Sedan` e `SUV` utilizam herança:


public class Popular extends Veiculo


Isso evita repetir os atributos e comportamentos que são comuns aos veículos.

### Abstração

`Veiculo` é uma classe abstrata. Ela possui comportamentos que todos os veículos devem ter, mas deixa a implementação dos valores específicos para cada categoria.


public abstract double calcularDiaria();

public abstract double calcularSeguro();

public abstract double calcularManutencao();


### Polimorfismo

O polimorfismo aparece principalmente no cálculo dos valores.

Apesar de a lista da frota ser formada por objetos do tipo `Veiculo`:


ArrayList<Veiculo> frota = new ArrayList<>();


ela pode armazenar objetos `Popular`, `Sedan` e `SUV`.

Quando o método `calcularDiaria()` é chamado, cada classe executa sua própria implementação.

### Interface

Foi criada a interface `GeradorRelatorio`, que possui o método:


void gerarRelatorio();


A classe `Locacao` implementa essa interface e fornece a implementação do relatório.

### Generics

Foram utilizadas listas genéricas para armazenar os dados do sistema:


ArrayList<Veiculo> frota = new ArrayList<>();
ArrayList<Cliente> clientes = new ArrayList<>();
ArrayList<Locacao> locacoes = new ArrayList<>();


Dessa forma, cada lista trabalha com o tipo de objeto correspondente.

---

## Tratamento de erros

Foram criadas duas exceções específicas para o sistema.

### VeiculoIndisponivelException

É utilizada quando o usuário tenta realizar uma locação de um veículo que já está ocupado ou quando o veículo informado não foi encontrado.

### DataInvalidaException

É utilizada quando a data de devolução não é posterior à data de início da locação.

Também existe o tratamento de `DateTimeParseException`, utilizado quando o usuário informa uma data em um formato inválido.

Exemplo:


ERRO: data inválida. Use AAAA-MM-DD.


---

## Persistência

O histórico das locações é salvo no arquivo:


historico.txt


A gravação é feita utilizando `FileWriter`.


FileWriter arquivo = new FileWriter("historico.txt", true);


O arquivo é aberto no modo de acréscimo, portanto uma nova locação é adicionada ao final do histórico sem apagar os registros anteriores.

O arquivo não precisa existir antes de executar o programa. Quando a primeira locação for realizada, ele será criado automaticamente.

---

## Diagrama de classes

A estrutura principal das classes pode ser representada da seguinte forma:


                         Veiculo
                       <<abstract>>
                            |
          +-----------------+-----------------+
          |                 |                 |
          |                 |                 |
       Popular            Sedan              SUV
          |                 |                 |
          +-----------------+-----------------+
                            |
                            |
                         Locacao
                        /       \
                       /         \
                      /           \
                 Cliente        Veiculo

                         Locacao
                            |
                            |
                    implements
                            |
                            v
                  GeradorRelatorio
                    <<interface>>


A classe `Veiculo` é a classe abstrata principal. `Popular`, `Sedan` e `SUV` herdam dela.

A classe `Locacao` mantém uma referência para o cliente e para o veículo utilizados na locação.

A `Locacao` também implementa a interface `GeradorRelatorio`.

---

## Principais classes

### Veiculo

É a classe abstrata que representa um veículo. Possui informações como placa, modelo, ano e disponibilidade.

Também define os métodos que serão implementados pelas categorias de veículos.

### Popular, Sedan e SUV

São as classes responsáveis por representar os diferentes tipos de veículos.

Cada uma define seus próprios valores de diária, seguro e manutenção.

### Cliente

Representa uma pessoa cadastrada no sistema. Possui nome, CPF e telefone.

### Locacao

Representa uma locação realizada. Armazena o cliente, o veículo, as datas e o valor calculado.

Também é responsável pela exibição do contrato e do relatório.

### GeradorRelatorio

Interface responsável por definir o método utilizado para gerar um relatório.

### Exceções

`VeiculoIndisponivelException` e `DataInvalidaException` são utilizadas para tratar situações específicas que podem ocorrer durante uma locação.

---

## Fluxo principal

O funcionamento básico de uma locação segue esta sequência:

Cadastrar veículo
        |
        v
Cadastrar cliente
        |
        v
Escolher veículo
        |
        v
Verificar disponibilidade
        |
        +---- Indisponível -> informar erro
        |
        v
Informar datas
        |
        v
Validar datas
        |
        +---- Inválidas -> informar erro
        |
        v
Criar locação
        |
        v
Calcular valor
        |
        v
Marcar veículo como indisponível
        |
        v
Exibir contrato
        |
        v
Salvar histórico
        |
        v
Devolver veículo
        |
        v
Veículo fica disponível novamente


---

## Cenários de teste

### Cadastro de veículo

Foi realizado o cadastro de veículos das três categorias para verificar se a frota é armazenada corretamente.

Exemplo:


Placa: ABC-1234
Modelo: Onix
Ano: 2024
Tipo: Popular


Resultado esperado:


Veículo cadastrado com sucesso!


### Cadastro de cliente

Exemplo:


Nome: João Silva
CPF: 12345678900
Telefone: 14999999999


Resultado esperado:


Cliente cadastrado com sucesso!


### Locação

Foi realizada uma locação utilizando um cliente e um veículo cadastrados.

Exemplo:


Cliente: 12345678900
Veículo: ABC-1234
Início: 2026-10-08
Devolução: 2026-10-11


O sistema deve criar a locação, calcular o valor, mostrar o contrato e deixar o veículo indisponível.

### Tentativa de alugar veículo ocupado

Depois de realizar uma locação, foi feita uma nova tentativa utilizando o mesmo veículo.

Resultado esperado:


ERRO: Veículo já está ocupado.


Esse teste verifica o tratamento da `VeiculoIndisponivelException`.

### Data inválida

Foi testada uma situação em que a data de devolução é anterior à data de início.

Exemplo:


Início: 2026-10-15
Devolução: 2026-10-10


Resultado esperado:


ERRO: A data de devolução deve ser posterior à data de início.


Esse teste verifica o tratamento da `DataInvalidaException`.

### Devolução

Depois de uma locação, foi realizada a devolução informando a placa do veículo.

Resultado esperado:

Veículo devolvido com sucesso!


O veículo deve voltar para o estado disponível.

### Histórico

Depois de realizar uma locação, o arquivo `historico.txt` deve ser criado e conter os dados da locação realizada.

---

## Como executar

É necessário ter o Java instalado.

Na raiz do projeto, execute:

java src/App.java


O menu será exibido no terminal e o sistema poderá ser utilizado.

---

## Tecnologias utilizadas

* Java
* Programação Orientada a Objetos
* ArrayList
* Java Time API
* FileWriter
* Git e GitHub

---

## Considerações finais

O projeto foi desenvolvido com o objetivo de colocar em prática os conceitos estudados durante a disciplina de Programação Orientada a Objetos.

A separação das classes em diferentes pacotes ajuda na organização do código, enquanto a utilização de herança, abstração e polimorfismo permite trabalhar com diferentes tipos de veículos sem precisar criar uma lógica completamente separada para cada um.

O sistema também possui tratamento para situações que poderiam gerar problemas durante uma locação, como tentar utilizar um veículo que já está ocupado ou informar datas inválidas. Por fim, o histórico das locações é salvo em arquivo para que os registros não fiquem somente durante a execução do programa.

