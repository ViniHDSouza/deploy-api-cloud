# Guia Prático: Deploy de API Java na Nuvem com Azure Functions e GitHub Actions

Este projeto serve como um guia prático e um exemplo funcional para demonstrar como realizar o deploy de uma API Java na nuvem, utilizando Azure Functions e automatizando o processo com GitHub Actions. O objetivo é fornecer um recurso completo que você possa replicar e adaptar para seus próprios projetos.

## 🚀 Visão Geral

O desafio de colocar uma API na nuvem envolve não apenas o desenvolvimento do código, mas também a configuração da infraestrutura, o empacotamento da aplicação e a automação do processo de deploy. Este guia aborda esses pontos, focando em:

*   **Azure Functions**: Uma solução serverless que permite executar seu código sem gerenciar servidores.
*   **Java**: A linguagem de programação utilizada para a API de exemplo.
*   **GitHub Actions**: Uma ferramenta de CI/CD (Integração Contínua/Entrega Contínua) para automatizar o build e o deploy da sua API diretamente do GitHub.

## 🛠️ Tecnologias Utilizadas

*   **Java 17**: Linguagem de programação.
*   **Apache Maven**: Gerenciador de dependências e ferramenta de build.
*   **Azure Functions**: Plataforma serverless da Microsoft.
*   **GitHub Actions**: Automação de CI/CD.

## 📂 Estrutura do Projeto

```
deploy-api-cloud/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── projetista/
│   │   │           └── api/
│   │   │               └── HelloApiFunction.java
│   │   └── resources/
├── .github/
│   └── workflows/
│       └── main_deploy.yml
├── host.json
├── local.settings.json
└── README.md
```

*   `pom.xml`: Configuração do Maven para o projeto Java e para o plugin do Azure Functions.
*   `src/main/java/com/projetista/api/HelloApiFunction.java`: Uma API Java simples que retorna uma mensagem de saudação.
*   `.github/workflows/main_deploy.yml`: O arquivo de workflow do GitHub Actions que define os passos para build e deploy.
*   `host.json`: Configurações globais para o Function App no Azure.
*   `local.settings.json`: Configurações para execução local da Azure Function (não deve ser versionado em repositórios públicos).
*   `README.md`: Este guia detalhado.

## ⚙️ Configuração e Execução Local

Para testar a API localmente antes do deploy, siga os passos abaixo:

### Pré-requisitos:

*   **Java Development Kit (JDK) 17** ou superior.
*   **Apache Maven 3.x**.
*   **Azure Functions Core Tools**: Instale-o globalmente via npm: `npm install -g azure-functions-core-tools@4 --unsafe-perm true`.

### Passos:

1.  **Clone este repositório** para sua máquina local.
2.  **Navegue até o diretório raiz do projeto**: `cd deploy-api-cloud`.
3.  **Compile o projeto Maven**: 
    ```bash
    mvn clean package
    ```
4.  **Execute a Azure Function localmente**: 
    ```bash
    mvn azure-functions:run
    ```
    A API estará disponível em `http://localhost:7071/api/hello`.

### Exemplo de Uso Local:

Abra seu navegador ou use `curl`:

```bash
curl http://localhost:7071/api/hello?name=Projetista
```

Você deverá ver uma resposta JSON como:

```json
{"message": "Olá, Projetista! Seu deploy na nuvem funcionou perfeitamente."}
```

## ☁️ Deploy na Nuvem com Azure Functions e GitHub Actions

Esta seção detalha como configurar o deploy automático da sua API para o Azure Functions usando GitHub Actions.

### Pré-requisitos:

*   Uma **conta Azure** ativa.
*   Um **repositório GitHub** para este projeto.
*   **Azure CLI** instalado e configurado localmente.

### Passos para Configuração do Deploy:

1.  **Crie um Function App no Azure**: 
    Você pode criar um Function App diretamente pelo portal do Azure ou usando o Azure CLI. Certifique-se de que o nome do Function App (`api-deploy-demonstracao` no `pom.xml` e `main_deploy.yml`) seja único globalmente.
    
    Exemplo via Azure CLI:
    ```bash
    az group create --name rg-deploy-demo --location eastus
    az functionapp create --resource-group rg-deploy-demo --consumption-plan-location eastus --runtime java --runtime-version 17 --functions-version 4 --name api-deploy-demonstracao --os-type Linux
    ```

2.  **Obtenha o Perfil de Publicação (Publish Profile)**:
    O GitHub Actions precisa de credenciais para se autenticar no Azure e realizar o deploy. O método mais seguro e recomendado é usar o perfil de publicação.
    
    *   No portal do Azure, navegue até o seu Function App.
    *   Em "Visão Geral" (Overview), clique em "Obter perfil de publicação" (Get publish profile) e salve o arquivo.
    *   Abra o arquivo `.PublishSettings` e copie todo o conteúdo.

3.  **Configure um Secret no GitHub**: 
    No seu repositório GitHub:
    
    *   Vá para `Settings` > `Secrets and variables` > `Actions`.
    *   Clique em `New repository secret`.
    *   Nomeie o secret como `AZURE_FUNCTIONAPP_PUBLISH_PROFILE`.
    *   Cole o conteúdo do perfil de publicação (copiado no passo anterior) no campo `Value`.
    *   Clique em `Add secret`.

4.  **Commit e Push para o GitHub**: 
    Com o arquivo `.github/workflows/main_deploy.yml` já configurado no seu projeto, faça um commit e push das suas alterações para a branch `main` do seu repositório GitHub.
    
    ```bash
    git add .
    git commit -m "Configura workflow de deploy"
    git push origin main
    ```

### Como Funciona o Workflow do GitHub Actions (`main_deploy.yml`):

*   **`on: push`**: O workflow é acionado automaticamente a cada push para a branch `main`.
*   **`on: workflow_dispatch`**: Permite acionar o workflow manualmente pela interface do GitHub.
*   **`jobs.build-and-deploy`**: Define um job que será executado em um ambiente `ubuntu-latest`.
    *   **`actions/checkout@v4`**: Clona o código do seu repositório.
    *   **`actions/setup-java@v4`**: Configura o ambiente Java 17.
    *   **`mvn clean package`**: Compila o projeto Java usando Maven, gerando o pacote JAR da função.
    *   **`Azure/functions-action@v1`**: Esta é a ação principal que realiza o deploy. Ela utiliza o `app-name` (nome do seu Function App no Azure) e o `publish-profile` (o secret que você configurou no GitHub) para autenticar e enviar o pacote da sua API para o Azure Functions.

### Verificando o Deploy:

Após o push, vá para a aba `Actions` do seu repositório GitHub para acompanhar a execução do workflow. Se tudo estiver configurado corretamente, o workflow será concluído com sucesso. Você poderá então acessar o endpoint da sua API no Azure:

`https://<seu-function-app-name>.azurewebsites.net/api/hello`

Substitua `<seu-function-app-name>` pelo nome que você deu ao seu Function App no Azure.

## 📝 Notas do Projetista

*   Este projeto utiliza Azure Functions, que é uma excelente opção para microsserviços serverless devido à sua escalabilidade e modelo de custo. Para APIs mais complexas ou com requisitos de infraestrutura específicos, Azure App Service (PaaS) ou Kubernetes (AKS) podem ser alternativas.
*   A segurança das credenciais é crucial. O uso de `secrets` no GitHub é a forma recomendada para armazenar informações sensíveis como o perfil de publicação.
*   Considere adicionar testes unitários e de integração ao seu projeto para garantir a qualidade do código antes do deploy.

---
