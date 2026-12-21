# 🔴 Pokédex Compose

Uma aplicação Android moderna e elegante para explorar informações sobre Pokémons, desenvolvida com as tecnologias mais recentes do ecossistema Android.

<div style="text-align: center;">

![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-purple?style=flat-square&logo=kotlin)
![Android](https://img.shields.io/badge/Android-API%2024+-green?style=flat-square&logo=android)
![Compose](https://img.shields.io/badge/Compose-Material%203-blue?style=flat-square&logo=android)
![Glance](https://img.shields.io/badge/Glance-1.2.0-orange?style=flat-square&logo=android)
![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-yellow?style=flat-square)

</div>

---

## 📱 Sobre o Projeto

Pokédex Compose é uma aplicação que permite aos usuários:
- 🔍 **Listar Pokémons** com paginação inteligente e cache local
- 🎯 **Buscar Pokémons** por ID ou nome completo e **filtrar por múltiplos tipos**
- 📊 **Visualizar detalhes completos**: stats, habilidades, fraquezas/resistências e cadeia evolutiva interativa
- ⚔️ **Comparar Pokémons lado a lado**: análise de atributos, vantagens de tipo e vencedor por estatística
- 🎲 **Widget na Tela Inicial (Jetpack Glance)**: sorteador de Pokémons interativo com layout responsivo e atalho para detalhes
- 🔊 **Gritos dos Pokémons**: Player de áudio integrado para escutar o som oficial de cada Pokémon
- 🤖 **Tradução automática offline** das descrições utilizando Google ML Kit
- ❤️ **Gerenciar favoritos** salvos localmente
- 💾 **Cache local inteligente** de dados para uso offline

A aplicação segue as melhores práticas de arquitetura Android moderna, padrões de design e utilização de bibliotecas Jetpack.

---

## 🛠️ Tech Stack

### Core & Framework
- **Kotlin** - Linguagem principal (2.0+)
- **Android 24+** - API mínima suportada
- **Compose** - Interface declarativa com Material Design 3
- **Jetpack Glance (1.2.0)** - AppWidgets reativos para a tela inicial do Android
- **Java 11** - Compilação com target moderno

### Arquitetura & Padrões
- **Clean Architecture** - Separação de responsabilidades em camadas (Data, Domain, Presentation)
- **MVVM** - Model-View-ViewModel para gerenciamento de estado
- **Repository Pattern** - Abstração da fonte de dados
- **RemoteMediator + Paging 3** - Paginação eficiente com cache local no Room

### AI & On-Device Machine Learning
- **Google ML Kit Translate** - Tradução on-device automática das descrições de espécies de inglês para português

### Networking & Image Loading
- **Retrofit 2** - Cliente HTTP type-safe
- **OkHttp** - Interceptação e logging de requisições
- **GSON** - Serialização/Desserialização JSON
- **Coil** - Carregamento de imagens assíncrono e em cache com suporte Compose

### Persistência Local
- **Room Database** - ORM SQLite com Type Safety
- **KSP (Kotlin Symbol Processing)** - Compilação de anotações Kotlin

### Injeção de Dependência
- **Koin** - Framework DI leve e intuitivo

### Testes
- **JUnit 4** - Testes unitários
- **Mockk** - Mocks para testes
- **Turbine** - Testes de Kotlin Flows
- **Espresso** - Testes de UI de instrumentação
- **Architecture Core Testing** - Testes de LiveData/StateFlow

---

## 🏗️ Arquitetura

### Estrutura do Projeto

```
PokedexCompose/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/pokedex/
│   │   │   │   ├── common/          # Código compartilhado (DB, DI, Retrofit)
│   │   │   │   │   ├── database/    # Room DB e Favoritos Dao/Entity
│   │   │   │   │   ├── di/          # Módulos Koin
│   │   │   │   │   ├── retrofit/    # Cliente HTTP
│   │   │   │   │   └── model/       # Enums e modelos compartilhados
│   │   │   │   │
│   │   │   │   ├── list/            # Feature: Lista, Busca e Favoritos
│   │   │   │   │   ├── data/        # Data Layer (DAO, API, Mappers, RemoteMediator)
│   │   │   │   │   ├── domain/      # Domain Layer (Use Cases, Repositories)
│   │   │   │   │   └── view/        # Presentation Layer (UI Compose, ViewModels)
│   │   │   │   │
│   │   │   │   ├── details/         # Feature: Detalhes do Pokémon e Comparador
│   │   │   │   │   ├── data/        # Data Layer & Translator (ML Kit)
│   │   │   │   │   ├── domain/      # Domain Layer
│   │   │   │   │   └── view/        # Presentation Layer & Comparador Lado a Lado
│   │   │   │   │
│   │   │   │   ├── widget/          # Feature: AppWidget para Tela Inicial (Jetpack Glance)
│   │   │   │   │   ├── PokedexWidget.kt
│   │   │   │   │   └── PokedexWidgetReceiver.kt
│   │   │   │   │
│   │   │   │   ├── ui/              # Temas e cores globais
│   │   │   │   └── utils/           # Funções utilitárias e extensões
│   │   │   │
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── test/                    # Testes unitários
│   │   └── androidTest/             # Testes de instrumentação
│   │
│   └── build.gradle.kts             # Build config do módulo
│
├── gradle/
│   └── libs.versions.toml           # Version Catalog de dependências
│
└── build.gradle.kts
```

### Fluxo de Dados (Data Flow)

```mermaid
graph TD
    UI[Compose UI / Screens] -->|Observa StateFlow| ViewModel[ViewModel]
    ViewModel -->|Executa| UseCase[Domain Use Cases]
    UseCase -->|Consulta| Repository[Pokemon Repository]
    Repository -->|Gerencia| RemoteMediator[RemoteMediator / Paging 3]
    RemoteMediator -->|Cache Local| Room[Room Database / SQLite]
    RemoteMediator -->|Requisições HTTP| Retrofit[Retrofit / PokéAPI v2]
    DetailsData[Details Data Layer] -->|Tradução On-Device| MLKit[Google ML Kit Translate]
    Widget[Jetpack Glance Widget] -->|Consulta & Salva| Room
    Widget -->|Fallback On-Demand| Retrofit
```

---

## 📚 Funcionalidades Principais

### 1️⃣ Listagem de Pokémons
- Paginação com **Paging 3** para rolagem fluida
- **RemoteMediator** sincroniza automaticamente dados da API com o banco local
- **Indicador de carregamento temático**: Animação de Pokébola com `rememberInfiniteTransition`

### 2️⃣ Busca & Filtros por Tipo
- **Busca por nome exato**: Digite o nome do pokémon (ex: "pikachu")
- **Busca por ID**: Digite o número identificador do pokémon (ex: "25")
- **Filtro por múltiplos tipos**: Dropdown com checkboxes para filtrar por um ou mais tipos (Grama, Fogo, Água, etc.)

### 3️⃣ Detalhes do Pokémon
Ao abrir os detalhes de um pokémon, você visualiza:
- 🖼️ **Arte Oficial**: Imagem de alta qualidade via Coil com cache inteligente
- ✨ **Visualização Shiny**: Alternância dinâmica entre a arte oficial tradicional e a versão Shiny através do botão *Shiny ✨*
- 📊 **Stats Atributos**: HP, Ataque, Defesa, Sp. Atk, Sp. Def e Velocidade com barras de progresso coloridas
- 🏷️ **Tipos**: Tags visuais coloridas de acordo com o elemento
- 🎯 **Habilidades**: Habilidades especiais do pokémon
- ⚡ **Relações de Dano & Fraquezas**: Cálculo de multiplicadores de dano, super efetividade e imunidades
- 📈 **Cadeia Evolutiva Interativa**: Árvore de evolução completa com suporte a navegação direta ao clicar em qualquer evolução
- 📝 **Descrição traduzida**: Informações da espécie traduzidas automaticamente via ML Kit

### 4️⃣ Tradução Automática no Dispositivo (Google ML Kit)
- As descrições originais da PokéAPI são em inglês e são traduzidas automaticamente para português **no próprio dispositivo** utilizando a API do **Google ML Kit Translate**
- Operação assíncrona com suporte a fallback gracioso caso o modelo não esteja baixado

### 5️⃣ Gerenciamento de Favoritos
- ❤️ **Salvar Favoritos**: Adicione ou remova qualquer pokémon da lista de favoritos com um toque
- 💾 **Persistência Local no Room**: Dados mantidos de forma persistente no banco de dados local (`favorite_table`)
- 📋 **Aba Dedicada**: Navegação rápida via barra inferior (BottomNavigation) para consultar Pokémons favoritados

### 6️⃣ Design, UX & Preservação de Estado
- Interface moderna com **Material Design 3**
- Paleta de cores dinâmica ajustada por tipo de pokémon
- Dark Mode automático integrado ao tema
- **Preservação de Estado da UI**: Uso de `rememberSaveableStateHolder` para manter a posição exata de rolagem da lista (`LazyListState`) e a aba ativa ao navegar

### 7️⃣ Comparador de Pokémons (Lado a Lado)
- 📊 **Confronto de Atributos Animado**: Comparativo direto de HP, Ataque, Defesa, Sp. Atk, Sp. Def e Velocidade com barras de progresso animadas (`Animatable` em 800ms) e troféu 🏆 indicando o vencedor de cada stat
- 📈 **Total Base Stats**: Comparação da soma total de poder de combate
- ⚔️ **Vantagem Elemental de Tipo**: Análise automatizada de fraquezas e ataques super efetivos entre os dois Pokémons (com card dedicado para vantagens ou confronto neutro)
- 🎨 **Design com Gradientes de Tipo**: Molduras circulares, fundos e textos de nome e ID renderizados com gradientes coloridos (`Brush.linearGradient`) dos tipos do Pokémon
- ✏️ **Seleção Dinâmica & UX Graciosa**: Alteração do ID de qualquer um dos dois Pokémons diretamente na tela, com transição suave de carregamento e tratamento de erro em pop-up sem fechar o comparador

### 8️⃣ Widget para Tela Inicial (Jetpack Glance)
- 🎲 **Sorteio Interativo de Pokémons**: Botão *"🎲 Sortear"* para sorteio aleatório de Pokémons diretamente na tela inicial do celular
- 📐 **Layout Responsivo Dinâmico (`SizeMode.Exact` & `LocalSize`)**: Adaptação automática e proporcional do tamanho da imagem, ícone, títulos e botões conforme o usuário redimensiona o card (tamanho padrão 3x2, com suporte fluido a 2x2, 4x3, etc.)
- ⚡ **Sem Piscadas de Imagem**: Gerenciamento rigoroso do ciclo de vida dos estados (`WidgetEntityState` e `WidgetImageState`) garantindo que a foto antiga nunca seja exibida enquanto a nova está baixando
- 🛡️ **Tratamento de Erros e Offline Gracioso**: Em caso de falha de conexão ou erro de rede, o widget desativa a tela de carregamento e exibe um estado seguro (*"⚠️ Erro" / "⚠️ Repetir"*)
- 🔍 **Acesso Rápido aos Detalhes**: Clique exclusivo no botão *"🔍 Detalhes"* para abrir diretamente a tela de detalhes completa do Pokémon sorteado

### 9️⃣ Gritos do Pokémon (Pokémon Cries)
- 🔊 **Player de Áudio Nativo (`android.media.MediaPlayer`)**: Botão dedicado de som na tela de detalhes do Pokémon para tocar o grito oficial do Pokémon
- ⚡ **Carregamento Dinâmico**: Obtenção das URLs de áudio da PokéAPI (`cries.latest`) com fallback dinâmico para os arquivos oficiais em alta qualidade
- ✨ **Animação Visual Reativa**: Ícone de som com animação fluida de escala (`animateFloatAsState`) e destaque visual enquanto o som está em execução
- 🛡️ **Gestão Inteligente de Ciclo de Vida**: Liberação automática do recurso de mídia (`DisposableEffect`) ao trocar de Pokémon ou sair da tela, evitando vazamento de memória ou reprodução indevida

---

## 🚀 Como Usar

### Pré-requisitos
- Android Studio Ladybug ou superior
- Android SDK 24 (API Level 24) ou superior
- Kotlin 2.0+
- Git

### Instalação

1. **Clone o repositório**
```bash
git clone https://github.com/RobertaMaria/PokedexCompose.git
cd PokedexCompose
```

2. **Abra no Android Studio**
- Abra a pasta do projeto no Android Studio.

3. **Sincronize as dependências**
- O Gradle fará o sync automaticamente ou execute `./gradlew build` via terminal.

4. **Execute a aplicação**
- Conecte um dispositivo físico ou inicie um emulador Android e clique em **Run (▶️)**.

---

## 🔌 API Integrada

A aplicação consome a **PokéAPI v2** (https://pokeapi.co/)

### Endpoints Utilizados

| Funcionalidade | Endpoint | Método |
|---|---|---|
| Listar pokémons | `GET /pokemon?limit=20&offset=X` | Paginado |
| Detalhes por ID | `GET /pokemon/{id}` | Único |
| Detalhes por nome | `GET /pokemon/{name}` | Único |
| Espécie | `GET /pokemon-species/{id}` | Detalhes |
| Cadeia evolutiva | `GET /evolution-chain/{id}` | Detalhes |
| Relações de tipo | `GET /type/{name}` | Detalhes |

---

## 💾 Banco de Dados Local

### Estratégia de Persistência

**RemoteMediator Pattern (Room + Paging 3):**
1. Primeira carga: Busca por pokémons na API REST
2. Armazena no Room Database (`pokemon_table` e `remote_keys_table`)
3. Garante consulta fluida e suporte a uso offline

**Tabelas Room:**
- `pokemon_table` - Armazena pokémons, imagens (artes oficial normal e shiny), estatísticas completas, alturas, pesos e tipos
- `remote_keys_table` - Gerencia chaves de paginação (prevKey, nextKey)
- `pokemon_specie_table` - Dados da espécie e evoluções
- `pokemon_evolution_table` - Estrutura da cadeia evolutiva
- `favorite_table` - Registro de Pokémons salvos como favoritos

---

## 🧪 Testes

A aplicação possui testes unitários e de integração abrangentes:

### Executar Testes Unitários
```bash
./gradlew test
```

### Executar Testes de Instrumentação (UI/Android)
```bash
./gradlew connectedAndroidTest
```

### Escopo de Testes
- ✅ Repository Pattern & Data Sources
- ✅ Use Cases de negócio
- ✅ ViewModels e validações de StateFlow
- ✅ Mappers e conversores de dados
- ✅ RemoteMediator e comportamento de paginação
- ✅ Componentes visuais em Compose (com tags de teste `testTag`)

---

## 🎨 Paleta de Cores por Tipo

| Tipo | Cor Hex | Tipo | Cor Hex |
|---|---|---|---|
| Normal | `#A8A878` | Terra | `#E0C068` |
| Fogo | `#F08030` | Voador | `#A890F0` |
| Água | `#6890F0` | Psíquico | `#F85888` |
| Elétrico | `#F8D030` | Inseto | `#A8B820` |
| Grama | `#78C850` | Rocha | `#B8A038` |
| Gelo | `#98D8D8` | Fantasma | `#705898` |
| Luta | `#C03028` | Dragão | `#7038F8` |
| Veneno | `#A040A0` | Sombrio | `#705848` |
| Metálico | `#B8B8D0` | Fada | `#EE99AC` |

---

## 📊 Performance & Otimizações

✅ **Paging 3 + RemoteMediator**: Carregamento sob demanda em lotes de 20 pokémons com cache SQLite.  
✅ **Lazy Loading de Imagens (Coil)**: Carregamento assíncrono com cache em memória/disco e placeholders.  
✅ **Kotlin Coroutines & Flow**: Operações assíncronas sem bloqueio da UI main thread.  
✅ **ML Kit On-Device**: Tradução executada localmente sem requisições adicionais a APIs externas.  
✅ **Jetpack Glance AppWidget**: Layouts reativos e inteligentes para a tela inicial sem causar consumo excessivo de bateria.  
✅ **State Preservation**: Manutenção do estado de rolagem com `rememberSaveable`.

---

## 📝 Roadmap Futuro

- [ ] **Gerenciador de Equipe (Team Builder)** - Montagem e salvamento de times de até 6 pokémons para batalha
- [ ] **Gráfico Radar de Stats** - Exibição de atributos em gráfico de radar/teia desenhado em Compose Canvas

---

## 👨‍💻 Autor

- GitHub: [@RobertaMaria](https://github.com/RobertaMaria)
- LinkedIn: [Roberta-Ramos](https://www.linkedin.com/in/roberta-ramos-14b0a6199/)
- Email: robertaji26@gmail.com
