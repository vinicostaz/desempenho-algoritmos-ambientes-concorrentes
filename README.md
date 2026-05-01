# Analise de Algoritmos de Ordenacao em Java

Este projeto compara o desempenho de quatro algoritmos de ordenacao em execucoes seriais e paralelas usando Java.

Ao executar a classe principal, o programa:

- gera vetores de entrada com diferentes caracteristicas;
- executa os algoritmos com 1, 2 e 4 threads;
- repete cada teste 5 vezes;
- mostra os resultados formatados no terminal;
- gera um unico arquivo CSV completo dentro da pasta `results/`;
- tenta abrir automaticamente o CSV gerado no final da execucao.

## Algoritmos implementados

- Quick Sort
- Merge Sort
- Counting Sort
- Insertion Sort

## Tipos de entrada testados

- Aleatorio
- Ordenado
- Reverso
- Poucos valores unicos

## Tamanhos e threads

Por padrao, a `Main` executa os testes com os tamanhos:

- 1.000 elementos
- 5.000 elementos
- 10.000 elementos

E com as quantidades de threads:

- 1 thread, representando a execucao serial
- 2 threads
- 4 threads

Cada combinacao e executada 5 vezes para permitir o calculo de estatisticas.

## Resultado gerado

A execucao principal gera um unico CSV em `results/`, com nome semelhante a:

```text
resultados-completos-20260430-211550.csv
```

Esse arquivo contem:

- algoritmo;
- modo de execucao, serial ou paralelo;
- tipo de entrada;
- tamanho do vetor;
- quantidade de threads;
- numero da amostra;
- tempo em nanossegundos;
- tempo em milissegundos;
- confirmacao se o vetor foi ordenado corretamente;
- media;
- minimo;
- maximo;
- desvio padrao.

## Como executar no Linux

No terminal, dentro da pasta do projeto:

```bash
chmod +x scripts/*.sh
./scripts/compile.sh
java -cp build/classes br.edu.benchmark.Main
```

Tambem pode rodar direto pelo script configuravel:

```bash
./scripts/run-benchmark.sh
```

Porem, para a entrega principal, o recomendado e usar a classe:

```bash
java -cp build/classes br.edu.benchmark.Main
```

## Como executar no Windows

No Windows, usando PowerShell ou Prompt de Comando dentro da pasta do projeto, compile assim:

```bat
mkdir build\classes
dir /s /b src\main\java\*.java > build\sources.txt
javac -encoding UTF-8 -d build\classes @build\sources.txt
```

Depois execute:

```bat
java -cp build\classes br.edu.benchmark.Main
```

Se estiver usando Git Bash no Windows, tambem pode usar os comandos do Linux:

```bash
./scripts/compile.sh
java -cp build/classes br.edu.benchmark.Main
```

## Executando pela IDE

Tambem e possivel executar apertando no botao **Run** da IDE.

Para isso, abra o arquivo:

```text
src/main/java/br/edu/benchmark/Main.java
```

Depois execute o metodo `main` da classe `br.edu.benchmark.Main`.

Esse modo tambem mostra os resultados no console da IDE e gera o CSV na pasta `results/`.

## Graficos dinamicos

O projeto tambem possui um visualizador Swing simples para abrir graficos a partir dos CSVs resumidos do benchmark configuravel:

```bash
./scripts/view-charts.sh
```

Para abrir um CSV resumido especifico:

```bash
./scripts/view-charts.sh results/resumo-ARQUIVO.csv
```

Observacao: a `Main` principal gera um CSV completo unico. O visualizador Swing foi mantido como recurso extra.

## Estrutura do projeto

- `src/main/java/br/edu/benchmark`: codigo fonte Java.
- `src/main/java/br/edu/benchmark/Main.java`: classe principal para rodar tudo de uma vez.
- `scripts/compile.sh`: script de compilacao para Linux/Git Bash.
- `scripts/run-benchmark.sh`: benchmark configuravel.
- `scripts/view-charts.sh`: visualizador Swing dos graficos.
- `results`: arquivos CSV gerados.
- `docs/relatorio.md`: base do relatorio do trabalho.

## Observacoes

Para rodar o projeto, e necessario ter o JDK instalado. O projeto foi testado com Java 21, mas deve funcionar em versoes modernas do Java que tenham suporte aos recursos usados no codigo.

Caso o CSV nao abra automaticamente ao final da execucao, o caminho completo do arquivo sera exibido no terminal ou no console da IDE.
