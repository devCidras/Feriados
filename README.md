<p align="center">
  <img src="app/src/main/res/drawable-nodpi/logo_feriados.png" alt="Logótipo da app Feriados" width="120">
</p>

<h1 align="center">Feriados</h1>

<p align="center">
  App Android que mostra os próximos feriados nacionais de Portugal<br>
  e deixa fazer planos para cada um deles.
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="Firebase" src="https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-FFCA28?logo=firebase&logoColor=black">
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white">
</p>

## Capturas de ecrã

A app segue o tema do telemóvel, por isso também funciona em modo escuro.

**Modo claro**

<table>
  <tr>
    <td align="center"><img src="docs/capturas/claro/1-login.png" width="170" alt="Ecrã de login (modo claro)"></td>
    <td align="center"><img src="docs/capturas/claro/2-lista.png" width="170" alt="Lista de feriados (modo claro)"></td>
    <td align="center"><img src="docs/capturas/claro/3-detalhe.png" width="170" alt="Detalhe de um feriado (modo claro)"></td>
    <td align="center"><img src="docs/capturas/claro/4-planos.png" width="170" alt="Os meus planos (modo claro)"></td>
    <td align="center"><img src="docs/capturas/claro/5-sem-internet.png" width="170" alt="Lista sem internet (modo claro)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Login</sub></td>
    <td align="center"><sub>Próximos feriados</sub></td>
    <td align="center"><sub>Detalhe</sub></td>
    <td align="center"><sub>Os meus planos</sub></td>
    <td align="center"><sub>Sem internet</sub></td>
  </tr>
</table>

**Modo escuro**

<table>
  <tr>
    <td align="center"><img src="docs/capturas/escuro/1-login.png" width="170" alt="Ecrã de login (modo escuro)"></td>
    <td align="center"><img src="docs/capturas/escuro/2-lista.png" width="170" alt="Lista de feriados (modo escuro)"></td>
    <td align="center"><img src="docs/capturas/escuro/3-detalhe.png" width="170" alt="Detalhe de um feriado (modo escuro)"></td>
    <td align="center"><img src="docs/capturas/escuro/4-planos.png" width="170" alt="Os meus planos (modo escuro)"></td>
    <td align="center"><img src="docs/capturas/escuro/5-sem-internet.png" width="170" alt="Lista sem internet (modo escuro)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Login</sub></td>
    <td align="center"><sub>Próximos feriados</sub></td>
    <td align="center"><sub>Detalhe</sub></td>
    <td align="center"><sub>Os meus planos</sub></td>
    <td align="center"><sub>Sem internet</sub></td>
  </tr>
</table>

**Lembrete na véspera de um feriado**

<p align="center">
  <img src="docs/capturas/notificacao.png" width="380" alt="Notificação &quot;Amanhã é feriado&quot;">
</p>

## Funcionalidades

- **Próximos feriados nacionais**, obtidos da API [Nager.Date](https://date.nager.at), com a data por extenso em português e o próximo feriado em destaque no topo.
- **Contagem de dias** em cada feriado ("Faltam 6 dias", "Amanhã", "É hoje").
- **Pontes e fins de semana prolongados:** um feriado à sexta ou segunda dá "Fim de semana prolongado", à terça ou quinta "Dá para fazer ponte", e ao sábado ou domingo avisa que não há folga extra.
- **Detalhe** com a explicação de porque é que o dia é feriado, a contagem de dias e o aviso da ponte.
- **Planos** para cada feriado, ligados à conta e guardados no Firestore: criar, editar, apagar e **partilhar** (WhatsApp, mensagens, etc.). A lista atualiza-se em tempo real e os feriados que já têm plano mostram "Tens 1 plano".
- **Funciona sem internet:** a última lista de feriados fica guardada no telemóvel. A app avisa quando perde a ligação e atualiza sozinha quando ela volta.
- **Lembrete na véspera:** às 9h do dia anterior a um feriado a app mostra uma notificação ("Amanhã é feriado", com o nome e o aviso de ponte). Funciona com a app fechada e sem internet, e no Android 13 ou superior pede licença para mostrar notificações.
- **Conta de utilizador** com email e palavra-passe (Firebase Authentication): iniciar sessão, registar e recuperar a palavra-passe.

## Tecnologias

| Para quê | O quê |
|---|---|
| Linguagem | Kotlin |
| Interface | Jetpack Compose com Material 3 |
| Navegação | Navigation Compose, com barra de navegação em baixo |
| Pedidos à API | Retrofit com conversor Gson |
| Autenticação | Firebase Authentication |
| Base de dados | Cloud Firestore |
| Cache local | SharedPreferences |
| Tarefas em segundo plano | WorkManager (lembrete diário) |
| Versões do Android | minSdk 24 (Android 7.0), compileSdk e targetSdk 36 |

## Estrutura do código

Todo o código está em [`app/src/main/java/com/example/feriados`](app/src/main/java/com/example/feriados).

| Ficheiro | O que faz |
|---|---|
| `MainActivity.kt` | Ponto de entrada: decide entre login e app principal e define a navegação |
| `EcraLogin.kt` | Ecrã de login, registo e recuperação de palavra-passe |
| `EcraFeriados.kt` | Lista dos próximos feriados, com o próximo em destaque e a marca dos planos |
| `EcraDetalhe.kt` | Detalhe de um feriado e formulário "Fazer plano" |
| `EcraPlanos.kt` | Lista dos planos, com editar, partilhar e apagar |
| `BarraTopo.kt`, `Utilitarios.kt`, `Destinos.kt` | Barra do topo, barra de navegação inferior e destinos |
| `FeriadosViewModel.kt` | Estado da lista: pede à API, usa a cache e avisa quando não há internet |
| `PlanosViewModel.kt` | Lê, cria, edita e apaga planos no Firestore |
| `ApiFeriados.kt`, `ProximosFeriados.kt` | Serviço Retrofit e filtro dos feriados nacionais futuros |
| `Feriado.kt` | Modelo do feriado, formatação de datas, contagem de dias e aviso de ponte ou fim de semana |
| `CacheFeriados.kt`, `LigacaoInternet.kt` | Cache no telemóvel e deteção de perda de ligação |
| `Lembretes.kt`, `LembreteWorker.kt` | Lembrete diário: qual é o feriado de amanhã, a hora do aviso e a notificação (WorkManager) |
| `Descricoes.kt` | Explicação de cada feriado |
| `ui/theme` | Cores e tipografia |

Fora do código: [`firestore.rules`](firestore.rules) tem as regras de segurança da base de dados.

## Como correr

1. Instala o [Android Studio](https://developer.android.com/studio) e clona o repositório.
2. Liga a app ao teu projeto Firebase (passos abaixo).
3. Abre a pasta do projeto, espera que o Gradle sincronize e corre a app num emulador ou telemóvel com Android 7.0 ou superior.

### Ligar ao Firebase

A app precisa do ficheiro `app/google-services.json`, que **não está no repositório**, porque cada pessoa usa o seu projeto Firebase. O ficheiro [`app/google-services.json.example`](app/google-services.json.example) mostra o formato.

1. Cria um projeto na [consola do Firebase](https://console.firebase.google.com) e adiciona uma app Android com o id `com.example.feriados`.
2. Descarrega o `google-services.json` e coloca-o na pasta `app/`.
3. Em **Authentication**, ativa o método **Email/palavra-passe**.
4. Em **Firestore Database**, cria uma base de dados com o ID `feriados`.
5. No separador **Regras**, cola o conteúdo de [`firestore.rules`](firestore.rules) e publica.

## Testes

Há testes automáticos para as contas com datas (dias que faltam, mudança de hora, pontes), para os filtros da lista de feriados e para a regra do lembrete (só avisa na véspera, às 9h). Correm no computador, sem emulador:

```
./gradlew testDebugUnitTest
```

## Segurança dos dados

Cada pessoa só consegue ler e alterar os seus planos, guardados em `users/{uid}/planos`. As regras do Firestore validam os campos e o tamanho do texto (até 500 caracteres) e, ao editar um plano, só o texto pode mudar.

## Ferramentas de apoio

Usei o Codex e o Claude como ferramentas de apoio na realização desta app.

## Licença

Distribuído com a licença [MIT](LICENSE).
