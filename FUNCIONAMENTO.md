# WhatsUT - Como Executar

## Comandos para rodar o programa

### 1️⃣ Compilar o projeto
```powershell
cd "e:\UTFPR\Atuais\Sistemas Distribuidos\Trabalho RMI\chat-sd"
$env:JAVA_HOME="C:\Users\Rafa\.jdk\jdk-21.0.8"
& "C:\Users\Rafa\.maven\maven-3.9.11\bin\mvn.cmd" clean compile
```

### 2️⃣ Iniciar o servidor (executar em um terminal)
```powershell
cd "e:\UTFPR\Atuais\Sistemas Distribuidos\Trabalho RMI\chat-sd"
$env:JAVA_HOME="C:\Users\Rafa\.jdk\jdk-21.0.8"
& "$env:JAVA_HOME\bin\java.exe" -cp "target\classes;C:\Users\Rafa\.m2\repository\org\projectlombok\lombok\1.18.42\lombok-1.18.42.jar;C:\Users\Rafa\.m2\repository\com\formdev\flatlaf\3.4.1\flatlaf-3.4.1.jar;C:\Users\Rafa\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar" com.edu.utfpr.server.ChatServer
```

### 3️⃣ Iniciar o cliente (executar em outro terminal)
```powershell
cd "e:\UTFPR\Atuais\Sistemas Distribuidos\Trabalho RMI\chat-sd"
$env:JAVA_HOME="C:\Users\Rafa\.jdk\jdk-21.0.8"
& "$env:JAVA_HOME\bin\java.exe" -cp "target\classes;C:\Users\Rafa\.m2\repository\org\projectlombok\lombok\1.18.42\lombok-1.18.42.jar;C:\Users\Rafa\.m2\repository\com\formdev\flatlaf\3.4.1\flatlaf-3.4.1.jar;C:\Users\Rafa\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar" com.edu.utfpr.client.LoginAndRegisterGUI
```

---

## 📂 Arquivos Principais para Apresentação

### 🔴 **SERVIDOR** (`src/main/java/com/edu/utfpr/server/`)

1. **`ChatServer.java`** ⭐ MAIS IMPORTANTE
   - Núcleo do sistema RMI
   - Gerenciamento de usuários, grupos e mensagens
   - Criptografia BCrypt para senhas
   - Integração com interface gráfica do servidor

2. **`ChatServerGUI.java`** ⭐ DESTAQUE
   - Interface gráfica moderna do servidor
   - Dashboard com estatísticas em tempo real
   - Monitoramento de usuários online e grupos ativos
   - Sistema de logs

3. **`IChatServer.java`**
   - Interface RMI com todos os métodos remotos
   - Contrato de comunicação cliente-servidor

### 🔵 **CLIENTE** (`src/main/java/com/edu/utfpr/client/`)

4. **`ChatClientGUI.java`** ⭐ DESTAQUE
   - Interface principal do chat
   - 3 abas: Meus Chats, Usuários Online, Grupos Públicos
   - Sistema de envio de mensagens e arquivos

5. **`LoginAndRegisterGUI.java`**
   - Tela de autenticação
   - Registro de novos usuários
   - Validação de credenciais

6. **`ChatClient.java`**
   - Implementação RMI do cliente
   - Callbacks para receber notificações do servidor
   - Métodos para comunicação bidirecional

7. **`IChatClient.java`**
   - Interface de callbacks RMI
   - Permite servidor notificar clientes

### 🟢 **COMPONENTES UI** (`src/main/java/com/edu/utfpr/client/components/`)

8. **`ChatTabsComponent.java`**
   - Lógica das 3 abas do chat
   - Criação de grupos e chats privados
   - Gerenciamento de convites

9. **`ChatRenderComponent.java`**
   - Renderização de mensagens no chat
   - Interface de envio de mensagens e arquivos
   - Processamento de comandos (/help, /members, /exit, etc.)

### 🟡 **ENTIDADES** (`src/main/java/com/edu/utfpr/core/entities/`)

10. **`Chat.java`**
    - Estrutura de dados para grupos e chats privados
    - Gerenciamento de membros e mensagens

11. **`User.java`**
    - Modelo de usuário
    - Credenciais criptografadas

12. **`Messages.java`**
    - Estrutura de mensagens de texto e arquivos

### 🟠 **SEGURANÇA E CONFIGURAÇÃO** (`src/main/java/com/edu/utfpr/server/`)

13. **`PasswordEncryption.java`**
    - Criptografia BCrypt para senhas
    - Hashing com salt automático

14. **`ServerConfig.java`**
    - Gerenciamento de configurações do servidor
    - Arquivo `server.properties`

---

## 💡 Roteiro de Apresentação Sugerido

1. **Estrutura do projeto** (1 min)
   - Mostrar organização de pastas
   - Arquitetura cliente-servidor com RMI

2. **Demonstração prática** (3-4 min)
   - Iniciar servidor → mostrar GUI do servidor
   - Abrir 2 clientes → criar usuários
   - Criar grupo → enviar mensagens
   - Demonstrar chat privado
   - Mostrar comandos de admin (/invites, /accept, /ban)

3. **Código-chave** (2-3 min)
   - **`ChatServer.java`**: Métodos RMI principais (registerUser, login, createInviteGroup)
   - **`ChatClientGUI.java`**: Interface das 3 abas
   - **`PasswordEncryption.java`**: Segurança com BCrypt
   - **`ChatServerGUI.java`**: Monitoramento em tempo real

4. **Diferenciais** (1 min)
   - Interface gráfica moderna (FlatLaf)
   - Criptografia de senhas
   - Dashboard de monitoramento do servidor
   - Sistema de aprovação de grupos
   - Envio de arquivos

---

## 📌 Ordem de Navegação no Código

```
1. IChatServer.java → Interface RMI (contrato)
2. ChatServer.java → Implementação do servidor
3. ChatServerGUI.java → Interface gráfica do servidor
4. IChatClient.java → Interface de callbacks
5. ChatClient.java → Implementação do cliente
6. LoginAndRegisterGUI.java → Tela de login
7. ChatClientGUI.java → Interface principal
8. ChatTabsComponent.java → Lógica das abas
9. ChatRenderComponent.java → Renderização de mensagens
10. PasswordEncryption.java → Segurança
```