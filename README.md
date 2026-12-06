# Radar Urbano 📡🏙️
**Aplicativo Nativo Android em Java para Mapeamento Cidadão de Ocorrências Urbanas**

O **Radar Urbano** é um aplicativo Android nativo desenvolvido exclusivamente em **Java (Java 17)**, utilizando o Android SDK moderno, layouts em XML com **ViewBinding** ativado, componentes do **Material Design 3** e persistência local via **SQLite**.

O propósito do aplicativo é capacitar cidadãos a registrarem e acompanharem problemas de infraestrutura urbana em suas cidades (buracos na via, iluminação pública apagada ou quebrada, vazamentos de água, descarte irregular de lixo, etc.), integrando obrigatoriamente **5 recursos de hardware e conectividade do smartphone**:

---

## 🚀 Os 5 Recursos de Hardware e Conectividade Integrados

1. **📍 GPS (Localização Geográfica):**
   - Utiliza a biblioteca oficial `FusedLocationProviderClient` (`com.google.android.gms:play-services-location`) para captura de alta precisão de **Latitude** e **Longitude**.
   - Atualização em tempo real na tela de registro com botão dedicado de *"Atualizar GPS"*.

2. **🌐 Internet (Geocodificação Reversa & Mapa Interativo):**
   - **Geocodificação Reversa:** Conecta-se via `HttpURLConnection` à API pública do **OpenStreetMap Nominatim** (`https://nominatim.openstreetmap.org/reverse`) com cabeçalho `User-Agent` customizado para traduzir as coordenadas em endereço legível (Rua, Número, Bairro, Cidade e Estado).
   - **Mapa Interativo:** Na tela de detalhes, renderiza um `WebView` com **Leaflet.js** e camadas OpenStreetMap centralizadas com pino (marcador) e círculo de precisão no ponto exato da ocorrência.
   - **Monitoramento de Conexão:** Utiliza `ConnectivityManager` e `NetworkCapabilities` para exibir badges visuais de status (*Online* / *Offline*).

3. **📷 Câmera (Registro Fotográfico em Alta Resolução):**
   - Utiliza `ActivityResultContracts.TakePicture` integrado ao `FileProvider` (`androidx.core.content.FileProvider`).
   - Salva a foto com timestamp no diretório protegido do aplicativo (`getExternalFilesDir(Environment.DIRECTORY_PICTURES)`), com pré-visualização responsiva e decodificação eficiente (`inSampleSize`) para evitar `OutOfMemoryError`.

4. **🎙️ Microfone (Relato de Voz do Cidadão):**
   - Gravação de áudio via `MediaRecorder` com codificação em **AAC / MPEG-4 (`.m4a`)** salva no diretório interno do aplicativo.
   - Inclui cronômetro de gravação (`00:00`) e player embutido via `MediaPlayer` com botões Play/Pause, barra de progresso (`SeekBar`) e tempo decorrido, disponível tanto na tela de cadastro (para conferir o áudio antes de salvar) quanto na tela de detalhes.

5. **🧭 Giroscópio & Nivelamento (SensorManager):**
   - Monitoramento contínuo via `SensorManager` com `Sensor.TYPE_GYROSCOPE` e fallback inteligente para `Sensor.TYPE_ACCELEROMETER` (para compatibilidade com emuladores Android ou aparelhos de entrada).
   - Painel de telemetria em tempo real mostrando os eixos **X, Y e Z em rad/s** e indicador visual dinâmico (*Verde: Aparelho Estável - Ideal para Fotografar* / *Laranja: Em Movimento*). Os dados técnicos do sensor são persistidos junto à ocorrência.

---

## 🏗️ Arquitetura e Estrutura Técnica

- **Linguagem:** 100% Java (Java 17), sem dependências de Kotlin.
- **Banco de Dados Local:** `SQLiteOpenHelper` com padrão DAO (`OcorrenciaDao.java`), garantindo persistência completa de todos os campos e exclusão atômica de registros e arquivos associados (fotos e áudios).
- **Processamento Assíncrono:** Centralizado em `AppExecutors.java` utilizando `ExecutorService` (threads dedicadas de disco e rede) e `Handler(Looper.getMainLooper())`, eliminando o risco de `NetworkOnMainThreadException` e evitando o obsoleto `AsyncTask`.
- **Gerenciamento de Permissões:** Tratamento de permissões em tempo de execução via `ActivityResultContracts.RequestMultiplePermissions` para `CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION` e `ACCESS_COARSE_LOCATION`.

---

## 📁 Estrutura de Arquivos do Projeto

```
RadarUrbano/
├── build.gradle                          # Configuração Gradle de nível de projeto (AGP 8.2.2)
├── settings.gradle                       # Declaração do módulo :app e repositórios
├── gradle.properties                     # JVM args e flags do AndroidX
├── app/
│   ├── build.gradle                      # Dependências (Play Services, Material 3, ViewBinding)
│   ├── proguard-rules.pro                # Regras de ofuscação
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml       # Permissões, Activities e FileProvider
│           ├── assets/
│           │   └── leaflet_map.html      # Página HTML interativa com Leaflet.js e OSM
│           ├── java/com/radarurbano/app/
│           │   ├── MainActivity.java     # Lista de ocorrências e painel de status
│           │   ├── CadastroOcorrenciaActivity.java # Formulário com Câmera, GPS, Microfone e Giroscópio
│           │   ├── DetalhesOcorrenciaActivity.java # Foto expandida, Player e Mapa Web Leaflet
│           │   ├── adapter/
│           │   │   └── OcorrenciaAdapter.java # Adapter do RecyclerView com decodificação segura
│           │   ├── database/
│           │   │   ├── DatabaseHelper.java    # SQLiteOpenHelper (criação e upgrade da tabela)
│           │   │   └── OcorrenciaDao.java     # DAO para CRUD e limpeza física de arquivos
│           │   ├── model/
│           │   │   └── Ocorrencia.java        # Modelo de dados da ocorrência urbana
│           │   └── util/
│           │       ├── AppExecutors.java      # Gerenciador de threads assíncronas (Disk, Net, UI)
│           │       ├── AudioPlayerHelper.java # Controle de playback de áudio (MediaPlayer)
│           │       ├── AudioRecorderHelper.java # Gravador de voz em AAC/.m4a (MediaRecorder)
│           │       ├── GeocodingService.java  # Requisição HTTP GET ao Nominatim OpenStreetMap
│           │       ├── NetworkUtils.java      # Verificador de conectividade com a Internet
│           │       └── SensorTelemetryHelper.java # Leitura do Giroscópio e cálculo de estabilidade
│           └── res/
│               ├── drawable/                  # Ícones vetoriais XML e shapes customizados
│               ├── layout/                    # Layouts XML com Material Design 3
│               ├── values/                    # strings.xml, colors.xml e themes.xml (Material 3)
│               ├── values-night/              # Suporte a tema escuro (Dark Theme)
│               └── xml/file_paths.xml         # Caminhos seguros para o FileProvider
```

---

## 📲 Como Abrir e Executar no Android Studio

1. Abra o **Android Studio** (versão Iguana, Jellyfish, Koala ou superior recomendada).
2. Selecione **File > Open...** e aponte para a pasta deste projeto (`Edu 5 de dez`).
3. Aguarde o Android Studio realizar a sincronização do Gradle (*Sync Project with Gradle Files*).
4. Conecte um smartphone Android via USB com a **Depuração USB ativada**, ou inicialize um emulador com **Google Play Services** (API 24 ou superior).
5. Clique no botão **Run (Shift + F10)** para compilar e instalar o app.

---

## 🧪 Testando os Sensores no Emulador

- **Câmera:** O emulador do Android Studio possui suporte a emulação de cena virtual (VirtualScene) ou webcam do computador.
- **GPS:** Na janela de controles estendidos do emulador (*Extended Controls > Location*), você pode enviar qualquer coordenada de latitude/longitude (ex: `-23.561684, -46.655981` na Av. Paulista, SP) e clicar em *"Atualizar GPS"* no app para ver o endereço traduzido via Nominatim.
- **Giroscópio / Acelerômetro:** Na aba *Extended Controls > Virtual Sensors*, você pode rotacionar o aparelho virtual e observar os eixos X, Y e Z atualizando em tempo real e o indicador mudando entre "Aparelho Estável" e "Em Movimento".
- **Microfone:** Na aba *Extended Controls > Microphone*, garanta que o microfone do host esteja habilitado para gravar relatos de voz reais.
