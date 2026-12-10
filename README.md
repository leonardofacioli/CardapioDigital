# Sabor da Casa · Cardápio Digital

Aplicativo da final de Mobile I. O cliente consulta três pratos, confere ingredientes, alergênicos e tempo de preparo, escolhe quantidades e vê o total do pedido. É uma simulação local: não há envio à cozinha, cobrança, conta ou servidor. As três telas são feitas em Kotlin com Jetpack Compose.

## Como executar no Android Studio (Windows, macOS ou Linux)

1. Clone este repositório ou extraia o ZIP do projeto. No Android Studio, escolha **Open** e selecione a pasta que contém **settings.gradle.kts**, **gradlew** e **app**. Não abra apenas a pasta app.
2. Use uma edição do Android Studio compatível com **Android Gradle Plugin 8.13.2**, por exemplo **Otter 2025.2.1** ou **Panda 2025.3.1**. No SDK Manager, instale **Android SDK Platform 36** (Android 16), **Android SDK Build-Tools 35.0.0** e **Android SDK Platform-Tools**. Se precisar selecionar uma versão específica das ferramentas, marque *Show Package Details*.
3. Em **Settings → Build, Execution, Deployment → Build Tools → Gradle**, aponte **Gradle JDK** para seu **JDK 21** (por exemplo, Temurin 21). Para o terminal, use esse mesmo JDK em JAVA_HOME. O projeto gera bytecode compatível com Java 17; com o JDK 21 não é necessário instalar outro Java. Use o Gradle Wrapper incluído (8.13).
4. Deixe o Gradle sincronizar. Na primeira compilação é necessária internet para baixar as dependências de Google Maven, Maven Central e Gradle. Depois de instalado, o aplicativo funciona offline.
5. Selecione um emulador no Device Manager ou um celular com depuração USB habilitada. O dispositivo precisa de **Android 7.0 / API 24 ou superior**. Selecione a configuração **app**, variante **debug**, e clique em **Run ▶**. A primeira tela mostra o cardápio.
6. Não crie .env nem secrets.properties. Nenhuma credencial é necessária. O caminho local do SDK é configurado pelo Android Studio; não precisa alterar código.

### Compilar e testar no terminal

Execute na mesma pasta de settings.gradle.kts. Se não abrir o projeto no Android Studio antes, configure ANDROID_HOME para o diretório do Android SDK. Comandos para **PowerShell**:

```powershell
.\gradlew.bat --version
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:installDebug
```

No **macOS/Linux ou Git Bash**:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
./gradlew :app:installDebug
```

Somente installDebug requer dispositivo ou emulador conectado. Abra **Sabor da Casa** no dispositivo após instalar. Se um ZIP perder a permissão de execução no Linux/macOS, rode `chmod +x gradlew`. APK: `app/build/outputs/apk/debug/app-debug.apk`. Relatório de testes: `app/build/reports/tests/testDebugUnitTest/index.html`. A suíte de interface usa Robolectric; seu primeiro uso baixa a imagem de testes da JVM e não exige AVD.

## Roteiro de demonstração

1. **Lista → detalhes:** no cardápio, toque na **Pizza Margherita**. A mesma tela de detalhes atende a qualquer prato; a rota transporta só o ID.
2. **Detalhes → pedido:** toque em **Adicionar ao pedido** e **Ver meu pedido**. Aumente para duas pizzas: 2 × R$ 32,90 = **R$ 65,80**. Escolha **Continuar escolhendo**, abra a **Salada da Horta** e veja os dois campos não informados. Adicione uma salada: o total passa a **R$ 85,70**. Remova tudo para ver o pedido vazio.
3. **Estado:** adicione um item e gire o aparelho; a rota e as quantidades são preservadas. O pedido existe para esta sessão, não é um histórico permanente.
4. **Operação assíncrona:** no cardápio da variante debug, abra **Demonstração**. **Cardápio da casa** mostra o progresso e depois os pratos; **Cardápio vazio** lê uma lista JSON vazia; **Falha de leitura** lê um JSON com estrutura incompatível. **Tentar novamente** e **Abrir cardápio da casa** voltam a ler o arquivo normal. A espera de 900 ms só é ativada pelo menu para tornar o progresso visível; o carregamento normal não tem atraso artificial. Os arquivos de demonstração e o acesso pelo menu não entram na experiência de release.

## Onde encontrar cada critério

| Critério | Implementação |
|---|---|
| 3 telas Compose (1,0) | TelaCardapio, TelaDetalhes e TelaPedido; MainActivity usa setContent. Sem res/layout. |
| Lista sob demanda (0,5) | LazyColumn e items com chave prato.id em TelaCardapio. O pedido também utiliza LazyColumn. |
| Estado e ações (1,0) | CardapioViewModel expõe StateFlow; a UI coleta com collectAsStateWithLifecycle. Adicionar, diminuir e remover passam pelo ViewModel. |
| Coroutines (1,0) | viewModelScope.launch inicia a operação; o repositório abre, lê e decodifica o arquivo em Dispatchers.IO. |
| Feedback (1,0) | Catalogo.Carregando, Erro, Vazio e Disponivel. ComCatalogo exibe o estado e oferece recuperação quando aplicável. Pedido vazio é um estado separado. |
| Navigation 3, uma Activity (1,0) | CardapioApp usa NavKey, rememberNavBackStack, entryProvider e NavDisplay; o manifesto registra apenas MainActivity. |
| Opcionais (0,5) | A salada tem alergenicos: null e omite tempoPreparoMin. O modelo aceita String? e Int?; a UI informa a ausência de cada um. |
| kotlinx.serialization (1,0) | Prato é @Serializable; lerCardapio chama Json.decodeFromString<List<Prato>> sobre o conteúdo real de assets. As rotas também são serializáveis. |
| Credenciais e logs (obrigatório) | O aplicativo não usa credenciais, serviços externos, permissão de internet nem chamadas de log de dados. Arquivos locais, chaves de assinatura e segredos estão no .gitignore. |

## Bibliotecas e ferramentas

- **Compose Foundation, UI e Material 3:** lista, textos, imagens, botões, tema e composição das telas. A Compose BOM alinha as versões dos componentes.
- **Activity Compose / KTX:** hospeda a interface na única ComponentActivity e obtém o ViewModel da Activity.
- **Lifecycle:** ciclo de vida do ViewModel, observação do estado com Compose e recuperação das quantidades com SavedStateHandle.
- **Navigation 3 (runtime e UI):** pilha de rotas e exibição do destino atual.
- **Kotlin coroutines e kotlinx.serialization JSON:** leitura assíncrona e transformação do JSON em modelos Kotlin.
- **Somente nos testes:** JUnit, coroutines-test, Compose UI Test e Robolectric exercitam regras, carregamento e cliques nas telas.

Para entender o fluxo de código e preparar a apresentação, consulte [o guia de estudo](docs/GUIA_DA_PROVA.md). Para levar a final ao mesmo repositório da parcial sem misturar as duas versões, veja [o passo a passo de entrega](docs/ENTREGA.md).

Referências: [Navigation 3 no Android](https://developer.android.com/guide/navigation/navigation-3), [listas em Compose](https://developer.android.com/develop/ui/compose/lists) e [serialização em Kotlin](https://kotlinlang.org/docs/serialization.html).
