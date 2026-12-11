# RangoLegal

Aplicativo Android de receitas caseiras e econômicas. O catálogo traz três receitas com fotos, tempo de preparo, custo estimado, rendimento e ingredientes. Cada receita pode ser preparada em um passo a passo, mesmo sem internet.

## Como executar

- Android Studio Quail 4 (2026.1.4) ou uma versão posterior compatível com o Android Gradle Plugin 9.4.
- JDK 21 para o Gradle. No Android Studio, configure o **Gradle JDK** nas configurações do Gradle. Pelo terminal, aponte `JAVA_HOME` para esse JDK.
- Android SDK Platform 37 e Android SDK Build-Tools 36.0.0 para compilar, disponíveis no **SDK Manager**.
- Emulador ou aparelho com Android 8.0 (API 26) ou superior.

### Pelo Android Studio

1. Clone este repositório e abra a pasta `RangoLegal` no Android Studio.
2. Aguarde a sincronização do Gradle. O Gradle Wrapper usa a versão 9.7.0 e a primeira compilação precisa de acesso à internet para baixar dependências.
3. Para criar um emulador, abra **View → Tool Windows → Device Manager** e clique em **+ → Create Virtual Device**. Escolha um perfil de celular, como um **Pixel**, e avance.
4. Selecione uma imagem de sistema do Android 8.0 (API 26) ou superior, faça o download se necessário e clique em **Finish**. Se já tiver um emulador compatível, pode usá-lo diretamente no próximo passo.
5. Na barra superior do Android Studio, selecione a configuração `app` e o emulador. Clique em **Run** (▶). Se o emulador estiver desligado, o Android Studio o inicia, instala o app e abre o RangoLegal.

Para ver o emulador dentro do Android Studio, mantenha **Launch in the Running Devices tool window** ativado em **Settings → Tools → Emulator**.

Para usar um aparelho compatível, habilite a depuração USB, conecte-o ao computador e selecione-o no lugar do emulador na barra superior.

O aplicativo usa um catálogo incluído no APK. Ele dispensa configuração de API, banco de dados, senhas e `secrets.properties`.

### Se o emulador travar ao iniciar no Windows

1. No **Device Manager**, abra o menu **⋮** do aparelho virtual e selecione **Stop**, se disponível.
2. Em **Tools → SDK Manager → SDK Tools**, atualize o **Android Emulator** para a versão **37.3.10 ou uma estável posterior** e clique em **Apply**. A versão 37.3.10 corrige um travamento no Windows quando a pasta do usuário ou do aparelho virtual tem caracteres acentuados. [Notas oficiais da correção](https://developer.android.com/studio/releases/emulator#37.3.10)
3. De volta ao **Device Manager**, use **⋮ → Cold Boot Now** para iniciar o aparelho sem carregar o estado anterior. Quando aparecer a tela inicial do Android, selecione o aparelho na barra superior e clique em **Run** (▶).

### Pelo terminal

Configure `ANDROID_HOME` com a pasta indicada em **Android SDK Location** no **SDK Manager**.

Para gerar o APK, rodar os testes unitários e executar o lint, use o comando abaixo na raiz do projeto. Essas tarefas funcionam com o emulador desligado. No Linux ou macOS, troque `.\gradlew.bat` por `sh ./gradlew` nos comandos desta seção.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Com um emulador iniciado ou um aparelho conectado, você pode executar o teste automatizado do fluxo entre as três telas.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Se o teste mostrar `INSTALL_FAILED_ALREADY_EXISTS`, execute-o em um aparelho virtual novo.

## Telas e funcionamento

| Tela | O que permite fazer |
| --- | --- |
| Receitas | Ver o catálogo em uma `LazyColumn` e buscar pelo nome, com ou sem acentos. |
| Detalhes | Consultar o custo, o tempo, o rendimento, os ingredientes e o modo de preparo. |
| Preparo guiado | Avançar e voltar pelas instruções e confirmar o fim do preparo. |

A `MainActivity` hospeda as três telas Compose. O `NavDisplay` do Navigation 3 observa a pilha criada por `rememberNavBackStack`. Os destinos de detalhes e preparo recebem o ID da receita. Assim, as duas telas consultam a mesma receita carregada no catálogo.

O `RecipeViewModel` expõe o estado por `StateFlow`, atualiza o filtro e permite tentar o carregamento novamente. O `RecipeRepository` lê `app/src/main/assets/recipes.json` em uma coroutine com `Dispatchers.IO` e transforma o JSON em objetos `Recipe` com `kotlinx.serialization`. A tela mostra um indicador enquanto carrega, as receitas em caso de sucesso e mensagens distintas para falha, catálogo vazio e busca sem resultados. A mensagem de falha oferece nova tentativa.

Quando `timeMinutes` (`Int?`) está ausente, a interface exibe “Tempo não informado”. A dica (`String?`) só aparece quando está disponível. Os testes locais exercitam a leitura do catálogo, esses campos opcionais, a busca e os estados de carregamento, erro, nova tentativa e catálogo vazio.

O aplicativo funciona offline e apresenta falhas com mensagens genéricas na interface. A regra `secrets.properties` no `.gitignore` protege arquivos locais com esse nome de serem adicionados normalmente ao Git.

[Créditos das fotos](docs/IMAGENS.md)
