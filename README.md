# Prova OnLine

Sistema Java Swing para aplicar simulados e treinar para certificações. A prova
é montada a partir de um banco de questões HSQLDB, com tempo controlado,
questões objetivas, subjetivas e binárias (verdadeiro/falso), resumo navegável,
relatório de desempenho em PDF e tema claro/escuro.

## Requisitos

- **JDK 21 ou superior** (o código é compilado com `--release 21`).
- Nenhum Maven/Gradle: as dependências ficam em `libs/`.

## Como compilar e executar (linha de comando)

```bash
./build.sh   # compila e gera out/artifacts/ProvaOnLine_jar/ProvaOnLine.jar
./run.sh     # executa o jar a partir da raiz do projeto
```

`build.sh` gera um *fat jar* com as bibliotecas embutidas. O `run.sh` entra na
raiz do projeto antes de iniciar, pois o programa lê `opcao.sim` e o banco
`SIMPMP.db` a partir da pasta atual.

Se preferir executar manualmente:

```bash
java -jar out/artifacts/ProvaOnLine_jar/ProvaOnLine.jar
```

## Como executar no IntelliJ IDEA

1. Abra o projeto (o módulo `ProvaOnLine.iml` já referencia as bibliotecas de `libs/`).
2. Confirme o JDK 21 em *Project Structure → Project*.
3. Execute a classe `jprova.Inicial` (classe principal).
4. Para importar questões, execute `jprova.banco.Importar`.

O artefato `ProvaOnLine:jar` já está configurado para incluir as bibliotecas.

## Configuração (`opcao.sim`)

O arquivo `opcao.sim` fica ao lado do banco e define a prova:

```ini
TITULO=Eletrônica e Robótica
TEMPO=1*60*60          # segundos (aceita multiplicação: 1*60*60 = 1 hora)
TOTAL_QUESTAO_O=10     # objetivas
TOTAL_QUESTAO_S=0      # subjetivas
TOTAL_QUESTAO_B=10     # binárias
SEMESTRE=1
NOTA_OBJ=50
NOTA_SUB=0
NOTA_BIN=50
VE_FRAUDE=0
AC=Componente;Arduino;Lei de Ohm;Sensores;Conceitos;Prática
AREA_ESCOLHIDA=
```

- `AC` lista as áreas de conhecimento separadas por `;`.
- `AREA_ESCOLHIDA` vazio significa todas as áreas.
- `VE_FRAUDE=1` ativa a verificação de processos (Windows/Linux).

## Banco de questões

O banco HSQLDB (`SIMPMP.db.script`, `.properties`, `.log`) fica na raiz. A
ferramenta **Importar** (`jprova.banco.Importar`) cria a tabela e importa
arquivos CSV delimitados por `«`, no formato dos exemplos em
`Outros/BancosProntos/`.

## Interface e tema

- Visual moderno com **FlatLaf** e HiDPI.
- Layouts responsivos com **MigLayout**; as janelas podem ser redimensionadas.
- Tema **claro** por padrão, com botão para alternar para **escuro**. A escolha
  é lembrada entre execuções (Preferências do Java).
- Atualizações de tela sempre na EDT, com `javax.swing.Timer` para o relógio.
- O relatório de desempenho é salvo automaticamente na **pasta em que o
  programa foi executado** (a mesma de `opcao.sim`/`SIMPMP.db`), sem pedir
  local. Se o nome já existir, um sufixo numérico é acrescentado.

## Estrutura

```
src/jprova/Inicial.java              tela principal do simulado
src/jprova/banco/                    acesso ao HSQLDB, questões e resultado
src/jprova/janela/                   telas (resumo, desempenho, relatório, etc.)
src/jprova/util/                     tema, ícones, tempo, configuração, processos
libs/                                hsqldb, iText, FlatLaf e MigLayout
```

## Bancos prontos

Na pasta `Outros/BancosProntos/` há conjuntos de questões (algoritmo, Java,
Python, Web, Mobile, Robótica, Computação Distribuída, OO) com seus próprios
`Questoes.csv` e `opcao.sim`. Para usar um deles, copie o CSV e o `opcao.sim`
para uma pasta com o banco e execute o sistema a partir dela.

---

Fernando Anselmo
