# Memorial Técnico Detalhado - Missoes do Dia (NUP 2)

Este guia foi estruturado para responder às perguntas fundamentais da banca: **O que é?**, **Para que serve?**, **Por que foi usado?** e **Como funciona no código?**.

---

## 1. Arquitetura e Organização
**Pergunta do Professor:** *"Como você estruturou seu código e por quê?"*

*   **O que é:** O projeto utiliza o **Repository Pattern** (Padrão de Repositório).
*   **Para que serve:** Isolar a origem dos dados da interface. A `MainActivity` não sabe se os dados vêm de um banco SQL ou da nuvem; ela apenas pede ao `MissionRepository`.
*   **Por que:** Facilita a manutenção. Se precisarmos mudar o banco de SQLite para Firebase, mudamos apenas no Repositório, sem quebrar a UI.
*   **Exemplo Prático:** A função `refreshMissionList()` na `MainActivity` chama `repository.getAllMissions()`. Ela não faz um `SELECT *`.

---

## 2. SQLite (Persistência Estruturada)
**Pergunta do Professor:** *"O que é o SQLite, onde ele está e por que escolheu essa forma de implementação?"*

*   **O que é:** Um motor de banco de dados relacional leve que não precisa de servidor.
*   **Para que serve:** Armazenar dados complexos e relacionados (como a lista de missões, títulos, descrições e status).
*   **No Código:**
    *   `MissionDbHelper.java`: Define o esquema (Tabela `missions`) e cria o banco.
    *   `MissionRepository.java`: Contém os métodos `createMission`, `updateMission` e `deleteMission`.
*   **Exemplo Prático:** Quando você clica em "Salvar", a função `repository.createMission(mission)` executa um `db.insert()` para gravar os dados na tabela.
*   **O "Porquê" da implementação em Memória:** No `MissionDbHelper`, usamos `super(context, null, null, VERSION)`. O nome `null` cria o banco na RAM. Escolhemos isso para a apresentação ser **determinística**: toda vez que você abre o app para o professor, ele começa do zero, permitindo mostrar o cadastro "ao vivo" sem lixo de testes anteriores.

---

## 3. SharedPreferences (Persistência Leve)
**Pergunta do Professor:** *"Qual a diferença entre isso e o SQLite? O que você guarda aqui?"*

*   **O que é:** Um sistema de armazenamento de arquivos XML para pares "Chave-Valor".
*   **Para que serve:** Guardar estados pequenos, configurações de usuário ou preferências que não precisam de uma tabela inteira.
*   **No Código:** Classe `PreferencesManager.java`.
*   **Exemplo Prático:** O nome do operador digitado no topo da tela.
*   **Por que:** Usar SQLite para guardar apenas uma "String" (nome do operador) seria um exagero computacional. SharedPreferences é muito mais rápido e eficiente para esse cenário. Além disso, usamos para persistir o `last_signal_at` (timestamp), garantindo que a informação não suma se o usuário apenas minimizar o app.

---

## 4. Service (Background Processing)
**Pergunta do Professor:** *"O que é um Service? Por que ele não trava a tela? Como ele avisa a UI?"*

*   **O que é:** Um componente que executa operações de longa duração em segundo plano, sem interface.
*   **Para que serve:** Manter o "Radar" funcionando. Ele varre as missões periodicamente sem que o usuário precise clicar em nada.
*   **No Código:** `MissionPulseService.java`.
*   **Mecânica (O pulo do gato):** Usamos um `Handler` com `postDelayed`.
*   **Por que:** Se usássemos um `while(true)`, a CPU ficaria em 100% e o app seria morto pelo Android. O `postDelayed` agenda a próxima execução, permitindo que o sistema "descanse" entre os pulsos, economizando bateria.
*   **Exemplo Prático:** A função `sendPulse()` busca no repositório qual é a missão mais urgente (`getTopPendingMissionTitle`) e envia essa informação para a Activity via Broadcast.

---

## 5. BroadcastReceiver (Comunicação entre Componentes)
**Pergunta do Professor:** *"O que é um Broadcast? A Intent é um broadcast? Como o seu app reage a ele?"*

*   **Diferença Vital:** A **Intent** é o **objeto/mensagem** (o envelope). O **Broadcast** é a **ação de enviar** (o rádio). O app envia uma Intent via Broadcast.
*   **O que é:** Um sistema de mensagens que permite ao app ouvir eventos.
*   **Para que serve:** Agir como um "ouvinte". Quando o sinal chega, o app decide o que fazer.
*   **No Código:** `MissionSignalReceiver.java`.
*   **Exemplo Prático:** Quando você clica em "Enviar Sinal", o método `sendBroadcast(intent)` dispara a mensagem. O Receiver captura, executa `preferencesManager.setLastSignalAt()` e, se o radar automático estiver ligado, chama `context.startService()`.

---

## 6. AsyncTask (Thread de Background)
**Pergunta do Professor:** *"Onde está a AsyncTask no seu código e o que ela faz exatamente passo a passo?"*

*   **O que é:** Uma classe para executar tarefas pesadas fora da thread principal.
*   **Diferença do Service:** O Service é **contínuo** (fica rodando sozinho). A AsyncTask é **transacional** (só roda quando você pede).
*   **Gatilho (Quando roda?):** Roda quando o usuário clica no botão **"Analisar missões"** na UI.
*   **O que ela faz no app:** Ela simula uma análise estatística das missões cadastradas no SQLite.
*   **Passo a passo no código:**
    1.  **`doInBackground`**: Acessa o `MissionRepository` e faz o cálculo de quantas missões existem e quais são críticas. Isso roda em segundo plano para **não travar o botão** na tela.
    2.  **`onProgressUpdate`**: Recebe valores da análise e atualiza a `analysisProgressBar` na `MainActivity` em tempo real.
    3.  **`onPostExecute`**: Pega o objeto `MissionReport` final e preenche o `TextView` com o resumo (Total, Pendentes, etc).

---

## 7. Diferencial de Interface (View Binding)
**Pergunta do Professor:** *"Como você acessa os elementos do XML? Por que não usou findViewById?"*

*   **O que é:** Uma ferramenta que gera classes de vínculo para os arquivos de layout.
*   **Para que serve:** Acessar os botões e textos de forma segura.
*   **Por que:** O `findViewById` é perigoso (pode retornar nulo se o ID estiver errado ou em outro XML) e lento (faz uma busca na árvore toda vez). O **View Binding** cria referências diretas em tempo de compilação, tornando o app mais estável e rápido.
