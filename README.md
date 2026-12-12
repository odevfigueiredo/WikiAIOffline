<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&amp;color=0:0B1220,55:0D9488,100:2563EB&amp;height=190&amp;section=header&amp;text=WikiAI%20Offline&amp;fontSize=50&amp;fontColor=ffffff&amp;animation=fadeIn&amp;fontAlignY=35&amp;desc=Conhecimento%20e%20IA%20local%2C%20mesmo%20sem%20internet&amp;descAlignY=58&amp;descSize=17" alt="WikiAI Offline" />

<div align="center">
  <p><strong>Consulte acervos ZIM em português e inglês e obtenha respostas com inteligência artificial executada diretamente no Android.</strong></p>
  <p>
    <img src="https://img.shields.io/badge/Status-Em_desenvolvimento-2563EB?style=for-the-badge" alt="Projeto em desenvolvimento" />
    <img src="https://img.shields.io/badge/Vers%C3%A3o-0.9.0-0D9488?style=for-the-badge" alt="Versão 0.9.0" />
    <img src="https://img.shields.io/badge/Android-13%2B-3DDC84?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Android 13 ou superior" />
    <img src="https://img.shields.io/badge/Arquitetura-ARM64-2563EB?style=for-the-badge" alt="Arquitetura ARM64" />
    <img src="https://img.shields.io/badge/IA-No_dispositivo-0F766E?style=for-the-badge" alt="Inteligência artificial no dispositivo" />
    <img src="https://img.shields.io/badge/Acervo-ZIM_local-111827?style=for-the-badge" alt="Acervo ZIM local" />
  </p>
  <p>
    <a href="https://github.com/odevfigueiredo/WikiAIOffline/releases/tag/v0.9.0">Baixar APK</a> ·
    <a href="./INSTRUCOES_PTBR.txt">Guia rápido</a> ·
    <a href="#-galeria">Galeria</a> ·
    <a href="./docs/ACESSO_LOCAL.md">Pesquisa e validação</a>
  </p>
</div>

[![Compilar e testar WikiAI Offline](https://github.com/odevfigueiredo/WikiAIOffline/actions/workflows/build-apk.yml/badge.svg?branch=main)](https://github.com/odevfigueiredo/WikiAIOffline/actions/workflows/build-apk.yml)

---

## 📖 Sobre

O **WikiAI Offline** é um aplicativo Android para pesquisar conteúdos de arquivos **ZIM** sem depender de uma conexão com a internet. Ele combina a consulta a acervos locais em português e inglês com um modelo de linguagem executado no próprio dispositivo.

O APK para **ARM64** inclui o modelo multilíngue **LFM2.5 350M**. Instale o aplicativo, abra um arquivo ZIM e pesquise. O modelo já está pronto para uso e é carregado na primeira consulta que precisa de geração.

O mesmo acervo e a IA ficam disponíveis em um painel para outros dispositivos na rede local. Na versão **0.9.0**, é possível adicionar acervos arquivo por arquivo, em lote a partir de uma pasta do Android ou de um compartilhamento de rede SMB.

> A utilização dos acervos e do modelo é local. A obtenção inicial dos arquivos ZIM e das dependências de compilação pode exigir acesso à internet.

---

## ✨ Funcionalidades

- **Leitura de acervos ZIM** com título e descrição quando esses dados estão no arquivo.
- **Importação em lote** pelo seletor de pastas do Android e de compartilhamentos SMB em computadores e NAS.
- **Busca local** por títulos e palavras-chave. A busca por título continua disponível em acervos sem índice de texto completo.
- **IA integrada:** geração de respostas curtas usando o modelo **LFM2.5 350M** incluído no APK.
- **Carregamento sob demanda:** o modelo é carregado na primeira consulta que precisa de geração.
- **Pesquisa bilíngue:** consultas em inglês também usam termos em português. O dicionário inglês–português já vem no APK. A busca em português pode recorrer a termos em inglês conforme a configuração e os acervos abertos.
- **Busca de imagens:** localize ilustrações e fórmulas por título, legenda ou assunto do artigo e amplie o resultado. A busca depende das imagens incluídas no próprio ZIM.
- **Visualização de arquivos locais:** abra uma imagem do aparelho pelo seletor do Android.
- **Fontes consultáveis** com trechos exibidos antes da síntese e acesso ao texto original por referências numeradas.
- **Preservação dos resultados:** os trechos continuam disponíveis caso a geração seja interrompida, ultrapasse o tempo ou produza referências inválidas.
- **Catálogo e histórico locais:** os dados de uso permanecem armazenados no dispositivo.
- **Modelos personalizados:** gerenciamento de modelo já instalado em **Acervo offline → Opções avançadas**.
- **Tratamento de acesso a arquivos:** cópia automática do ZIM, com progresso, quando o Android não permite manter o acesso direto ao arquivo selecionado.
- **Painel web opcional:** pareamento por código, consulta ao catálogo, busca, síntese local, leitura das fontes e remoção de um acervo do catálogo com confirmação. O painel se adapta a computadores e celulares.

---

## 🧱 Tecnologias

<div align="center">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&amp;logo=gradle&amp;logoColor=white" alt="Gradle" />
  <img src="https://img.shields.io/badge/Android_NDK-0F766E?style=for-the-badge" alt="Android NDK" />
  <img src="https://img.shields.io/badge/CMake-064F8C?style=for-the-badge&amp;logo=cmake&amp;logoColor=white" alt="CMake" />
  <img src="https://img.shields.io/badge/ZIM-Offline-2563EB?style=for-the-badge" alt="Arquivos ZIM" />
  <img src="https://img.shields.io/badge/GGUF-Modelo_local-334155?style=for-the-badge" alt="Modelo GGUF local" />
</div>

---

## 📱 Como começar

### 1. Instale o aplicativo

Baixe o APK de teste da release **0.9.0** e instale-o em um smartphone ou tablet **ARM64** com **Android 13 ou superior**. O pacote tem cerca de **315 MB** e já inclui o modelo de IA. [Release no GitHub](https://github.com/odevfigueiredo/WikiAIOffline/releases/tag/v0.9.0)

### 2. Adicione acervos ZIM

Abra **Adicionar acervos** ou toque no ícone **Gerenciar acervo**. Escolha como abrir sua coleção. [Catálogo de acervos do Kiwix](https://library.kiwix.org/)

| Opção | Como usar |
| --- | --- |
| **Arquivos ZIM** | Escolha um ou mais arquivos pelo seletor do Android. |
| **Pasta do Android** | Escolha uma pasta pelo seletor. A pesquisa inclui até 128 ZIMs e seis níveis de subpastas. Para acervos maiores, escolha uma subpasta. |
| **Pasta da rede** | Digite o IPv4 privado do computador ou NAS, como 192.168.1.20, e o nome do compartilhamento, como Acervos. A subpasta é opcional. Abra a pasta, navegue pelas subpastas e selecione todos os arquivos da pasta atual ou só os que quiser importar. |

Na opção de rede, o servidor precisa oferecer **SMB2 ou SMB3 na porta TCP 445**. Use acesso de convidado se estiver habilitado no servidor ou informe usuário, senha e, se necessário, domínio. As credenciais são usadas durante a conexão. Os ZIMs são copiados para o Android, usam espaço no aparelho e ficam disponíveis quando o servidor ou o Wi-Fi estiver desligado. Para obter uma edição nova, importe o arquivo atualizado.

O catálogo usa o título e a descrição do ZIM quando disponíveis. Se faltar o título, o aplicativo mostra o nome do arquivo.

> Arquivos disponíveis apenas na área privada de outro aplicativo precisam ser disponibilizados pelo seletor de arquivos do Android antes de serem abertos no WikiAI Offline.

### 3. Pesquise e consulte as fontes

1. Digite uma pergunta em português ou inglês sobre o conteúdo do acervo. Por exemplo, `quadratic formula` também pesquisa por **fórmula de Bhaskara** em acervos em português.
2. Confira os trechos exibidos conforme a busca os encontra.
3. Quando necessário, aguarde o carregamento do modelo para gerar uma resposta curta a partir do trecho mais relevante.
4. Toque na referência numerada para consultar o texto original.

A marcação **[1]** identifica a fonte do trecho enviado à IA. Os demais resultados permanecem disponíveis para leitura.

Para buscar imagens, abra **Imagens**, digite o assunto e toque em **Buscar imagens**. Toque num resultado para ampliar e, quando houver artigo associado, abrir a fonte. O navegador tem a mesma busca na aba **Imagens**. No Android, **Abrir imagem do dispositivo** permite visualizar um arquivo escolhido no aparelho.

### 4. Abra o painel em outro dispositivo

1. Conecte o Android e o dispositivo cliente à mesma rede privada, como o Wi-Fi doméstico. O Android também aceita Ethernet com endereço IPv4 privado.
2. Toque no ícone **Acesso pela rede** no WikiAI Offline e em **Ativar acesso local**.
3. No outro dispositivo, leia o QR ou digite o endereço `http://` exibido. Informe o código de oito dígitos em até cinco minutos.
4. No navegador, use **Pesquisar** para ver as fontes e **Gerar resposta com IA** quando quiser uma síntese. Abra uma fonte para conferir o texto. Na lista de acervos, use a remoção para desvincular um ZIM do catálogo. Para incluir acervos, use **Adicionar acervos** no Android.
5. Mantenha o WikiAI Offline visível no Android. **Sair** encerra a sessão no navegador. No Android, **Encerrar acesso local** fecha o painel para todos os navegadores e **Gerar código e desconectar navegadores** revoga as sessões para permitir um novo pareamento.

> O painel usa HTTP na rede local. Ative apenas em uma rede privada de confiança. Se a página não abrir, confira o endereço completo e se a rede permite comunicação entre os dispositivos.

### 5. Gerencie o modelo

Em **Acervo offline → Opções avançadas**, é possível trocar ou remover um modelo personalizado que já tenha sido instalado no dispositivo.

---

## 📸 Galeria

### Adicionar acervos na versão 0.9.0

<table>
  <tr>
    <td align="center" width="50%"><strong>Opções de importação</strong></td>
    <td align="center" width="50%"><strong>Pasta compartilhada</strong></td>
  </tr>
  <tr>
    <td align="center"><img width="330" src="docs/screenshots/android-adicionar-acervos.webp" alt="Tela do Android com as opções Arquivos ZIM, Pasta do Android e Pasta da rede" /></td>
    <td align="center"><img width="330" src="docs/screenshots/android-pasta-rede.png" alt="Lista de subpastas e arquivos ZIM de um compartilhamento SMB de teste" /></td>
  </tr>
</table>

### Painel e Android na versão 0.7.0

Capturas do APK 0.7.0 em execução no Android e do painel conectado pelo navegador. O acervo de teste contém material sobre fotossíntese.

### Web

<p align="center">
  <img width="100%" src="docs/screenshots/lan-desktop.webp" alt="Biblioteca offline com acervos ZIM no painel web" />
  <br /><sub>Biblioteca offline e gerenciamento do catálogo</sub>
</p>

<p align="center">
  <img width="100%" src="docs/screenshots/lan-source.webp" alt="Texto original da fonte consultada pelo painel web" />
  <br /><sub>Leitura da fonte original no navegador</sub>
</p>

### Mobile

<table>
  <tr>
    <td align="center" width="50%"><strong>Painel no navegador</strong></td>
    <td align="center" width="50%"><strong>Acesso pela rede no Android</strong></td>
  </tr>
  <tr>
    <td align="center"><img width="330" src="docs/screenshots/lan-mobile.webp" alt="Pesquisa e resposta com IA local em um navegador móvel" /></td>
    <td align="center"><img width="330" src="docs/screenshots/lan-android.webp" alt="Janela do Android para ativar o acesso pela rede" /></td>
  </tr>
</table>

### Busca de imagens na versão 0.8.0

<p align="center">
  <img width="100%" src="docs/screenshots/lan-images.webp" alt="Busca por quadratic formula mostra a fórmula de Bhaskara e o discriminante em um acervo ZIM em português" />
  <br /><sub>Uma consulta em inglês encontra imagens do acervo em português</sub>
</p>

<table>
  <tr>
    <td align="center" width="50%"><strong>Fórmula ampliada no navegador</strong></td>
    <td align="center" width="50%"><strong>Busca de imagens no Android</strong></td>
  </tr>
  <tr>
    <td align="center"><img width="330" src="docs/screenshots/lan-formula.webp" alt="Fórmula de Bhaskara ampliada com botão para abrir o artigo" /></td>
    <td align="center"><img width="330" src="docs/screenshots/android-imagens.webp" alt="Resultado da busca por quadratic formula no Android em modo avião" /></td>
  </tr>
</table>

---

## 🗂️ Estrutura do projeto

```text
WikiAIOffline/
├── app/src/main/                  App Android, interface e integração local
│   └── assets/lan/                Painel web incorporado ao APK
├── docs/                          Pesquisa, validação e capturas
├── gradle/                        Configuração do Gradle e revisão do modelo
├── patches/                       Ajustes do llama.cpp para Android
├── tests/                         Testes Kotlin de busca e resposta
└── .github/workflows/build-apk.yml CI e geração do APK de teste
```

[Arquitetura do WikiAI Offline](ARQUITETURA_PTBR.txt)

---

## ⚙️ Compilação

### Requisitos

| Componente | Versão / requisito |
|---|---|
| Git | Instalado |
| JDK | **17** |
| Android SDK Platform | **36** |
| Android Build Tools | **36.0.0** |
| Android NDK | **29.0.13113456** |
| CMake | **3.31.6** |
| Arquitetura padrão do APK | **ARM64 (arm64-v8a)** |

No Windows, utilize um caminho com caracteres ASCII, como `C:\Projetos\WikiAIOffline`, para evitar problemas com ferramentas nativas de compilação.

### Windows

```powershell
.\PREPARAR_IA_WINDOWS.bat
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleOfflineDebug
```

### Linux e macOS

```bash
bash PREPARAR_IA_LINUX_MAC.sh
bash gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleOfflineDebug
```

### APK gerado

O resultado ARM64 da compilação de depuração é salvo em:

```text
app/build/outputs/apk/offline/WikiAI-Offline-v0.9.0-arm64-v8a-debug.apk
```

Para compilar para um emulador **x86_64**, acrescente o parâmetro `-PwikiAbis=x86_64` ao comando Gradle.

A tarefa `assembleOfflineDebug` incorpora e alinha o modelo no APK para acesso direto e realiza as verificações de integridade e assinatura previstas no processo de compilação.

### Compilação após preparação offline

Na primeira compilação, o projeto baixa dependências e o arquivo **GGUF** correspondente à revisão fixada do modelo. Com os componentes necessários já em cache, é possível compilar sem acessar a rede utilizando `--offline` e apontando para um modelo previamente verificado:

```bash
bash gradlew --offline -PwikiModelFile=/caminho/para/modelo.gguf :app:testDebugUnitTest :app:lintDebug :app:assembleOfflineDebug
```

O processo de build verifica o **tamanho** e o **SHA-256** do modelo informado. O caminho do exemplo deve ser substituído pelo arquivo real.

---

## 🧪 Testes e qualidade

Os cenários exercitados no Android e no navegador estão no relatório de acesso local. [Validação da versão 0.9.0](docs/ACESSO_LOCAL.md#importação-de-acervos-na-versão-090) · [Validação da versão 0.8.0](docs/ACESSO_LOCAL.md#busca-de-imagens-na-versão-080) · [Validação da versão 0.7.0](docs/ACESSO_LOCAL.md#validação) · [Validação da versão 0.6.0](TEST_REPORT.txt)

O projeto disponibiliza testes Kotlin e tarefas de verificação pelo Gradle:

```bash
bash gradlew :app:testDebugUnitTest :app:lintDebug
```

Também é possível executar os scripts específicos:

**Windows**

```powershell
.\tests\executar_tests_windows.bat
```

**Linux e macOS**

```bash
bash tests/executar_tests_linux_mac.sh
```

### GitHub Actions

O CI executa os testes, o Lint e a compilação ARM64. Para baixar o APK de teste assinado, abra **Actions → Compilar e testar WikiAI Offline → Run workflow**. A execução manual disponibiliza o APK em **Artifacts** por 2 dias. [Configuração do workflow](.github/workflows/build-apk.yml)

> A compilação em CI requer acesso à internet para obter o SDK, as dependências e o arquivo do modelo. A possibilidade de uso offline refere-se ao aplicativo instalado e aos acervos armazenados no dispositivo.

---

## 🔐 Privacidade e limitações

- **Execução local.** A pesquisa e a inferência são feitas no Android, inclusive em modo avião com o painel desativado. As permissões de rede viabilizam o compartilhamento opcional na LAN.
- **Compartilhamento temporário.** O código para conectar um navegador vence em cinco minutos. As sessões existentes podem ser revogadas no Android. Como o painel usa HTTP, o tráfego pode ser lido na rede.
- **Acervo separado** do APK. Cada biblioteca ZIM é obtida e adicionada pelo usuário.
- **Respostas geradas** podem omitir informações ou acrescentar detalhes ausentes do trecho. A referência indica o contexto usado pela IA e abre a fonte para conferência.

---

## 📚 Referências

- [Biblioteca do Kiwix — acervos ZIM](https://library.kiwix.org/)
- [LFM2.5 350M GGUF — cartão do modelo](https://huggingface.co/LiquidAI/LFM2.5-350M-GGUF)
- [Acesso à rede local no Android](https://developer.android.com/privacy-and-security/local-network-permission)
- [Licenças e fontes incluídas no projeto](LICENCAS_E_FONTE.txt)

---

<div align="center">
  <p>Desenvolvido por <a href="https://github.com/odevfigueiredo">Jonatha Figueiredo</a></p>
  <img width="100%" src="https://capsule-render.vercel.app/api?type=waving&amp;color=0:2563EB,45:0D9488,100:0B1220&amp;height=120&amp;section=footer" alt="" />
</div>
