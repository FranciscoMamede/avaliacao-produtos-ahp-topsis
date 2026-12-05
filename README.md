# CompareAI — Avaliação Comparativa Multicritério (AHP-TOPSIS)

Aplicativo Android em **Kotlin + Jetpack Compose (Material 3)** com arquitetura **MVVM**,
desenvolvido para a disciplina FACOM32503 (Programação para Dispositivos Móveis — UFU).

O AHP gera os pesos dos critérios a partir de comparações par a par (escala de Saaty) e valida
a consistência (RC ≤ 0,10). O TOPSIS usa esses pesos para ranquear os produtos pela distância
euclidiana às soluções ideais A+ e A−.

## Como abrir e executar

1. Abra a pasta `DecidePlus` no **Android Studio** (Ladybug 2024.2 ou mais recente).
2. Aguarde o *Gradle Sync* (o Android Studio baixa o Gradle 8.9 indicado em `gradle/wrapper`).
   Se ele pedir para gerar o *Gradle wrapper*, aceite.
3. Execute no emulador ou no aparelho (minSdk 26 / Android 8.0).
4. Testes dos motores: `app/src/test/.../AhpTopsisTest.kt` → botão ▶ ao lado da classe
   (ou `./gradlew test`). Eles reproduzem a simulação do enunciado (Produto C, C* = 0,8419).

## Fluxo de telas (NavHost)

| Etapa | Tela | Arquivo |
|---|---|---|
| — | Splash CompareAI (primeira tela; espera os dados carregarem) | `ui/screens/SplashScreen.kt` |
| 1/4 | Categorias (cards) | `CategoriesScreen.kt` |
| 1/4 | Produtos da categoria e detalhes do produto | `ProductsScreens.kt` |
| 2/4 | Comparação par a par (Saaty), pesos e RC em tempo real | `AhpScreen.kt` |
| 3/4 | Matriz de decisão (valores por produto/critério) | `EvaluationScreen.kt` |
| 3/4 | Resumo + botão "Calcular ranking TOPSIS" | `SummaryScreen.kt` |
| 4/4 | Ranking final com vencedor destacado | `RankingScreen.kt` |
| 4/4 | Gráficos, matriz normalizada ponderada, A+/A−, matriz AHP | `DetailsScreen.kt` |

Se a RC passar de 0,10 o cartão fica vermelho ("REVER") e o botão de avançar é bloqueado.

## Arquitetura (4 camadas)

```
ui/            Compose: telas, componentes, tema, navegação
ui/DecisionViewModel.kt   StateFlow<DecisionUiState>; orquestra os motores (TOPSIS em Dispatchers.Default)
domain/        AhpEngine (média geométrica, λmax, IC, RC), SaatyScale, TopsisEngine
data/          DecisionRepository → Retrofit (remoto) com fallback para assets/ (offline)
```

## Base de dados remota

O dataset `app/src/main/assets/dados-categorias-ahp-topsis.json` tem 4 categorias
(Notebooks, Smartphones, Veículos Elétricos, Nuvem), cada uma com 4 produtos, 5 critérios
(benefício/custo) e uma matriz pareada padrão consistente.

A base remota é esse mesmo arquivo, lido direto do GitHub (link *raw* da branch `main`):

`https://raw.githubusercontent.com/FranciscoMamede/ahp-topsis-product-evaluation/main/app/src/main/assets/dados-categorias-ahp-topsis.json`

Ao alterar o JSON na `main`, o app recebe os novos dados na próxima abertura (o GitHub pode
levar alguns minutos para atualizar o cache). Para usar outra base (Firebase Hosting, API própria),
passe a URL na compilação: `./gradlew assembleDebug -PdataUrl=https://...`

Sem rede, o app usa a cópia local e mostra "Modo offline · dados locais" na tela de categorias.
Com a base remota ativa aparece "Dados sincronizados da base remota".

**Teste local da base remota (emulador):** o build *debug* permite HTTP só para `10.0.2.2`
(o PC visto pelo emulador). Sirva a pasta `assets` (ex.: `npx http-server app/src/main/assets -p 8765`)
e compile com `-PdataUrl=http://10.0.2.2:8765/dados-categorias-ahp-topsis.json`.

Os nomes de produtos e fabricantes do dataset são fictícios e os valores são ilustrativos.
As fotos (`imageUrl`) são imagens ilustrativas do [Unsplash](https://unsplash.com/license),
de uso livre; elas não retratam os produtos fictícios.
