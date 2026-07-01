# Clínica Saúde Integral — Pipeline MDE

Pipeline de Engenharia Dirigida por Modelos (MDE) para o domínio de uma clínica médica, construído com **Eclipse EMF/Ecore**. O projeto implementa transformações **PIM → PSM → M2T**, partindo de um modelo `.ecore` e gerando automaticamente código-fonte e artefatos de configuração para uma aplicação Spring Boot.

## Visão geral

A partir do modelo `clinica.ecore` (que define entidades como Paciente, Médico, Consulta, Especialidade, Prontuário etc.), o motor de transformação (`MotorGeracao.java`) gera:

- **Classes Java (POJOs)** com atributos, relacionamentos, getters/setters e valores padrão, prontas para anotação como entidades JPA
- **Script SQL** (`schema.sql`) com as instruções `CREATE TABLE` correspondentes ao modelo
- **Configuração Spring Boot** (`application.properties`) com datasource, porta e configurações do JPA
- **App.java** — aplicativo de console interativo (via `Scanner`) para cadastrar pacientes, médicos e agendar consultas, usado para demonstrar que o modelo `.ecore` foi refletido no código gerado, sem ajustes manuais

## Tecnologias

- Java
- Eclipse EMF (Ecore / XMI)
- Spring Boot (código gerado)
- PostgreSQL (SQL gerado)

## Estrutura do projeto

```
clinica/
├── clinica.ecore                  # Modelo PIM do domínio
├── clinica.ocl                    # Restrições OCL (não consumidas pelo transformador — limitação conhecida)
├── clinica_instancia.xmi          # Instância de exemplo do modelo
├── representations.aird           # Representações gráficas (Sirius)
├── model/                         # Artefatos adicionais de modelagem
├── META-INF/
└── src/
            └── MotorGeracao.java  # Motor de transformação M2T
```

A saída gerada (`.java`, `schema.sql`, `application.properties`) aparece em `src/gerado/clinica/` após a execução.


### Pré-requisitos

- Eclipse IDE 
- JDK 17+

### Passos

1. Importe o projeto no Eclipse 
2. Certifique-se de que `clinica.ecore` está na raiz do projeto (caminho lido como relativo em `MotorGeracao.java`)
3. Rode o motor de geração: botão direito em `MotorGeracao.java` → **Run As → Java Application**
4. Os artefatos gerados aparecerão em `src/gerado/clinica/`


## Transformações realizadas

| Etapa | Entrada | Saída |
|---|---|---|
| M2T (Java) | `EClass` do Ecore | Classe Java com atributos, referências, getters/setters |
| M2T (SQL) | `EClass` concretas | `CREATE TABLE` com colunas tipadas |
| M2T (Config) | — | `application.properties` (Spring Boot) |
| M2T (App) | Classes geradas | `App.java` interativo via console |

## Mapeamento de tipos

| Tipo Ecore | Java | SQL |
|---|---|---|
| `EString` | `String` | `VARCHAR(255)` |
| `EInt` | `int` | `INT` |
| `EDouble` | `double` | `DECIMAL(10,2)` |
| `EBoolean` | `boolean` | `BOOLEAN` |