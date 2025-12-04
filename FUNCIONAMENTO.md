# WhatsUT - Como Executar

## Comandos para rodar o programa

### 1️⃣ Compilar o projeto
```powershell
cd "e:\UTFPR\Atuais\Sistemas Distribuidos\Trabalho RMI\Trabalho_RMI-master"
$env:JAVA_HOME="C:\Users\Rafa\.jdk\jdk-21.0.8"
& "C:\Users\Rafa\.maven\maven-3.9.11\bin\mvn.cmd" clean compile
```

### 2️⃣ Iniciar o servidor (executar em um terminal)
```powershell
cd "e:\UTFPR\Atuais\Sistemas Distribuidos\Trabalho RMI\Trabalho_RMI-master"
$env:JAVA_HOME="C:\Users\Rafa\.jdk\jdk-21.0.8"
& "$env:JAVA_HOME\bin\java.exe" -cp "target\classes;C:\Users\Rafa\.m2\repository\org\projectlombok\lombok\1.18.42\lombok-1.18.42.jar;C:\Users\Rafa\.m2\repository\com\formdev\flatlaf\3.4.1\flatlaf-3.4.1.jar" com.edu.utfpr.server.ChatServer
```

### 3️⃣ Iniciar o cliente (executar em outro terminal)
```powershell
cd "e:\UTFPR\Atuais\Sistemas Distribuidos\Trabalho RMI\Trabalho_RMI-master"
$env:JAVA_HOME="C:\Users\Rafa\.jdk\jdk-21.0.8"
& "$env:JAVA_HOME\bin\java.exe" -cp "target\classes;C:\Users\Rafa\.m2\repository\org\projectlombok\lombok\1.18.42\lombok-1.18.42.jar;C:\Users\Rafa\.m2\repository\com\formdev\flatlaf\3.4.1\flatlaf-3.4.1.jar" com.edu.utfpr.client.LoginAndRegisterGUI
```

---

## 📝 Observações:
- Execute o **servidor** primeiro (comando 2)
- Depois execute um ou mais **clientes** (comando 3) em terminais separados
- Só é necessário compilar (comando 1) quando houver alterações no código

### A Ideia Básica

**Pense em uma conversa telefônica:**
- Existe uma **central telefônica** (o servidor) que fica ligada 24 horas esperando ligações
- Existem **vários telefones** (os clientes) que podem ligar para essa central
- Quando você quer falar com alguém, a central conecta você com a pessoa

**No WhatsUT funciona assim:**
1. **O Servidor** é como uma sala de bate-papo que fica sempre aberta
2. **Os Clientes** são os usuários que entram nessa sala
3. Quando você envia uma mensagem, ela vai primeiro pro servidor
4. O servidor então entrega essa mensagem para quem deve receber

### O que você pode fazer?

✅ **Criar uma conta** - Como criar seu perfil no WhatsApp  
✅ **Ver quem está online** - Lista de amigos conectados  
✅ **Conversar no privado** - Mensagem só entre você e outra pessoa  
✅ **Criar grupos** - Sala de conversa com várias pessoas  
✅ **Enviar mensagens** - Texto que todos do grupo podem ver  
✅ **Enviar arquivos** - Compartilhar documentos, imagens, etc  
✅ **Entrar em grupos** - Pedir para participar de conversas existentes  
✅ **Administrar grupos** - Se você criou o grupo, pode adicionar/remover pessoas  

### Como as mensagens chegam até você?

**Passo a passo de uma mensagem:**

1. **João** escreve "Olá pessoal!" no grupo "Amigos"
2. O computador do João envia essa mensagem para o **Servidor**
3. O Servidor verifica: "Quem está nesse grupo 'Amigos'?"
4. Encontra: João, Maria e Pedro
5. O Servidor envia "Olá pessoal!" para o computador da Maria
6. O Servidor envia "Olá pessoal!" para o computador do Pedro
7. Maria e Pedro veem a mensagem aparecer na tela deles

**É como um carteiro digital!** 📬

### Grupos: Como funcionam?

**Criar um grupo:**
- Você clica em "Criar novo grupo"
- Dá um nome (ex: "Estudos de Java")
- Escolhe o que acontece se você sair (grupo continua ou é deletado)
- Pronto! Você é o administrador

**Entrar num grupo:**
- Você vê a lista de grupos públicos
- Clica no que te interessa
- Se você não for membro, o sistema pede aprovação ao administrador
- Se você já for membro (como quando você cria), entra direto

**Administrador do grupo pode:**
- Aceitar novos membros (comando `/accept nome`)
- Remover pessoas (comando `/remove nome`)
- Ver quem quer entrar (comando `/invites`)

### Recursos Especiais

**Comandos que você pode digitar no chat:**
- `/help` - Mostra todos os comandos disponíveis
- `/members` - Lista todas as pessoas do grupo
- `/exit` - Sair do grupo
- `/invites` - (só admin) Ver pedidos de entrada
- `/accept João` - (só admin) Aceitar o João no grupo
- `/remove Maria` - (só admin) Remover a Maria do grupo

**Enviar arquivos:**
- Clique no botão 📎
- Escolha um arquivo do seu computador
- A pessoa recebe e pode abrir

### Por que "Distribuído"?

"Distribuído" significa que o programa funciona em **vários computadores ao mesmo tempo**:
- Um computador roda o servidor (a central)
- Vários computadores rodam os clientes (os usuários)
- Todos se conectam pela internet

É diferente de um programa normal que roda só no seu computador. Aqui, vários computadores trabalham juntos!

### Tecnologia por trás (RMI)

**RMI = Remote Method Invocation** (Chamada de Método Remoto)

Traduzindo: é uma forma de um programa pedir para outro programa (em outro computador) fazer algo por ele.

**Exemplo prático:**
- Seu programa (cliente) quer enviar uma mensagem
- Ele "liga" pro servidor e diz: "Ei, envia essa mensagem pro grupo X"
- O servidor faz isso e responde: "Ok, mensagem enviada!"

É como você pedir para alguém fazer algo à distância, mas com programas! 🤝

---

## 📋 Visão Geral Técnica

WhatsUT é uma aplicação de chat distribuído desenvolvida em Java utilizando **RMI (Remote Method Invocation)** para comunicação entre cliente e servidor. A aplicação simula um sistema de mensagens similar ao WhatsApp, permitindo conversas em grupo, chats privados e envio de arquivos.

## 🏗️ Arquitetura

A aplicação segue uma arquitetura **cliente-servidor distribuída** baseada em RMI:

```
┌─────────────┐         RMI          ┌─────────────┐
│   Cliente   │ ◄─────────────────► │   Servidor  │
│  (ChatClient)│                      │ (ChatServer)│
└─────────────┘                      └─────────────┘
      │                                      │
      │                                      │
   [GUI]                              [Gerenciamento]
      │                                      │
      ├─ Login/Registro                     ├─ Usuários
      ├─ Enviar Mensagens                   ├─ Grupos
      ├─ Criar Grupos                       ├─ Mensagens
      ├─ Chat Privado                       └─ Autenticação
      └─ Enviar Arquivos
```

### Componentes Principais

#### 1. **Servidor (ChatServer)**
- **Porta:** 1099 (RMI Registry)
- **Responsabilidades:**
  - Gerenciar usuários conectados
  - Controlar grupos públicos e privados
  - Distribuir mensagens entre clientes
  - Gerenciar autenticação (login/registro)
  - Controlar permissões e administradores de grupos
  - Transferir arquivos entre usuários

#### 2. **Cliente (ChatClient + GUI)**
- **Componentes:**
  - `ChatClient`: Lógica de negócio e comunicação RMI
  - `LoginAndRegisterGUI`: Interface de autenticação
  - `ChatClientGUI`: Interface principal do chat
  - `ChatTabsComponent`: Abas de navegação (Usuários, Grupos, Meus Chats)
  - `ChatRenderComponent`: Renderização de mensagens
  - `NewGroupDialog`: Diálogo para criação de grupos

## 🔄 Fluxo de Funcionamento

### 1. Inicialização do Sistema

```
1. Servidor inicia RMI Registry (porta 1099)
2. Servidor registra o serviço "GroupChatService"
3. Cliente inicia e conecta ao servidor via RMI
4. Cliente registra seu próprio serviço "ClientListenService_[username]"
```

### 2. Autenticação

#### Registro de Usuário
```java
Cliente → Servidor: registerUser(username, password)
Servidor: Verifica se usuário já existe
Servidor: Armazena credenciais em HashMap
Servidor → Cliente: Confirmação ou exceção
```

#### Login
```java
Cliente → Servidor: login(username, password, hostName, clientServiceName)
Servidor: Valida credenciais
Servidor: Conecta cliente ao servidor
Servidor: Adiciona usuário à lista de conectados
Servidor: Notifica todos os clientes da atualização da lista
```

### 3. Comunicação em Tempo Real

O sistema usa **callbacks RMI** para notificações assíncronas:

```java
// Servidor notifica clientes sobre mudanças
updateUserList(List<User>)        // Lista de usuários online
updatePublicGroupList(List<Chat>) // Grupos públicos disponíveis
updateChatList(List<Chat>)        // Chats do usuário
receiveMessage(Messages)          // Nova mensagem recebida
```

### 4. Criação e Gerenciamento de Grupos

#### Criar Grupo Público
```
1. Usuário abre diálogo de criação
2. Define nome do grupo e opção de saída do admin
3. Cliente → Servidor: createChatGroup(name, creator, exitMethod)
4. Servidor cria Chat com UUID único
5. Servidor adiciona criador como admin e membro
6. Servidor notifica todos sobre novo grupo
```

#### Tipos de Grupo
- **Grupos Públicos**: Visíveis na aba "Grupos públicos", requerem aprovação do admin
- **Chats Privados**: Conversas 1-a-1 entre dois usuários

### 5. Sistema de Mensagens

#### Envio de Mensagem
```
1. Usuário digita mensagem no campo de texto
2. Cliente → Servidor: sendMessage(userName, chat, message)
3. Servidor cria objeto Messages(sender, content)
4. Servidor adiciona mensagem ao histórico do chat
5. Servidor itera sobre membros do grupo
6. Para cada membro online:
   - Verifica se está no chat atual
   - Servidor → Cliente: receiveMessage(message)
7. Cliente atualiza interface com nova mensagem
```

#### Comandos Especiais no Chat
- `/members` - Lista todos os membros do grupo
- `/invites` - (Admin) Lista pedidos pendentes de entrada
- `/exit` - Sair do grupo
- `/accept [username]` - (Admin) Aceitar usuário no grupo
- `/remove [username]` - (Admin) Remover usuário do grupo
- `/help` - Lista de comandos disponíveis

### 6. Envio de Arquivos

```
1. Usuário clica no botão 📎
2. Seleciona arquivo no sistema
3. Cliente lê bytes do arquivo
4. Cliente → Servidor: sendFile(sender, receiver, bytes, filename)
5. Servidor localiza destinatário
6. Servidor → Cliente destinatário: receiveFile(sender, filename, bytes)
7. Cliente salva arquivo em diretório temporário
8. Exibe diálogo perguntando se deseja abrir
```

### 7. Solicitação de Entrada em Grupo

```
1. Usuário clica em grupo público
2. Sistema verifica se já é membro
   - Se SIM: Abre chat diretamente
   - Se NÃO: Envia pedido de acesso
3. Cliente → Servidor: createInviteGroup(userName, chat)
4. Servidor adiciona usuário à lista pendingUsers
5. Admin pode ver pedidos com comando /invites
6. Admin aceita com /accept [username]
7. Servidor move usuário de pendingUsers para members
8. Servidor notifica usuário aceito
```

### 8. Sistema de Administração

#### Responsabilidades do Admin
- Aceitar ou recusar pedidos de entrada
- Remover membros do grupo
- Transferir administração (em caso de saída)

#### Saída do Admin
Quando o admin sai, há duas opções configuradas na criação do grupo:

**Opção 1: Escolher novo admin**
```
1. Admin sai do grupo
2. Servidor escolhe membro aleatório como novo admin
3. Envia mensagem informando novo admin
4. Atualiza objeto Chat
```

**Opção 2: Deletar grupo**
```
1. Admin sai do grupo
2. Servidor remove chat da lista de grupos
3. Notifica todos os membros
4. Grupo é excluído permanentemente
```

## 📦 Estrutura de Dados

### Classe User
```java
public class User {
    public String name;              // Nome do usuário
    public IChatClient client;       // Referência RMI para callback
}
```

### Classe Chat
```java
public class Chat {
    public UUID chatId;                    // Identificador único
    public String name;                    // Nome do grupo/chat
    public User admin;                     // Administrador
    public User created_by;                // Criador
    public Boolean isGroup;                // Grupo ou chat privado
    public Boolean exitAdminMethodRandom;  // Método de saída do admin
    public List<User> members;             // Membros atuais
    public List<User> pendingUsers;        // Aguardando aprovação
    public List<Messages> messages;        // Histórico de mensagens
}
```

### Classe Messages
```java
public class Messages {
    public User sender;     // Quem enviou
    public String content;  // Conteúdo da mensagem
}
```

## 🔐 Segurança e Autenticação

- **Armazenamento de Credenciais**: HashMap em memória (não persistente)
- **Validação**: Servidor valida credenciais antes de conectar cliente
- **Exceções Customizadas**:
  - `UserAlreadyRegisteredException`: Usuário já existe
  - `InvalidUserOrPasswordException`: Credenciais inválidas

## 🌐 Comunicação RMI

### Interfaces Remotas

#### IChatServer
```java
void createChatGroup(String chatName, String creator, boolean exitMethod)
void createPrivateChat(String user1, String user2)
void sendMessage(String user, Chat chat, String message, JPanel inputPanel)
void registerUser(String userName, String password)
void login(String userName, String password, String hostName, String clientServiceName)
// ... outros métodos
```

#### IChatClient
```java
void updateUserList(List<User> currentUsers)
void updatePublicGroupList(List<Chat> groups)
void updateChatList(List<Chat> MyChats)
void receiveMessage(Messages message)
void receiveFile(String sender, String fileName, byte[] fileData, int length)
// ... outros métodos
```

## 🚀 Execução da Aplicação

### 1. Compilar
```powershell
javac -encoding UTF-8 -d target/classes -sourcepath src/main/java (Get-ChildItem -Path src/main/java -Filter *.java -Recurse).FullName
```

### 2. Iniciar Servidor
```powershell
java -cp target/classes com.edu.utfpr.server.ChatServer
```

### 3. Iniciar Cliente
```powershell
java -cp target/classes com.edu.utfpr.client.LoginAndRegisterGUI
```

## 🎯 Funcionalidades Principais

✅ Registro e login de usuários  
✅ Lista de usuários online em tempo real  
✅ Criação de grupos públicos  
✅ Chats privados entre dois usuários  
✅ Envio de mensagens em tempo real  
✅ Envio e recebimento de arquivos  
✅ Sistema de permissões (admin/membros)  
✅ Solicitação e aprovação de entrada em grupos  
✅ Comandos especiais no chat (/help, /members, /exit, etc.)  
✅ Histórico de mensagens por chat  
✅ Notificações em tempo real via callbacks RMI  

## 🔧 Tecnologias Utilizadas

- **Java RMI**: Comunicação distribuída
- **Java Swing**: Interface gráfica
- **Java Serialization**: Transferência de objetos pela rede
- **Observer Pattern**: Listeners para atualização da UI
- **UUID**: Identificação única de chats

## 📝 Observações Técnicas

1. **Persistência**: O sistema não possui persistência de dados. Ao reiniciar o servidor, todos os dados são perdidos.

2. **Escalabilidade**: A arquitetura atual suporta múltiplos clientes conectados simultaneamente através do RMI.

3. **Sincronização**: O servidor usa estruturas thread-safe (Vector) para gerenciar usuários conectados.

4. **Network**: Configurado para localhost, mas pode ser adaptado para rede distribuída alterando o hostname.

5. **Callbacks Bidirecionais**: Tanto servidor quanto cliente implementam interfaces remotas, permitindo comunicação bidirecional assíncrona.
