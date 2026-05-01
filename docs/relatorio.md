# Analise Comparativa de Algoritmos de Ordenacao em Ambientes Seriais e Paralelos

## Resumo

Este trabalho analisa o desempenho de quatro algoritmos de ordenacao implementados em Java: Quick Sort, Merge Sort, Counting Sort e Insertion Sort. Cada algoritmo foi executado em versao serial e em versoes paralelas com diferentes quantidades de threads. Os testes variam o tamanho e a natureza dos conjuntos de entrada, registrando os tempos em arquivos CSV para posterior analise estatistica e visualizacao grafica.

## Introducao

A eficiencia computacional e um fator importante em sistemas que precisam processar grandes volumes de dados. Algoritmos de ordenacao possuem comportamentos diferentes conforme o tamanho da entrada, a distribuicao dos valores e o ambiente de processamento. Por isso, este trabalho compara algoritmos com caracteristicas distintas: Quick Sort e Merge Sort, baseados em divisao e conquista; Counting Sort, baseado em contagem de ocorrencias; e Insertion Sort, simples e eficiente para entradas pequenas ou quase ordenadas.

As implementacoes paralelas utilizam recursos de concorrencia da linguagem Java. Quick Sort e Merge Sort foram paralelizados com `ForkJoinPool`, enquanto Counting Sort e Insertion Sort utilizam divisao por blocos e threads. O objetivo e observar quando a paralelizacao traz ganho real e quando o custo de criacao, sincronizacao e combinacao das tarefas reduz sua vantagem.

## Metodologia

Foi desenvolvido um framework de testes em Java capaz de gerar entradas de diferentes tipos: aleatoria, ordenada, reversa e com poucos valores unicos. Para cada combinacao de algoritmo, tipo de entrada, tamanho e numero de threads, sao realizadas cinco amostras. O tempo e medido com `System.nanoTime()`, convertido para milissegundos e registrado em CSV.

Os arquivos gerados sao:

- `benchmark-*.csv`, com cada execucao individual.
- `resumo-*.csv`, com media, minimo, maximo e desvio padrao.

Os parametros podem ser ajustados na execucao:

```bash
./scripts/run-benchmark.sh --sizes=1000,5000,10000,25000 --threads=1,2,4,8
```

A analise estatistica considera a media e o desvio padrao para identificar padroes de desempenho e estabilidade. A visualizacao pode ser feita pelo visualizador Swing incluido no projeto:

```bash
./scripts/view-charts.sh
```

## Resultados e Discussao

Os resultados devem ser gerados na maquina utilizada para a apresentacao, pois o desempenho depende diretamente do processador, quantidade de nucleos, memoria disponivel e carga do sistema. Em geral, espera-se observar:

- Quick Sort tende a apresentar bom desempenho geral em entradas aleatorias.
- Merge Sort costuma ser estavel e se beneficia bem de paralelizacao em entradas maiores.
- Counting Sort e muito eficiente quando o intervalo de valores e limitado, mas seu consumo de memoria cresce com o maior valor presente.
- Insertion Sort e competitivo apenas em entradas pequenas ou parcialmente ordenadas; em entradas grandes, seu custo quadratico fica evidente.
- Versoes paralelas podem ser mais lentas em entradas pequenas, pois o custo de coordenar threads pode superar o ganho de processamento.

Os graficos devem demonstrar a relacao entre tamanho da entrada e tempo medio de execucao. Recomenda-se comparar cada algoritmo separadamente e tambem observar o impacto da variacao de threads.

## Conclusao

O estudo mostra que nao existe um algoritmo universalmente superior em todos os cenarios. O desempenho depende do tamanho da entrada, da distribuicao dos dados e da capacidade de paralelizacao do algoritmo. A paralelizacao tende a ser vantajosa em entradas maiores e em algoritmos com divisao natural do problema, como Merge Sort e Quick Sort. Para entradas pequenas, a versao serial frequentemente e suficiente e pode evitar custos desnecessarios de concorrencia.

## Referencias

- Cormen, T. H.; Leiserson, C. E.; Rivest, R. L.; Stein, C. *Introduction to Algorithms*. MIT Press.
- Oracle. *Java Platform, Standard Edition Documentation*. Disponivel em: https://docs.oracle.com/en/java/
- Sedgewick, R.; Wayne, K. *Algorithms*. Addison-Wesley.

## Anexos

Codigo fonte das implementacoes:

- `src/main/java/br/edu/benchmark/QuickSort.java`
- `src/main/java/br/edu/benchmark/MergeSort.java`
- `src/main/java/br/edu/benchmark/CountingSort.java`
- `src/main/java/br/edu/benchmark/InsertionSort.java`
- `src/main/java/br/edu/benchmark/BenchmarkRunner.java`
- `src/main/java/br/edu/benchmark/ChartViewer.java`

Link do GitHub:

- Inserir o link do repositorio apos publicar o projeto.
