# Como explicar o cardápio na prova

Comece com o aplicativo aberto. Vale mais mostrar o caminho de uma pizza pelo código do que tentar decorar os nomes de todas as classes.

## 1. Da parcial para a final

| Na parcial | Na final | Por quê |
|---|---|---|
| Dois layouts XML e duas Activities | Uma MainActivity e três funções de tela com @Composable | O Android cria uma Activity; Compose desenha em Kotlin a tela que a navegação selecionou. |
| findViewById e atribuições a .text | Text, Button, Column e parâmetros de estado | A descrição da tela é recalculada quando o estado observado muda (recomposição). |
| Três cartões escritos à mão | LazyColumn com items(dados.pratos, key = { it.id }) | A quantidade de cartões acompanha a lista, como o professor sugeriu com RecyclerView na parcial. |
| Intent explícita leva o ID | A chave Detalhes(pratoId) leva o ID pela pilha do Navigation 3 | É outra tela do mesmo aplicativo sem criar outra Activity. |
| Lista com find por ID | Lista para exibição + mapa por ID | O índice é montado uma vez por carga. A tela faz uma consulta esperada O(1) em vez de procurar um a um, O(n) no pior caso. |
| Três objetos escritos em Kotlin | Três registros em assets/cardapio.json | Ainda são dados locais, mas a leitura e a desserialização acontecem de verdade. |

A “parte do HTML” agora são funções com @Composable. Exemplo real simplificado: `Text(prato.nome)` descreve o texto a exibir e `Button(onClick = adicionar)` associa um clique a uma ação. Não há busca de Views por ID nem alteração de um TextView. Os poucos XML que sobraram são o manifesto, o nome do app e as ilustrações vetoriais da parcial; nenhum é layout de tela.

## 2. Em qual ordem abrir os arquivos

Os arquivos Kotlin estão em app/src/main/java/com/example/cardapiodigital/.

1. **MainActivity.kt**: chama setContent e cria o ViewModel com o repositório e o estado salvo. O repositório recebe apenas o AssetManager; o ViewModel não guarda a tela.
2. **dados/CardapioRepository.kt** e **app/src/main/assets/cardapio.json**: a função suspensa carregar abre o arquivo. O bloco withContext(Dispatchers.IO) tira a operação da thread da interface. O leitor é fechado por use. A função lerCardapio converte o texto em List<Prato> e valida preços, tempos e IDs únicos.
3. **modelo/Prato.kt**: é o contrato entre o JSON e o Kotlin. @Serializable pede ao plugin que gere o serializador. Campos com valor padrão null aceitam informação ausente. Os valores dos pratos e quantidades são usados para calcular cada subtotal em centavos; moeda formata só na apresentação.
4. **ui/CardapioViewModel.kt** e **ui/EstadoCardapio.kt**: concentram estado e ações. A interface recebe um StateFlow de leitura; somente o ViewModel publica cópias atualizadas. Ele cancela a leitura anterior se outra for iniciada. Durante um erro, não transforma falha em lista vazia.
5. **ui/CardapioApp.kt**: observe rememberNavBackStack(Cardapio). Um toque empilha Detalhes(2) para a pizza, outro empilha Pedido. NavDisplay associa cada chave a uma função Compose via entryProvider. Voltar retira uma chave; continuar escolhendo retorna à raiz. As rotas carregam IDs, nunca a descrição nem os preços duplicados.
6. **ui/TelaCardapio.kt**, **TelaDetalhes.kt**, **TelaPedido.kt** e **Componentes.kt**: cada função recebe dados e funções de clique. O botão chama uma ação do ViewModel; o StateFlow muda; a interface reflete o novo valor. O menu debug usa apenas um booleano local para indicar se está aberto.

## 3. Siga uma pizza pelo código

A pizza tem ID 2 e preço 3290. Tocar no cartão empilha Detalhes(2). A tela lê porId[2], apresenta o preço e passa o clique de “Adicionar” ao ViewModel. Na primeira vez, quantidades[2] não existe; o operador ?: usa zero. O novo mapa passa a ter a chave 2 com valor 1. Aumentando mais uma unidade, o valor fica 2. O subtotal é 3290 × 2 = 6580. Só na exibição os centavos viram “R$ 65,80”.

Ao diminuir de 1 para zero, o item sai do pedido. Cada prato aceita até 20 unidades. A tela desabilita o botão no limite, e o próprio ViewModel também aplica a regra. O total é calculado dos subtotais; não mantemos uma segunda variável que possa ficar fora de sincronia.

## 4. Perguntas que você pode demonstrar

**Por que usar coroutines se os dados não vêm da internet?** Ler um arquivo é entrada/saída e o conteúdo precisa ser analisado. O repositório faz esse trabalho fora da thread da interface. O ViewModel inicia a coroutine em viewModelScope e publica o resultado; ao ser descartado, seu escopo é cancelado. O delay da demonstração apenas deixa o progresso visível.

**Que diferença existe entre vazio e erro?** Vazio é uma leitura bem-sucedida cujo JSON é []. Erro é falha de leitura, de formato ou de validação; não sabemos que o cardápio está vazio. Os dois resultados têm textos e ações próprios. Mostre a troca pelo menu Demonstração.

**Por que dois tipos de estado?** Catalogo descreve o resultado da carga. Quantidades guarda o que o cliente escolheu. Um cardápio cheio pode coexistir com um pedido vazio. O ViewModel mantém as escolhas inclusive se você demonstrar erro e reabrir o cardápio normal.

**O que muda se o tempo ou os alergênicos forem nulos?** O cartão de detalhes informa “Tempo não informado” ou “Informação não fornecida”. Null não significa zero minutos nem ausência de alergênicos. A salada mostra os dois exemplos, um campo omitido e um null explícito.

**Por que guardar o ID e o preço em centavos?** O ID identifica o prato mesmo que sua posição na lista mude. O valor em centavos evita erros de arredondamento nas contas: somamos e multiplicamos inteiros, depois formatamos no padrão brasileiro. O índice por ID exige que os IDs sejam únicos; o repositório verifica isso.

**O pedido vai para onde?** Fica no aplicativo. O ViewModel sobrevive à rotação. O SavedStateHandle guarda pares de IDs e quantidades para a restauração de uma sessão pelo Android. Não existe compra, envio ao restaurante ou histórico permanente. Evitamos rede e credenciais porque o objetivo é estudar o fluxo do cardápio.

**Como mostrar que é Navigation 3?** Abra CardapioApp.kt: NavKey identifica a rota, a pilha guarda os destinos, e NavDisplay escolhe a tela do topo. Abra o manifesto e mostre que há somente uma Activity. Não existe NavHostController do Navigation 2.

## 5. Ensaio de dois minutos

Mostre uma pizza nos detalhes e duas unidades no pedido. Aponte no código o preço em centavos, a rota com o ID e a ação adicionar. Volte, abra a salada e mostre os opcionais. Na tela inicial, abra Demonstração, force o erro, recupere o cardápio e depois mostre a lista vazia. Para diferenciar falha de uma aplicação travada, indique qual texto o usuário vê e qual ação permite continuar.
